package com.klaudjoshkurta.fishbowl.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Keep accent text readable even on the deepest cream and brightest charcoal surfaces.
internal val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2662B6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9E8FF),
    onPrimaryContainer = Color(0xFF103769),
    inversePrimary = Color(0xFFA8CBFF),

    secondary = Color(0xFF1D6E5F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFBDEFE1),
    onSecondaryContainer = Color(0xFF073F35),

    tertiary = Color(0xFFB03822),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDBD1),
    onTertiaryContainer = Color(0xFF681D0E),

    error = Color(0xFFB3263C),
    onError = Color.White,
    errorContainer = Color(0xFFFFDADF),
    onErrorContainer = Color(0xFF67051D),

    background = Color(0xFFFAF6EE),
    onBackground = Color(0xFF1C1917),
    surface = Color(0xFFF4EDE0),
    onSurface = Color(0xFF1C1917),
    surfaceVariant = Color(0xFFEDE4D6),
    onSurfaceVariant = Color(0xFF574F46),
    surfaceBright = Color(0xFFFFFCF6),
    surfaceDim = Color(0xFFE9DFCF),
    surfaceContainerLowest = Color(0xFFFFFEFB),
    surfaceContainerLow = Color(0xFFF5EEE3),
    surfaceContainer = Color(0xFFF2EADC),
    surfaceContainerHigh = Color(0xFFEEE5D6),
    surfaceContainerHighest = Color(0xFFEBE1D1),
    inverseSurface = Color(0xFF35302B),
    inverseOnSurface = Color(0xFFF9F2E8),
    outline = Color(0xFF786F64),
    outlineVariant = Color(0xFFD3C8B9),
    scrim = Color.Black,
).withFixedAccents()

internal val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA8CBFF),
    onPrimary = Color(0xFF082F60),
    primaryContainer = Color(0xFF174980),
    onPrimaryContainer = Color(0xFFD9E8FF),
    inversePrimary = Color(0xFF2662B6),

    secondary = Color(0xFF8DDCCA),
    onSecondary = Color(0xFF00382F),
    secondaryContainer = Color(0xFF105145),
    onSecondaryContainer = Color(0xFFBDEFE1),

    tertiary = Color(0xFFFFB49F),
    onTertiary = Color(0xFF581B0D),
    tertiaryContainer = Color(0xFF7F301C),
    onTertiaryContainer = Color(0xFFFFDBD1),

    error = Color(0xFFFFB2BD),
    onError = Color(0xFF5C0017),
    errorContainer = Color(0xFF86152B),
    onErrorContainer = Color(0xFFFFDADF),

    background = Color(0xFF171513),
    onBackground = Color(0xFFF7F0E6),
    surface = Color(0xFF25221F),
    onSurface = Color(0xFFF7F0E6),
    surfaceVariant = Color(0xFF3B3530),
    onSurfaceVariant = Color(0xFFD4C9BB),
    surfaceBright = Color(0xFF423C36),
    surfaceDim = Color(0xFF171513),
    surfaceContainerLowest = Color(0xFF100F0D),
    surfaceContainerLow = Color(0xFF211E1B),
    surfaceContainer = Color(0xFF292521),
    surfaceContainerHigh = Color(0xFF332E29),
    surfaceContainerHighest = Color(0xFF3C3630),
    inverseSurface = Color(0xFFF3EBDF),
    inverseOnSurface = Color(0xFF322D28),
    outline = Color(0xFFAA9F91),
    outlineVariant = Color(0xFF564F47),
    scrim = Color.Black,
).withFixedAccents()

// Material fixed roles retain the same tones when the user switches themes.
private fun ColorScheme.withFixedAccents() = copy(
    primaryFixed = Color(0xFFD9E8FF),
    primaryFixedDim = Color(0xFFA8CBFF),
    onPrimaryFixed = Color(0xFF001C3E),
    onPrimaryFixedVariant = Color(0xFF123F76),
    secondaryFixed = Color(0xFFBDEFE1),
    secondaryFixedDim = Color(0xFF8DDCCA),
    onSecondaryFixed = Color(0xFF00211B),
    onSecondaryFixedVariant = Color(0xFF064B40),
    tertiaryFixed = Color(0xFFFFDBD1),
    tertiaryFixedDim = Color(0xFFFFB49F),
    onTertiaryFixed = Color(0xFF3D0C02),
    onTertiaryFixedVariant = Color(0xFF792915),
)
