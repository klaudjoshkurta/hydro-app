package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.utils.drawableRes
import com.klaudjoshkurta.hydro.utils.renderIconSticker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlin.math.roundToInt
import com.klaudjoshkurta.hydro.ui.theme.HydroStickers
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.runtime.remember

private val containerResources = DrinkContainer.entries.map { it.drawableRes() } + R.drawable.ic_plus
private val fishResources = BowlFish.entries.map { it.artworkRes() }

// Keep one set for the navigation host, independent of sheet visibility and selected page.
@Composable
internal fun rememberCarouselStickers() = rememberStickers(containerResources, 1f)

@Composable
internal fun rememberFishStickers() = rememberStickers(fishResources, HydroStickers.fishScale)

@Composable
private fun rememberStickers(resources: List<Int>, scale: Float): List<ImageBitmap>? {
    val inspecting = LocalInspectionMode.current
    val local = LocalContext.current
    val context = if (inspecting) local else local.applicationContext
    val size = HydroStickers.carousel.size * scale
    val limit = if (inspecting) 320 else HydroStickers.carouselMaxPixels
    val sizePx = with(LocalDensity.current) { size.roundToPx() }.coerceAtMost((limit * scale).roundToInt())
    val finish = HydroStickers.carousel.finish.toPixels(sizePx / size.value)
    fun render(res: Int): ImageBitmap {
        val side = if (res == R.drawable.ic_plus) (sizePx * HydroStickers.customScale).roundToInt() else sizePx
        return renderIconSticker(context, res, side, finish)
    }
    if (inspecting) return remember(context, sizePx, resources) { resources.map(::render) }
    return produceState<List<ImageBitmap>?>(null, context, sizePx, resources) {
        val renderer = Dispatchers.Default.limitedParallelism(2)
        value = resources.map { res -> async(renderer) { render(res) } }.awaitAll()
    }.value
}
