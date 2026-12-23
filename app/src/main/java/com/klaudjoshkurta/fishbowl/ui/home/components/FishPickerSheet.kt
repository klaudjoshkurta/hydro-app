package com.klaudjoshkurta.fishbowl.ui.home.components

import androidx.compose.ui.res.stringResource
import androidx.annotation.DrawableRes
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.AnnotatedString
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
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

@Composable
internal fun BowlFish.displayName() = stringResource(when (this) {
    BowlFish.GOLDFISH -> R.string.fish_goldfish
    BowlFish.CLOWNFISH -> R.string.fish_clownfish
    BowlFish.BETTA -> R.string.fish_betta
    BowlFish.PUFFERFISH -> R.string.fish_pufferfish
    BowlFish.AXOLOTL -> R.string.fish_axolotl
    BowlFish.JELLYFISH -> R.string.fish_jellyfish
    BowlFish.OCTOPUS -> R.string.fish_octopus
})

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
        CarouselEntry(stickers[index], AnnotatedString(species.displayName()), FishbowlStickers.fishScale)
    }
    StickerCarouselSheet(entries, pagerState, stringResource(R.string.choose_fish), onDismiss) { page ->
        onSelect(fish[page])
        onDismiss()
    }
}

@FishbowlPreview
@Composable
private fun FishPickerSheetPreview() {
    PreviewSurface {
        rememberFishStickers()?.let { stickers ->
            FishPickerSheet(stickers, selected = BowlFish.BETTA, onSelect = {}, onDismiss = {})
        }
    }
}
