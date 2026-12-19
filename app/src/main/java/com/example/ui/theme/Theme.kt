package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalSystemAccent = staticCompositionLocalOf { SystemCyan }

val SystemShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun HunterSystemTheme(
    themeAccent: SystemThemeAccent = SystemThemeAccent.CYAN_OBSIDIAN,
    content: @Composable () -> Unit
) {
    val accent = themeAccent.primary
    val colorScheme = darkColorScheme(
        primary = accent,
        onPrimary = MidnightBlack,
        primaryContainer = PanelNavyElevated,
        onPrimaryContainer = IceHolo,
        secondary = ElectricBlue,
        onSecondary = TextPrimary,
        secondaryContainer = GraphiteDark,
        onSecondaryContainer = ManaGlow,
        tertiary = RoyalPurple,
        onTertiary = TextPrimary,
        tertiaryContainer = GraphiteElevated,
        onTertiaryContainer = TextPrimary,
        background = MidnightBlack,
        onBackground = TextPrimary,
        surface = ObsidianVoid,
        onSurface = TextPrimary,
        surfaceVariant = GraphiteDark,
        onSurfaceVariant = TextSecondary,
        outline = accent.copy(alpha = 0.45f),
        outlineVariant = HoloBorderDim,
        error = PenaltyCrimson,
        onError = TextPrimary
    )

    CompositionLocalProvider(LocalSystemAccent provides accent) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SystemTypography,
            shapes = SystemShapes,
            content = content
        )
    }
}
