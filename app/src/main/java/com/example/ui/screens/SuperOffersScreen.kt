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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.OfferCategory
import com.example.data.RewardUiState
import com.example.data.SuperOffer
import com.example.i18n.LocalAppStrings
import com.example.ui.components.BalancePillsRow
import com.example.ui.components.CoinRewardChip
import com.example.ui.components.DiamondRewardChip
import com.example.ui.components.MaxRewardSubTopBar
import com.example.ui.components.PremiumWhiteCard
import com.example.ui.components.RoyalGradientCard
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

@Composable
fun SuperOffersScreen(
  uiState: RewardUiState,
  showBackButton: Boolean,
  onCompleteOffer: (String) -> Unit,
  onBack: () -> Unit,
  onOpenWallet: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var selectedCategory by remember { mutableStateOf(OfferCategory.ALL) }
  var selectedOffer by remember { mutableStateOf<SuperOffer?>(null) }

  val filteredOffers = remember(uiState.superOffers, selectedCategory) {
    if (selectedCategory == OfferCategory.ALL) {
      uiState.superOffers
    } else {
      uiState.superOffers.filter { it.category == selectedCategory }
    }
  }

  Scaffold(
    topBar = {
      if (showBackButton) {
        MaxRewardSubTopBar(
          title = strings.superOffersTitle,
          coins = uiState.coins,
          diamonds = uiState.diamonds,
          onBack = onBack,
          onBalanceClick = onOpenWallet,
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
            text = strings.superOffersTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          BalancePillsRow(
            coins = uiState.coins,
            diamonds = uiState.diamonds,
            onClick = onOpenWallet,
          )
        }
      }
    },
    snackbarHost = { SnackbarHost(snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .testTag("super_offers_screen"),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          RoyalGradientCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite.copy(alpha = 0.18f),
                modifier = Modifier.size(44.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.LocalOffer,
                    contentDescription = null,
                    tint = PureWhite,
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = strings.superOffersTitle,
                  style = MaterialTheme.typography.titleLarge,
                  color = PureWhite,
                )
                Text(
                  text = strings.superOffersSubtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = PureWhite.copy(alpha = 0.85f),
                )
              }
            }
          }
        }

        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val categories = listOf(
              OfferCategory.ALL to strings.filterAll,
              OfferCategory.APPS to strings.filterApps,
              OfferCategory.SURVEYS to strings.filterSurveys,
              OfferCategory.SIGNUPS to strings.filterSignups,
            )
            items(categories) { (category, label) ->
              FilterChip(
                selected = selectedCategory == category,
                onClick = { selectedCategory = category },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = PureWhite,
                ),
                modifier = Modifier.testTag("offer_filter_${category.name.lowercase()}"),
              )
            }
          }
        }

        items(filteredOffers, key = { it.id }) { offer ->
          PremiumWhiteCard(
            onClick = { if (!offer.completed) selectedOffer = offer },
            modifier = Modifier.testTag("offer_card_${offer.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = offer.title.resolve(uiState.language),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = offer.description.resolve(uiState.language),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (offer.completed) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = strings.completed,
                  tint = ext.successColor,
                  modifier = Modifier.size(24.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CoinRewardChip(amount = offer.rewardCoins)
                DiamondRewardChip(amount = offer.rewardDiamonds)
              }

              Button(
                onClick = { selectedOffer = offer },
                enabled = !offer.completed,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("offer_start_${offer.id}"),
              ) {
                Text(
                  text = if (offer.completed) strings.completed else strings.startNow,
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      }
    }
  }

  selectedOffer?.let { offer ->
    AlertDialog(
      onDismissRequest = { selectedOffer = null },
      title = {
        Text(
          text = offer.title.resolve(uiState.language),
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = strings.offerStepsTitle,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          offer.steps.forEachIndexed { index, step ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.TaskAlt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "${index + 1}. ${step.resolve(uiState.language)}",
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }
          Spacer(modifier = Modifier.height(4.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CoinRewardChip(amount = offer.rewardCoins)
            DiamondRewardChip(amount = offer.rewardDiamonds)
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val id = offer.id
            selectedOffer = null
            onCompleteOffer(id)
            scope.launch { snackbarHostState.showSnackbar(strings.offerCompletedMsg) }
          },
          modifier = Modifier.testTag("offer_complete_confirm"),
        ) {
          Text(strings.completeOfferBtn)
        }
      },
      dismissButton = {
        TextButton(onClick = { selectedOffer = null }) {
          Text(strings.cancel)
        }
      },
    )
  }
}
