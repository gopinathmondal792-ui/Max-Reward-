package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccountStatus
import com.example.data.RewardUiState
import com.example.i18n.LocalAppStrings
import com.example.ui.components.BalancePillsRow
import com.example.ui.components.CoinRewardChip
import com.example.ui.components.DiamondRewardChip
import com.example.ui.components.PremiumWhiteCard
import com.example.ui.components.RoyalGradientCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue

@Composable
fun HomeDashboardScreen(
  uiState: RewardUiState,
  onClaimDailyCheckIn: () -> Unit,
  onNavigateWatchEarn: () -> Unit,
  onNavigateSuperOffers: () -> Unit,
  onNavigatePlayGames: () -> Unit,
  onNavigateEarnDiamonds: () -> Unit,
  onNavigateSpinWin: () -> Unit,
  onNavigateWallet: () -> Unit,
  onNavigateWithdrawal: () -> Unit,
  onNavigateSettings: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current
  val firstName = uiState.userName.substringBefore(" ")

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("home_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 640.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Top Greeting & Balance Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "${strings.helloUser}, $firstName",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = "${strings.cloudSyncBadge} • ${strings.safeTestModeBadge}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            BalancePillsRow(
              coins = uiState.coins,
              diamonds = uiState.diamonds,
              onClick = onNavigateWallet,
            )
            IconButton(
              onClick = onNavigateSettings,
              modifier = Modifier.testTag("home_settings_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = strings.settingsTitle,
                tint = MaterialTheme.colorScheme.onBackground,
              )
            }
          }
        }
      }

      if (uiState.accountStatus == AccountStatus.SUSPENDED) {
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = strings.accountSuspendedNotice,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
      }

      // Royal Blue Hero Balance Card with Artwork Overlay
      item {
        RoyalGradientCard {
          Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Text(
                text = strings.totalBalance,
                style = MaterialTheme.typography.labelLarge,
                color = PureWhite.copy(alpha = 0.82f),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Rounded.MonetizationOn,
                      contentDescription = strings.coins,
                      tint = ext.coinColor,
                      modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = uiState.coins.toString(),
                      style = MaterialTheme.typography.headlineLarge,
                      color = PureWhite,
                    )
                  }
                  Text(
                    text = strings.coins,
                    style = MaterialTheme.typography.labelMedium,
                    color = PureWhite.copy(alpha = 0.78f),
                  )
                }

                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Rounded.Diamond,
                      contentDescription = strings.diamonds,
                      tint = Color(0xFF7DD3FC),
                      modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = uiState.diamonds.toString(),
                      style = MaterialTheme.typography.headlineLarge,
                      color = PureWhite,
                    )
                  }
                  Text(
                    text = strings.diamonds,
                    style = MaterialTheme.typography.labelMedium,
                    color = PureWhite.copy(alpha = 0.78f),
                  )
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = onNavigateWallet,
                  colors = ButtonDefaults.buttonColors(
                    containerColor = PureWhite,
                    contentColor = RoyalBlue,
                  ),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("hero_wallet_button"),
                ) {
                  Text(
                    text = strings.walletTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Button(
                  onClick = onNavigateWithdrawal,
                  colors = ButtonDefaults.buttonColors(
                    containerColor = PureWhite.copy(alpha = 0.18f),
                    contentColor = PureWhite,
                  ),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("hero_withdraw_button"),
                ) {
                  Text(
                    text = strings.withdrawAction,
                    style = MaterialTheme.typography.labelLarge,
                  )
                }
              }
            }
          }
        }
      }

      // Daily Streak Check-In Card
      item {
        PremiumWhiteCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.dailyCheckIn,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            CoinRewardChip(amount = 50)
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            (1..7).forEach { day ->
              val completed = day <= uiState.streakDays
              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
              ) {
                Column(
                  modifier = Modifier.padding(vertical = 8.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "${strings.dayPrefix.take(1)}$day",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (completed) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Icon(
                    imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = if (completed) PureWhite else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Button(
            onClick = onClaimDailyCheckIn,
            enabled = !uiState.dailyCheckInClaimed && uiState.accountStatus == AccountStatus.ACTIVE,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("claim_daily_checkin_button"),
          ) {
            Text(
              text = if (uiState.dailyCheckInClaimed) strings.checkedInToday else strings.claimDailyBonus,
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }

      // 6-Module Earning Hub Grid
      item {
        SectionHeader(title = strings.earningHub)
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            EarningActionTile(
              title = strings.quickWatchEarn,
              badge = "${uiState.videoTasks.count { !it.watched }}",
              icon = Icons.Rounded.PlayCircleFilled,
              accent = RoyalBlue,
              testTag = "tile_watch_earn",
              onClick = onNavigateWatchEarn,
              modifier = Modifier.weight(1f),
            )
            EarningActionTile(
              title = strings.quickSuperOffers,
              badge = "${uiState.superOffers.count { !it.completed }}",
              icon = Icons.Rounded.LocalOffer,
              accent = Color(0xFF0284C7),
              testTag = "tile_super_offers",
              onClick = onNavigateSuperOffers,
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            EarningActionTile(
              title = strings.quickPlayGames,
              badge = "2x",
              icon = Icons.Rounded.SportsEsports,
              accent = Color(0xFF2563EB),
              testTag = "tile_play_games",
              onClick = onNavigatePlayGames,
              modifier = Modifier.weight(1f),
            )
            EarningActionTile(
              title = strings.quickEarnDiamonds,
              badge = "+💎",
              icon = Icons.Rounded.Diamond,
              accent = DiamondCyan,
              testTag = "tile_earn_diamonds",
              onClick = onNavigateEarnDiamonds,
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            EarningActionTile(
              title = strings.quickSpinWin,
              badge = "${uiState.spinsRemaining}",
              icon = Icons.Rounded.Casino,
              accent = Color(0xFF1D4ED8),
              testTag = "tile_spin_win",
              onClick = onNavigateSpinWin,
              modifier = Modifier.weight(1f),
            )
            EarningActionTile(
              title = strings.quickWithdraw,
              badge = "UPI",
              icon = Icons.Rounded.AccountBalanceWallet,
              accent = Color(0xFF0F766E),
              testTag = "tile_withdrawal",
              onClick = onNavigateWithdrawal,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Visual Featured Banner Card
      item {
        SectionHeader(
          title = strings.featuredHighlights,
          actionLabel = strings.viewAll,
          onActionClick = onNavigateSuperOffers,
        )
        Spacer(modifier = Modifier.height(10.dp))

        PremiumWhiteCard(
          onClick = onNavigateSpinWin,
          modifier = Modifier.testTag("featured_spin_banner"),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(136.dp)
              .clip(RoundedCornerShape(16.dp)),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_hero_rewards),
              contentDescription = strings.quickSpinWin,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(
                      Color(0xCC0B3D91),
                      Color(0x55155EEF),
                      Color.Transparent,
                    ),
                  ),
                )
                .padding(16.dp),
            ) {
              Column(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = strings.spinWinTitle,
                  style = MaterialTheme.typography.titleLarge,
                  color = PureWhite,
                )
                Text(
                  text = strings.spinWinSubtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = PureWhite.copy(alpha = 0.9f),
                  modifier = Modifier.widthIn(max = 220.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  CoinRewardChip(amount = 200)
                  DiamondRewardChip(amount = 15)
                }
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

@Composable
private fun EarningActionTile(
  title: String,
  badge: String,
  icon: ImageVector,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  PremiumWhiteCard(
    onClick = onClick,
    modifier = modifier.testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Top,
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(24.dp),
          )
        }
      }
      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
      ) {
        Text(
          text = badge,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
