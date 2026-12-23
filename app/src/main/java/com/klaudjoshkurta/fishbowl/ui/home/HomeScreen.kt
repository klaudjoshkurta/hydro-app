package com.klaudjoshkurta.fishbowl.ui.home

import com.klaudjoshkurta.fishbowl.ui.components.FishbowlIconButton
import androidx.compose.ui.res.stringResource
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import com.klaudjoshkurta.fishbowl.utils.decodeArtwork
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
import androidx.compose.runtime.State
import com.klaudjoshkurta.fishbowl.ui.home.components.PickerArtwork
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import com.klaudjoshkurta.fishbowl.ui.home.components.AddWaterBottomSheet
import com.klaudjoshkurta.fishbowl.ui.home.components.AnimatedFishbowl
import com.klaudjoshkurta.fishbowl.ui.home.components.DailyIntakeHeader
import com.klaudjoshkurta.fishbowl.ui.home.components.rememberIntakeAnimation
import com.klaudjoshkurta.fishbowl.ui.home.components.FishPickerSheet
import com.klaudjoshkurta.fishbowl.ui.home.components.GoalCelebration
import com.klaudjoshkurta.fishbowl.ui.home.components.artworkRes
import com.klaudjoshkurta.fishbowl.utils.LocalStickerCache
import com.klaudjoshkurta.fishbowl.utils.StickerRequest
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes
import com.klaudjoshkurta.fishbowl.ui.components.rememberFishbowlFeedback
import com.klaudjoshkurta.fishbowl.ui.components.WithoutRipple
import com.klaudjoshkurta.fishbowl.ui.components.FishbowlButton
import androidx.compose.ui.platform.LocalInspectionMode
import com.klaudjoshkurta.fishbowl.utils.rememberArtwork
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewData

data class FishbowlArtwork(
    val bowl: ImageBitmap,
    val water: ImageBitmap,
    val fish: Map<BowlFish, ImageBitmap>,
)

@Composable
internal fun rememberFishbowlSticker(initialFish: () -> BowlFish = { BowlFish.GOLDFISH }): FishbowlArtwork? {
    val local = LocalContext.current
    val context = if (LocalInspectionMode.current) local else local.applicationContext
    val density = LocalDensity.current
    val sizePx = with(density) { FishbowlStickers.fishbowl.size.roundToPx() }
    val cache = LocalStickerCache.current
    val finish = FishbowlStickers.fishbowl.finish.toPixels(density.density)
    val request = StickerRequest(R.drawable.fishbowl_dry, sizePx, finish)
    val side = sizePx - 2 * finish.padding
    // Keep the initial decode order stable when the user changes fish.
    val first = remember { initialFish() }
    fun sprite(species: BowlFish): ImageBitmap {
        val options = BitmapFactory.Options().apply { inSampleSize = 4 }
        return BitmapFactory.decodeResource(context.resources, species.artworkRes(), options).asImageBitmap()
    }

    // Start both jobs before checking either result so the two artwork workers can overlap.
    val bowl = rememberArtwork(context, request, cache) { request.render(context, cache) }
    val contents = rememberArtwork(context, side, cache, first) {
        val water = checkNotNull(decodeArtwork(context, R.drawable.fishbowl_water, side))
        water.asImageBitmap() to sprite(first)
    }
    if (bowl == null || contents == null) return null

    val sprites = rememberArtwork(context, contents) {
        BowlFish.entries.associateWith { if (it == first) contents.second else sprite(it) }
    }
    return remember(bowl, contents, sprites) {
        FishbowlArtwork(bowl, contents.first, sprites ?: mapOf(first to contents.second))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreen(
    fishbowl: FishbowlArtwork?,
    waterMl: Int,
    celebrateGoal: () -> Boolean,
    onCelebrationStarted: () -> Unit,
    goalMl: Int,
    unit: WaterUnit = WaterUnit.ML,
    onEditGoal: () -> Unit,
    onAddWater: (DrinkContainer) -> Unit,
    pickers: State<PickerArtwork>?,
    showAddSheet: Boolean,
    sheetVisible: Boolean,
    onShowAddSheet: (Boolean) -> Unit,
    onCustomAmount: (WaterUnit) -> Unit,
    onNavigateToMenu: () -> Unit,
    onNavigateToHistory: () -> Unit,
    fishMessagesEnabled: Boolean,
    selectedFish: BowlFish,
    onFishSelected: (BowlFish) -> Unit,
    library: ContainerLibrary? = ContainerLibrary(),
    onAddPhoto: (PhotoContainer) -> Unit = {},
    onCreateContainer: () -> Unit = {},
) {
    val animation = rememberIntakeAnimation(waterMl)
    val feedback = rememberFishbowlFeedback()
    var pickingFish by rememberSaveable { mutableStateOf(false) }
    val stickers = if (showAddSheet && library != null) pickers?.value?.containers else null
    val fishStickers = if (pickingFish) pickers?.value?.fish else null
    val waiting = showAddSheet && stickers == null
    BackHandler(enabled = waiting) { onShowAddSheet(false) }
    BackHandler(enabled = pickingFish && fishStickers == null) { pickingFish = false }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {},
                actions = {
                    WithoutRipple {
                        FishbowlIconButton(
                            onClick = {
                                feedback.tap()
                                onNavigateToHistory()
                            },
                            modifier = Modifier.size(FishbowlSizes.touchTarget),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_calendar_heart),
                                contentDescription = stringResource(R.string.history)
                            )
                        }
                        FishbowlIconButton(
                            onClick = {
                                feedback.tap()
                                onNavigateToMenu()
                            },
                            modifier = Modifier.size(FishbowlSizes.touchTarget),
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
                    modifier = Modifier.sizeIn(maxWidth = FishbowlStickers.fishbowl.size, maxHeight = FishbowlStickers.fishbowl.size).aspectRatio(1f),
                ) {
                    if (fishbowl != null) {
                        AnimatedFishbowl(
                            artwork = fishbowl,
                            selectedFish = selectedFish,
                            onFishClick = {
                                feedback.tap()
                                pickingFish = true
                            },
                            isForeground = sheetVisible && !showAddSheet && !pickingFish,
                            showMessages = fishMessagesEnabled,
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
                    FishbowlButton(
                        onClick = {
                            feedback.tap()
                            onShowAddSheet(true)
                        },
                        modifier = Modifier.size(FishbowlSizes.compactAction),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        if (waiting) {
                            CircularProgressIndicator(modifier = Modifier.size(FishbowlSizes.addIcon), strokeWidth = FishbowlSizes.loadingStroke)
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_plus),
                                contentDescription = stringResource(R.string.add_water),
                                modifier = Modifier.size(FishbowlSizes.addIcon),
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
        } else if (showAddSheet && stickers != null && library != null) {
            AddWaterBottomSheet(
                library = library,
                onSelectPhoto = onAddPhoto,
                onCreateContainer = onCreateContainer,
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
        celebrateGoal = { celebrate },
        onCelebrationStarted = {},
        goalMl = PreviewData.goalMl,
        onEditGoal = {},
        onAddWater = {},
        pickers = null,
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

@FishbowlPreview
@Composable
private fun HomeScreenPreview() {
    PreviewSurface {
        HomeSample(PreviewData.intakeMl)
    }
}

@FishbowlPreview
@Composable
private fun EmptyBowlPreview() {
    PreviewSurface {
        HomeSample(0)
    }
}

@FishbowlPreview
@Composable
private fun DailyGoalReachedPreview() {
    PreviewSurface {
        HomeSample(PreviewData.goalMl, celebrate = true)
    }
}
