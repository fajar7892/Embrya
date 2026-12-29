package com.example.embrya.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
  primary = TealPrimary,
  onPrimary = TealOnPrimary,
  primaryContainer = TealPrimaryContainer,
  onPrimaryContainer = TealOnPrimaryContainer,
  secondary = TealSecondary,
  onSecondary = TealOnSecondary,
  secondaryContainer = TealSecondaryContainer,
  onSecondaryContainer = TealOnSecondaryContainer,
  tertiary = TealTertiary,
  onTertiary = TealOnTertiary,
  tertiaryContainer = TealTertiaryContainer,
  onTertiaryContainer = TealOnTertiaryContainer,
  background = BackgroundLight,
  onBackground = OnBackgroundLight,
  surface = SurfaceLight,
  onSurface = OnSurfaceLight,
  surfaceVariant = SurfaceVariantLight,
  onSurfaceVariant = OnSurfaceVariantLight,
  outline = OutlineLight,
  outlineVariant = Color(0xFFDDE9E3),
  error = ErrorLight,
  onError = OnErrorLight,
  errorContainer = ErrorContainerLight,
  onErrorContainer = OnErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
  primary = TealPrimaryDark,
  onPrimary = TealOnPrimaryDark,
  primaryContainer = TealPrimaryContainerDark,
  onPrimaryContainer = TealOnPrimaryContainerDark,
  secondary = TealSecondaryDark,
  onSecondary = TealOnSecondaryDark,
  secondaryContainer = TealSecondaryContainerDark,
  onSecondaryContainer = TealOnSecondaryContainerDark,
  tertiary = TealTertiaryDark,
  onTertiary = TealOnTertiaryDark,
  tertiaryContainer = TealTertiaryContainerDark,
  onTertiaryContainer = TealOnTertiaryContainerDark,
  background = BackgroundDark,
  onBackground = OnBackgroundDark,
  surface = SurfaceDark,
  onSurface = OnSurfaceDark,
  surfaceVariant = SurfaceVariantDark,
  onSurfaceVariant = OnSurfaceVariantDark,
  outline = OutlineDark,
  error = ErrorDark,
  onError = OnErrorDark,
  errorContainer = ErrorContainerDark,
  onErrorContainer = OnErrorContainerDark
)

/** Warna klasifikasi risiko — sengaja lepas dari dynamic color & dark scheme. */
data class RiskColors(
  val green: Color = RiskGreen,
  val greenContainer: Color = RiskGreenContainer,
  val onGreenContainer: Color = OnRiskGreenContainer,
  val yellow: Color = RiskYellow,
  val yellowContainer: Color = RiskYellowContainer,
  val onYellowContainer: Color = OnRiskYellowContainer,
  val red: Color = RiskRed,
  val redContainer: Color = RiskRedContainer,
  val onRedContainer: Color = OnRiskRedContainer
)

val LocalRiskColors = staticCompositionLocalOf { RiskColors() }

@Composable
fun EmbryaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  CompositionLocalProvider(LocalRiskColors provides RiskColors()) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content
    )
  }
}
