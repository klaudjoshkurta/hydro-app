package com.klaudjoshkurta.fishbowl.ui.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.ui.home.rememberContainerSticker
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlShapes
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import com.klaudjoshkurta.fishbowl.ui.components.bounceClickable
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import androidx.compose.ui.unit.dp

internal data class CarouselEntry(
    val sticker: ImageBitmap?,
    val title: AnnotatedString,
    val scale: Float = 1f,
    val opensEditor: Boolean = false,
    val photoId: String? = null,
    val lastUsed: Boolean = false,
)

@Composable
internal fun StickerCarouselItem(
    entry: CarouselEntry,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sticker = entry.sticker ?: entry.photoId?.let { rememberContainerSticker(it) }
    Box(modifier.bounceClickable(onClick = onClick).requiredSize(size * entry.scale),
        contentAlignment = Alignment.Center) {
        if (sticker != null) {
            Image(sticker, entry.title.text, Modifier.fillMaxSize())
        }
        if (entry.lastUsed) {
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = Space.x3),
                shape = FishbowlShapes.circle,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(stringResource(R.string.last_used), Modifier.padding(horizontal = Space.x3, vertical = Space.x1),
                    style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@FishbowlPreview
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
