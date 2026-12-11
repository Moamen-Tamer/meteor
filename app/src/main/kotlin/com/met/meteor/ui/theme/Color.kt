package com.met.meteor.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class MetColors(
    val background: Color,
    val surface: Color,
    val surfaceSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentStrong: Color,
    val accentSubtle: Color,
    val onAccent: Color,
    val border: Color,
    val borderStrong: Color,
    val success: Color,
    val successSubtle: Color,
    val warning: Color,
    val warningSubtle: Color,
    val error: Color,
    val errorSubtle: Color,
    val disabled: Color,
    val focus: Color,
    val scrim: Color
)

val LightColors = MetColors(
    background = Color(0xFFF8F5F0),
    surface = Color(0xFFFFFDFA),
    surfaceSecondary = Color(0xFFEEEAE1),
    textPrimary = Color(0xFF241C17),
    textSecondary = Color(0xFF6E645A),
    textTertiary = Color(0xFF8A8178),
    accent = Color(0xFFCE6330),
    accentStrong = Color(0xFFB5541F),
    accentSubtle = Color(0xFFF6EEE1),
    onAccent = Color(0xFFFDFAF3),
    border = Color(0xFFE2DDD4),
    borderStrong = Color(0xFFC9C1B5),
    success = Color(0xFF389560),
    successSubtle = Color(0xFFE4F1E7),
    warning = Color(0xFFEDB154),
    warningSubtle = Color(0xFFF9EFD7),
    error = Color(0xFFD63330),
    errorSubtle = Color(0xFFF9E4E2),
    disabled = Color(0xFFB7B0A5),
    focus = Color(0xFFCE6330),
    scrim = Color(0x66241C17)
)

val DarkColors = MetColors(
    background = Color(0xFF191410),
    surface = Color(0xFF2A231E),
    surfaceSecondary = Color(0xFF362F29),
    textPrimary = Color(0xFFF3F0EA),
    textSecondary = Color(0xFFB1A9A1),
    textTertiary = Color(0xFF998F84),
    accent = Color(0xFFE57F46),
    accentStrong = Color(0xFFE57F46),
    accentSubtle = Color(0xFF3A2A1D),
    onAccent = Color(0xFF2A1608),
    border = Color(0xFF3A342E),
    borderStrong = Color(0xFF554C43),
    success = Color(0xFF4AB074),
    successSubtle = Color(0xFF233A2A),
    warning = Color(0xFFEFBA64),
    warningSubtle = Color(0xFF3D3117),
    error = Color(0xFFF0574E),
    errorSubtle = Color(0xFF46252B),
    disabled = Color(0xFF6B635A),
    focus = Color(0xFFE57F46),
    scrim = Color(0x8C000000)
)

val LocalMetColors = staticCompositionLocalOf { LightColors }
