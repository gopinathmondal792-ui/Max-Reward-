package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountStatus
import com.example.data.AdminDashboardUiState
import com.example.data.AdminPnlSummary
import com.example.data.FirestoreUserAccount
import com.example.data.FirestoreWithdrawalRequest
import com.example.data.LedgerCategory
import com.example.data.LedgerEntryType
import com.example.data.MaxRewardRepository
import com.example.data.WithdrawalStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
  private val repository: MaxRewardRepository,
) : ViewModel() {

  private val adminError = MutableStateFlow<String?>(null)

  private fun unwrapError(error: Throwable, tag: String): String {
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val rootError = firestoreError ?: error
    Log.w(tag, "Admin stream error", rootError)
    return rootError.localizedMessage ?: "Admin sync error"
  }

  private val usersFlow = repository.observeAllUsers()
    .catch { e ->
      adminError.value = unwrapError(e, "AdminUsersFlow")
      emit(emptyList())
    }

  private val withdrawalsFlow = repository.observeAllWithdrawals()
    .catch { e ->
      adminError.value = unwrapError(e, "AdminWithdrawalsFlow")
      emit(emptyList())
    }

  private val ledgerFlow = repository.observePlatformLedger()
    .catch { e ->
      adminError.value = unwrapError(e, "AdminLedgerFlow")
      emit(emptyList())
    }

  val uiState: StateFlow<AdminDashboardUiState> = combine(
    usersFlow,
    withdrawalsFlow,
    ledgerFlow,
    adminError,
  ) { users, withdrawals, ledger, err ->
    val totalRevenue = ledger
      .filter { LedgerEntryType.safeFrom(it.entryType) == LedgerEntryType.REVENUE }
      .sumOf { it.amountUsd }

    val totalExpenses = ledger
      .filter { LedgerEntryType.safeFrom(it.entryType) == LedgerEntryType.EXPENSE }
      .sumOf { it.amountUsd }

    val pendingWithdrawals = withdrawals.filter {
      WithdrawalStatus.safeFrom(it.status) == WithdrawalStatus.PENDING
    }
    val pendingLiability = pendingWithdrawals.sumOf { it.estimatedValueInr }
    val totalCoins = users.sumOf { it.coins }

    AdminDashboardUiState(
      isLoading = false,
      errorMessage = err,
      users = users,
      withdrawals = withdrawals,
      ledgerEntries = ledger,
      summary = AdminPnlSummary(
        totalRevenue = totalRevenue,
        totalExpenses = totalExpenses,
        netProfitLoss = totalRevenue - totalExpenses,
        pendingPayoutLiability = pendingLiability,
        totalUsersCount = users.size,
        totalCoinsInCirculation = totalCoins,
        pendingRequestsCount = pendingWithdrawals.size,
      ),
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = AdminDashboardUiState(isLoading = true),
  )

  fun clearError() {
    adminError.value = null
  }

  fun adjustUserBalance(targetUser: FirestoreUserAccount, coinDelta: Long, diamondDelta: Long) {
    viewModelScope.launch {
      repository.adminAdjustUserBalance(targetUser, coinDelta, diamondDelta)
        .onFailure { adminError.value = it.localizedMessage }
    }
  }

  fun toggleUserStatus(targetUser: FirestoreUserAccount) {
    val current = AccountStatus.safeFrom(targetUser.accountStatus)
    val next = if (current == AccountStatus.ACTIVE) AccountStatus.SUSPENDED else AccountStatus.ACTIVE
    viewModelScope.launch {
      repository.adminSetUserStatus(targetUser.userId, next)
        .onFailure { adminError.value = it.localizedMessage }
    }
  }

  fun reviewWithdrawal(request: FirestoreWithdrawalRequest, approve: Boolean, note: String) {
    viewModelScope.launch {
      repository.adminReviewWithdrawal(request, approve, note)
        .onFailure { adminError.value = it.localizedMessage }
    }
  }

  fun addLedgerEntry(title: String, category: LedgerCategory, entryType: LedgerEntryType, amount: Double) {
    viewModelScope.launch {
      repository.adminAddLedgerEntry(title, category, entryType, amount)
        .onFailure { adminError.value = it.localizedMessage }
    }
  }

  fun deleteLedgerEntry(entryId: String) {
    viewModelScope.launch {
      repository.adminDeleteLedgerEntry(entryId)
        .onFailure { adminError.value = it.localizedMessage }
    }
  }
}
