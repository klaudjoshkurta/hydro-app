package com.klaudjoshkurta.hydro.ui.drinkingtips

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.utils.StickerImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrinkingTipsScreen(onNavigateBack: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Drinking tips") },
                navigationIcon = {
                    CompositionLocalProvider(LocalRippleConfiguration provides null) {
                        IconButton(onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onNavigateBack()
                        }) {
                            Icon(painterResource(R.drawable.ic_arrow_right), "Back", Modifier.rotate(180f))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Surface(shape = RoundedCornerShape(28.dp), color = colors.surfaceContainerLow) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 20.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StickerImage(R.drawable.menu_water_drinking_tips, null, 112.dp)
                    Column(Modifier.weight(1f)) {
                        Text("Try a new flavor", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Add a slice of lemon, a few mint leaves or frozen berries to your water.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
            Text("Make it a habit", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            TipRow(
                R.drawable.container_mug_350ml_12oz,
                "Start with breakfast",
                "Pour a glass of water while your coffee brews or your tea steeps.",
            )
            TipRow(
                R.drawable.container_water_bottle_500ml_17oz,
                "Pack a bottle",
                "Leave a filled bottle next to your keys so it’s easy to grab on your way out.",
            )
            TipRow(
                R.drawable.container_glass_250ml_8oz,
                "Keep water in sight",
                "Put a glass on your desk and refill it when you take a break.",
            )
            TipRow(
                R.drawable.container_small_cup_150ml_5oz,
                "Choose a favorite cup",
                "Measure how much your cup holds once so you know what to log each time.",
            )
        }
    }
}

@Composable
private fun TipRow(@DrawableRes icon: Int, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StickerImage(
            drawableRes = icon,
            contentDescription = null,
            size = 76.dp,
            outlineWidth = 2.dp,
            shadowBlur = 3.dp,
            shadowOffsetY = 2.dp,
        )
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
