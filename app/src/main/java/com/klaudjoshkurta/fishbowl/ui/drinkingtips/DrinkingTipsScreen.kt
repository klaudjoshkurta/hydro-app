package com.klaudjoshkurta.fishbowl.ui.drinkingtips

import com.klaudjoshkurta.fishbowl.ui.components.FishbowlIconButton
import androidx.compose.ui.res.stringResource
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.utils.StickerImage
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlShapes
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlType
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import com.klaudjoshkurta.fishbowl.ui.components.rememberFishbowlFeedback
import com.klaudjoshkurta.fishbowl.ui.components.WithoutRipple
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrinkingTipsScreen(onNavigateBack: () -> Unit) {
    val feedback = rememberFishbowlFeedback()
    val colors = MaterialTheme.colorScheme
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.tips)) },
                navigationIcon = {
                    WithoutRipple {
                        FishbowlIconButton(onClick = {
                            feedback.tap()
                            onNavigateBack()
                        }) {
                            Icon(painterResource(R.drawable.ic_arrow_right), stringResource(R.string.back), Modifier.rotate(180f))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(Space.x5),
            verticalArrangement = Arrangement.spacedBy(Space.x6),
        ) {
            Surface(shape = FishbowlShapes.card, color = colors.surfaceContainerLow) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = Space.x1, end = Space.x5, top = Space.tipHeaderVertical, bottom = Space.tipHeaderVertical),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StickerImage(R.drawable.menu_water_drinking_tips, null, FishbowlStickers.tipsHeader)
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.flavor), style = FishbowlType.featuredTitle)
                        Spacer(Modifier.height(Space.compactGap))
                        Text(
                            stringResource(R.string.flavor_detail),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
            Text(stringResource(R.string.habit), style = FishbowlType.sectionTitle)
            TipRow(
                R.drawable.container_mug_350ml_12oz,
                stringResource(R.string.breakfast),
                stringResource(R.string.breakfast_detail),
            )
            TipRow(
                R.drawable.container_water_bottle_500ml_17oz,
                stringResource(R.string.pack_bottle),
                stringResource(R.string.pack_bottle_detail),
            )
            TipRow(
                R.drawable.container_glass_250ml_8oz,
                stringResource(R.string.keep_visible),
                stringResource(R.string.keep_visible_detail),
            )
            TipRow(
                R.drawable.container_small_cup_150ml_5oz,
                stringResource(R.string.favorite_cup),
                stringResource(R.string.favorite_cup_detail),
            )
        }
    }
}

@Composable
private fun TipRow(@DrawableRes icon: Int, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.x3),
    ) {
        StickerImage(
            drawableRes = icon,
            contentDescription = null,
            spec = FishbowlStickers.tip,
        )
        Column(Modifier.weight(1f)) {
            Text(title, style = FishbowlType.rowTitle)
            Spacer(Modifier.height(Space.x1))
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@FishbowlPreview
@Composable
private fun DrinkingTipsScreenPreview() {
    PreviewSurface {
        DrinkingTipsScreen(onNavigateBack = {})
    }
}

@FishbowlPreview
@Composable
private fun TipRowPreview() {
    PreviewSurface {
        TipRow(
            R.drawable.container_mug_350ml_12oz,
            stringResource(R.string.breakfast),
            stringResource(R.string.breakfast_detail),
        )
    }
}
