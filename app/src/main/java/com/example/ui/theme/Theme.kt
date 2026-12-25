package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LumenDarkColorScheme = darkColorScheme(
    primary = LumenGold,
    onPrimary = VoidObsidian,
    primaryContainer = LumenGoldContainer,
    onPrimaryContainer = LumenGold,
    secondary = PrismCyan,
    onSecondary = VoidObsidian,
    secondaryContainer = PrismCyanContainer,
    onSecondaryContainer = PrismCyan,
    tertiary = ArcaneViolet,
    onTertiary = VoidObsidian,
    tertiaryContainer = ArcaneVioletContainer,
    onTertiaryContainer = ArcaneViolet,
    background = VoidObsidian,
    onBackground = TextPrimary,
    surface = SanctuarySurface,
    onSurface = TextPrimary,
    surfaceVariant = SanctuarySurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = SanctuaryCardBorder,
    outlineVariant = SanctuarySlate,
    error = CrimsonAlert,
    onError = VoidObsidian,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonAlert
)

val LumenShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun LumenBastionTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LumenDarkColorScheme,
        typography = LumenTypography,
        shapes = LumenShapes,
        content = content
    )
}
