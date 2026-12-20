package com.klaudjoshkurta.hydro.utils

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.core.graphics.createBitmap

@Composable
fun StickerImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    text: String? = null,
    textSize: TextUnit = 20.sp,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    textSpacing: Dp = 2.dp,
    typeface: Typeface = Typeface.DEFAULT_BOLD,
    outlineWidth: Dp = 4.dp,
    outlineColor: Color = Color.White,
    shadowBlur: Dp = 6.dp,
    shadowOffsetX: Dp = 0.dp,
    shadowOffsetY: Dp = 3.dp,
    shadowColor: Color = Color.Black.copy(alpha = 0.22f),
    staggerMillis: Int = 0,
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    val sizePx = with(density) { size.roundToPx() }.coerceAtLeast(1)
    val outlinePx = with(density) { outlineWidth.toPx() }
    val blurPx = with(density) { shadowBlur.toPx() }
    val offsetXPx = with(density) { shadowOffsetX.toPx() }
    val offsetYPx = with(density) { shadowOffsetY.toPx() }
    val textSizePx = with(density) { textSize.toPx() }
    val textSpacingPx = with(density) { textSpacing.roundToPx() }

    val stickerBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        drawableRes,
        sizePx,
        text,
        textSizePx,
        textColor,
        textSpacingPx,
        typeface,
        outlinePx,
        outlineColor,
        blurPx,
        offsetXPx,
        offsetYPx,
        shadowColor,
    ) {
        value = withContext(Dispatchers.Default) {
            createStickerBitmap(
                context = context,
                drawableRes = drawableRes,
                targetSizePx = sizePx,
                text = text,
                textSizePx = textSizePx,
                textColorArgb = textColor.toArgb(),
                textSpacingPx = textSpacingPx,
                textTypeface = typeface,
                outlinePx = outlinePx,
                outlineColorArgb = outlineColor.toArgb(),
                shadowBlurPx = blurPx,
                shadowOffsetXPx = offsetXPx,
                shadowOffsetYPx = offsetYPx,
                shadowColorArgb = shadowColor.toArgb(),
            )?.asImageBitmap()
        }
    }

    val bitmap = stickerBitmap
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

internal fun renderIconSticker(
    context: Context,
    @DrawableRes drawableRes: Int,
    sizePx: Int,
    pixelsPerDp: Float,
    outlineWidthDp: Float = 6f,
): ImageBitmap {
    val bitmap = createStickerBitmap(
        context = context,
        drawableRes = drawableRes,
        targetSizePx = sizePx,
        text = null,
        textSizePx = 0f,
        textColorArgb = 0,
        textSpacingPx = 0,
        textTypeface = Typeface.DEFAULT,
        outlinePx = outlineWidthDp * pixelsPerDp,
        outlineColorArgb = Color.White.toArgb(),
        shadowBlurPx = 6f * pixelsPerDp,
        shadowOffsetXPx = 0f,
        shadowOffsetYPx = 3f * pixelsPerDp,
        shadowColorArgb = Color.Black.copy(alpha = 0.22f).toArgb(),
    )
    return checkNotNull(bitmap).apply { prepareToDraw() }.asImageBitmap()
}

private fun createStickerBitmap(
    context: Context,
    @DrawableRes drawableRes: Int,
    targetSizePx: Int,
    text: String?,
    textSizePx: Float,
    textColorArgb: Int,
    textSpacingPx: Int,
    textTypeface: Typeface,
    outlinePx: Float,
    outlineColorArgb: Int,
    shadowBlurPx: Float,
    shadowOffsetXPx: Float,
    shadowOffsetYPx: Float,
    shadowColorArgb: Int,
): Bitmap? {
    val drawable = ContextCompat.getDrawable(context, drawableRes) ?: return null

    // Reserve padding so the outline and blurred shadow never clip
    val pad = ceil(outlinePx + shadowBlurPx + maxOf(abs(shadowOffsetXPx), abs(shadowOffsetYPx))).toInt()
    val contentMaxPx = (targetSizePx - pad * 2).coerceAtLeast(1)

    val intrinsicW = drawable.intrinsicWidth.takeIf { it > 0 } ?: contentMaxPx
    val intrinsicH = drawable.intrinsicHeight.takeIf { it > 0 } ?: contentMaxPx
    val scale = minOf(contentMaxPx.toFloat() / intrinsicW, contentMaxPx.toFloat() / intrinsicH)
    val drawW = (intrinsicW * scale).roundToInt().coerceAtLeast(1)
    val drawH = (intrinsicH * scale).roundToInt().coerceAtLeast(1)

    val iconBitmap = drawable.toBitmap(width = drawW, height = drawH, config = Bitmap.Config.ARGB_8888)

    val source = if (text.isNullOrBlank()) {
        iconBitmap
    } else {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = textColorArgb
            textSize = textSizePx
            typeface = textTypeface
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
        val firstBaseline = iconBottom + textSpacingPx - textTop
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

    val result = renderStickerBitmap(source, pad, outlinePx, outlineColorArgb, shadowBlurPx,
        shadowOffsetXPx, shadowOffsetYPx, shadowColorArgb)
    // Drawable.toBitmap can return the bitmap owned by the resource cache.
    if (source !== (drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap) source.recycle()
    return result
}

internal fun renderStickerBitmap(
    source: Bitmap,
    pad: Int,
    outlinePx: Float,
    outlineColorArgb: Int,
    shadowBlurPx: Float,
    shadowOffsetXPx: Float,
    shadowOffsetYPx: Float,
    shadowColorArgb: Int,
): Bitmap {
    val outW = source.width + pad * 2
    val outH = source.height + pad * 2

    // 1. Build the solid white die-cut silhouette in 3 rings so thin text strokes don't leave pinholes
    val outlineBitmap = createBitmap(outW, outH)
    val outlineCanvas = Canvas(outlineBitmap)
    val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = PorterDuffColorFilter(outlineColorArgb, PorterDuff.Mode.SRC_IN)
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

    if (shadowBlurPx > 0f) {
        val shadowMask = outlineBitmap.extractAlpha()
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = shadowColorArgb
            maskFilter = BlurMaskFilter(shadowBlurPx, BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawBitmap(shadowMask, shadowOffsetXPx, shadowOffsetYPx, shadowPaint)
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
