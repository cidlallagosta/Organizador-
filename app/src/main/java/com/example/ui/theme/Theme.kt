package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColors =
  lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaDarkContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = SageSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = OchreTertiary,
    onTertiary = Color.White,
    tertiaryContainer = OchreContainer,
    onTertiaryContainer = OnOchreContainer,
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedContainer,
    onErrorContainer = AlertRed,
    background = LinenBackground,
    onBackground = InkOnSurface,
    surface = LinenBackground,
    onSurface = InkOnSurface,
    surfaceVariant = PaperSurfaceSubtle,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = PaperSurface,
    surfaceContainer = PaperSurfaceSubtle,
    surfaceContainerHigh = PaperSurfaceHigh,
    surfaceContainerHighest = PaperSurfaceHigh,
    outline = HairlineOutlineStrong,
    outlineVariant = HairlineOutline,
  )

private val DarkColors =
  darkColorScheme(
    primary = TerracottaLight,
    onPrimary = Color(0xFF3A1405),
    primaryContainer = TerracottaDarkBg,
    onPrimaryContainer = OnTerracottaDarkBg,
    secondary = SageLight,
    onSecondary = Color(0xFF0A2923),
    secondaryContainer = SageDarkBg,
    onSecondaryContainer = OnSageDarkBg,
    tertiary = OchreLight,
    onTertiary = Color(0xFF312000),
    tertiaryContainer = OchreDarkBg,
    onTertiaryContainer = OnOchreDarkBg,
    error = AlertRedLight,
    onError = Color(0xFF3D0E0A),
    errorContainer = AlertRedDarkBg,
    onErrorContainer = AlertRedLight,
    background = CharcoalBackground,
    onBackground = CreamInk,
    surface = CharcoalBackground,
    onSurface = CreamInk,
    surfaceVariant = CharcoalSurfaceSubtle,
    onSurfaceVariant = CreamInkMuted,
    surfaceContainerLowest = CharcoalSurface,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalSurfaceSubtle,
    surfaceContainerHigh = CharcoalSurfaceHigh,
    surfaceContainerHighest = CharcoalSurfaceHigh,
    outline = CharcoalOutlineStrong,
    outlineVariant = CharcoalOutline,
  )

val AppShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

val LocalIsDarkTheme = staticCompositionLocalOf { false }

enum class ThemeMode(val label: String) {
  SYSTEM("Sistema"),
  LIGHT("Claro"),
  DARK("Oscuro"),
}

@Composable
fun OrganizadorTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val isDark =
    when (themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  val colorScheme = if (isDark) DarkColors else LightColors
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = !isDark
          isAppearanceLightNavigationBars = !isDark
        }
      }
    }
  }

  CompositionLocalProvider(LocalIsDarkTheme provides isDark) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}

fun noteTintColor(tintKey: String, isDark: Boolean): Color =
  when (tintKey) {
    "sage" -> if (isDark) NoteTintSageDark else NoteTintSageLight
    "terracotta" -> if (isDark) NoteTintTerracottaDark else NoteTintTerracottaLight
    "ochre" -> if (isDark) NoteTintOchreDark else NoteTintOchreLight
    "slate" -> if (isDark) NoteTintSlateDark else NoteTintSlateLight
    else -> if (isDark) NoteTintCreamDark else NoteTintCreamLight
  }
