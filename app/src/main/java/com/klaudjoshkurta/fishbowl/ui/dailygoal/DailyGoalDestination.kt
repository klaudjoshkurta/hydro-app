package com.klaudjoshkurta.fishbowl.ui.dailygoal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.fishbowl.ui.settings.SettingsViewModel

@Composable
internal fun DailyGoalDestination(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // The editor reads its starting value once, so wait for the saved goal.
    if (state.loaded) {
        DailyGoalScreen(
            goalMl = state.goalMl,
            onNavigateBack = onNavigateBack,
            onSave = { updatedGoal ->
                viewModel.setDailyGoal(updatedGoal)
                onNavigateBack()
            },
        )
    }
}
