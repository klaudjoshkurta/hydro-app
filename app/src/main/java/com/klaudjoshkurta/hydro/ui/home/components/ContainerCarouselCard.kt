package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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

    StickerImage(
        modifier = modifier,
        drawableRes = container.drawableRes(),
        contentDescription = null,
        size = 200.dp,
        outlineWidth = 6.dp,
        text = container.label()
    )

//    Column(
//        modifier = modifier.padding(vertical = 18.dp, horizontal = 12.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.spacedBy(8.dp),
//    ) {
//        Text(
//            text = container.label(),
//            style = MaterialTheme.typography.titleSmall,
//        )
//        Text(
//            text = formatWaterAmount(container.amountMl, unit),
//            style = MaterialTheme.typography.bodySmall,
//            color = MaterialTheme.colorScheme.onSurfaceVariant,
//        )
//    }
}