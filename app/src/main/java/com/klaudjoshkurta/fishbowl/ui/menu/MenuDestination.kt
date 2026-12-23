package com.klaudjoshkurta.fishbowl.ui.menu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.fishbowl.ui.profile.ProfileViewModel

@Composable
internal fun MenuDestination(
    onNavigateToAchievements: () -> Unit,
    onNavigateToDrinkingTips: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (!state.loaded) return
    MenuScreen(
        profileName = state.name,
        avatarSeed = state.avatarSeed,
        avatarColor = state.avatarColor,
        onNavigateToAchievements = onNavigateToAchievements,
        onNavigateToDrinkingTips = onNavigateToDrinkingTips,
        onNavigateToAbout = onNavigateToAbout,
        onNavigateBack = onNavigateBack,
        onNavigateToProfile = onNavigateToProfile,
        onNavigateToSettings = onNavigateToSettings,
    )
}
