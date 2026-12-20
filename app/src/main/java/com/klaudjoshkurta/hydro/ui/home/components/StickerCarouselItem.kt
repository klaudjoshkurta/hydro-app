package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import com.klaudjoshkurta.hydro.ui.components.bounceClickable
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface
import androidx.compose.ui.unit.dp

internal data class CarouselEntry(
    val sticker: ImageBitmap,
    val title: AnnotatedString,
    val scale: Float = 1f,
    val opensEditor: Boolean = false,
)

@Composable
internal fun StickerCarouselItem(
    entry: CarouselEntry,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Image(
        bitmap = entry.sticker,
        modifier = modifier
            .bounceClickable(
                onClick = onClick
            )
            .requiredSize(size * entry.scale),
        contentDescription = entry.title.text,
    )
}

@HydroPreview
@Composable
private fun StickerCarouselItemPreview() {
    PreviewSurface {
        rememberFishStickers()?.let { stickers ->
            StickerCarouselItem(
                entry = CarouselEntry(stickers.first(), AnnotatedString("Goldfish")),
                size = 180.dp,
                onClick = {},
            )
        }
    }
}
