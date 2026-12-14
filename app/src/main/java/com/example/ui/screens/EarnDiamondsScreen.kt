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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RewardUiState
import com.example.i18n.LocalAppStrings
import com.example.ui.components.DiamondRewardChip
import com.example.ui.components.MaxRewardSubTopBar
import com.example.ui.components.PremiumWhiteCard
import com.example.ui.components.RoyalGradientCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import kotlinx.coroutines.launch

@Composable
fun EarnDiamondsScreen(
  uiState: RewardUiState,
  onOpenChest: () -> Unit,
  onClaimQuest: (String) -> Unit,
  onConvertDiamonds: suspend () -> Boolean,
  onBack: () -> Unit,
  onOpenWallet: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var isConverting by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      MaxRewardSubTopBar(
        title = strings.earnDiamondsTitle,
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
        .testTag("earn_diamonds_screen"),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Mystery Diamond Chest Card
        item {
          RoyalGradientCard {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhite.copy(alpha = 0.18f),
                modifier = Modifier.size(62.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Diamond,
                    contentDescription = strings.diamonds,
                    tint = Color(0xFF7DD3FC),
                    modifier = Modifier.size(34.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.mysteryChestTitle,
                  style = MaterialTheme.typography.titleLarge,
                  color = PureWhite,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = strings.mysteryChestDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = PureWhite.copy(alpha = 0.85f),
                )
              }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
              onClick = {
                onOpenChest()
                scope.launch { snackbarHostState.showSnackbar("+15 ${strings.diamonds}") }
              },
              enabled = !uiState.dailyChestOpened,
              colors = ButtonDefaults.buttonColors(
                containerColor = PureWhite,
                contentColor = RoyalBlue,
                disabledContainerColor = PureWhite.copy(alpha = 0.3f),
                disabledContentColor = PureWhite,
              ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_diamond_chest_btn"),
            ) {
              Icon(
                imageVector = if (uiState.dailyChestOpened) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (uiState.dailyChestOpened) strings.chestOpenedLabel else strings.openChestBtn,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        // Convert Diamonds -> Coins Card
        item {
          PremiumWhiteCard(modifier = Modifier.testTag("convert_diamonds_card")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.diamondContainer,
                modifier = Modifier.size(44.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = null,
                    tint = ext.diamondColor,
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.convertSectionTitle,
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = strings.convertDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
              onClick = {
                if (isConverting) return@Button
                scope.launch {
                  isConverting = true
                  val ok = onConvertDiamonds()
                  isConverting = false
                  snackbarHostState.showSnackbar(
                    if (ok) strings.convertedMsg else strings.notEnoughDiamonds,
                  )
                }
              },
              enabled = !isConverting,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("convert_diamonds_button"),
            ) {
              Text(strings.convertBtn, style = MaterialTheme.typography.labelLarge)
            }
          }
        }

        item {
          SectionHeader(title = strings.diamondQuestsTitle)
        }

        items(uiState.diamondQuests, key = { it.id }) { quest ->
          PremiumWhiteCard(modifier = Modifier.testTag("diamond_quest_${quest.id}")) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = quest.title.resolve(uiState.language),
                  style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = quest.subtitle.resolve(uiState.language),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                DiamondRewardChip(amount = quest.rewardDiamonds)
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                onClick = {
                  onClaimQuest(quest.id)
                  scope.launch {
                    snackbarHostState.showSnackbar("+${quest.rewardDiamonds} ${strings.diamonds}")
                  }
                },
                enabled = !quest.claimed,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("claim_diamond_quest_${quest.id}"),
              ) {
                Text(if (quest.claimed) strings.claimed else strings.claim)
              }
            }
          }
        }
      }
    }
  }
}
