package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JhalakColorScheme =
  darkColorScheme(
    primary = ElectricCoral,
    onPrimary = PureWhite,
    primaryContainer = SoftCoralContainer,
    onPrimaryContainer = PureWhite,
    secondary = VividCyan,
    onSecondary = ObsidianBlack,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = VividCyan,
    tertiary = SaffronGold,
    onTertiary = ObsidianBlack,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = SaffronGold,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CharcoalSurface,
    onSurface = PureWhite,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = CoolSilver,
    outline = GlassBorder,
    outlineVariant = MutedAsh,
  )

private val JhalakShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun JhalakTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = JhalakColorScheme,
    typography = Typography,
    shapes = JhalakShapes,
    content = content,
  )
}
