package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.hydro.R
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.utils.formatWaterAmount
import com.klaudjoshkurta.hydro.utils.label
import kotlinx.coroutines.launch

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
    val amountStyle = SpanStyle(MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.SemiBold)
    val entries = DrinkContainer.entries.mapIndexed { index, container ->
        val label = container.label()
        CarouselEntry(stickers[index], buildAnnotatedString {
            append("$label · ")
            withStyle(amountStyle) { append(formatWaterAmount(container.amountMl, unit)) }
        })
    } + CarouselEntry(stickers.last(), AnnotatedString(stringResource(R.string.custom_amount)), CustomStickerScale, opensEditor = true)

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StickerCarouselSheet(
    entries: List<CarouselEntry>,
    pagerState: PagerState,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }

    fun closeThen(action: () -> Unit) {
        if (closing) return
        closing = true
        scope.launch {
            try {
                sheetState.hide()
                if (!sheetState.isVisible) action()
            } finally {
                closing = false
            }
        }
    }

    val baseMotion = MaterialTheme.motionScheme
    val sheetMotion = remember(baseMotion) {
        object : MotionScheme by baseMotion {
            override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> =
                tween(360, easing = LinearOutSlowInEasing)

            override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> =
                tween(260, easing = FastOutSlowInEasing)
        }
    }
    MaterialTheme(motionScheme = sheetMotion) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            sheetGesturesEnabled = !closing,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.55f)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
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
}
