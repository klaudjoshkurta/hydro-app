package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.utils.formatWaterAmount
import com.klaudjoshkurta.hydro.utils.label
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun ContainerCarousel(
    stickers: List<ImageBitmap>,
    unit: WaterUnit,
    pagerState: PagerState,
    onSelectContainer: (DrinkContainer) -> Unit,
    onCustomClick: () -> Unit,
) {
    val containers = DrinkContainer.entries
    val scope = rememberCoroutineScope()
    val activeContainer = containers.getOrNull(pagerState.currentPage)
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(pagerState, haptics) {
        snapshotFlow { pagerState.currentPage }.drop(1).collect {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
    }

    val activate: (DrinkContainer?) -> Unit = { container ->
        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
        if (container == null) onCustomClick() else onSelectContainer(container)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CarouselTitle(pagerState, unit)

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {

            val stickerSize = minOf(MaxStickerSize, maxWidth, maxHeight).coerceAtLeast(2.dp)
            // Keep tap targets separate while allowing transparent image margins to overlap.
            val pageWidth = stickerSize * 0.66f
            val horizontalPadding = ((maxWidth - pageWidth) / 2).coerceAtLeast(0.dp)

            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(pageWidth),
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxWidth(),
            ) { page ->

                val container = containers.getOrNull(page)

                ContainerCarouselItem(
                    sticker = stickers[page],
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
                        if (container == null || page == pagerState.currentPage) {
                            activate(container)
                        } else {
                            scope.launch { pagerState.animateScrollToPage(page) }
                        }
                    },
                )
            }
        }

        Button(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .width(100.dp)
                .height(64.dp),
            onClick = { activate(activeContainer) },
        ) {
            CarouselActionIcon(showArrow = activeContainer == null) {
                1f - pagerState.getOffsetDistanceInPages(containers.size).coerceIn(0f, 1f)
            }
        }
    }
}

@Composable
private fun CarouselTitle(pagerState: PagerState, unit: WaterUnit) {
    val containers = DrinkContainer.entries
    val current = pagerState.currentPage
    val amountStyle = SpanStyle(
        color = MaterialTheme.colorScheme.tertiary,
        fontWeight = FontWeight.SemiBold,
    )
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1f else -1f
    Box(
        modifier = Modifier.clipToBounds().padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Keep both neighbors ready so reversing a drag never swaps the visible text.
        for (page in maxOf(0, current - 1)..minOf(containers.size, current + 1)) {
            val container = containers.getOrNull(page)
            Text(
                text = buildAnnotatedString {
                    if (container == null) {
                        append("Custom amount")
                    } else {
                        append("${container.label()} · ")
                        withStyle(amountStyle) {
                            append(formatWaterAmount(container.amountMl, unit))
                        }
                    }
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val offset = pagerState.getOffsetDistanceInPages(page).coerceIn(-1f, 1f)
                        translationX = direction * offset * minOf(size.width, 198.dp.toPx())
                        alpha = 1f - offset.absoluteValue
                    }
                    .then(if (page == current) Modifier else Modifier.clearAndSetSemantics {}),
            )
        }
    }
}

@Composable
private fun CarouselActionIcon(showArrow: Boolean, arrowProgress: () -> Float) {
    val tint = LocalContentColor.current
    Canvas(
        Modifier.size(24.dp).semantics {
            contentDescription = if (showArrow) "Enter custom amount" else "Add water"
        },
    ) {
        // Match the 24-unit viewports of ic_check and ic_arrow_right.
        val t = arrowProgress()
        val unit = size.minDimension / 24f
        val tip = Offset(lerp(9f, 19f, t), lerp(17f, 12f, t)) * unit
        val upper = Offset(lerp(20f, 12f, t), lerp(6f, 5f, t)) * unit
        val lower = Offset(lerp(4f, 12f, t), lerp(12f, 19f, t)) * unit
        drawLine(tint, tip, upper, 2 * unit, StrokeCap.Round)
        drawLine(tint, tip, lower, 2 * unit, StrokeCap.Round)
        // Grow the shaft from the moving joint so it never detaches.
        drawLine(tint, tip, tip - Offset(14f * t * unit, 0f), 2 * unit, StrokeCap.Round)
    }
}
