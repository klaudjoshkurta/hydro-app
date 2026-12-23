package com.klaudjoshkurta.fishbowl.ui.home.components

import com.klaudjoshkurta.fishbowl.ui.components.FishbowlBottomSheet
import com.klaudjoshkurta.fishbowl.ui.home.ContainerLibrary
import com.klaudjoshkurta.fishbowl.ui.home.PhotoContainer
import androidx.compose.runtime.remember

import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.fishbowl.R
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
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import com.klaudjoshkurta.fishbowl.utils.formatWaterAmount
import com.klaudjoshkurta.fishbowl.utils.label
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlType
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface

internal sealed class ContainerOption(val key: String) {
    class BuiltIn(val item: DrinkContainer) : ContainerOption(item.name)
    class Photo(val item: PhotoContainer) : ContainerOption("photo:${item.id}")
    object Amount : ContainerOption("amount")
    object Camera : ContainerOption("camera")
}

internal fun containerOptions(library: ContainerLibrary): List<ContainerOption> {
    val items = DrinkContainer.entries.map { ContainerOption.BuiltIn(it) } +
        library.photos.map { ContainerOption.Photo(it) }
    return items.sortedByDescending { it.key == library.last } + ContainerOption.Amount + ContainerOption.Camera
}

@Composable
internal fun AddWaterBottomSheet(
    stickers: List<ImageBitmap>,
    unit: WaterUnit,
    onDismiss: () -> Unit,
    onSelectContainer: (DrinkContainer) -> Unit,
    onCustomClick: () -> Unit,
    visible: Boolean,
    library: ContainerLibrary = ContainerLibrary(),
    onSelectPhoto: (PhotoContainer) -> Unit = {},
    onCreateContainer: () -> Unit = {},
) {
    val options = remember(library) { containerOptions(library) }
    val start = options.indexOfFirst { it.key == "photo:${library.focus}" }.coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = start) { options.size }
    if (!visible) return
    val amountStyle = FishbowlType.carouselAmount.copy(color = MaterialTheme.colorScheme.tertiary)
    fun title(label: String, ml: Int) = buildAnnotatedString {
        append("$label · ")
        withStyle(amountStyle) { append(formatWaterAmount(ml, unit)) }
    }
    val entries = options.map { option ->
        val last = option.key == library.last
        when (option) {
            is ContainerOption.BuiltIn -> CarouselEntry(stickers[option.item.ordinal],
                title(option.item.label(), option.item.amountMl), lastUsed = last)
            is ContainerOption.Photo -> CarouselEntry(null,
                title(stringResource(R.string.my_container), option.item.amountMl),
                photoId = option.item.id, lastUsed = last)
            ContainerOption.Amount -> CarouselEntry(stickers.last(),
                AnnotatedString(stringResource(R.string.custom_amount)), FishbowlStickers.customScale, opensEditor = true)
            ContainerOption.Camera -> CarouselEntry(stickers[DrinkContainer.entries.size],
                AnnotatedString(stringResource(R.string.new_container)), FishbowlStickers.customScale, opensEditor = true)
        }
    }

    StickerCarouselSheet(entries, pagerState, stringResource(R.string.add_water), onDismiss) { page ->
        when (val option = options[page]) {
            ContainerOption.Amount -> onCustomClick()
            ContainerOption.Camera -> onCreateContainer()
            is ContainerOption.BuiltIn -> {
                onSelectContainer(option.item)
                onDismiss()
            }
            is ContainerOption.Photo -> {
                onSelectPhoto(option.item)
                onDismiss()
            }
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
    FishbowlBottomSheet(onDismissRequest = onDismiss) { closeThen ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(FishbowlSizes.pickerHeightFraction)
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

@FishbowlPreview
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
