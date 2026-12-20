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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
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
import com.klaudjoshkurta.hydro.utils.renderIconSticker
import com.klaudjoshkurta.hydro.ui.theme.Space
import com.klaudjoshkurta.hydro.ui.theme.HydroStickers
import com.klaudjoshkurta.hydro.ui.theme.HydroSizes
import com.klaudjoshkurta.hydro.ui.components.rememberHydroFeedback
import com.klaudjoshkurta.hydro.ui.components.WithoutRipple
import com.klaudjoshkurta.hydro.ui.components.HydroButton
import androidx.compose.ui.platform.LocalInspectionMode
import com.klaudjoshkurta.hydro.utils.rememberArtwork
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface
import com.klaudjoshkurta.hydro.ui.preview.PreviewData

data class FishbowlArtwork(
    val bowl: ImageBitmap,
    val water: ImageBitmap,
    val fish: Map<BowlFish, ImageBitmap>,
)

@Composable
internal fun rememberFishbowlSticker(): FishbowlArtwork? {
    val local = LocalContext.current
    val context = if (LocalInspectionMode.current) local else local.applicationContext
    val density = LocalDensity.current
    val sizePx = with(density) { HydroStickers.fishbowl.size.roundToPx() }
    return rememberArtwork(context, sizePx, density.density) {
        val finish = HydroStickers.fishbowl.finish.toPixels(density.density)
        val bowl = renderIconSticker(
            context = context,
            drawableRes = R.drawable.fishbowl_dry,
            sizePx = sizePx,
            finish = finish,
        )
        val side = sizePx - 2 * finish.padding
        val water = checkNotNull(ContextCompat.getDrawable(context, R.drawable.fishbowl_water))
            .toBitmap(side, side).asImageBitmap()
        // Keep the swimming sprites separate from the outlined picker stickers.
        val options = BitmapFactory.Options().apply { inSampleSize = 4 }
        val fish = BowlFish.entries.associateWith {
            BitmapFactory.decodeResource(context.resources, it.artworkRes(), options).asImageBitmap()
        }
        FishbowlArtwork(bowl, water, fish)
    }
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
    val feedback = rememberHydroFeedback()
    var pickingFish by rememberSaveable { mutableStateOf(false) }
    val waiting = showAddSheet && stickers == null
    BackHandler(enabled = waiting) { onShowAddSheet(false) }
    BackHandler(enabled = pickingFish && fishStickers == null) { pickingFish = false }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {},
                actions = {
                    WithoutRipple {
                        HydroIconButton(
                            onClick = {
                                feedback.tap()
                                onNavigateToHistory()
                            },
                            modifier = Modifier.size(HydroSizes.touchTarget),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_calendar_heart),
                                contentDescription = stringResource(R.string.history)
                            )
                        }
                        HydroIconButton(
                            onClick = {
                                feedback.tap()
                                onNavigateToMenu()
                            },
                            modifier = Modifier.size(HydroSizes.touchTarget),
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
                    feedback.tap()
                    onEditGoal()
                }
                Box(
                    modifier = Modifier.sizeIn(maxWidth = HydroStickers.fishbowl.size, maxHeight = HydroStickers.fishbowl.size).aspectRatio(1f),
                ) {
                    if (fishbowl != null) {
                        AnimatedFishbowl(
                            artwork = fishbowl,
                            selectedFish = selectedFish,
                            onFishClick = {
                                feedback.tap()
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
                modifier = Modifier.fillMaxWidth().padding(Space.x4),
                contentAlignment = Alignment.Center
            ) {
                WithoutRipple {
                    HydroButton(
                        onClick = {
                            feedback.tap()
                            onShowAddSheet(true)
                        },
                        modifier = Modifier.size(HydroSizes.compactAction),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        if (waiting) {
                            CircularProgressIndicator(modifier = Modifier.size(HydroSizes.addIcon), strokeWidth = HydroSizes.loadingStroke)
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_plus),
                                contentDescription = stringResource(R.string.add_water),
                                modifier = Modifier.size(HydroSizes.addIcon),
                            )
                        }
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

@Composable
private fun HomeSample(amount: Int, celebrate: Boolean = false) {
    HomeScreen(
        fishbowl = rememberFishbowlSticker(),
        waterMl = amount,
        celebrateGoal = celebrate,
        onCelebrationStarted = {},
        goalMl = PreviewData.goalMl,
        onEditGoal = {},
        onAddWater = {},
        stickers = null,
        fishStickers = null,
        showAddSheet = false,
        sheetVisible = true,
        onShowAddSheet = {},
        onCustomAmount = {},
        onNavigateToMenu = {},
        onNavigateToHistory = {},
        fishMessagesEnabled = false,
        selectedFish = BowlFish.GOLDFISH,
        onFishSelected = {},
    )
}

@HydroPreview
@Composable
private fun HomeScreenPreview() {
    PreviewSurface {
        HomeSample(PreviewData.intakeMl)
    }
}

@HydroPreview
@Composable
private fun EmptyBowlPreview() {
    PreviewSurface {
        HomeSample(0)
    }
}

@HydroPreview
@Composable
private fun DailyGoalReachedPreview() {
    PreviewSurface {
        HomeSample(PreviewData.goalMl, celebrate = true)
    }
}
