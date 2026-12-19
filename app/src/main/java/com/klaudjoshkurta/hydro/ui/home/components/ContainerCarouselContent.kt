package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Button

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.utils.formatWaterAmount
import com.klaudjoshkurta.hydro.utils.label
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun ContainerCarouselContent(
    unit: WaterUnit,
    pagerState: PagerState,
    onSelectContainer: (DrinkContainer) -> Unit,
    onCustomClick: () -> Unit,
) {
    val containers = DrinkContainer.entries
    val scope = rememberCoroutineScope()
    val activeContainer = containers.getOrNull(pagerState.currentPage)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = activeContainer?.let { "${it.label()} · ${formatWaterAmount(it.amountMl, unit)}" } ?: "Custom amount",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp),
        )

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val stickerSize = minOf(300.dp, maxWidth, maxHeight).coerceAtLeast(2.dp)
            // Keep tap targets separate while allowing transparent image margins to overlap.
            val pageWidth = stickerSize * 0.66f
            val horizontalPadding = ((maxWidth - pageWidth) / 2).coerceAtLeast(0.dp)
            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(pageWidth),
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                beyondViewportPageCount = 2,
                modifier = Modifier.fillMaxWidth(),
            ) { page ->
                val container = containers.getOrNull(page)
                ContainerCarouselCard(
                    container = container,
                    size = stickerSize,
                    unit = unit,
                    modifier = Modifier
                        .width(pageWidth)
                        .graphicsLayer {
                            val signedOffset = pagerState.getOffsetDistanceInPages(page)
                                .coerceIn(-1f, 1f)
                            val pageOffset = signedOffset.absoluteValue
                            rotationZ = signedOffset * 11f
                            translationY = 12.dp.toPx() * pageOffset * pageOffset
                            val scale = lerp(1f, 0.71f, pageOffset)
                            scaleX = scale
                            scaleY = scale
                            alpha = lerp(1f, 0.45f, pageOffset)
                        },
                    onClick = {
                        if (container == null) {
                            onCustomClick()
                        } else if (page == pagerState.currentPage) {
                            onSelectContainer(container)
                        } else {
                            scope.launch { pagerState.animateScrollToPage(page) }
                        }
                    },
                )
            }
        }

        Button(
            onClick = { activeContainer?.let(onSelectContainer) ?: onCustomClick() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(52.dp),
        ) {
            Text(if (activeContainer == null) "Enter amount" else "Add water")
        }
    }
}
