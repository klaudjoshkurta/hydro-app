package com.klaudjoshkurta.hydro.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont

private val googleSansFont = GoogleFont("Google Sans")
private val googleSans = FontFamily(
    Font(googleFont = googleSansFont, weight = FontWeight.Normal),
    Font(googleFont = googleSansFont, weight = FontWeight.Medium),
    Font(googleFont = googleSansFont, weight = FontWeight.SemiBold),
    Font(googleFont = googleSansFont, weight = FontWeight.Bold),
)

private val defaults = Typography()

val Typography = Typography(
    displayLarge = defaults.displayLarge.copy(fontFamily = googleSans),
    displayMedium = defaults.displayMedium.copy(fontFamily = googleSans),
    displaySmall = defaults.displaySmall.copy(fontFamily = googleSans),
    headlineLarge = defaults.headlineLarge.copy(fontFamily = googleSans),
    headlineMedium = defaults.headlineMedium.copy(fontFamily = googleSans),
    headlineSmall = defaults.headlineSmall.copy(fontFamily = googleSans),
    titleLarge = defaults.titleLarge.copy(fontFamily = googleSans),
    titleMedium = defaults.titleMedium.copy(fontFamily = googleSans),
    titleSmall = defaults.titleSmall.copy(fontFamily = googleSans),
    bodyLarge = defaults.bodyLarge.copy(fontFamily = googleSans),
    bodyMedium = defaults.bodyMedium.copy(fontFamily = googleSans),
    bodySmall = defaults.bodySmall.copy(fontFamily = googleSans),
    labelLarge = defaults.labelLarge.copy(fontFamily = googleSans),
    labelMedium = defaults.labelMedium.copy(fontFamily = googleSans),
    labelSmall = defaults.labelSmall.copy(fontFamily = googleSans),
)
