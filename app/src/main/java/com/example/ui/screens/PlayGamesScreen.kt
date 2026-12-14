package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LocalizedText
import com.example.data.RewardUiState
import com.example.i18n.LocalAppStrings
import com.example.ui.components.CoinRewardChip
import com.example.ui.components.MaxRewardSubTopBar
import com.example.ui.components.PremiumWhiteCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private data class MathPrompt(
  val a: Int,
  val b: Int,
  val options: List<Int>,
) {
  val answer: Int get() = a + b
}

private fun randomMathPrompt(): MathPrompt {
  val a = Random.nextInt(4, 25)
  val b = Random.nextInt(3, 22)
  val ans = a + b
  val distractors = setOf(ans + 2, ans - 3, ans + 5).filter { it != ans }.take(2)
  return MathPrompt(a, b, (listOf(ans) + distractors).shuffled())
}

@Composable
fun PlayGamesScreen(
  uiState: RewardUiState,
  onMiniGameReward: (LocalizedText, Int) -> Unit,
  onClaimPartnerGame: (String) -> Unit,
  onBack: () -> Unit,
  onOpenWallet: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var showTapBlitz by remember { mutableStateOf(false) }
  var tapTimeLeft by remember { mutableIntStateOf(10) }
  var tapScore by remember { mutableIntStateOf(0) }

  var showMathSprint by remember { mutableStateOf(false) }
  var mathRound by remember { mutableIntStateOf(1) }
  var mathCorrect by remember { mutableIntStateOf(0) }
  var mathPrompt by remember { mutableStateOf(randomMathPrompt()) }

  LaunchedEffect(showTapBlitz) {
    if (showTapBlitz) {
      tapTimeLeft = 10
      tapScore = 0
      while (tapTimeLeft > 0) {
        delay(1000L)
        tapTimeLeft -= 1
      }
    }
  }

  Scaffold(
    topBar = {
      MaxRewardSubTopBar(
        title = strings.playGamesTitle,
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
        .testTag("play_games_screen"),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Games Hero Banner
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(152.dp)
              .clip(RoundedCornerShape(22.dp)),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_games_banner),
              contentDescription = strings.playGamesTitle,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    listOf(Color(0xD90B3D91), Color(0x66155EEF), Color.Transparent),
                  ),
                )
                .padding(18.dp),
            ) {
              Column(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = strings.playGamesTitle,
                  style = MaterialTheme.typography.headlineMedium,
                  color = PureWhite,
                )
                Text(
                  text = strings.playGamesSubtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = PureWhite.copy(alpha = 0.9f),
                  modifier = Modifier.widthIn(max = 240.dp),
                )
              }
            }
          }
        }

        // Mini-Game 1: Tap Blitz
        item {
          PremiumWhiteCard(modifier = Modifier.testTag("minigame_tap_card")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.TouchApp,
                    contentDescription = null,
                    tint = RoyalBlue,
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.miniGameTapTitle,
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = strings.miniGameTapDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                onClick = { showTapBlitz = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("play_tap_blitz_btn"),
              ) {
                Text(strings.playNow)
              }
            }
          }
        }

        // Mini-Game 2: Quick Math Sprint
        item {
          PremiumWhiteCard(modifier = Modifier.testTag("minigame_math_card")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.diamondContainer,
                modifier = Modifier.size(48.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Calculate,
                    contentDescription = null,
                    tint = ext.diamondColor,
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.miniGameMathTitle,
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = strings.miniGameMathDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                onClick = {
                  mathRound = 1
                  mathCorrect = 0
                  mathPrompt = randomMathPrompt()
                  showMathSprint = true
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("play_math_sprint_btn"),
              ) {
                Text(strings.playNow)
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(4.dp))
          SectionHeader(title = strings.partnerGamesTitle)
        }

        items(uiState.partnerGames, key = { it.id }) { game ->
          PremiumWhiteCard(modifier = Modifier.testTag("partner_game_${game.id}")) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (game.claimed) ext.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(48.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = if (game.claimed) Icons.Rounded.CheckCircle else Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = if (game.claimed) ext.successColor else MaterialTheme.colorScheme.primary,
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = game.title.resolve(uiState.language),
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = game.genre.resolve(uiState.language),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                CoinRewardChip(amount = game.rewardCoins)
              }
              Button(
                onClick = {
                  onClaimPartnerGame(game.id)
                  scope.launch {
                    snackbarHostState.showSnackbar("+${game.rewardCoins} ${strings.coins}")
                  }
                },
                enabled = !game.claimed,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("claim_partner_game_${game.id}"),
              ) {
                Text(if (game.claimed) strings.claimed else strings.claim)
              }
            }
          }
        }
      }
    }
  }

  // Interactive Tap Blitz Dialog
  if (showTapBlitz) {
    val rewardCoins = (tapScore * 3).coerceIn(15, 120)
    AlertDialog(
      onDismissRequest = { showTapBlitz = false },
      title = { Text(strings.miniGameTapTitle) },
      text = {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            Text(
              text = "${strings.timeLeftLabel}: ${tapTimeLeft}s",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "${strings.scoreLabel}: $tapScore",
              style = MaterialTheme.typography.titleSmall,
            )
          }

          if (tapTimeLeft > 0) {
            Surface(
              onClick = { tapScore += 1 },
              shape = CircleShape,
              color = RoyalBlue,
              shadowElevation = 6.dp,
              modifier = Modifier
                .size(116.dp)
                .testTag("tap_blitz_orb"),
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Bolt,
                  contentDescription = strings.tapFastPrompt,
                  tint = PureWhite,
                  modifier = Modifier.size(38.dp),
                )
                Text(
                  text = strings.tapFastPrompt,
                  style = MaterialTheme.typography.labelMedium,
                  color = PureWhite,
                )
              }
            }
          } else {
            Text(
              text = "${strings.gameOverTitle} +$rewardCoins ${strings.coins}",
              style = MaterialTheme.typography.titleMedium,
              color = ext.successColor,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showTapBlitz = false
            onMiniGameReward(
              LocalizedText("Tap Blitz Mini-Game", "ট্যাপ ব্লিটজ গেম", "टैप ब्लिट्ज़ गेम"),
              rewardCoins,
            )
            scope.launch {
              snackbarHostState.showSnackbar("+$rewardCoins ${strings.coins}")
            }
          },
          enabled = tapTimeLeft == 0,
          modifier = Modifier.testTag("collect_tap_reward"),
        ) {
          Text("${strings.collectReward} (+$rewardCoins)")
        }
      },
      dismissButton = {
        TextButton(onClick = { showTapBlitz = false }) { Text(strings.close) }
      },
    )
  }

  // Interactive Quick Math Sprint Dialog
  if (showMathSprint) {
    val finished = mathRound > 3
    val rewardCoins = (mathCorrect * 30).coerceAtLeast(15)
    AlertDialog(
      onDismissRequest = { showMathSprint = false },
      title = { Text(strings.miniGameMathTitle) },
      text = {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (!finished) {
            Text(
              text = "${strings.mathQuestionLabel} ($mathRound / 3)",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "${mathPrompt.a} + ${mathPrompt.b} = ?",
              style = MaterialTheme.typography.headlineLarge,
              fontWeight = FontWeight.Bold,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              mathPrompt.options.forEach { option ->
                OutlinedButton(
                  onClick = {
                    if (option == mathPrompt.answer) {
                      mathCorrect += 1
                    }
                    mathRound += 1
                    if (mathRound <= 3) {
                      mathPrompt = randomMathPrompt()
                    }
                  },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("math_option_$option"),
                ) {
                  Text(option.toString(), style = MaterialTheme.typography.titleMedium)
                }
              }
            }
          } else {
            Text(
              text = "${strings.gameOverTitle} ($mathCorrect/3)",
              style = MaterialTheme.typography.titleMedium,
            )
            CoinRewardChip(amount = rewardCoins)
          }
        }
      },
      confirmButton = {
        if (finished) {
          Button(
            onClick = {
              showMathSprint = false
              onMiniGameReward(
                LocalizedText("Quick Math Sprint", "দ্রুত অঙ্ক স্প্রিন্ট", "क्विक मैथ स्प्रिंट"),
                rewardCoins,
              )
              scope.launch {
                snackbarHostState.showSnackbar("+$rewardCoins ${strings.coins}")
              }
            },
            modifier = Modifier.testTag("collect_math_reward"),
          ) {
            Text("${strings.collectReward} (+$rewardCoins)")
          }
        }
      },
      dismissButton = {
        TextButton(onClick = { showMathSprint = false }) { Text(strings.close) }
      },
    )
  }
}
