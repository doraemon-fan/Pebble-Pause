package com.pebblepause.app.core.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = SkyBlue,
    onPrimary = DeepNavy,
    primaryContainer = SkyBlueContainer,
    onPrimaryContainer = DeepNavy,
    secondary = MintGreen,
    onSecondary = DeepNavy,
    secondaryContainer = MintContainer,
    onSecondaryContainer = DeepNavy,
    tertiary = CoralAccent,
    onTertiary = DeepNavy,
    tertiaryContainer = CoralContainer,
    onTertiaryContainer = DeepNavy,
    background = WarmCream,
    onBackground = DeepNavy,
    surface = SoftCreamSurface,
    onSurface = DeepNavy,
    surfaceVariant = WarmSand,
    onSurfaceVariant = SlateNavy,
    outline = SlateNavy.copy(alpha = 0.25f)
)

private val DarkColors = darkColorScheme(
    primary = SkyBlue,
    onPrimary = DarkNavyBg,
    primaryContainer = DarkNavySurfaceVariant,
    onPrimaryContainer = DarkTextPrimary,
    secondary = MintGreen,
    onSecondary = DarkNavyBg,
    secondaryContainer = DarkNavySurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = CoralAccent,
    onTertiary = DarkNavyBg,
    tertiaryContainer = DarkNavySurfaceVariant,
    onTertiaryContainer = DarkTextPrimary,
    background = DarkNavyBg,
    onBackground = DarkTextPrimary,
    surface = DarkNavySurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkNavySurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkTextSecondary.copy(alpha = 0.25f)
)

@Composable
fun PebblePauseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = PebbleTypography,
        content = content
    )
}
