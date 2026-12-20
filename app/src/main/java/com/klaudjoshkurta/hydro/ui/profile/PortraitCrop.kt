package com.klaudjoshkurta.hydro.ui.profile

import com.klaudjoshkurta.hydro.ui.components.HydroTextButton
import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.hydro.R
import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

internal class PortraitCrop(private val source: Bitmap) {
    val image = source.asImageBitmap()
    private val base = minOf(source.width, source.height)
    private val middle = Offset(source.width / 2f, source.height / 2f)
    private var center by mutableStateOf(middle)
    var zoom by mutableFloatStateOf(1f)
        private set

    // Both the preview and the segmenter use the same rectangle in source pixels.
    val side get() = (base / zoom).roundToInt().coerceAtLeast(1)
    val origin get() = IntOffset(
        (center.x - side / 2f).roundToInt().coerceIn(0, source.width - side),
        (center.y - side / 2f).roundToInt().coerceIn(0, source.height - side),
    )

    fun transform(newZoom: Float, focus: Offset = Offset.Zero, pan: Offset = Offset.Zero) {
        val oldSide = base / zoom
        zoom = newZoom.coerceIn(1f, 4f)
        val newSide = base / zoom
        // Keep the source point under the pinch centroid as the fingers move.
        val next = center + focus * (oldSide - newSide) - pan * newSide
        val half = newSide / 2
        center = Offset(
            next.x.coerceIn(half, source.width - half),
            next.y.coerceIn(half, source.height - half),
        )
    }

    fun reset() {
        zoom = 1f
        center = middle
    }

    // Share the original pixels, but keep edits independent of the accepted frame.
    fun copyForEditing() = PortraitCrop(source).also {
        it.center = center
        it.zoom = zoom
    }

    fun bitmap(): Bitmap = Bitmap.createBitmap(source, origin.x, origin.y, side, side)
}

@Composable
internal fun CropControls(crop: PortraitCrop) {
    val photoZoomLabel = stringResource(R.string.photo_zoom)
    val cropPreviewLabel = stringResource(R.string.crop_preview)
    Text(stringResource(R.string.crop_help), style = MaterialTheme.typography.bodyMedium)
    Canvas(
        Modifier.widthIn(max = 320.dp).fillMaxWidth().aspectRatio(1f)
            .clip(CircleShape)
            .semantics { contentDescription = cropPreviewLabel }
            .pointerInput(crop) {
                detectTransformGestures { centroid, pan, scale, _ ->
                    val width = size.width.toFloat()
                    crop.transform(crop.zoom * scale, centroid / width - Offset(0.5f, 0.5f), pan / width)
                }
            },
    ) {
        val width = size.width.roundToInt()
        drawImage(
            image = crop.image,
            srcOffset = crop.origin,
            srcSize = IntSize(crop.side, crop.side),
            dstSize = IntSize(width, width),
        )
    }
    Row(Modifier.widthIn(max = 320.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("%.1f×".format(crop.zoom), style = MaterialTheme.typography.labelLarge)
        Slider(
            value = crop.zoom,
            onValueChange = { crop.transform(it) },
            valueRange = 1f..4f,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                .semantics { contentDescription = photoZoomLabel },
        )
        HydroTextButton(onClick = crop::reset) { Text(stringResource(R.string.reset)) }
    }
}
