package com.klaudjoshkurta.fishbowl.ui.home

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import com.klaudjoshkurta.fishbowl.ui.home.components.PickerArtwork

@Composable
internal fun HomeDestination(
    viewModel: HomeViewModel,
    containers: ContainerViewModel = hiltViewModel(),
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
    val library by containers.library.collectAsStateWithLifecycle()
    val editing by containers.editing.collectAsStateWithLifecycle()
    LaunchedEffect(showAddSheet) {
        if (!showAddSheet) containers.clearFocus()
    }
    if (editing && sheetVisible) ContainerEditor(containers)
    HomeScreen(
        library = library,
        onAddPhoto = viewModel::addPhotoContainer,
        onCreateContainer = { containers.edit(true) },
        fishbowl = fishbowl,
        waterMl = state.waterMl,
        celebrateGoal = { celebrateGoal },
        onCelebrationStarted = viewModel::onCelebrationStarted,
        goalMl = state.goalMl,
        unit = state.unit,
        onEditGoal = onEditGoal,
        onAddWater = viewModel::addWater,
        pickers = pickers,
        showAddSheet = showAddSheet && !editing,
        sheetVisible = sheetVisible && !editing,
        onShowAddSheet = viewModel::showAddSheet,
        onCustomAmount = onCustomAmount,
        onNavigateToMenu = onNavigateToMenu,
        onNavigateToHistory = onNavigateToHistory,
        fishMessagesEnabled = state.fishMessages,
        selectedFish = state.selectedFish,
        onFishSelected = viewModel::selectFish,
    )
}
