package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.Dp
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.utils.formatWaterAmount
import com.klaudjoshkurta.hydro.utils.label

@Composable
fun ContainerCarouselItem(
    sticker: ImageBitmap,
    container: DrinkContainer?,
    size: Dp,
    unit: WaterUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val imageSize = if (container == null) size * CustomStickerScale else size
    Image(
        bitmap = sticker,
        modifier = modifier
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = onClick
            )
            .requiredSize(imageSize),
        contentDescription = container?.let { "${it.label()}, ${formatWaterAmount(it.amountMl, unit)}" } ?: "Custom amount",
    )
}
