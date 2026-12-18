package com.klaudjoshkurta.hydro.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.dp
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

@Composable
fun StickerImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    outlineWidth: Dp = 4.dp,
    outlineColor: Color = Color.White,
    shadowBlur: Dp = 6.dp,
    shadowOffsetX: Dp = 0.dp,
    shadowOffsetY: Dp = 3.dp,
    shadowColor: Color = Color.Black.copy(alpha = 0.22f),
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    val sizePx = with(density) { size.roundToPx() }.coerceAtLeast(1)
    val outlinePx = with(density) { outlineWidth.toPx() }
    val blurPx = with(density) { shadowBlur.toPx() }
    val offsetXPx = with(density) { shadowOffsetX.toPx() }
    val offsetYPx = with(density) { shadowOffsetY.toPx() }

    val stickerBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        drawableRes,
        sizePx,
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
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size),
        )
    } else {
        Box(modifier = modifier.size(size))
    }
}

private fun createStickerBitmap(
    context: Context,
    @DrawableRes drawableRes: Int,
    targetSizePx: Int,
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

    val source = drawable.toBitmap(width = drawW, height = drawH, config = Bitmap.Config.ARGB_8888)

    val outW = drawW + pad * 2
    val outH = drawH + pad * 2

    // 1. Build the solid white die-cut silhouette by dilating in two rings (avoids gaps on thin parts)
    val outlineBitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
    val outlineCanvas = Canvas(outlineBitmap)
    val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = PorterDuffColorFilter(outlineColorArgb, PorterDuff.Mode.SRC_IN)
    }

    if (outlinePx > 0f) {
        val rings = listOf(outlinePx * 0.5f to 12, outlinePx to 24)
        for ((radius, steps) in rings) {
            for (i in 0 until steps) {
                val angle = 2.0 * PI * i / steps
                val dx = (cos(angle) * radius).toFloat()
                val dy = (sin(angle) * radius).toFloat()
                outlineCanvas.drawBitmap(source, pad + dx, pad + dy, outlinePaint)
            }
        }
    }
    outlineCanvas.drawBitmap(source, pad.toFloat(), pad.toFloat(), outlinePaint)

    // 2. Composite: shadow -> white outline -> original artwork
    val result = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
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
    source.recycle()
    return result
}