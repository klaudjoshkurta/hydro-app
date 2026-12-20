package com.klaudjoshkurta.hydro.ui.home.components

import com.klaudjoshkurta.hydro.ui.components.PressBounce
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp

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
            .clickable(
                interactionSource = null,
                indication = PressBounce,
                onClick = onClick
            )
            .requiredSize(size * entry.scale),
        contentDescription = entry.title.text,
    )
}
