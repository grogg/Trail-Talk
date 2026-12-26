package com.joshuaglenlee.trailtalk.ui.theme

import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val TrailDarkColorScheme = darkColorScheme(
  primary = PineDarkAccent,
  onPrimary = PineInkDark,
  primaryContainer = PineDeep,
  onPrimaryContainer = PineSoft,
  secondary = TrailAmberDark,
  onSecondary = AmberInkDark,
  secondaryContainer = AmberContainerDark,
  onSecondaryContainer = TrailAmberSoft,
  tertiary = MossSage,
  onTertiary = Color.White,
  background = ForestNightBg,
  onBackground = BirchLight,
  surface = ForestNightSurface,
  onSurface = BirchLight,
  surfaceVariant = ForestNightSurfaceHigh,
  onSurfaceVariant = BirchMuted,
  outline = OutlineDark,
  error = ErrorPink,
)

private val TrailLightColorScheme = lightColorScheme(
  primary = PineDeep,
  onPrimary = Color.White,
  primaryContainer = PineSoft,
  onPrimaryContainer = PineDeep,
  secondary = TrailAmber,
  onSecondary = Color.White,
  secondaryContainer = TrailAmberSoft,
  onSecondaryContainer = AmberInkLight,
  tertiary = PineMedium,
  onTertiary = Color.White,
  tertiaryContainer = MossContainer,
  onTertiaryContainer = PineDeep,
  background = StoneLightBg,
  onBackground = InkDark,
  surface = StoneSurface,
  onSurface = InkDark,
  surfaceVariant = StoneSurfaceVariant,
  onSurfaceVariant = InkMuted,
  outline = OutlineLight,
  error = ErrorCrimson,
)

private val TrailTalkShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TrailTalkTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) TrailDarkColorScheme else TrailLightColorScheme
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = generateSequence(view.context) { (it as? ContextWrapper)?.baseContext }
        .filterIsInstance<Activity>()
        .firstOrNull()
        ?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = !darkTheme
          isAppearanceLightNavigationBars = !darkTheme
        }
      }
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = TrailTalkTypography,
    shapes = TrailTalkShapes,
    content = content,
  )
}
