package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountStatus
import com.example.data.FirestoreTransaction
import com.example.data.FirestoreUserAccount
import com.example.data.FirestoreWithdrawalRequest
import com.example.data.LocalizedText
import com.example.data.MaxRewardRepository
import com.example.data.PayoutMethod
import com.example.data.RewardCatalog
import com.example.data.RewardUiState
import com.example.data.SpinSegment
import com.example.data.TransactionType
import com.example.data.UiPreferences
import com.example.data.WalletTransaction
import com.example.data.WithdrawalRequest
import com.example.data.WithdrawalStatus
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class MaxRewardViewModel(
  private val repository: MaxRewardRepository,
  private val currentUserId: String,
  private val firebaseUser: FirebaseUser,
  private val prefsFlow: StateFlow<UiPreferences>,
  private val pendingReferralCode: String,
  private val pendingDisplayName: String = "",
) : ViewModel() {

  private val latestAccount = MutableStateFlow<FirestoreUserAccount?>(null)
  private val isAdminFlag = MutableStateFlow(false)
  private val actionError = MutableStateFlow<String?>(null)

  init {
    viewModelScope.launch {
      repository.ensureUserAccountInitialized(firebaseUser, pendingReferralCode, pendingDisplayName)
        .onFailure { e -> actionError.value = e.localizedMessage }
      repository.checkAndBootstrapAdmin(firebaseUser)
        .onSuccess { isAdmin -> isAdminFlag.value = isAdmin }
    }
  }

  private fun formatTimestamp(ts: Timestamp?): String {
    if (ts == null) return "Syncing..."
    val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    return fmt.format(ts.toDate())
  }

  private fun unwrapError(error: Throwable, tag: String): String {
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val rootError = firestoreError ?: error
    Log.w(tag, "Stream error", rootError)
    return rootError.localizedMessage ?: "Failed to sync data"
  }

  private val accountFlow = repository.observeUserAccount(currentUserId)
    .catch { error ->
      actionError.value = unwrapError(error, "UserAccountFlow")
      emit(null)
    }

  private val transactionsFlow = repository.observeTransactions(currentUserId)
    .catch { error ->
      actionError.value = unwrapError(error, "TransactionsFlow")
      emit(emptyList())
    }

  private val withdrawalsFlow = repository.observeUserWithdrawals(currentUserId)
    .catch { error ->
      actionError.value = unwrapError(error, "WithdrawalsFlow")
      emit(emptyList())
    }

  val uiState: StateFlow<RewardUiState> = combine(
    accountFlow,
    transactionsFlow,
    withdrawalsFlow,
    prefsFlow,
    isAdminFlag,
  ) { account, transactions, withdrawals, prefs, isAdmin ->
    latestAccount.value = account
    val today = repository.todayUtcDateString()

    val mappedVideos = RewardCatalog.videos.map { v ->
      v.copy(watched = account != null && v.id in account.completedVideoIds)
    }
    val mappedOffers = RewardCatalog.offers.map { o ->
      o.copy(completed = account != null && o.id in account.completedOfferIds)
    }
    val mappedGames = RewardCatalog.partnerGames.map { g ->
      g.copy(claimed = account != null && g.id in account.claimedPartnerGameIds)
    }
    val mappedQuests = RewardCatalog.diamondQuests.map { q ->
      q.copy(claimed = account != null && q.id in account.claimedDiamondQuestIds)
    }
    val mappedTransactions = transactions.map { tx ->
      WalletTransaction(
        id = tx.id,
        title = LocalizedText(
          en = tx.titleEn,
          bn = tx.titleBn,
          hi = tx.titleHi,
        ),
        timestamp = formatTimestamp(tx.createdAt),
        coinsDelta = tx.coinsDelta.toInt(),
        diamondsDelta = tx.diamondsDelta.toInt(),
        type = TransactionType.safeFrom(tx.txType),
      )
    }
    val mappedWithdrawals = withdrawals.map { req ->
      WithdrawalRequest(
        id = req.id,
        method = PayoutMethod.safeFrom(req.method),
        coinsAmount = req.coinsAmount.toInt(),
        estimatedValueInr = req.estimatedValueInr,
        destinationId = req.destinationId,
        timestamp = formatTimestamp(req.createdAt),
        status = WithdrawalStatus.safeFrom(req.status),
        adminNote = req.adminNote,
      )
    }

    RewardUiState(
      isLoading = account == null,
      errorMessage = actionError.value,
      userId = currentUserId,
      userName = account?.displayName ?: (firebaseUser.displayName ?: "Max User"),
      userEmail = account?.email ?: (firebaseUser.email ?: ""),
      referralCode = account?.referralCode ?: "",
      accountStatus = AccountStatus.safeFrom(account?.accountStatus),
      isAdminUser = isAdmin,
      language = prefs.language,
      darkTheme = prefs.darkTheme,
      soundHapticsEnabled = prefs.soundHapticsEnabled,
      notificationsEnabled = prefs.notificationsEnabled,
      coins = account?.coins?.toInt() ?: 0,
      diamonds = account?.diamonds?.toInt() ?: 0,
      lifetimeCoins = account?.lifetimeCoins?.toInt() ?: 0,
      streakDays = account?.streakDays?.toInt() ?: 0,
      dailyCheckInClaimed = account?.lastCheckInDay == today,
      spinsRemaining = account?.spinsRemaining?.toInt() ?: 0,
      totalSpinsCount = account?.totalSpinsCount?.toInt() ?: 0,
      totalTasksCompleted = account?.totalTasksCompleted?.toInt() ?: 0,
      dailyChestOpened = account?.lastChestDay == today,
      videoTasks = mappedVideos,
      superOffers = mappedOffers,
      partnerGames = mappedGames,
      diamondQuests = mappedQuests,
      transactions = mappedTransactions,
      withdrawalRequests = mappedWithdrawals,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = RewardUiState(
      isLoading = true,
      userId = currentUserId,
      userName = firebaseUser.displayName ?: "Max User",
      userEmail = firebaseUser.email ?: "",
    ),
  )

  fun clearError() {
    actionError.value = null
  }

  fun updateUserName(newName: String) {
    viewModelScope.launch {
      repository.updateDisplayName(currentUserId, newName)
        .onFailure { actionError.value = it.localizedMessage }
    }
  }

  fun claimDailyCheckIn() {
    val account = latestAccount.value ?: return
    if (account.accountStatus == AccountStatus.SUSPENDED.name) return
    viewModelScope.launch {
      repository.claimDailyCheckIn(currentUserId, account)
        .onFailure { actionError.value = it.localizedMessage }
    }
  }

  fun completeVideoTask(videoId: String) {
    val account = latestAccount.value ?: return
    if (account.accountStatus == AccountStatus.SUSPENDED.name) return
    val video = RewardCatalog.videos.firstOrNull { it.id == videoId } ?: return
    viewModelScope.launch {
      repository.completeVideoTask(currentUserId, video, account)
        .onFailure { actionError.value = it.localizedMessage }
    }
  }

  fun completeSuperOffer(offerId: String) {
    val account = latestAccount.value ?: return
    if (account.accountStatus == AccountStatus.SUSPENDED.name) return
    val offer = RewardCatalog.offers.firstOrNull { it.id == offerId } ?: return
    viewModelScope.launch {
      repository.completeSuperOffer(currentUserId, offer, account)
        .onFailure { actionError.value = it.localizedMessage }
    }
  }

  fun creditMiniGameReward(gameTitle: LocalizedText, earnedCoins: Int) {
    val account = latestAccount.value ?: return
    if (account.accountStatus == AccountStatus.SUSPENDED.name) return
    viewModelScope.launch {
      repository.creditMiniGameReward(currentUserId, gameTitle, earnedCoins, account)
        .onFailure { actionError.value = it.localizedMessage }
    }
  }

  fun claimPartnerGame(gameId: String) {
    val account = latestAccount.value ?: return
    if (account.accountStatus == AccountStatus.SUSPENDED.name) return
    val game = RewardCatalog.partnerGames.firstOrNull { it.id == gameId } ?: return
    viewModelScope.launch {
      repository.claimPartnerGame(currentUserId, game, account)
        .onFailure { actionError.value = it.localizedMessage }
    }
  }

  fun openDailyDiamondChest() {
    val account = latestAccount.value ?: return
    if (account.accountStatus == AccountStatus.SUSPENDED.name) return
    viewModelScope.launch {
      repository.openDailyDiamondChest(currentUserId, account)
        .onFailure { actionError.value = it.localizedMessage }
    }
  }

  fun claimDiamondQuest(questId: String) {
    val account = latestAccount.value ?: return
    if (account.accountStatus == AccountStatus.SUSPENDED.name) return
    val quest = RewardCatalog.diamondQuests.firstOrNull { it.id == questId } ?: return
    viewModelScope.launch {
      repository.claimDiamondQuest(currentUserId, quest, account)
        .onFailure { actionError.value = it.localizedMessage }
    }
  }

  suspend fun convertDiamondsToCoins(): Boolean {
    val account = latestAccount.value ?: return false
    if (account.accountStatus == AccountStatus.SUSPENDED.name) return false
    return repository.convertDiamondsToCoins(currentUserId, account)
      .onFailure { actionError.value = it.localizedMessage }
      .getOrDefault(false)
  }

  fun recordSpinOutcome(segment: SpinSegment) {
    val account = latestAccount.value ?: return
    if (account.accountStatus == AccountStatus.SUSPENDED.name) return
    viewModelScope.launch {
      repository.recordSpinOutcome(currentUserId, segment, account)
        .onFailure { actionError.value = it.localizedMessage }
    }
  }

  fun grantBonusSpins() {
    val account = latestAccount.value ?: return
    if (account.accountStatus == AccountStatus.SUSPENDED.name) return
    viewModelScope.launch {
      repository.grantBonusSpins(currentUserId, account)
        .onFailure { actionError.value = it.localizedMessage }
    }
  }

  suspend fun submitWithdrawalRequest(
    method: PayoutMethod,
    coinsAmount: Int,
    destinationId: String,
  ): Boolean {
    val account = latestAccount.value ?: return false
    if (account.accountStatus == AccountStatus.SUSPENDED.name) return false
    return repository.submitWithdrawalRequest(currentUserId, account, method, coinsAmount, destinationId)
      .onFailure { actionError.value = it.localizedMessage }
      .getOrDefault(false)
  }
}
