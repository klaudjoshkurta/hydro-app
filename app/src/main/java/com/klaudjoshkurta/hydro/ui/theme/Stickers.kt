package com.klaudjoshkurta.hydro.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.ceil

internal data class StickerSpec(
    val size: Dp,
    val finish: StickerFinish = HydroStickers.standard,
)

internal data class StickerFinish(
    val outline: Dp = 4.dp,
    val blur: Dp = 6.dp,
    val drop: Dp = 3.dp,
    val offsetX: Dp = 0.dp,
    val outlineColor: Color = Color.White,
    val shadowColor: Color = Color.Black.copy(alpha = 0.22f),
) {
    fun toPixels(pixelsPerDp: Float) = StickerPixels(
        outline = outline.value * pixelsPerDp,
        blur = blur.value * pixelsPerDp,
        drop = drop.value * pixelsPerDp,
        offsetX = offsetX.value * pixelsPerDp,
        outlineColor = outlineColor,
        shadowColor = shadowColor,
    )
}

/** The bitmap and any artwork layered inside it must reserve the same inset. */
internal data class StickerPixels(
    val outline: Float,
    val blur: Float,
    val drop: Float,
    val offsetX: Float = 0f,
    val outlineColor: Color = HydroStickers.standard.outlineColor,
    val shadowColor: Color = HydroStickers.standard.shadowColor,
    val padding: Int = ceil(outline + blur + maxOf(abs(offsetX), abs(drop))).toInt(),
)

internal object HydroStickers {
    val standard = StickerFinish()

    private val rowFinish = StickerFinish(outline = 2.dp, blur = 3.dp, drop = 2.dp)
    val menu = StickerSpec(72.dp, rowFinish)
    val tip = StickerSpec(76.dp, rowFinish)
    val summary = StickerSpec(96.dp)
    val tipsHeader = StickerSpec(112.dp)
    val aboutFish = StickerSpec(148.dp)

    val badge = StickerSpec(112.dp, StickerFinish(outline = 3.dp, blur = 4.dp, drop = 2.dp))
    val badgeDetail = StickerSpec(240.dp, StickerFinish(outline = 6.dp, blur = 8.dp, drop = 4.dp))

    val history = StickerSpec(56.dp, StickerFinish(outline = 2.dp, blur = 2.dp, drop = 1.dp))
    val historyCustom = history.copy(size = 36.dp)

    val fishbowl = StickerSpec(400.dp)
    val onboardingBowlSize = 340.dp
    val carousel = StickerSpec(300.dp, StickerFinish(outline = 6.dp))
    const val carouselMaxPixels = 720
    const val customScale = 0.52f
    const val fishScale = 0.76f

    // Portraits use a fixed 512 px output regardless of display density.
    val avatarSize = 112.dp
    val avatarPreviewSize = 240.dp
    val portrait = StickerPixels(outline = 12f, blur = 12f, drop = 6f, padding = 32)
    val portraitContentPixels = 512 - 2 * portrait.padding
}
