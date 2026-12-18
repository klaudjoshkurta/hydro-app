package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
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
    onSelectContainer: (DrinkContainer) -> Unit,
    onCustomClick: () -> Unit,
) {
    val containers = DrinkContainer.entries
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { containers.size })
    val scope = rememberCoroutineScope()
    val activeContainer = containers[pagerState.currentPage]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Log water",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val pageWidth = 148.dp
            val horizontalPadding = ((maxWidth - pageWidth) / 2).coerceAtLeast(0.dp)
            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(pageWidth),
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                pageSpacing = 12.dp,
                beyondViewportPageCount = 2,
                modifier = Modifier.fillMaxWidth(),
            ) { page ->
                val container = containers[page]
                ContainerCarouselCard(
                    container = container,
                    unit = unit,
                    modifier = Modifier
                        .width(pageWidth)
                        .graphicsLayer {
                            val pageOffset = (
                                    (pagerState.currentPage - page) +
                                            pagerState.currentPageOffsetFraction
                                    )
                                .absoluteValue
                                .coerceIn(0f, 1f)
                            val scale = lerp(1f, 0.78f, pageOffset)
                            scaleX = scale
                            scaleY = scale
                            alpha = lerp(1f, 0.45f, pageOffset)
                        },
                    onClick = {
                        if (page == pagerState.currentPage) {
                            onSelectContainer(container)
                        } else {
                            scope.launch { pagerState.animateScrollToPage(page) }
                        }
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = { onSelectContainer(activeContainer) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(52.dp),
        ) {
            Text(
                "Add ${activeContainer.label()} · ${formatWaterAmount(activeContainer.amountMl, unit)}"
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        FilledTonalButton(
            onClick = onCustomClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(52.dp),
        ) {
            Text("Custom amount")
        }
    }
}