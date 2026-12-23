package com.klaudjoshkurta.fishbowl.utils

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.util.TypedValue
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.scale
import kotlin.math.roundToInt

// Compute both dimensions from the original bounds, before any decoder rounding.
internal fun fittedSize(width: Int, height: Int, maxSide: Int): Pair<Int, Int> {
    val scale = maxSide.toFloat() / maxOf(width, height)
    return (width * scale).roundToInt().coerceAtLeast(1) to
        (height * scale).roundToInt().coerceAtLeast(1)
}

internal fun sampleSize(width: Int, height: Int, maxSide: Int): Int =
    Integer.highestOneBit((maxOf(width, height) / maxSide).coerceAtLeast(1))

/** Returns an owned software bitmap suitable for compositing and reading alpha. */
internal fun decodeArtwork(context: Context, @DrawableRes id: Int, maxSide: Int): Bitmap? {
    val resources = context.resources
    val path = TypedValue().also { resources.getValue(id, it, true) }.string
    if (path == null || path.endsWith(".xml") || path.endsWith(".9.png")) {
        val drawable = ContextCompat.getDrawable(context, id) ?: return null
        val (w, h) = fittedSize(
            drawable.intrinsicWidth.takeIf { it > 0 } ?: maxSide,
            drawable.intrinsicHeight.takeIf { it > 0 } ?: maxSide,
            maxSide,
        )
        val bitmap = drawable.toBitmap(w, h, Bitmap.Config.ARGB_8888)
        // A bitmap XML alias can return the shared resource itself.
        return if (bitmap === (drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else bitmap
    }
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        decodeSized(resources, id, maxSide)
    } else {
        decodeSampled(resources, id, maxSide)
    }
}

@RequiresApi(Build.VERSION_CODES.P)
private fun decodeSized(resources: Resources, @DrawableRes id: Int, maxSide: Int): Bitmap =
    ImageDecoder.decodeBitmap(ImageDecoder.createSource(resources, id)) { decoder, info, _ ->
        val (w, h) = fittedSize(info.size.width, info.size.height, maxSide)
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        decoder.setTargetSize(w, h)
    }

private fun decodeSampled(resources: Resources, @DrawableRes id: Int, maxSide: Int): Bitmap? {
    val options = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
        inScaled = false
    }
    BitmapFactory.decodeResource(resources, id, options)
    if (options.outWidth <= 0 || options.outHeight <= 0) return null
    val (w, h) = fittedSize(options.outWidth, options.outHeight, maxSide)
    options.inSampleSize = sampleSize(options.outWidth, options.outHeight, maxSide)
    options.inJustDecodeBounds = false
    val sampled = BitmapFactory.decodeResource(resources, id, options) ?: return null
    val result = sampled.scale(w, h)
    if (result !== sampled) sampled.recycle()
    return result
}
