package com.klaudjoshkurta.hydro.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.ui.home.components.PickerArtwork

@Composable
internal fun HomeDestination(
    viewModel: HomeViewModel,
    fishbowl: FishbowlArtwork?,
    pickers: State<PickerArtwork>?,
    sheetVisible: Boolean,
    onEditGoal: () -> Unit,
    onCustomAmount: (WaterUnit) -> Unit,
    onNavigateToMenu: () -> Unit,
    onNavigateToHistory: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val showAddSheet by viewModel.addSheetVisible.collectAsStateWithLifecycle()
    val celebrateGoal by viewModel.celebrateGoal.collectAsStateWithLifecycle()
    HomeScreen(
        fishbowl = fishbowl,
        waterMl = state.waterMl,
        celebrateGoal = { celebrateGoal },
        onCelebrationStarted = viewModel::onCelebrationStarted,
        goalMl = state.goalMl,
        unit = state.unit,
        onEditGoal = onEditGoal,
        onAddWater = viewModel::addWater,
        pickers = pickers,
        showAddSheet = showAddSheet,
        sheetVisible = sheetVisible,
        onShowAddSheet = viewModel::showAddSheet,
        onCustomAmount = onCustomAmount,
        onNavigateToMenu = onNavigateToMenu,
        onNavigateToHistory = onNavigateToHistory,
        fishMessagesEnabled = state.fishMessages,
        selectedFish = state.selectedFish,
        onFishSelected = viewModel::selectFish,
    )
}
