package com.klaudjoshkurta.fishbowl.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun SettingsDestination(
    onEditGoal: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (state.loaded) {
        SettingsScreen(
            goalMl = state.goalMl,
            onEditGoal = onEditGoal,
            theme = state.theme,
            onThemeChange = viewModel::setTheme,
            haptics = state.haptics,
            onHapticsChange = viewModel::setHaptics,
            fishMessages = state.fishMessages,
            onFishMessagesChange = viewModel::setFishMessages,
            onNavigateBack = onNavigateBack,
        )
    }
}
