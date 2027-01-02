package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DrawerDarkColorScheme = darkColorScheme(
  primary = ElectricPeriwinkle,
  onPrimary = Color(0xFF0A1020),
  primaryContainer = PeriwinkleContainer,
  onPrimaryContainer = OnPeriwinkleContainer,
  secondary = MintSparkle,
  onSecondary = Color(0xFF062118),
  secondaryContainer = MintContainer,
  onSecondaryContainer = OnMintContainer,
  tertiary = AmberWarm,
  onTertiary = Color(0xFF261800),
  error = CoralError,
  onError = Color(0xFF2B0A0A),
  errorContainer = CoralErrorContainer,
  onErrorContainer = CoralError,
  background = ObsidianBackground,
  onBackground = TextPrimary,
  surface = ObsidianBackground,
  onSurface = TextPrimary,
  surfaceVariant = SurfaceSlateElevated,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLowest = SurfaceSlate,
  surfaceContainerLow = SurfaceSlate,
  surfaceContainer = SurfaceSlateElevated,
  surfaceContainerHigh = SurfaceSlateHigh,
  surfaceContainerHighest = SurfaceSlateHigh,
  outline = BorderStrong,
  outlineVariant = BorderHairline,
)

val AppShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CajonIaTheme(content: @Composable () -> Unit) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = false
          isAppearanceLightNavigationBars = false
        }
      }
    }
  }

  MaterialTheme(
    colorScheme = DrawerDarkColorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
