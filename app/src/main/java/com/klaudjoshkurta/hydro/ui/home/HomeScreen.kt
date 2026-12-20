package com.klaudjoshkurta.hydro.ui.home

import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
import androidx.compose.ui.res.stringResource
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.ui.home.components.AddWaterBottomSheet
import com.klaudjoshkurta.hydro.ui.home.components.AnimatedFishbowl
import com.klaudjoshkurta.hydro.ui.home.components.DailyIntakeHeader
import com.klaudjoshkurta.hydro.ui.home.components.rememberIntakeAnimation
import com.klaudjoshkurta.hydro.ui.home.components.FishPickerSheet
import com.klaudjoshkurta.hydro.ui.home.components.GoalCelebration
import com.klaudjoshkurta.hydro.ui.home.components.artworkRes
import com.klaudjoshkurta.hydro.ui.home.components.RippleFreeButton
import com.klaudjoshkurta.hydro.utils.renderIconSticker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.ceil

private val FishbowlSize = 400.dp

data class FishbowlArtwork(
    val bowl: ImageBitmap,
    val water: ImageBitmap,
    val fish: Map<BowlFish, ImageBitmap>,
)

@Composable
internal fun rememberFishbowlSticker(): FishbowlArtwork? {
    val context = LocalContext.current.applicationContext
    val density = LocalDensity.current
    val sizePx = with(density) { FishbowlSize.roundToPx() }
    return produceState<FishbowlArtwork?>(null, context, sizePx, density.density) {
        value = withContext(Dispatchers.Default) {
            val bowl = renderIconSticker(
                context = context,
                drawableRes = R.drawable.fishbowl_dry,
                sizePx = sizePx,
                pixelsPerDp = density.density,
                outlineWidthDp = 4f,
            )
            // Same inset as the sticker's outline, blur and vertical shadow offset.
            val inset = ceil(13f * density.density).toInt()
            val side = sizePx - 2 * inset
            val water = checkNotNull(ContextCompat.getDrawable(context, R.drawable.fishbowl_water))
                .toBitmap(side, side).asImageBitmap()
            // Keep the swimming sprites separate from the outlined picker stickers.
            val options = BitmapFactory.Options().apply { inSampleSize = 4 }
            val fish = BowlFish.entries.associateWith {
                BitmapFactory.decodeResource(context.resources, it.artworkRes(), options).asImageBitmap()
            }
            FishbowlArtwork(bowl, water, fish)
        }
    }.value
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    fishbowl: FishbowlArtwork?,
    waterMl: Int,
    celebrateGoal: Boolean,
    onCelebrationStarted: () -> Unit,
    goalMl: Int,
    onEditGoal: () -> Unit,
    onAddWater: (DrinkContainer) -> Unit,
    stickers: List<ImageBitmap>?,
    fishStickers: List<ImageBitmap>?,
    showAddSheet: Boolean,
    sheetVisible: Boolean,
    onShowAddSheet: (Boolean) -> Unit,
    onCustomAmount: (WaterUnit) -> Unit,
    onNavigateToMenu: () -> Unit,
    onNavigateToHistory: () -> Unit,
    fishMessagesEnabled: Boolean,
    selectedFish: BowlFish,
    onFishSelected: (BowlFish) -> Unit,
) {
    val unit = WaterUnit.ML
    val animation = rememberIntakeAnimation(waterMl)
    val haptics = LocalHapticFeedback.current
    var pickingFish by rememberSaveable { mutableStateOf(false) }
    val waiting = showAddSheet && stickers == null
    BackHandler(enabled = waiting) { onShowAddSheet(false) }
    BackHandler(enabled = pickingFish && fishStickers == null) { pickingFish = false }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {},
                actions = {
                    CompositionLocalProvider(LocalRippleConfiguration provides null) {
                        HydroIconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onNavigateToHistory()
                            },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_calendar_heart),
                                contentDescription = stringResource(R.string.history)
                            )
                        }
                        HydroIconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onNavigateToMenu()
                            },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_menu),
                                contentDescription = stringResource(R.string.menu)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                DailyIntakeHeader(animation, waterMl, goalMl, unit) {
                    haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    onEditGoal()
                }
                Box(
                    modifier = Modifier.sizeIn(maxWidth = FishbowlSize, maxHeight = FishbowlSize).aspectRatio(1f),
                ) {
                    if (fishbowl != null) {
                        AnimatedFishbowl(
                            artwork = fishbowl,
                            selectedFish = selectedFish,
                            onFishClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                pickingFish = true
                            },
                            showMessages = fishMessagesEnabled && !showAddSheet && !pickingFish && sheetVisible,
                            waterMl = waterMl,
                            goalMl = goalMl,
                            animation = animation,
                            modifier = Modifier.matchParentSize(),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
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
                            contentDescription = stringResource(R.string.add_water),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        if (sheetVisible && !showAddSheet && !pickingFish) {
            GoalCelebration(celebrateGoal, onCelebrationStarted)
        }

        if (pickingFish && fishStickers != null && sheetVisible) {
            FishPickerSheet(
                stickers = fishStickers,
                selected = selectedFish,
                onSelect = onFishSelected,
                onDismiss = { pickingFish = false },
            )
        } else if (showAddSheet && stickers != null) {
            AddWaterBottomSheet(
                stickers = stickers,
                unit = unit,
                visible = sheetVisible,
                onDismiss = { onShowAddSheet(false) },
                onSelectContainer = onAddWater,
                onCustomClick = { onCustomAmount(unit) },
            )
        }
    }
}
