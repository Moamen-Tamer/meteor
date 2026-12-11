package com.met.meteor.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun METeorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    CompositionLocalProvider(LocalMetColors provides colors) {
        MaterialTheme(
            colorScheme = metColorScheme(colors),
            typography = metMaterialTypography(),
            content = content
        )
    }
}

private fun metColorScheme(colors: MetColors): ColorScheme = lightColorScheme(
    primary = colors.accentStrong,
    onPrimary = colors.onAccent,
    primaryContainer = colors.accentSubtle,
    onPrimaryContainer = colors.textPrimary,
    secondary = colors.textSecondary,
    onSecondary = colors.onAccent,
    secondaryContainer = colors.surfaceSecondary,
    onSecondaryContainer = colors.textPrimary,
    tertiary = colors.accent,
    onTertiary = colors.onAccent,
    error = colors.error,
    onError = colors.onAccent,
    errorContainer = colors.errorSubtle,
    onErrorContainer = colors.textPrimary,
    background = colors.background,
    onBackground = colors.textPrimary,
    surface = colors.surface,
    onSurface = colors.textPrimary,
    surfaceVariant = colors.surfaceSecondary,
    onSurfaceVariant = colors.textSecondary,
    outline = colors.borderStrong,
    outlineVariant = colors.border,
    scrim = colors.scrim,
    inverseSurface = colors.textPrimary,
    inverseOnSurface = colors.background,
    inversePrimary = colors.accentStrong,
    surfaceContainer = colors.surface,
    surfaceContainerHigh = colors.surface,
    surfaceContainerHighest = colors.surface,
    surfaceContainerLow = colors.surface,
    surfaceContainerLowest = colors.surface
)

object Met {
    val colors: MetColors
        @Composable get() = LocalMetColors.current
}
