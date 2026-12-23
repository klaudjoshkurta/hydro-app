package com.klaudjoshkurta.fishbowl.ui.theme

import android.graphics.Typeface
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Typography
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp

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

/** Fishbowl's emphasized styles share the Google Sans scale used by MaterialTheme. */
internal object FishbowlType {
    val displaySmallBold = Typography.displaySmall.copy(fontWeight = FontWeight.Bold)
    val headlineMediumBold = Typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
    val headlineSmallBold = Typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
    val featuredTitle = Typography.titleLarge.copy(fontWeight = FontWeight.Bold)
    val sectionTitle = Typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
    val rowTitle = Typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)

    val carouselTitle = Typography.titleLarge.copy(fontWeight = FontWeight.Medium)
    val carouselAmount = SpanStyle(fontWeight = FontWeight.SemiBold)

    // Tabular digits keep each column aligned as the amount rolls.
    val intakeAmount = Typography.displayLarge.copy(
        fontSize = 64.sp,
        lineHeight = 76.sp,
        fontFeatureSettings = "tnum",
        fontWeight = FontWeight.SemiBold,
    )
    val intakeUnit = intakeAmount.copy(fontSize = 28.sp, lineHeight = 34.sp)

    val amountEntry = Typography.displayLarge.copy(
        fontSize = 96.sp,
        lineHeight = 104.sp,
        fontWeight = FontWeight.SemiBold,
    )
    val amountAutoSize = TextAutoSize.StepBased(32.sp, amountEntry.fontSize)

    // Sticker labels use Android's bitmap renderer rather than Compose text.
    val stickerTextSize = 20.sp
    val stickerTypeface: Typeface get() = Typeface.DEFAULT_BOLD
}
