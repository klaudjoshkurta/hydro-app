package com.klaudjoshkurta.fishbowl.ui.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.fishbowl.ui.home.FishbowlArtwork

@Composable
internal fun OnboardingDestination(
    fishbowl: FishbowlArtwork?,
    fishStickers: () -> List<ImageBitmap>?,
    onCompleted: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.completed) {
        if (state.completed) onCompleted()
    }
    OnboardingScreen(
        fishbowl = fishbowl,
        fishStickers = fishStickers,
        fish = state.selectedFish,
        onFishSelected = viewModel::selectFish,
        goalMl = state.goalMl,
        onOnboardingComplete = viewModel::complete,
    )
}
