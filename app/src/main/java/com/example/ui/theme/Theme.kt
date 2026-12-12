package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HabitBridgeColorScheme =
  darkColorScheme(
    primary = SwiftRed,
    onPrimary = ClearWhite,
    primaryContainer = PrimaryContainerRed,
    onPrimaryContainer = OnPrimaryContainerRed,
    secondary = BridgeCharcoal,
    onSecondary = ClearWhite,
    tertiary = PrimarySoftRed,
    onTertiary = ClearWhite,
    background = RouteBlack,
    onBackground = ClearWhite,
    surface = RouteBlack,
    onSurface = ClearWhite,
    surfaceVariant = BridgeCharcoal,
    onSurfaceVariant = OnSurfaceVariantGray,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = BridgeCharcoal,
    surfaceContainerHigh = SurfaceContainerHigh,
    outline = OutlineGray,
    outlineVariant = OutlineVariantGray,
  )

val HabitBridgeShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun HabitBridgeTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = HabitBridgeColorScheme,
    typography = HabitBridgeTypography,
    shapes = HabitBridgeShapes,
    content = content,
  )
}
