package com.klaudjoshkurta.fishbowl.ui.home.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.utils.drawableRes
import com.klaudjoshkurta.fishbowl.utils.LocalStickerCache
import com.klaudjoshkurta.fishbowl.utils.StickerRequest
import com.klaudjoshkurta.fishbowl.utils.stickerDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlin.math.roundToInt
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.runtime.remember

private val containerResources = DrinkContainer.entries.map { it.drawableRes() } + listOf(R.drawable.ic_camera, R.drawable.ic_plus)
private val fishResources = BowlFish.entries.map { it.artworkRes() }

internal data class PickerArtwork(
    val containers: List<ImageBitmap>? = null,
    val fish: List<ImageBitmap>? = null,
)

@Composable
internal fun rememberCarouselStickers() = rememberPickerArtwork(fishFirst = false).value.containers

@Composable
internal fun rememberFishStickers() = rememberPickerArtwork(fishFirst = true).value.fish

@Composable
internal fun rememberPickerArtwork(fishFirst: Boolean): State<PickerArtwork> {
    val inspecting = LocalInspectionMode.current
    val cache = LocalStickerCache.current
    val local = LocalContext.current
    val context = if (inspecting) local else local.applicationContext
    val density = LocalDensity.current
    val limit = if (inspecting) 320 else FishbowlStickers.carouselMaxPixels
    fun requests(resources: List<Int>, scale: Float): List<StickerRequest> {
        val size = FishbowlStickers.carousel.size * scale
        val sizePx = with(density) { size.roundToPx() }.coerceAtMost((limit * scale).roundToInt())
        val finish = FishbowlStickers.carousel.finish.toPixels(sizePx / size.value)
        return resources.map { res ->
            val side = if (res == R.drawable.ic_plus || res == R.drawable.ic_camera) (sizePx * FishbowlStickers.customScale).roundToInt() else sizePx
            StickerRequest(res, side, finish)
        }
    }
    return key(context, density.density, cache) {
        val containers = remember { requests(containerResources, 1f) }
        val fish = remember { requests(fishResources, FishbowlStickers.fishScale) }
        fun render(request: StickerRequest) = checkNotNull(request.render(context, cache))
        if (inspecting) {
            remember(fishFirst) {
                val preview = if (fishFirst) PickerArtwork(fish = fish.map(::render))
                else PickerArtwork(containers = containers.map(::render))
                mutableStateOf(preview)
            }
        } else {
            // Skip cancels queued fish work. Keep finished batches and cached individual stickers.
            produceState(PickerArtwork(), fishFirst) {
                suspend fun load(batch: List<StickerRequest>) = coroutineScope {
                    batch.map { async(stickerDispatcher) { render(it) } }.awaitAll()
                }
                if (fishFirst && value.fish == null) value = value.copy(fish = load(fish))
                if (value.containers == null) value = value.copy(containers = load(containers))
                if (value.fish == null) value = value.copy(fish = load(fish))
            }
        }
    }
}
