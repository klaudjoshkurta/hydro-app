package com.klaudjoshkurta.hydro.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.ui.home.components.AddWaterBottomSheet
import com.klaudjoshkurta.hydro.ui.home.components.RippleFreeButton
import com.klaudjoshkurta.hydro.utils.renderIconSticker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val FishbowlSize = 400.dp

@Composable
internal fun rememberFishbowlSticker(): ImageBitmap? {
    val context = LocalContext.current.applicationContext
    val density = LocalDensity.current
    val sizePx = with(density) { FishbowlSize.roundToPx() }
    return produceState<ImageBitmap?>(null, context, sizePx, density.density) {
        value = withContext(Dispatchers.Default) {
            renderIconSticker(
                context = context,
                drawableRes = R.drawable.fishbowl_dry,
                sizePx = sizePx,
                pixelsPerDp = density.density,
                outlineWidthDp = 4f,
            )
        }
    }.value
}

@Composable
fun HomeScreen(
    fishbowl: ImageBitmap?,
    stickers: List<ImageBitmap>?,
    showAddSheet: Boolean,
    sheetVisible: Boolean,
    onShowAddSheet: (Boolean) -> Unit,
    onCustomAmount: (WaterUnit) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val unit = WaterUnit.ML
    val haptics = LocalHapticFeedback.current
    val waiting = showAddSheet && stickers == null
    BackHandler(enabled = waiting) { onShowAddSheet(false) }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            if (fishbowl != null) {
                Image(
                    bitmap = fishbowl,
                    contentDescription = null,
                    modifier = Modifier.size(FishbowlSize),
                )
            }

            Box(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                RippleFreeButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onShowAddSheet(true)
                    },
                    modifier = Modifier.width(100.dp).height(64.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    if (waiting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_plus),
                            contentDescription = "Add water",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        if (showAddSheet && stickers != null) {
            AddWaterBottomSheet(
                stickers = stickers,
                unit = unit,
                visible = sheetVisible,
                onDismiss = { onShowAddSheet(false) },
                onSelectContainer = { /**container -> onAddWater(container.amountMl, container)*/ },
                onCustomClick = { onCustomAmount(unit) },
            )
        }
    }
}
