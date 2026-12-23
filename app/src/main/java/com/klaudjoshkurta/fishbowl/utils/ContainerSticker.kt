package com.klaudjoshkurta.fishbowl.utils

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.google.mlkit.vision.segmentation.subject.Subject
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenter
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

internal sealed interface ContainerStickerResult {
    data class Success(val sticker: ImageBitmap) : ContainerStickerResult
    data object IncompleteFrame : ContainerStickerResult
    data object NotAContainer : ContainerStickerResult
}

internal data class CutoutBounds(
    val left: Int,
    val top: Int,
    val width: Int,
    val height: Int,
    val solidPixels: Int,
)

internal data class DetectedLabel(
    val text: String,
    val confidence: Float,
)

internal fun decodeContainer(resolver: ContentResolver, uri: Uri): Bitmap {
    fun open() = requireNotNull(resolver.openInputStream(uri))
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    open().use { BitmapFactory.decodeStream(it, null, options) }
    val side = maxOf(options.outWidth, options.outHeight)
    require(side > 0)
    options.inSampleSize = 1
    while ((side / options.inSampleSize) > 1280) options.inSampleSize *= 2
    options.inJustDecodeBounds = false
    options.inPreferredConfig = Bitmap.Config.ARGB_8888
    val bitmap = requireNotNull(open().use { BitmapFactory.decodeStream(it, null, options) })
    val exif = open().use { ExifInterface(it) }
    val matrix = Matrix().apply {
        if (exif.isFlipped) postScale(-1f, 1f)
        postRotate(exif.rotationDegrees.toFloat())
    }
    val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    if (rotated !== bitmap) bitmap.recycle()
    return rotated
}

// Reject multiple subjects and require a visible margin on all four sides.
internal fun fitsContainerFrame(w: Int, h: Int, x: Int, y: Int, width: Int, height: Int): Boolean {
    val margin = maxOf(2, minOf(w, h) / 50)
    return x >= margin && y >= margin && x + width <= w - margin && y + height <= h - margin &&
        width * height >= w * h / 20
}

// Feather the boundary without letting faint background pixels bloom into white halos.
internal fun cleanConfidenceAlpha(confidence: Float): Float =
    ((confidence - 0.4f) / 0.4f).coerceIn(0f, 1f)

internal fun applyConfidenceMask(
    pixels: IntArray,
    width: Int,
    height: Int,
    confidences: FloatArray,
): CutoutBounds? {
    require(pixels.size == width * height && confidences.size == pixels.size)
    var left = width
    var top = height
    var right = -1
    var bottom = -1
    var solid = 0
    for (i in pixels.indices) {
        val srcAlpha = (pixels[i] ushr 24) and 0xff
        val alpha = (srcAlpha * cleanConfidenceAlpha(confidences[i])).roundToInt().coerceIn(0, 255)
        pixels[i] = (pixels[i] and 0x00ffffff) or (alpha shl 24)
        if (alpha >= 128) {
            val x = i % width
            val y = i / width
            if (x < left) left = x
            if (x > right) right = x
            if (y < top) top = y
            if (y > bottom) bottom = y
            solid++
        }
    }
    if (solid == 0 || right < left || bottom < top) return null
    return CutoutBounds(
        left = left,
        top = top,
        width = right - left + 1,
        height = bottom - top + 1,
        solidPixels = solid,
    )
}

private val positiveContainerLabels = setOf(
    "cup",
    "tableware",
    "porcelain",
    "saucer",
    "cookware and bakeware",
    "coffee",
    "cappuccino",
    "juice",
    "cola",
    "wine",
    "drink",
    "beverage",
    "bottle",
    "mug",
    "drinkware",
    "pitcher",
    "jug",
    "tumbler",
    "flask",
    "thermos",
    "kettle",
    "teapot",
    "glassware",
    "stemware",
    "jar",
)

private val nonContainerLabels = setOf(
    "person", "selfie", "face", "hair", "beard", "moustache", "portrait", "man", "woman",
    "child", "baby", "crowd", "people",
    "animal", "dog", "cat", "bird", "pet", "insect", "fish", "horse", "reptile", "mammal",
    "wildlife", "puppy", "kitten",
    "car", "vehicle", "bicycle", "motorcycle", "bus", "truck", "train", "airplane", "boat",
    "wheel", "tire",
    "computer", "laptop", "keyboard", "mouse", "mobile phone", "phone", "television",
    "monitor", "camera", "headphones", "watch", "clock",
    "shoe", "sneakers", "boot", "sandal", "clothing", "shirt", "pants", "jeans", "dress",
    "jacket", "hat", "cap", "glasses", "sunglasses", "bag", "backpack", "handbag",
    "jewellery", "ring", "necklace",
    "tree", "mountain", "sky", "cloud", "beach", "building", "house", "room", "street",
    "road", "landscape", "garden", "forest", "river", "ocean", "lake",
    "furniture", "chair", "couch", "sofa", "bed", "pillow", "book", "document",
    "musical instrument", "guitar", "piano", "ball", "sports equipment", "tool", "scissors",
    "umbrella", "flag", "money", "coin", "screenshot",
)

/**
 * Validates ML Kit Image Labeling output. Accepts recognized drinkware/containers and
 * ambiguous generic objects (e.g. plain metal/plastic bottles not in the 400-label base map),
 * while rejecting high-confidence non-containers such as people, pets, electronics, or apparel.
 */
internal fun isLikelyDrinkContainer(labels: List<DetectedLabel>): Boolean {
    val normalized = labels.map { (text, confidence) -> DetectedLabel(text.trim().lowercase(), confidence) }
    if (normalized.any { it.confidence >= 0.45f && it.text in positiveContainerLabels }) {
        return true
    }
    return normalized.none { it.confidence >= 0.72f && it.text in nonContainerLabels }
}

internal fun createContainerSegmenter(): SubjectSegmenter {
    val subjectOptions = SubjectSegmenterOptions.SubjectResultOptions.Builder()
        .enableConfidenceMask()
        .enableSubjectBitmap()
        .build()
    val options = SubjectSegmenterOptions.Builder()
        .enableMultipleSubjects(subjectOptions)
        .build()
    return SubjectSegmentation.getClient(options)
}

internal suspend fun containerSticker(
    photo: Bitmap,
    segmenter: SubjectSegmenter? = null,
): ContainerStickerResult = withContext(Dispatchers.IO) {
    val input = InputImage.fromBitmap(photo, 0)
    val result = if (segmenter != null) {
        segmenter.process(input).await()
    } else {
        createContainerSegmenter().use { it.process(input).await() }
    }
    val item = result.subjects.singleOrNull() ?: return@withContext ContainerStickerResult.IncompleteFrame
    val cutout = extractSubjectBitmap(photo, item)
        ?: return@withContext ContainerStickerResult.IncompleteFrame
    try {
        if (!validateContainerCutout(cutout)) {
            return@withContext ContainerStickerResult.NotAContainer
        }
        val scale = FishbowlStickers.containerContentPixels.toFloat() / maxOf(cutout.width, cutout.height)
        val source = cutout.scale(
            (cutout.width * scale).roundToInt().coerceAtLeast(1),
            (cutout.height * scale).roundToInt().coerceAtLeast(1),
            filter = true,
        )
        try {
            ContainerStickerResult.Success(
                renderStickerBitmap(source, FishbowlStickers.containerPhoto).asImageBitmap(),
            )
        } finally {
            if (source !== cutout) source.recycle()
        }
    } finally {
        cutout.recycle()
    }
}

private fun extractSubjectBitmap(photo: Bitmap, item: Subject): Bitmap? {
    val mask = item.confidenceMask
    val expectedSize = item.width * item.height
    if (mask != null && expectedSize > 0 && mask.remaining() == expectedSize) {
        val startX = item.startX.coerceIn(0, photo.width - 1)
        val startY = item.startY.coerceIn(0, photo.height - 1)
        val w = item.width.coerceAtMost(photo.width - startX)
        val h = item.height.coerceAtMost(photo.height - startY)
        if (w == item.width && h == item.height) {
            val confidences = FloatArray(expectedSize)
            mask.duplicate().get(confidences)
            val pixels = IntArray(expectedSize)
            photo.getPixels(pixels, 0, w, startX, startY, w, h)
            val bounds = applyConfidenceMask(pixels, w, h, confidences) ?: return null
            if (bounds.solidPixels < maxOf(1, (photo.width * photo.height) / 100)) return null
            if (!fitsContainerFrame(
                    photo.width,
                    photo.height,
                    startX + bounds.left,
                    startY + bounds.top,
                    bounds.width,
                    bounds.height,
                )
            ) {
                return null
            }
            return Bitmap.createBitmap(
                pixels,
                bounds.top * w + bounds.left,
                w,
                bounds.width,
                bounds.height,
                Bitmap.Config.ARGB_8888,
            )
        }
    }
    if (!fitsContainerFrame(photo.width, photo.height, item.startX, item.startY, item.width, item.height)) {
        return null
    }
    val fallback = item.bitmap ?: return null
    return fallback.copy(Bitmap.Config.ARGB_8888, false)
}

private suspend fun validateContainerCutout(cutout: Bitmap): Boolean {
    val padding = 16
    val composite = createBitmap(cutout.width + padding * 2, cutout.height + padding * 2)
    return try {
        val canvas = Canvas(composite)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(cutout, padding.toFloat(), padding.toFloat(), null)
        val options = ImageLabelerOptions.Builder()
            .setConfidenceThreshold(0.45f)
            .build()
        val labels = ImageLabeling.getClient(options).use { labeler ->
            labeler.process(InputImage.fromBitmap(composite, 0)).await()
        }
        isLikelyDrinkContainer(labels.map { DetectedLabel(it.text, it.confidence) })
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        // Don't block sticker creation if the optional classification check fails unexpectedly.
        true
    } finally {
        composite.recycle()
    }
}
