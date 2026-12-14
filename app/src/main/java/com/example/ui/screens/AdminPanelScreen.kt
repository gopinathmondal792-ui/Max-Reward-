package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AccountStatus
import com.example.data.AdminDashboardUiState
import com.example.data.FirestoreUserAccount
import com.example.data.FirestoreWithdrawalRequest
import com.example.data.LedgerCategory
import com.example.data.LedgerEntryType
import com.example.data.WithdrawalStatus
import com.example.i18n.LocalAppStrings
import com.example.ui.components.PremiumWhiteCard
import com.example.ui.components.RoyalGradientCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
  uiState: AdminDashboardUiState,
  onAdjustUserBalance: (FirestoreUserAccount, Long, Long) -> Unit,
  onToggleUserStatus: (FirestoreUserAccount) -> Unit,
  onReviewWithdrawal: (FirestoreWithdrawalRequest, Boolean, String) -> Unit,
  onAddLedgerEntry: (String, LedgerCategory, LedgerEntryType, Double) -> Unit,
  onDeleteLedgerEntry: (String) -> Unit,
  onClearError: () -> Unit,
  onSwitchToUserApp: () -> Unit,
  onSignOut: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current
  val snackbarHostState = remember { SnackbarHostState() }

  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var showAddLedgerDialog by remember { mutableStateOf(false) }
  var reviewingWithdrawal by remember { mutableStateOf<Pair<FirestoreWithdrawalRequest, Boolean>?>(null) }
  var adjustingUser by remember { mutableStateOf<FirestoreUserAccount?>(null) }

  LaunchedEffect(uiState.errorMessage) {
    val err = uiState.errorMessage
    if (!err.isNullOrBlank()) {
      snackbarHostState.showSnackbar(err)
      onClearError()
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.AdminPanelSettings,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.adminDashboardTitle,
              style = MaterialTheme.typography.titleLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        },
        actions = {
          TextButton(
            onClick = onSwitchToUserApp,
            modifier = Modifier.testTag("admin_switch_user_btn"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Smartphone,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(strings.switchToUserView)
          }
          IconButton(
            onClick = onSignOut,
            modifier = Modifier.testTag("admin_sign_out_btn"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Logout,
              contentDescription = strings.signOut,
              tint = MaterialTheme.colorScheme.error,
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
        ),
      )
    },
    snackbarHost = { SnackbarHost(snackbarHostState) },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .padding(innerPadding)
        .testTag("admin_panel_screen"),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      val tabs = listOf(
        strings.adminPnlTab,
        "${strings.adminWithdrawalsTab} (${uiState.summary.pendingRequestsCount})",
        "${strings.adminUsersTab} (${uiState.summary.totalUsersCount})",
      )
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
      ) {
        tabs.forEachIndexed { index, title ->
          Tab(
            selected = selectedTab == index,
            onClick = { selectedTab = index },
            text = {
              Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
              )
            },
            modifier = Modifier.testTag("admin_tab_$index"),
          )
        }
      }

      if (uiState.isLoading) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      } else {
        when (selectedTab) {
          0 -> PnlDashboardTab(
            uiState = uiState,
            onOpenAddLedger = { showAddLedgerDialog = true },
            onDeleteLedgerEntry = onDeleteLedgerEntry,
          )
          1 -> WithdrawalsManagementTab(
            uiState = uiState,
            onReviewClick = { req, approve -> reviewingWithdrawal = req to approve },
          )
          else -> UsersManagementTab(
            uiState = uiState,
            onAdjustClick = { user -> adjustingUser = user },
            onToggleStatus = onToggleUserStatus,
          )
        }
      }
    }
  }

  if (showAddLedgerDialog) {
    AddLedgerEntryDialog(
      onDismiss = { showAddLedgerDialog = false },
      onConfirm = { title, category, type, amount ->
        onAddLedgerEntry(title, category, type, amount)
        showAddLedgerDialog = false
      },
    )
  }

  reviewingWithdrawal?.let { (request, approve) ->
    ReviewWithdrawalDialog(
      request = request,
      approve = approve,
      onDismiss = { reviewingWithdrawal = null },
      onConfirm = { note ->
        onReviewWithdrawal(request, approve, note)
        reviewingWithdrawal = null
      },
    )
  }

  adjustingUser?.let { target ->
    AdjustUserBalanceDialog(
      user = target,
      onDismiss = { adjustingUser = null },
      onConfirm = { coinDelta, diamondDelta ->
        onAdjustUserBalance(target, coinDelta, diamondDelta)
        adjustingUser = null
      },
    )
  }
}

@Composable
private fun PnlDashboardTab(
  uiState: AdminDashboardUiState,
  onOpenAddLedger: () -> Unit,
  onDeleteLedgerEntry: (String) -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current
  val summary = uiState.summary
  val isProfit = summary.netProfitLoss >= 0.0

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        RoyalGradientCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (isProfit) strings.netProfit else strings.netLoss,
              style = MaterialTheme.typography.titleMedium,
              color = PureWhite.copy(alpha = 0.88f),
            )
            Surface(
              shape = CircleShape,
              color = PureWhite.copy(alpha = 0.18f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = if (isProfit) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                  contentDescription = null,
                  tint = PureWhite,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (isProfit) "+P&L" else "-P&L",
                  style = MaterialTheme.typography.labelSmall,
                  color = PureWhite,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(6.dp))
          val sign = if (summary.netProfitLoss < 0) "-" else ""
          Text(
            text = "${sign}₹${String.format(Locale.US, "%.2f", abs(summary.netProfitLoss))}",
            style = MaterialTheme.typography.displayMedium,
            color = PureWhite,
            fontWeight = FontWeight.Bold,
          )

          Spacer(modifier = Modifier.height(16.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = PureWhite.copy(alpha = 0.14f),
              modifier = Modifier.weight(1f),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = strings.totalRevenue,
                  style = MaterialTheme.typography.labelMedium,
                  color = PureWhite.copy(alpha = 0.8f),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "₹${String.format(Locale.US, "%.2f", summary.totalRevenue)}",
                  style = MaterialTheme.typography.titleMedium,
                  color = PureWhite,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = PureWhite.copy(alpha = 0.14f),
              modifier = Modifier.weight(1f),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = strings.totalExpenses,
                  style = MaterialTheme.typography.labelMedium,
                  color = PureWhite.copy(alpha = 0.8f),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "₹${String.format(Locale.US, "%.2f", summary.totalExpenses)}",
                  style = MaterialTheme.typography.titleMedium,
                  color = PureWhite,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AdminMetricTile(
            label = strings.pendingLiability,
            value = "₹${String.format(Locale.US, "%.2f", summary.pendingPayoutLiability)}",
            modifier = Modifier.weight(1f),
          )
          AdminMetricTile(
            label = strings.totalUsersLabel,
            value = summary.totalUsersCount.toString(),
            modifier = Modifier.weight(1f),
          )
          AdminMetricTile(
            label = strings.coinsInCirculation,
            value = "${summary.totalCoinsInCirculation}",
            modifier = Modifier.weight(1f),
          )
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SectionHeader(
            title = strings.adminPnlTab,
            modifier = Modifier.weight(1f),
          )
          Button(
            onClick = onOpenAddLedger,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("add_ledger_entry_btn"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(strings.addLedgerEntry)
          }
        }
      }

      if (uiState.ledgerEntries.isEmpty()) {
        item {
          PremiumWhiteCard {
            Text(
              text = strings.emptyTransactions,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        items(uiState.ledgerEntries, key = { it.id }) { entry ->
          val isRev = LedgerEntryType.safeFrom(entry.entryType) == LedgerEntryType.REVENUE
          val cat = LedgerCategory.safeFrom(entry.category)
          PremiumWhiteCard(modifier = Modifier.testTag("ledger_item_${entry.id}")) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isRev) ext.successContainer else ext.pendingContainer,
                modifier = Modifier.size(42.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = if (isRev) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                    contentDescription = null,
                    tint = if (isRev) ext.successColor else ext.pendingColor,
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = entry.title,
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = cat.label,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = "${if (isRev) "+" else "-"}₹${String.format(Locale.US, "%.2f", entry.amountUsd)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (isRev) ext.successColor else MaterialTheme.colorScheme.error,
              )
              IconButton(onClick = { onDeleteLedgerEntry(entry.id) }) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = strings.cancel,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AdminMetricTile(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  PremiumWhiteCard(modifier = modifier) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun WithdrawalsManagementTab(
  uiState: AdminDashboardUiState,
  onReviewClick: (FirestoreWithdrawalRequest, Boolean) -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current
  var filterStatus by remember { mutableStateOf<WithdrawalStatus?>(null) }

  val filtered = remember(uiState.withdrawals, filterStatus) {
    if (filterStatus == null) uiState.withdrawals
    else uiState.withdrawals.filter { WithdrawalStatus.safeFrom(it.status) == filterStatus }
  }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val filters = listOf(
            null to strings.filterAll,
            WithdrawalStatus.PENDING to strings.statusPending,
            WithdrawalStatus.APPROVED to strings.statusApproved,
            WithdrawalStatus.REJECTED to strings.statusRejected,
          )
          items(filters) { (status, label) ->
            FilterChip(
              selected = filterStatus == status,
              onClick = { filterStatus = status },
              label = { Text(label) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = PureWhite,
              ),
            )
          }
        }
      }

      if (filtered.isEmpty()) {
        item {
          PremiumWhiteCard {
            Text(
              text = strings.noRequestsYet,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        items(filtered, key = { it.id }) { req ->
          val status = WithdrawalStatus.safeFrom(req.status)
          val (chipColor, chipTextColor, statusLabel) = when (status) {
            WithdrawalStatus.PENDING -> Triple(ext.pendingContainer, ext.pendingColor, strings.statusPending)
            WithdrawalStatus.APPROVED -> Triple(ext.successContainer, ext.successColor, strings.statusApproved)
            WithdrawalStatus.REJECTED -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error, strings.statusRejected)
          }

          PremiumWhiteCard(modifier = Modifier.testTag("admin_withdrawal_${req.id}")) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${req.userName} (${req.method})",
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = req.userEmail,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "${req.coinsAmount} ${strings.coins} • ₹${String.format(Locale.US, "%.2f", req.estimatedValueInr)}",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "${strings.destinationIdLabel}: ${req.destinationId}",
                  style = MaterialTheme.typography.bodyMedium,
                )
                if (!req.adminNote.isNullOrBlank()) {
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "Note: ${req.adminNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Surface(
                shape = RoundedCornerShape(50),
                color = chipColor,
              ) {
                Text(
                  text = statusLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = chipTextColor,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
              }
            }

            if (status == WithdrawalStatus.PENDING) {
              Spacer(modifier = Modifier.height(12.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = { onReviewClick(req, true) },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = ext.successColor,
                    contentColor = PureWhite,
                  ),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("approve_withdrawal_${req.id}"),
                ) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(strings.approveBtn)
                }
                OutlinedButton(
                  onClick = { onReviewClick(req, false) },
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("reject_withdrawal_${req.id}"),
                ) {
                  Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(strings.rejectBtn)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun UsersManagementTab(
  uiState: AdminDashboardUiState,
  onAdjustClick: (FirestoreUserAccount) -> Unit,
  onToggleStatus: (FirestoreUserAccount) -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current
  var searchQuery by rememberSaveable { mutableStateOf("") }

  val filteredUsers = remember(uiState.users, searchQuery) {
    val q = searchQuery.trim().lowercase(Locale.US)
    if (q.isEmpty()) uiState.users
    else uiState.users.filter {
      it.displayName.lowercase(Locale.US).contains(q) ||
        it.email.lowercase(Locale.US).contains(q) ||
        it.referralCode.lowercase(Locale.US).contains(q)
    }
  }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          placeholder = { Text("Search users by name or email...") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_user_search"),
        )
      }

      items(filteredUsers, key = { it.userId }) { user ->
        val status = AccountStatus.safeFrom(user.accountStatus)
        val isActive = status == AccountStatus.ACTIVE
        PremiumWhiteCard(modifier = Modifier.testTag("admin_user_${user.userId}")) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = user.displayName,
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = user.email,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "${user.coins} 🪙  •  ${user.diamonds} 💎  •  Code: ${user.referralCode}",
                style = MaterialTheme.typography.labelLarge,
                color = RoyalBlue,
              )
            }

            Surface(
              shape = RoundedCornerShape(50),
              color = if (isActive) ext.successContainer else MaterialTheme.colorScheme.errorContainer,
            ) {
              Text(
                text = status.name,
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) ext.successColor else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = { onAdjustClick(user) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("adjust_user_${user.userId}"),
            ) {
              Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.adjustBalanceBtn)
            }

            OutlinedButton(
              onClick = { onToggleStatus(user) },
              border = BorderStroke(
                1.dp,
                if (isActive) MaterialTheme.colorScheme.error.copy(alpha = 0.5f) else ext.successColor.copy(alpha = 0.6f),
              ),
              colors = ButtonDefaults.outlinedButtonColors(
                contentColor = if (isActive) MaterialTheme.colorScheme.error else ext.successColor,
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("toggle_status_${user.userId}"),
            ) {
              Icon(
                imageVector = if (isActive) Icons.Rounded.PersonOff else Icons.Rounded.PersonOutline,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (isActive) strings.suspendBtn else strings.activateBtn)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AddLedgerEntryDialog(
  onDismiss: () -> Unit,
  onConfirm: (String, LedgerCategory, LedgerEntryType, Double) -> Unit,
) {
  val strings = LocalAppStrings.current
  var title by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(LedgerCategory.AD_REVENUE) }
  var amountText by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.addLedgerEntry) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Description") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(LedgerCategory.entries) { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat.label) },
            )
          }
        }
        OutlinedTextField(
          value = amountText,
          onValueChange = { input ->
            amountText = input.filter { it.isDigit() || it == '.' }
          },
          label = { Text("Amount (₹)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      val amount = amountText.toDoubleOrNull()
      Button(
        onClick = {
          if (title.trim().length >= 2 && amount != null && amount >= 0.0) {
            onConfirm(title, selectedCategory, selectedCategory.defaultType, amount)
          }
        },
        enabled = title.trim().length >= 2 && amount != null && amount >= 0.0,
      ) {
        Text(strings.save)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    },
  )
}

@Composable
private fun ReviewWithdrawalDialog(
  request: FirestoreWithdrawalRequest,
  approve: Boolean,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  val strings = LocalAppStrings.current
  var note by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(if (approve) strings.approveBtn else strings.rejectBtn)
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "${request.userName} • ${request.coinsAmount} ${strings.coins} (₹${String.format(Locale.US, "%.2f", request.estimatedValueInr)})",
          style = MaterialTheme.typography.titleSmall,
        )
        Text(
          text = "${request.method}: ${request.destinationId}",
          style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("Admin Note (Optional)") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(note) },
        colors = if (approve) {
          ButtonDefaults.buttonColors()
        } else {
          ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        },
      ) {
        Text(if (approve) strings.approveBtn else strings.rejectBtn)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    },
  )
}

@Composable
private fun AdjustUserBalanceDialog(
  user: FirestoreUserAccount,
  onDismiss: () -> Unit,
  onConfirm: (Long, Long) -> Unit,
) {
  val strings = LocalAppStrings.current
  var coinDeltaInput by remember { mutableStateOf("0") }
  var diamondDeltaInput by remember { mutableStateOf("0") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("${strings.adjustBalanceBtn}: ${user.displayName}") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Current: ${user.coins} 🪙 • ${user.diamonds} 💎",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        OutlinedTextField(
          value = coinDeltaInput,
          onValueChange = { s -> coinDeltaInput = s.filter { it.isDigit() || it == '-' } },
          label = { Text("Coins Delta (+/-)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = diamondDeltaInput,
          onValueChange = { s -> diamondDeltaInput = s.filter { it.isDigit() || it == '-' } },
          label = { Text("Diamonds Delta (+/-)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      val coinsDelta = coinDeltaInput.toLongOrNull()
      val diamondsDelta = diamondDeltaInput.toLongOrNull()
      Button(
        onClick = {
          if (coinsDelta != null && diamondsDelta != null) {
            onConfirm(coinsDelta, diamondsDelta)
          }
        },
        enabled = coinsDelta != null && diamondsDelta != null && (coinsDelta != 0L || diamondsDelta != 0L),
      ) {
        Text(strings.save)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    },
  )
}
