package com.klaudjoshkurta.hydro.ui.about

import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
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
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.utils.StickerImage
import com.klaudjoshkurta.hydro.ui.theme.HydroShapes
import com.klaudjoshkurta.hydro.ui.theme.Space
import com.klaudjoshkurta.hydro.ui.theme.HydroType
import com.klaudjoshkurta.hydro.ui.theme.HydroStickers
import com.klaudjoshkurta.hydro.ui.components.rememberHydroFeedback
import com.klaudjoshkurta.hydro.ui.components.WithoutRipple
import androidx.compose.ui.platform.LocalInspectionMode
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val version = if (LocalInspectionMode.current) "1.0" else remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }
    val feedback = rememberHydroFeedback()
    val colors = MaterialTheme.colorScheme
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.about)) },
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
                .verticalScroll(rememberScrollState()).padding(horizontal = Space.x5, vertical = Space.x3),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StickerImage(R.drawable.fish_goldfish, null, HydroStickers.aboutFish)
            Text("Hydro", style = HydroType.displaySmallBold, color = colors.primary)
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
            Surface(shape = HydroShapes.card, color = colors.surfaceContainerLow) {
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
        StickerImage(icon, null, HydroStickers.menu)
        Column(Modifier.weight(1f)) {
            Text(title, style = HydroType.rowTitle)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@HydroPreview
@Composable
private fun AboutScreenPreview() {
    PreviewSurface {
        AboutScreen(onNavigateBack = {})
    }
}

@HydroPreview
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
