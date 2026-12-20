package com.klaudjoshkurta.hydro.ui.home.components

import com.klaudjoshkurta.hydro.ui.components.HydroBottomSheet

import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.hydro.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.utils.formatWaterAmount
import com.klaudjoshkurta.hydro.utils.label
import com.klaudjoshkurta.hydro.ui.theme.Space
import com.klaudjoshkurta.hydro.ui.theme.HydroType
import com.klaudjoshkurta.hydro.ui.theme.HydroStickers
import com.klaudjoshkurta.hydro.ui.theme.HydroSizes
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface

@Composable
fun AddWaterBottomSheet(
    stickers: List<ImageBitmap>,
    unit: WaterUnit,
    onDismiss: () -> Unit,
    onSelectContainer: (DrinkContainer) -> Unit,
    onCustomClick: () -> Unit,
    visible: Boolean,
) {
    val pagerState = rememberPagerState { DrinkContainer.entries.size + 1 }
    if (!visible) return
    val amountStyle = HydroType.carouselAmount.copy(color = MaterialTheme.colorScheme.tertiary)
    val entries = DrinkContainer.entries.mapIndexed { index, container ->
        val label = container.label()
        CarouselEntry(stickers[index], buildAnnotatedString {
            append("$label · ")
            withStyle(amountStyle) { append(formatWaterAmount(container.amountMl, unit)) }
        })
    } + CarouselEntry(stickers.last(), AnnotatedString(stringResource(R.string.custom_amount)), HydroStickers.customScale, opensEditor = true)

    StickerCarouselSheet(entries, pagerState, stringResource(R.string.add_water), onDismiss) { page ->
        val container = DrinkContainer.entries.getOrNull(page)
        if (container == null) {
            onCustomClick()
        } else {
            onSelectContainer(container)
            onDismiss()
        }
    }
}

@Composable
internal fun StickerCarouselSheet(
    entries: List<CarouselEntry>,
    pagerState: PagerState,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    HydroBottomSheet(onDismissRequest = onDismiss) { closeThen ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(HydroSizes.pickerHeightFraction)
                .navigationBarsPadding()
                .padding(bottom = Space.x6),
        ) {
            StickerCarousel(
                entries = entries,
                pagerState = pagerState,
                confirmLabel = confirmLabel,
                onConfirm = { page -> closeThen { onConfirm(page) } },
            )
        }
    }
}

@HydroPreview
@Composable
private fun AddWaterBottomSheetPreview() {
    PreviewSurface {
        rememberCarouselStickers()?.let { stickers ->
            AddWaterBottomSheet(
                stickers = stickers,
                unit = WaterUnit.ML,
                onDismiss = {},
                onSelectContainer = {},
                onCustomClick = {},
                visible = true,
            )
        }
    }
}
