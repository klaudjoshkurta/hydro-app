package com.klaudjoshkurta.hydro.utils

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.Segmentation
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import kotlin.math.sqrt
import com.klaudjoshkurta.hydro.ui.theme.HydroStickers

internal fun decodePortrait(resolver: ContentResolver, uri: Uri): Bitmap {
    fun open() = requireNotNull(resolver.openInputStream(uri))
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    open().use { BitmapFactory.decodeStream(it, null, options) }
    val side = maxOf(options.outWidth, options.outHeight)
    require(side > 0)
    options.inSampleSize = 1
    while (side / options.inSampleSize > 1280) options.inSampleSize *= 2
    options.inJustDecodeBounds = false
    options.inPreferredConfig = Bitmap.Config.ARGB_8888
    val bitmap = requireNotNull(open().use { BitmapFactory.decodeStream(it, null, options) })
    val exif = open().use { ExifInterface(it) }
    val matrix = Matrix().apply {
        if (exif.isFlipped) postScale(-1f, 1f)
        postRotate(exif.rotationDegrees.toFloat())
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

// A null result means the model didn't find enough foreground for a portrait.
internal suspend fun selfieSticker(photo: Bitmap): ImageBitmap? =
    withContext(Dispatchers.IO) {
        val options = SelfieSegmenterOptions.Builder()
            .setDetectorMode(SelfieSegmenterOptions.SINGLE_IMAGE_MODE)
            .build()
        val segmenter = Segmentation.getClient(options)
        val mask = try {
            Tasks.await(segmenter.process(InputImage.fromBitmap(photo, 0)))
        } finally {
            segmenter.close()
        }
        val w = photo.width
        val h = photo.height
        check(mask.width == w && mask.height == h)
        val confidence = mask.buffer.asFloatBuffer()
        val pixels = IntArray(w * h)
        photo.getPixels(pixels, 0, w, 0, 0, w, h)
        var left = w
        var top = h
        var right = -1
        var bottom = -1
        var solid = 0
        val radius = minOf(w, h) / 2f
        for (i in pixels.indices) {
            val x = i % w
            val y = i / w
            // Match the circular preview after segmentation so the outline follows the arc.
            val dx = x + 0.5f - w / 2f
            val dy = y + 0.5f - h / 2f
            val coverage = (radius + 0.5f - sqrt(dx * dx + dy * dy)).coerceIn(0f, 1f)
            // Feather the boundary without letting faint background pixels grow into white halos.
            val opacity = ((confidence.get() - 0.4f) / 0.4f).coerceIn(0f, 1f)
            val alpha = (Color.alpha(pixels[i]) * opacity * coverage).roundToInt()
            pixels[i] = (pixels[i] and 0xffffff) or (alpha shl 24)
            if (alpha >= 128) {
                left = minOf(left, x)
                right = maxOf(right, x)
                top = minOf(top, y)
                bottom = maxOf(bottom, y)
                solid++
            }
        }
        if (solid < maxOf(1, pixels.size / 100)) return@withContext null
        val cutout = Bitmap.createBitmap(pixels, top * w + left, w, right - left + 1,
            bottom - top + 1, Bitmap.Config.ARGB_8888)
        val scale = HydroStickers.portraitContentPixels.toFloat() / maxOf(cutout.width, cutout.height)
        val source = cutout.scale(
            (cutout.width * scale).roundToInt().coerceAtLeast(1),
            (cutout.height * scale).roundToInt().coerceAtLeast(1),
            filter = true,
        )
        renderStickerBitmap(source, HydroStickers.portrait).asImageBitmap()
    }
