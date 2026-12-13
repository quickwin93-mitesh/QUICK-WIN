package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val QuickWinColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = NavyDeep,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldGlow,
    secondary = PureWhite,
    onSecondary = NavyDeep,
    secondaryContainer = NavyElevated,
    onSecondaryContainer = SoftWhite,
    tertiary = EmeraldBright,
    onTertiary = NavyDeep,
    background = NavyDeep,
    onBackground = PureWhite,
    surface = NavySurface,
    onSurface = PureWhite,
    surfaceVariant = NavyCard,
    onSurfaceVariant = SlateLight,
    outline = NavyBorder,
    outlineVariant = SlateMuted,
    error = CoralError,
    onError = PureWhite,
    errorContainer = CoralContainer,
    onErrorContainer = PureWhite
)

val QuickWinShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun QuickWinTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = QuickWinColorScheme,
        typography = QuickWinTypography,
        shapes = QuickWinShapes,
        content = content
    )
}
