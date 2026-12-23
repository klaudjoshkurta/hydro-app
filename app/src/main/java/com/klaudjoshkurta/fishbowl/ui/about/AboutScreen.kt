package com.klaudjoshkurta.fishbowl.ui.about

import com.klaudjoshkurta.fishbowl.ui.components.FishbowlIconButton
import androidx.compose.ui.res.stringResource
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.utils.StickerImage
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlShapes
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlType
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import com.klaudjoshkurta.fishbowl.ui.components.rememberFishbowlFeedback
import com.klaudjoshkurta.fishbowl.ui.components.WithoutRipple
import androidx.compose.ui.platform.LocalInspectionMode
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val version = if (LocalInspectionMode.current) "1.0" else remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }
    val feedback = rememberFishbowlFeedback()
    val colors = MaterialTheme.colorScheme
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.about)) },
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
                .verticalScroll(rememberScrollState()).padding(horizontal = Space.x5, vertical = Space.x3),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StickerImage(R.drawable.fish_goldfish, null, FishbowlStickers.aboutFish)
            Text(stringResource(R.string.app_name), style = FishbowlType.displaySmallBold, color = colors.primary)
            if (!version.isNullOrBlank()) {
                Text(stringResource(R.string.version, version), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
            Spacer(Modifier.height(Space.x4))
            Text(
                stringResource(R.string.about_intro),
                modifier = Modifier.padding(horizontal = Space.x3),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(Space.x7))
            Surface(shape = FishbowlShapes.card, color = colors.surfaceContainerLow) {
                Column(Modifier.padding(vertical = Space.x2)) {
                    FeatureRow(
                        R.drawable.container_glass_250ml_8oz,
                        stringResource(R.string.log_drink),
                        stringResource(R.string.log_drink_detail),
                    )
                    FeatureRow(
                        R.drawable.menu_settings,
                        stringResource(R.string.set_goal),
                        stringResource(R.string.set_goal_detail),
                    )
                    FeatureRow(
                        R.drawable.menu_water_drinking_achievements,
                        stringResource(R.string.explore_badges),
                        stringResource(R.string.explore_badges_detail),
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureRow(@DrawableRes icon: Int, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}
            .padding(start = Space.x2, end = Space.x5, top = Space.rowVertical, bottom = Space.rowVertical),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.x2),
    ) {
        StickerImage(icon, null, FishbowlStickers.menu)
        Column(Modifier.weight(1f)) {
            Text(title, style = FishbowlType.rowTitle)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@FishbowlPreview
@Composable
private fun AboutScreenPreview() {
    PreviewSurface {
        AboutScreen(onNavigateBack = {})
    }
}

@FishbowlPreview
@Composable
private fun FeatureRowPreview() {
    PreviewSurface {
        FeatureRow(
            R.drawable.container_glass_250ml_8oz,
            stringResource(R.string.log_drink),
            stringResource(R.string.log_drink_detail),
        )
    }
}
