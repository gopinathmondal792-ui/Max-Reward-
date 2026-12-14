package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.RewardCatalog
import com.example.data.RewardUiState
import com.example.data.SpinSegment
import com.example.i18n.LocalAppStrings
import com.example.ui.components.CoinRewardChip
import com.example.ui.components.DiamondRewardChip
import com.example.ui.components.MaxRewardSubTopBar
import com.example.ui.components.PremiumWhiteCard
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DeepNavyBlue
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.MistBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SpinAndWinScreen(
  uiState: RewardUiState,
  onSpinWon: (SpinSegment) -> Unit,
  onGrantBonusSpins: () -> Unit,
  onBack: () -> Unit,
  onOpenWallet: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val segments = RewardCatalog.spinSegments
  val wheelRotation = remember { Animatable(0f) }
  var isSpinning by remember { mutableStateOf(false) }
  var wonSegment by remember { mutableStateOf<SpinSegment?>(null) }

  Scaffold(
    topBar = {
      MaxRewardSubTopBar(
        title = strings.spinWinTitle,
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
        .background(MaterialTheme.colorScheme.background)
        .padding(innerPadding)
        .testTag("spin_win_screen"),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Text(
          text = strings.spinWinSubtitle,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Casino,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "${strings.spinsRemaining}: ${uiState.spinsRemaining}",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }

        // Custom Canvas Spin Wheel
        Box(
          modifier = Modifier
            .size(308.dp)
            .padding(6.dp),
          contentAlignment = Alignment.Center,
        ) {
          SpinWheelCanvas(
            segments = segments,
            rotationDegrees = wheelRotation.value,
            modifier = Modifier.fillMaxSize(),
          )

          // Top Pointer Triangle
          Canvas(
            modifier = Modifier
              .align(Alignment.TopCenter)
              .size(28.dp),
          ) {
            val pointerPath = Path().apply {
              moveTo(size.width / 2f, size.height)
              lineTo(0f, 0f)
              lineTo(size.width, 0f)
              close()
            }
            drawPath(pointerPath, color = CoinGold)
            drawPath(pointerPath, color = DeepNavyBlue, style = Stroke(width = 3f))
          }

          // Center Hub Cap
          Surface(
            shape = CircleShape,
            color = PureWhite,
            shadowElevation = 6.dp,
            modifier = Modifier.size(56.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
                .background(RoyalBlue, CircleShape),
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(24.dp),
              )
            }
          }
        }

        Button(
          onClick = {
            if (isSpinning) return@Button
            if (uiState.spinsRemaining <= 0) {
              scope.launch { snackbarHostState.showSnackbar(strings.noSpinsLeftMsg) }
              return@Button
            }
            isSpinning = true
            val targetIdx = Random.nextInt(segments.size)
            val sweep = 360f / segments.size
            val targetMod = ((270f - (targetIdx * sweep + sweep / 2f)) % 360f + 360f) % 360f
            val currentMod = ((wheelRotation.value % 360f) + 360f) % 360f
            val delta = ((targetMod - currentMod) + 360f) % 360f
            val finalAngle = wheelRotation.value + (5 * 360f) + delta

            scope.launch {
              wheelRotation.animateTo(
                targetValue = finalAngle,
                animationSpec = tween(
                  durationMillis = 3200,
                  easing = CubicBezierEasing(0.12f, 0.85f, 0.25f, 1f),
                ),
              )
              val prize = segments[targetIdx]
              onSpinWon(prize)
              wonSegment = prize
              isSpinning = false
            }
          },
          enabled = !isSpinning,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("spin_now_button"),
        ) {
          Text(
            text = if (isSpinning) strings.spinningLabel else strings.spinNowBtn,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        PremiumWhiteCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.spinsRemaining,
              style = MaterialTheme.typography.titleSmall,
            )
            OutlinedButton(
              onClick = {
                onGrantBonusSpins()
                scope.launch { snackbarHostState.showSnackbar("+2 ${strings.spinsRemaining}") }
              },
              enabled = !isSpinning,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.testTag("bonus_spins_button"),
            ) {
              Text(strings.getBonusSpinsBtn)
            }
          }
        }
      }
    }
  }

  wonSegment?.let { segment ->
    AlertDialog(
      onDismissRequest = { wonSegment = null },
      title = { Text(strings.spinWonTitle) },
      text = {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = segment.label,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          if (segment.coins > 0) CoinRewardChip(amount = segment.coins)
          if (segment.diamonds > 0) DiamondRewardChip(amount = segment.diamonds)
        }
      },
      confirmButton = {
        Button(
          onClick = { wonSegment = null },
          modifier = Modifier.testTag("spin_result_ok"),
        ) {
          Text(strings.confirm)
        }
      },
    )
  }
}

@Composable
private fun SpinWheelCanvas(
  segments: List<SpinSegment>,
  rotationDegrees: Float,
  modifier: Modifier = Modifier,
) {
  val sliceColors = listOf(
    RoyalBlue,
    PureWhite,
    DeepNavyBlue,
    MistBlue,
    DiamondCyan,
    PureWhite,
    RoyalBlue,
    MistBlue,
  )

  Canvas(modifier = modifier) {
    val diameter = size.minDimension
    val radius = diameter / 2f
    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
    val arcSize = Size(diameter, diameter)
    val sweepAngle = 360f / segments.size

    // Outer Royal Rim
    drawCircle(
      color = DeepNavyBlue,
      radius = radius,
      center = center,
    )

    rotate(degrees = rotationDegrees, pivot = center) {
      val innerPadding = 12f
      val wheelSize = Size(diameter - innerPadding * 2, diameter - innerPadding * 2)
      val wheelTopLeft = Offset(topLeft.x + innerPadding, topLeft.y + innerPadding)
      val wheelRadius = (diameter - innerPadding * 2) / 2f

      segments.forEachIndexed { index, segment ->
        val startAngle = index * sweepAngle
        val bgColor = sliceColors[index % sliceColors.size]
        val isDarkSlice = bgColor == RoyalBlue || bgColor == DeepNavyBlue || bgColor == DiamondCyan

        drawArc(
          color = bgColor,
          startAngle = startAngle,
          sweepAngle = sweepAngle,
          useCenter = true,
          topLeft = wheelTopLeft,
          size = wheelSize,
        )

        drawArc(
          color = DeepNavyBlue.copy(alpha = 0.35f),
          startAngle = startAngle,
          sweepAngle = sweepAngle,
          useCenter = true,
          topLeft = wheelTopLeft,
          size = wheelSize,
          style = Stroke(width = 2f),
        )

        // Draw slice label at ~64% radius
        val midAngleRad = Math.toRadians((startAngle + sweepAngle / 2f).toDouble())
        val labelRadius = wheelRadius * 0.64f
        val x = center.x + (labelRadius * cos(midAngleRad)).toFloat()
        val y = center.y + (labelRadius * sin(midAngleRad)).toFloat()

        drawContext.canvas.nativeCanvas.apply {
          save()
          translate(x, y)
          rotate(startAngle + sweepAngle / 2f + 90f)
          val paint = android.graphics.Paint().apply {
            color = if (isDarkSlice) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#0B3D91")
            textSize = radius * 0.11f
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
          }
          drawText(segment.label, 0f, paint.textSize / 3f, paint)
          restore()
        }
      }
    }

    // Crisp outer border ring
    drawCircle(
      color = PureWhite,
      radius = radius - 4f,
      center = center,
      style = Stroke(width = 6f),
    )
  }
}
