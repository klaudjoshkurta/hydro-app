package com.klaudjoshkurta.hydro.ui.home.components

import com.klaudjoshkurta.hydro.ui.components.HydroButton
import com.klaudjoshkurta.hydro.utils.stickerPop
import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.hydro.R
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import com.klaudjoshkurta.hydro.ui.theme.Space
import com.klaudjoshkurta.hydro.ui.theme.HydroType
import com.klaudjoshkurta.hydro.ui.theme.HydroStickers
import com.klaudjoshkurta.hydro.ui.theme.HydroSizes
import com.klaudjoshkurta.hydro.ui.theme.HydroMotion
import com.klaudjoshkurta.hydro.ui.components.rememberHydroFeedback
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.utils.label
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.Row

@Composable
internal fun StickerCarousel(
    entries: List<CarouselEntry>,
    pagerState: PagerState,
    confirmLabel: String,
    onConfirm: (Int) -> Unit,
    showConfirmText: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val feedback = rememberHydroFeedback()

    LaunchedEffect(pagerState, feedback) {
        snapshotFlow { pagerState.currentPage }.drop(1).collect {
            feedback.pageTick()
        }
    }

    val activate: (Int) -> Unit = { page ->
        feedback.tap()
        onConfirm(page)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CarouselTitle(pagerState, entries)

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {

            val stickerSize = minOf(HydroStickers.carousel.size, maxWidth, maxHeight).coerceAtLeast(2.dp)
            // Keep tap targets separate while allowing transparent image margins to overlap.
            val pageWidth = stickerSize * HydroSizes.carouselPageFraction
            val horizontalPadding = ((maxWidth - pageWidth) / 2).coerceAtLeast(0.dp)

            // Share the entrance across pages, including pages composed during a swipe.
            val entrance = Modifier.stickerPop()
            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(pageWidth),
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxWidth(),
            ) { page ->

                StickerCarouselItem(
                    entry = entries[page],
                    size = stickerSize,
                    modifier = Modifier
                        .width(pageWidth)
                        .then(entrance)
                        .graphicsLayer {
                            val signedOffset = pagerState.getOffsetDistanceInPages(page)
                                .coerceIn(-1f, 1f)
                            val pageOffset = signedOffset.absoluteValue
                            rotationZ = signedOffset * HydroMotion.Carousel.tilt
                            translationY = HydroMotion.Carousel.drop.toPx() * pageOffset * pageOffset
                            val scale = lerp(1f, HydroMotion.Carousel.neighborScale, pageOffset)
                            scaleX = scale
                            scaleY = scale
                            alpha = lerp(1f, HydroMotion.Carousel.neighborAlpha, pageOffset)
                        },
                    onClick = {
                        if (entries[page].opensEditor || page == pagerState.currentPage) {
                            activate(page)
                        } else {
                            scope.launch { pagerState.animateScrollToPage(page) }
                        }
                    },
                )
            }
        }

        if (showConfirmText) {
            HydroButton(
                modifier = Modifier.padding(horizontal = Space.x6).fillMaxWidth().height(HydroSizes.primaryActionHeight),
                onClick = { activate(pagerState.currentPage) },
            ) {
                Text(confirmLabel, style = MaterialTheme.typography.titleMedium)
            }
        } else HydroButton(
            modifier = Modifier
                .padding(horizontal = Space.x6)
                .size(HydroSizes.compactAction),
            onClick = { activate(pagerState.currentPage) },
        ) {
            CarouselActionIcon(label = {
                val entry = entries[pagerState.currentPage]
                if (entry.opensEditor) entry.title.text else confirmLabel
            }) {
                val current = pagerState.currentPage
                val offset = pagerState.currentPageOffsetFraction
                val neighbor = current + if (offset > 0) 1 else -1
                val from = if (entries[current].opensEditor) 1f else 0f
                val to = if (entries.getOrNull(neighbor)?.opensEditor == true) 1f else 0f
                lerp(from, to, offset.absoluteValue)
            }
        }
    }
}

@Composable
private fun CarouselTitle(pagerState: PagerState, entries: List<CarouselEntry>) {
    val current = pagerState.currentPage
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1f else -1f
    Box(
        modifier = Modifier.clipToBounds().padding(horizontal = Space.x6),
        contentAlignment = Alignment.Center,
    ) {
        // Keep both neighbors ready so reversing a drag never swaps the visible text.
        for (page in maxOf(0, current - 1)..minOf(entries.lastIndex, current + 1)) {
            Text(
                text = entries[page].title,
                style = HydroType.carouselTitle,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val offset = pagerState.getOffsetDistanceInPages(page).coerceIn(-1f, 1f)
                        translationX = direction * offset * minOf(size.width, HydroMotion.Carousel.titleTravel.toPx())
                        alpha = 1f - offset.absoluteValue
                    }
                    .then(if (page == current) Modifier else Modifier.clearAndSetSemantics {}),
            )
        }
    }
}

@Composable
private fun CarouselActionIcon(label: () -> String, arrowProgress: () -> Float) {
    val tint = LocalContentColor.current
    Canvas(
        Modifier.size(HydroSizes.confirmIcon).semantics {
            contentDescription = label()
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

@HydroPreview
@Composable
private fun StickerCarouselPreview() {
    PreviewSurface {
        rememberCarouselStickers()?.let { stickers ->
            val entries = DrinkContainer.entries.mapIndexed { index, container ->
                CarouselEntry(stickers[index], AnnotatedString(container.label()))
            } + CarouselEntry(stickers.last(), AnnotatedString("Custom amount"), HydroStickers.customScale, opensEditor = true)
            Box(Modifier.fillMaxHeight(HydroSizes.pickerHeightFraction)) {
                StickerCarousel(
                    entries = entries,
                    pagerState = rememberPagerState(initialPage = entries.lastIndex) { entries.size },
                    confirmLabel = "Continue",
                    onConfirm = {},
                )
            }
        }
    }
}

@HydroPreview
@Composable
private fun CarouselActionIconsPreview() {
    PreviewSurface {
        Row {
            CarouselActionIcon({ "Confirm" }) { 0f }
            CarouselActionIcon({ "Continue" }) { 1f }
        }
    }
}
