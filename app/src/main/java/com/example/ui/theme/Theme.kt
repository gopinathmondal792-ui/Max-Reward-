package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ExtendedColors(
  val gradientStart: Color,
  val gradientEnd: Color,
  val coinColor: Color,
  val coinContainer: Color,
  val coinOnContainer: Color,
  val diamondColor: Color,
  val diamondContainer: Color,
  val diamondOnContainer: Color,
  val successColor: Color,
  val successContainer: Color,
  val pendingColor: Color,
  val pendingContainer: Color,
  val cardBorder: Color,
)

private val LightExtendedColors = ExtendedColors(
  gradientStart = DeepNavyBlue,
  gradientEnd = RoyalBlue,
  coinColor = CoinGold,
  coinContainer = CoinGoldSoft,
  coinOnContainer = CoinGoldDark,
  diamondColor = DiamondCyan,
  diamondContainer = DiamondCyanSoft,
  diamondOnContainer = DiamondCyanDark,
  successColor = EmeraldSuccess,
  successContainer = EmeraldSuccessSoft,
  pendingColor = AmberPending,
  pendingContainer = AmberPendingSoft,
  cardBorder = Slate200,
)

private val DarkExtendedColors = ExtendedColors(
  gradientStart = Color(0xFF0F296B),
  gradientEnd = RoyalBlue,
  coinColor = Color(0xFFFBBF24),
  coinContainer = Color(0xFF451A03),
  coinOnContainer = Color(0xFFFDE68A),
  diamondColor = Color(0xFF38BDF8),
  diamondContainer = Color(0xFF0C4A6E),
  diamondOnContainer = Color(0xFFBAE6FD),
  successColor = Color(0xFF34D399),
  successContainer = Color(0xFF064E3B),
  pendingColor = Color(0xFFFBBF24),
  pendingContainer = Color(0xFF451A03),
  cardBorder = Slate700,
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
  primary = RoyalBlue,
  onPrimary = PureWhite,
  primaryContainer = MistBlue,
  onPrimaryContainer = DeepNavyBlue,
  secondary = BrightSkyBlue,
  onSecondary = PureWhite,
  secondaryContainer = SoftIceBlue,
  onSecondaryContainer = DeepNavyBlue,
  tertiary = DiamondCyan,
  onTertiary = PureWhite,
  tertiaryContainer = DiamondCyanSoft,
  onTertiaryContainer = DiamondCyanDark,
  background = FrostWhite,
  onBackground = Slate900,
  surface = PureWhite,
  onSurface = Slate900,
  surfaceVariant = SoftIceBlue,
  onSurfaceVariant = Slate600,
  outline = Slate200,
  outlineVariant = MistBlue,
  error = RoseError,
  onError = PureWhite,
  errorContainer = RoseErrorSoft,
  onErrorContainer = RoseError,
)

private val DarkColorScheme = darkColorScheme(
  primary = SkyGlowBlue,
  onPrimary = MidnightCanvas,
  primaryContainer = DeepRoyalContainer,
  onPrimaryContainer = PureWhite,
  secondary = BrightSkyBlue,
  onSecondary = MidnightCanvas,
  secondaryContainer = MidnightSurfaceHigh,
  onSecondaryContainer = MistBlue,
  tertiary = Color(0xFF38BDF8),
  onTertiary = MidnightCanvas,
  tertiaryContainer = Color(0xFF0C4A6E),
  onTertiaryContainer = Color(0xFFBAE6FD),
  background = MidnightCanvas,
  onBackground = PureWhite,
  surface = MidnightSurface,
  onSurface = PureWhite,
  surfaceVariant = MidnightSurfaceHigh,
  onSurfaceVariant = Slate400,
  outline = Slate700,
  outlineVariant = MidnightSurfaceHigh,
  error = Color(0xFFF87171),
  onError = MidnightCanvas,
  errorContainer = Color(0xFF7F1D1D),
  onErrorContainer = Color(0xFFFECACA),
)

val MaxRewardShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MaxRewardTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

  CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = MaxRewardTypography,
      shapes = MaxRewardShapes,
      content = content,
    )
  }
}
