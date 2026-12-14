package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.DeepNavyBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  onSplashComplete: () -> Unit = {},
) {
  val strings = LocalAppStrings.current
  val scaleAnim = remember { Animatable(0.82f) }
  val alphaAnim = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    scaleAnim.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
    )
    alphaAnim.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 450),
    )
    delay(650L)
    onSplashComplete()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(DeepNavyBlue, RoyalBlue, Color(0xFF1D4ED8)),
        ),
      )
      .safeDrawingPadding()
      .padding(horizontal = 32.dp)
      .testTag("splash_screen"),
  ) {
    Column(
      modifier = Modifier.align(Alignment.Center),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        modifier = Modifier
          .size(116.dp)
          .scale(scaleAnim.value),
        shape = RoundedCornerShape(30.dp),
        color = PureWhite.copy(alpha = 0.14f),
        shadowElevation = 12.dp,
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_app_icon_fg),
          contentDescription = strings.brandTitle,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxSize()
            .padding(6.dp)
            .clip(RoundedCornerShape(24.dp)),
        )
      }

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = strings.brandTitle,
        style = MaterialTheme.typography.headlineLarge,
        color = PureWhite,
        fontWeight = FontWeight.Bold,
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = strings.brandTagline,
        style = MaterialTheme.typography.bodyLarge,
        color = PureWhite.copy(alpha = 0.85f),
        modifier = Modifier.alpha(alphaAnim.value),
      )
    }

    Column(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 44.dp)
        .fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      LinearProgressIndicator(
        modifier = Modifier
          .width(180.dp)
          .height(6.dp)
          .clip(RoundedCornerShape(50)),
        color = PureWhite,
        trackColor = PureWhite.copy(alpha = 0.25f),
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = strings.splashLoading,
        style = MaterialTheme.typography.labelMedium,
        color = PureWhite.copy(alpha = 0.82f),
      )
    }
  }
}
