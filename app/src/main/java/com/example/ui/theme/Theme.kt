package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SystemColorScheme = darkColorScheme(
    primary = SystemCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = PanelNavyElevated,
    onPrimaryContainer = IceHolo,
    secondary = ElectricBlue,
    onSecondary = TextPrimary,
    secondaryContainer = PanelNavy,
    onSecondaryContainer = ManaGlow,
    tertiary = MonarchViolet,
    onTertiary = TextPrimary,
    tertiaryContainer = PanelNavyElevated,
    onTertiaryContainer = TextPrimary,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = DeepNavy,
    onSurface = TextPrimary,
    surfaceVariant = PanelNavy,
    onSurfaceVariant = TextSecondary,
    outline = HoloBorder,
    outlineVariant = HoloBorderDim,
    error = PenaltyCrimson,
    onError = TextPrimary
)

val SystemShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun HunterSystemTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SystemColorScheme,
        typography = SystemTypography,
        shapes = SystemShapes,
        content = content
    )
}
