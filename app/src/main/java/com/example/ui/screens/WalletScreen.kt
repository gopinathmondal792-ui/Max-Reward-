package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RewardUiState
import com.example.data.TransactionType
import com.example.i18n.LocalAppStrings
import com.example.ui.components.MaxRewardSubTopBar
import com.example.ui.components.PremiumWhiteCard
import com.example.ui.components.RoyalGradientCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue

@Composable
fun WalletScreen(
  uiState: RewardUiState,
  showBackButton: Boolean,
  onBack: () -> Unit,
  onNavigateWithdrawal: () -> Unit,
  onNavigateEarnDiamonds: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current
  var filterType by remember { mutableStateOf<TransactionType?>(null) }

  val filteredTransactions = remember(uiState.transactions, filterType) {
    if (filterType == null) {
      uiState.transactions
    } else {
      uiState.transactions.filter { it.type == filterType }
    }
  }

  Scaffold(
    topBar = {
      if (showBackButton) {
        MaxRewardSubTopBar(
          title = strings.walletTitle,
          coins = uiState.coins,
          diamonds = uiState.diamonds,
          onBack = onBack,
          onBalanceClick = {},
        )
      } else {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.walletTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = strings.cloudSyncBadge,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .testTag("wallet_screen"),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Wallet Summary Card
        item {
          RoyalGradientCard {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.totalBalance,
                style = MaterialTheme.typography.labelLarge,
                color = PureWhite.copy(alpha = 0.85f),
              )
              Text(
                text = "${strings.lifetimeEarned}: ${uiState.lifetimeCoins}",
                style = MaterialTheme.typography.labelMedium,
                color = PureWhite.copy(alpha = 0.82f),
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite.copy(alpha = 0.14f),
                modifier = Modifier.weight(1f),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Rounded.MonetizationOn,
                      contentDescription = strings.coins,
                      tint = ext.coinColor,
                      modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = strings.coins,
                      style = MaterialTheme.typography.labelMedium,
                      color = PureWhite.copy(alpha = 0.85f),
                    )
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = uiState.coins.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }

              Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite.copy(alpha = 0.14f),
                modifier = Modifier.weight(1f),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Rounded.Diamond,
                      contentDescription = strings.diamonds,
                      tint = Color(0xFF7DD3FC),
                      modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = strings.diamonds,
                      style = MaterialTheme.typography.labelMedium,
                      color = PureWhite.copy(alpha = 0.85f),
                    )
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = uiState.diamonds.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onNavigateWithdrawal,
                colors = ButtonDefaults.buttonColors(
                  containerColor = PureWhite,
                  contentColor = RoyalBlue,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(46.dp)
                  .testTag("wallet_withdraw_btn"),
              ) {
                Text(
                  text = strings.withdrawAction,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
              }
              Button(
                onClick = onNavigateEarnDiamonds,
                colors = ButtonDefaults.buttonColors(
                  containerColor = PureWhite.copy(alpha = 0.18f),
                  contentColor = PureWhite,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(46.dp)
                  .testTag("wallet_convert_btn"),
              ) {
                Text(
                  text = strings.convertAction,
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }

        item {
          SectionHeader(title = strings.transactionHistory)
          Spacer(modifier = Modifier.height(8.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val filters = listOf(
              null to strings.filterAll,
              TransactionType.EARNED to strings.filterEarned,
              TransactionType.CONVERTED to strings.filterConverted,
              TransactionType.WITHDRAWAL to strings.filterWithdrawals,
            )
            items(filters) { (type, label) ->
              FilterChip(
                selected = filterType == type,
                onClick = { filterType = type },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = PureWhite,
                ),
                modifier = Modifier.testTag("wallet_filter_${type?.name?.lowercase() ?: "all"}"),
              )
            }
          }
        }

        if (filteredTransactions.isEmpty()) {
          item {
            PremiumWhiteCard {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(
                  imageVector = Icons.Rounded.AccountBalanceWallet,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(36.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = strings.emptyTransactions,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        } else {
          items(filteredTransactions, key = { it.id }) { tx ->
            PremiumWhiteCard(modifier = Modifier.testTag("tx_item_${tx.id}")) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                val (icon, tint, bg) = when (tx.type) {
                  TransactionType.EARNED -> Triple(Icons.Rounded.ArrowDownward, ext.successColor, ext.successContainer)
                  TransactionType.CONVERTED -> Triple(Icons.Rounded.SwapHoriz, ext.diamondColor, ext.diamondContainer)
                  TransactionType.WITHDRAWAL -> Triple(Icons.Rounded.ArrowUpward, ext.pendingColor, ext.pendingContainer)
                  TransactionType.ADMIN_ADJUSTMENT -> Triple(Icons.Rounded.AdminPanelSettings, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                }
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = bg,
                  modifier = Modifier.size(42.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = icon,
                      contentDescription = null,
                      tint = tint,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = tx.title.resolve(uiState.language),
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Text(
                    text = tx.timestamp,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Column(horizontalAlignment = Alignment.End) {
                  if (tx.coinsDelta != 0) {
                    val prefix = if (tx.coinsDelta > 0) "+" else ""
                    Text(
                      text = "$prefix${tx.coinsDelta} 🪙",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = if (tx.coinsDelta > 0) ext.successColor else ext.pendingColor,
                    )
                  }
                  if (tx.diamondsDelta != 0) {
                    val prefix = if (tx.diamondsDelta > 0) "+" else ""
                    Text(
                      text = "$prefix${tx.diamondsDelta} 💎",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = ext.diamondColor,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
