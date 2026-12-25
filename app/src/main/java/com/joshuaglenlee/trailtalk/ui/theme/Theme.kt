package com.joshuaglenlee.trailtalk.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TrailDarkColorScheme = darkColorScheme(
  primary = PineDarkAccent,
  onPrimary = Color(0xFF06291A),
  primaryContainer = PineDeep,
  onPrimaryContainer = PineSoft,
  secondary = TrailAmberDark,
  onSecondary = Color(0xFF3A1A00),
  secondaryContainer = Color(0xFF532807),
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
  error = Color(0xFFFFB4AB),
)

private val TrailLightColorScheme = lightColorScheme(
  primary = PineDeep,
  onPrimary = Color.White,
  primaryContainer = PineSoft,
  onPrimaryContainer = PineDeep,
  secondary = TrailAmber,
  onSecondary = Color.White,
  secondaryContainer = TrailAmberSoft,
  onSecondaryContainer = Color(0xFF4A2000),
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

  MaterialTheme(
    colorScheme = colorScheme,
    typography = TrailTalkTypography,
    shapes = TrailTalkShapes,
    content = content,
  )
}
