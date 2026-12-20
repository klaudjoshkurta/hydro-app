package com.klaudjoshkurta.hydro.ui.drinkingtips

import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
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
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.utils.StickerImage
import com.klaudjoshkurta.hydro.ui.theme.HydroShapes
import com.klaudjoshkurta.hydro.ui.theme.Space
import com.klaudjoshkurta.hydro.ui.theme.HydroType
import com.klaudjoshkurta.hydro.ui.theme.HydroStickers
import com.klaudjoshkurta.hydro.ui.components.rememberHydroFeedback
import com.klaudjoshkurta.hydro.ui.components.WithoutRipple
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrinkingTipsScreen(onNavigateBack: () -> Unit) {
    val feedback = rememberHydroFeedback()
    val colors = MaterialTheme.colorScheme
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.tips)) },
                navigationIcon = {
                    WithoutRipple {
                        HydroIconButton(onClick = {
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
            Surface(shape = HydroShapes.card, color = colors.surfaceContainerLow) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = Space.x1, end = Space.x5, top = Space.tipHeaderVertical, bottom = Space.tipHeaderVertical),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StickerImage(R.drawable.menu_water_drinking_tips, null, HydroStickers.tipsHeader)
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.flavor), style = HydroType.featuredTitle)
                        Spacer(Modifier.height(Space.compactGap))
                        Text(
                            stringResource(R.string.flavor_detail),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
            Text(stringResource(R.string.habit), style = HydroType.sectionTitle)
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
            spec = HydroStickers.tip,
        )
        Column(Modifier.weight(1f)) {
            Text(title, style = HydroType.rowTitle)
            Spacer(Modifier.height(Space.x1))
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@HydroPreview
@Composable
private fun DrinkingTipsScreenPreview() {
    PreviewSurface {
        DrinkingTipsScreen(onNavigateBack = {})
    }
}

@HydroPreview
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
