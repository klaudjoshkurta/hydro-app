package com.klaudjoshkurta.hydro.ui.about

import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
import androidx.compose.ui.res.stringResource
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.utils.StickerImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }
    val haptics = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.about)) },
                navigationIcon = {
                    CompositionLocalProvider(LocalRippleConfiguration provides null) {
                        HydroIconButton(onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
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
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StickerImage(R.drawable.fish_goldfish, null, 148.dp)
            Text("Hydro", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = colors.primary)
            if (!version.isNullOrBlank()) {
                Text(stringResource(R.string.version, version), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.about_intro),
                modifier = Modifier.padding(horizontal = 12.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(28.dp))
            Surface(shape = RoundedCornerShape(28.dp), color = colors.surfaceContainerLow) {
                Column(Modifier.padding(vertical = 8.dp)) {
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
            .padding(start = 8.dp, end = 20.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StickerImage(icon, null, 72.dp, outlineWidth = 2.dp, shadowBlur = 3.dp, shadowOffsetY = 2.dp)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
