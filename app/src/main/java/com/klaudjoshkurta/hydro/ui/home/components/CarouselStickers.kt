package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.utils.drawableRes
import com.klaudjoshkurta.hydro.utils.renderIconSticker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlin.math.roundToInt

internal val MaxStickerSize = 300.dp
internal const val CustomStickerScale = 0.52f
internal const val FishStickerScale = 0.76f

private val containerResources = DrinkContainer.entries.map { it.drawableRes() } + R.drawable.ic_plus
private val fishResources = BowlFish.entries.map { it.artworkRes() }

// Keep one set for the navigation host, independent of sheet visibility and selected page.
@Composable
internal fun rememberCarouselStickers() = rememberStickers(containerResources, 1f)

@Composable
internal fun rememberFishStickers() = rememberStickers(fishResources, FishStickerScale)

@Composable
private fun rememberStickers(resources: List<Int>, scale: Float): List<ImageBitmap>? {
    val context = LocalContext.current.applicationContext
    val size = MaxStickerSize * scale
    val sizePx = with(LocalDensity.current) { size.roundToPx() }.coerceAtMost((720 * scale).roundToInt())
    return produceState<List<ImageBitmap>?>(null, context, sizePx, resources) {
        val renderer = Dispatchers.Default.limitedParallelism(2)
        val pixelsPerDp = sizePx / size.value
        value = resources.map { res ->
            async(renderer) {
                val side = if (res == R.drawable.ic_plus) (sizePx * CustomStickerScale).roundToInt() else sizePx
                renderIconSticker(context, res, side, pixelsPerDp)
            }
        }.awaitAll()
    }.value
}
