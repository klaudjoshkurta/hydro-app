package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.utils.StickerImage
import com.klaudjoshkurta.hydro.utils.drawableRes
import com.klaudjoshkurta.hydro.utils.formatWaterAmount
import com.klaudjoshkurta.hydro.utils.label

@Composable
fun ContainerCarouselCard(
    container: DrinkContainer?,
    size: Dp,
    unit: WaterUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val imageSize = if (container == null) size * 0.72f else size
    StickerImage(
        modifier = modifier.clickable(onClick = onClick).requiredSize(imageSize),
        drawableRes = container?.drawableRes() ?: R.drawable.ic_plus,
        contentDescription = container?.let {
            "${it.label()}, ${formatWaterAmount(it.amountMl, unit)}"
        } ?: "Custom amount",
        size = imageSize,
        outlineWidth = 6.dp,
    )
}
