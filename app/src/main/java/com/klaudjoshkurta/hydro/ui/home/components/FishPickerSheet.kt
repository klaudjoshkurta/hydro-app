package com.klaudjoshkurta.hydro.ui.home.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.AnnotatedString
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.domain.model.BowlFish
@DrawableRes
internal fun BowlFish.artworkRes() = when (this) {
    BowlFish.GOLDFISH -> R.drawable.fish_goldfish
    BowlFish.CLOWNFISH -> R.drawable.fish_clownfish
    BowlFish.BETTA -> R.drawable.fish_betta
    BowlFish.PUFFERFISH -> R.drawable.fish_pufferfish
    BowlFish.AXOLOTL -> R.drawable.fish_axolotl
    BowlFish.JELLYFISH -> R.drawable.fish_jellyfish
    BowlFish.OCTOPUS -> R.drawable.fish_mini_octopus
}

internal fun BowlFish.displayName() = name.lowercase().replaceFirstChar { it.uppercase() }

@Composable
internal fun FishPickerSheet(
    stickers: List<ImageBitmap>,
    selected: BowlFish,
    onSelect: (BowlFish) -> Unit,
    onDismiss: () -> Unit,
) {
    val fish = BowlFish.entries
    val pagerState = rememberPagerState(initialPage = fish.indexOf(selected)) { fish.size }
    val entries = fish.mapIndexed { index, species ->
        CarouselEntry(stickers[index], AnnotatedString(species.displayName()), FishStickerScale)
    }
    StickerCarouselSheet(entries, pagerState, "Choose fish", onDismiss) { page ->
        onSelect(fish[page])
        onDismiss()
    }
}
