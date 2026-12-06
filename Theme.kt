package com.privateguard.callguard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = ObsidianBg,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldBright,
    secondary = SkyAccent,
    onSecondary = ObsidianBg,
    secondaryContainer = SkyContainer,
    onSecondaryContainer = SkyAccent,
    tertiary = AmberWarning,
    tertiaryContainer = AmberContainer,
    error = CoralDanger,
    onError = TextPrimary,
    errorContainer = CoralContainer,
    onErrorContainer = CoralDanger,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle
)

@Composable
fun CallGuardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = CallGuardTypography,
        content = content
    )
}
