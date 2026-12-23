package com.klaudjoshkurta.fishbowl.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.Rect
import android.graphics.Typeface
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.core.graphics.createBitmap
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlType
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import com.klaudjoshkurta.fishbowl.ui.theme.StickerFinish
import com.klaudjoshkurta.fishbowl.ui.theme.StickerPixels
import com.klaudjoshkurta.fishbowl.ui.theme.StickerSpec
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import com.klaudjoshkurta.fishbowl.R

/** Custom artwork can override individual parts of the standard sticker finish. */
@Composable
fun StickerImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    text: String? = null,
    textSize: TextUnit = FishbowlType.stickerTextSize,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    textSpacing: Dp = Space.stickerTextGap,
    typeface: Typeface = FishbowlType.stickerTypeface,
    outlineWidth: Dp = FishbowlStickers.standard.outline,
    outlineColor: Color = FishbowlStickers.standard.outlineColor,
    shadowBlur: Dp = FishbowlStickers.standard.blur,
    shadowOffsetX: Dp = FishbowlStickers.standard.offsetX,
    shadowOffsetY: Dp = FishbowlStickers.standard.drop,
    shadowColor: Color = FishbowlStickers.standard.shadowColor,
    staggerMillis: Int = 0,
) {
    val finish = StickerFinish(
        outline = outlineWidth,
        blur = shadowBlur,
        drop = shadowOffsetY,
        offsetX = shadowOffsetX,
        outlineColor = outlineColor,
        shadowColor = shadowColor,
    )
    StickerImage(
        drawableRes, contentDescription, StickerSpec(size, finish), modifier,
        text, textSize, textColor, textSpacing, typeface, staggerMillis,
    )
}

@Composable
internal fun StickerImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    spec: StickerSpec,
    modifier: Modifier = Modifier,
    text: String? = null,
    textSize: TextUnit = FishbowlType.stickerTextSize,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    textSpacing: Dp = Space.stickerTextGap,
    typeface: Typeface = FishbowlType.stickerTypeface,
    staggerMillis: Int = 0,
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    val size = spec.size
    val sizePx = with(density) { size.roundToPx() }.coerceAtLeast(1)
    val finish = spec.finish.toPixels(density.density)
    val textSizePx = with(density) { textSize.toPx() }
    val textSpacingPx = with(density) { textSpacing.roundToPx() }

    val cache = LocalStickerCache.current
    val request = StickerRequest(
        drawableRes, sizePx, finish,
        text?.takeUnless { it.isBlank() }?.let {
            StickerCaption(it, textSizePx, textColor.toArgb(), textSpacingPx, typeface)
        },
    )
    val bitmap = key(cache, request) {
        // A hit can be displayed on the first frame, even when a lazy item was disposed.
        val hit = remember { cache?.get(request)?.asImageBitmap() }
        hit ?: rememberArtwork(context, request) { request.render(context, cache) }
    }
    if (bitmap != null) {
        val imageModifier = if (text.isNullOrBlank()) {
            modifier.size(size)
        } else {
            with(density) { modifier.size(bitmap.width.toDp(), bitmap.height.toDp()) }
        }
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = imageModifier.stickerPop(staggerMillis),
        )
    } else {
        Box(modifier = modifier.size(size))
    }
}

private fun Bitmap.visibleBottom(): Int {
    val row = IntArray(width)
    for (y in height - 1 downTo 0) {
        getPixels(row, 0, width, 0, y, width, 1)
        // Ignore nearly transparent pixels along the artwork's edge.
        if (row.any { (it ushr 24) >= 8 }) return y + 1
    }
    return 0
}

internal data class StickerCaption(
    val text: String,
    val sizePx: Float,
    val colorArgb: Int,
    val spacingPx: Int,
    val typeface: Typeface,
)

internal data class StickerRequest(
    @DrawableRes val drawableRes: Int,
    val targetSizePx: Int,
    val finish: StickerPixels,
    val caption: StickerCaption? = null,
) {
    fun render(context: Context, cache: StickerCache?): ImageBitmap? {
        fun create() = createStickerBitmap(context)?.apply { prepareToDraw() }
        val bitmap = if (cache == null) create() else cache.getOrRender(this, ::create)
        return bitmap?.asImageBitmap()
    }
}

private fun StickerRequest.createStickerBitmap(context: Context): Bitmap? {
    val pad = finish.padding
    val contentMaxPx = (targetSizePx - pad * 2).coerceAtLeast(1)
    val iconBitmap = decodeArtwork(context, drawableRes, contentMaxPx) ?: return null
    val drawW = iconBitmap.width
    val drawH = iconBitmap.height

    val source = if (caption == null) {
        iconBitmap
    } else {
        val text = caption.text
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = caption.colorArgb
            textSize = caption.sizePx
            typeface = caption.typeface
            textAlign = Paint.Align.CENTER
        }
        val fm = textPaint.fontMetrics
        val lineHeight = ceil(fm.descent - fm.ascent).toInt().coerceAtLeast(1)
        val lines = text.lines()
        val firstLine = lines.first()
        val bounds = Rect()
        textPaint.getTextBounds(firstLine, 0, firstLine.length, bounds)
        val textTop = if (bounds.isEmpty) fm.ascent else bounds.top.toFloat()
        val iconBottom = iconBitmap.visibleBottom()
        val firstBaseline = iconBottom + caption.spacingPx - textTop
        val lastBaseline = firstBaseline + lines.lastIndex * lineHeight

        val textBlockW = lines.maxOf { ceil(textPaint.measureText(it)).toInt() }.coerceAtLeast(1) + 4

        val sourceW = maxOf(drawW, textBlockW)
        val sourceH = maxOf(1, iconBottom, ceil(lastBaseline + fm.bottom).toInt())

        createBitmap(sourceW, sourceH).also { combined ->
            val combinedCanvas = Canvas(combined)
            combinedCanvas.drawBitmap(
                iconBitmap,
                (sourceW - drawW) / 2f,
                0f,
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
            )
            lines.forEachIndexed { index, line ->
                combinedCanvas.drawText(line, sourceW / 2f, firstBaseline + index * lineHeight, textPaint)
            }
            iconBitmap.recycle()
        }
    }

    val result = renderStickerBitmap(source, finish)
    source.recycle()
    return result
}

internal fun renderStickerBitmap(source: Bitmap, finish: StickerPixels): Bitmap {
    val pad = finish.padding
    val outlinePx = finish.outline
    val outW = source.width + pad * 2
    val outH = source.height + pad * 2

    // 1. Build the solid white die-cut silhouette in 3 rings so thin text strokes don't leave pinholes
    val outlineBitmap = createBitmap(outW, outH)
    val outlineCanvas = Canvas(outlineBitmap)
    val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = PorterDuffColorFilter(finish.outlineColor.toArgb(), PorterDuff.Mode.SRC_IN)
    }

    if (outlinePx > 0f) {
        val rings = listOf(
            outlinePx * 0.33f to 12,
            outlinePx * 0.66f to 16,
            outlinePx to 24,
        )
        for ([radius, steps] in rings) {
            for (i in 0 until steps) {
                val angle = 2.0 * PI * i / steps
                val dx = (cos(angle) * radius).toFloat()
                val dy = (sin(angle) * radius).toFloat()
                outlineCanvas.drawBitmap(source, pad + dx, pad + dy, outlinePaint)
            }
        }
    }
    outlineCanvas.drawBitmap(source, pad.toFloat(), pad.toFloat(), outlinePaint)

    // 2. Composite: shadow -> white outline -> original icon + text
    val result = createBitmap(outW, outH)
    val canvas = Canvas(result)

    if (finish.blur > 0f) {
        val shadowMask = outlineBitmap.extractAlpha()
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = finish.shadowColor.toArgb()
            maskFilter = BlurMaskFilter(finish.blur, BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawBitmap(shadowMask, finish.offsetX, finish.drop, shadowPaint)
        shadowMask.recycle()
    }

    canvas.drawBitmap(outlineBitmap, 0f, 0f, null)
    canvas.drawBitmap(
        source,
        pad.toFloat(),
        pad.toFloat(),
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
    )

    outlineBitmap.recycle()
    return result
}

@FishbowlPreview
@Composable
private fun StickerImagePreview() {
    PreviewSurface {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StickerImage(R.drawable.menu_settings, null, FishbowlStickers.menu)
            StickerImage(R.drawable.badge_7_days, null, FishbowlStickers.badge)
            StickerImage(R.drawable.fish_goldfish, null, FishbowlStickers.tipsHeader, text = "Goldfish")
        }
    }
}
