package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.utils.StickerImage
import com.klaudjoshkurta.hydro.utils.drawableRes
import com.klaudjoshkurta.hydro.utils.formatWaterAmount
import com.klaudjoshkurta.hydro.utils.label

@Composable
fun ContainerCarouselCard(
    container: DrinkContainer,
    unit: WaterUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = container.label()
    val amount = formatWaterAmount(container.amountMl, unit)
    StickerImage(
        modifier = modifier.clickable(onClick = onClick),
        drawableRes = container.drawableRes(),
        contentDescription = "$name, $amount",
        size = 200.dp,
        outlineWidth = 6.dp,
    )
}
