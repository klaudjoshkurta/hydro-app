package com.klaudjoshkurta.fishbowl.ui.achievements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun AchievementsDestination(
    onNavigateBack: () -> Unit,
    viewModel: AchievementsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (state.loaded) {
        AchievementsScreen(
            streakDays = state.streakDays,
            onNavigateBack = onNavigateBack,
        )
    }
}
