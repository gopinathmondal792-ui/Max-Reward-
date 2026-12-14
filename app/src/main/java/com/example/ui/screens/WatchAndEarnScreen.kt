package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.RewardUiState
import com.example.data.VideoTask
import com.example.i18n.LocalAppStrings
import com.example.ui.components.CoinRewardChip
import com.example.ui.components.MaxRewardSubTopBar
import com.example.ui.components.PremiumWhiteCard
import com.example.ui.components.RoyalGradientCard
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun WatchAndEarnScreen(
  uiState: RewardUiState,
  onCompleteVideo: (String) -> Unit,
  onBack: () -> Unit,
  onOpenWallet: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var activeVideo by remember { mutableStateOf<VideoTask?>(null) }
  var secondsLeft by remember { mutableIntStateOf(5) }

  LaunchedEffect(activeVideo?.id) {
    if (activeVideo != null) {
      secondsLeft = 5
      while (secondsLeft > 0) {
        delay(1000L)
        secondsLeft -= 1
      }
    }
  }

  val watchedCount = uiState.videoTasks.count { it.watched }
  val totalCount = uiState.videoTasks.size

  Scaffold(
    topBar = {
      MaxRewardSubTopBar(
        title = strings.watchEarnTitle,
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
        .testTag("watch_earn_screen"),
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
            Text(
              text = strings.watchEarnSubtitle,
              style = MaterialTheme.typography.titleMedium,
              color = PureWhite,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.dailyWatchLimit,
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite.copy(alpha = 0.85f),
              )
              Text(
                text = "$watchedCount / $totalCount",
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
              progress = { if (totalCount > 0) watchedCount.toFloat() / totalCount else 0f },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
              color = PureWhite,
              trackColor = PureWhite.copy(alpha = 0.25f),
            )
          }
        }

        items(uiState.videoTasks, key = { it.id }) { video ->
          PremiumWhiteCard(modifier = Modifier.testTag("video_card_${video.id}")) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (video.watched) ext.successContainer else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = if (video.watched) Icons.Rounded.CheckCircle else Icons.Rounded.PlayCircleFilled,
                    contentDescription = null,
                    tint = if (video.watched) ext.successColor else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = video.title.resolve(uiState.language),
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = video.sponsor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Rounded.Timer,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                      text = video.durationLabel,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Spacer(modifier = Modifier.height(8.dp))
                CoinRewardChip(amount = video.rewardCoins)
              }

              Spacer(modifier = Modifier.width(8.dp))

              Button(
                onClick = { activeVideo = video },
                enabled = !video.watched,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.testTag("watch_button_${video.id}"),
              ) {
                if (!video.watched) {
                  Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                  text = if (video.watched) strings.claimed else strings.watchNow,
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      }
    }
  }

  // Simulated Video Player Dialog
  activeVideo?.let { video ->
    AlertDialog(
      onDismissRequest = { activeVideo = null },
      title = {
        Text(
          text = video.title.resolve(uiState.language),
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(140.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(54.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = if (secondsLeft > 0) Icons.Rounded.PlayArrow else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(32.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = if (secondsLeft > 0) {
                  "${strings.watchingVideo} ($secondsLeft ${strings.secondsRemaining})"
                } else {
                  "+${video.rewardCoins} ${strings.coins}"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          LinearProgressIndicator(
            progress = { (5 - secondsLeft) / 5f },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(50)),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val id = video.id
            activeVideo = null
            onCompleteVideo(id)
            scope.launch { snackbarHostState.showSnackbar(strings.videoRewardClaimedMsg) }
          },
          enabled = secondsLeft == 0,
          modifier = Modifier.testTag("claim_video_dialog_button"),
        ) {
          Text(strings.claimVideoReward)
        }
      },
      dismissButton = {
        TextButton(onClick = { activeVideo = null }) {
          Text(strings.cancel)
        }
      },
    )
  }
}
