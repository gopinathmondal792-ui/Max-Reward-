package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.PayoutMethod
import com.example.data.RewardUiState
import com.example.data.WithdrawalStatus
import com.example.i18n.LocalAppStrings
import com.example.ui.components.MaxRewardSubTopBar
import com.example.ui.components.PremiumWhiteCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

@Composable
fun WithdrawalScreen(
  uiState: RewardUiState,
  onSubmitWithdrawal: suspend (PayoutMethod, Int, String) -> Boolean,
  onBack: () -> Unit,
  onOpenWallet: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var selectedMethod by rememberSaveable { mutableStateOf(PayoutMethod.UPI) }
  var amountInput by rememberSaveable { mutableStateOf("500") }
  var destinationId by rememberSaveable { mutableStateOf("") }
  var isSubmitting by remember { mutableStateOf(false) }
  var showSubmittedDialog by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      MaxRewardSubTopBar(
        title = strings.withdrawalTitle,
        coins = uiState.coins,
        diamonds = uiState.diamonds,
        onBack = onBack,
        onBalanceClick = onOpenWallet,
      )
    },
    snackbarHost = { SnackbarHost(snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .testTag("withdrawal_screen"),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Explicit Demo Mode Disclaimer Banner
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = strings.withdrawalInfoTitle,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = strings.withdrawalInfoBody,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          }
        }

        // Payout Method Picker
        item {
          PremiumWhiteCard {
            Text(
              text = strings.selectMethod,
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              val pairs = PayoutMethod.entries.chunked(2)
              pairs.forEach { rowMethods ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  rowMethods.forEach { method ->
                    val active = method == selectedMethod
                    val icon = when (method) {
                      PayoutMethod.UPI -> Icons.Rounded.AccountBalanceWallet
                      PayoutMethod.PAYPAL -> Icons.Rounded.Payment
                      PayoutMethod.BANK -> Icons.Rounded.AccountBalance
                      PayoutMethod.GIFT_CARD -> Icons.Rounded.CardGiftcard
                    }
                    Surface(
                      shape = RoundedCornerShape(16.dp),
                      color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                      border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) MaterialTheme.colorScheme.primary else ext.cardBorder,
                      ),
                      modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedMethod = method }
                        .testTag("payout_method_${method.name.lowercase()}"),
                    ) {
                      Column(modifier = Modifier.padding(12.dp)) {
                        Icon(
                          imageVector = icon,
                          contentDescription = method.displayName,
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                          text = method.displayName,
                          style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                          text = "Min ${method.minCoins} 🪙",
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Amount & Destination Input
        item {
          PremiumWhiteCard {
            OutlinedTextField(
              value = amountInput,
              onValueChange = { input ->
                amountInput = input.filter { it.isDigit() }
              },
              label = { Text(strings.enterAmountCoins) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("withdrawal_amount_input"),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("500", "1000", "1500").forEach { preset ->
                FilterChip(
                  selected = amountInput == preset,
                  onClick = { amountInput = preset },
                  label = { Text("$preset 🪙") },
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = destinationId,
              onValueChange = { destinationId = it },
              label = { Text(strings.destinationIdLabel) },
              placeholder = { Text(strings.destinationHint) },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("withdrawal_destination_input"),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
              onClick = {
                if (isSubmitting) return@Button
                val coins = amountInput.toIntOrNull() ?: 0
                scope.launch {
                  isSubmitting = true
                  val ok = onSubmitWithdrawal(selectedMethod, coins, destinationId)
                  isSubmitting = false
                  if (ok) {
                    destinationId = ""
                    showSubmittedDialog = true
                  } else {
                    snackbarHostState.showSnackbar(strings.invalidWithdrawalMsg)
                  }
                }
              },
              enabled = !isSubmitting,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_withdrawal_button"),
            ) {
              if (isSubmitting) {
                CircularProgressIndicator(
                  color = PureWhite,
                  strokeWidth = 2.dp,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
              }
              Text(strings.submitRequestBtn, style = MaterialTheme.typography.labelLarge)
            }
          }
        }

        // Recent Requests (strictly Pending Review Demo — no fake paid confirmations)
        item {
          SectionHeader(title = strings.recentRequestsTitle)
        }

        if (uiState.withdrawalRequests.isEmpty()) {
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
          items(uiState.withdrawalRequests, key = { it.id }) { req ->
            val (badgeBg, badgeFg, badgeIcon, badgeLabel) = when (req.status) {
              WithdrawalStatus.PENDING -> listOf(ext.pendingContainer, ext.pendingColor, Icons.Rounded.Schedule, strings.statusPending)
              WithdrawalStatus.APPROVED -> listOf(ext.successContainer, ext.successColor, Icons.Rounded.CheckCircle, strings.statusApproved)
              WithdrawalStatus.REJECTED -> listOf(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error, Icons.Rounded.Cancel, strings.statusRejected)
            }
            @Suppress("UNCHECKED_CAST")
            val bgColor = badgeBg as androidx.compose.ui.graphics.Color
            @Suppress("UNCHECKED_CAST")
            val fgColor = badgeFg as androidx.compose.ui.graphics.Color
            val iconVec = badgeIcon as androidx.compose.ui.graphics.vector.ImageVector
            val statusStr = badgeLabel as String

            PremiumWhiteCard(modifier = Modifier.testTag("withdrawal_req_${req.id}")) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${req.method.displayName} • ${req.coinsAmount} ${strings.coins}",
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "${req.destinationId} • ${req.timestamp}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (!req.adminNote.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = req.adminNote,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
                Surface(
                  shape = RoundedCornerShape(50),
                  color = bgColor,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = iconVec,
                      contentDescription = null,
                      tint = fgColor,
                      modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = statusStr,
                      style = MaterialTheme.typography.labelSmall,
                      color = fgColor,
                      fontWeight = FontWeight.Bold,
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

  if (showSubmittedDialog) {
    AlertDialog(
      onDismissRequest = { showSubmittedDialog = false },
      title = { Text(strings.requestSubmittedTitle) },
      text = { Text(strings.requestSubmittedBody) },
      confirmButton = {
        Button(
          onClick = { showSubmittedDialog = false },
          modifier = Modifier.testTag("withdrawal_demo_dialog_ok"),
        ) {
          Text(strings.confirm)
        }
      },
    )
  }
}
