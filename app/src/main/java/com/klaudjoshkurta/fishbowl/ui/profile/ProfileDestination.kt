package com.klaudjoshkurta.fishbowl.ui.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun ProfileDestination(
    onNavigateBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // The form copies its starting values once, so wait for the saved profile.
    if (state.loaded) {
        ProfileScreen(
            name = state.name,
            avatarColor = state.avatarColor,
            avatarSeed = state.avatarSeed,
            onSave = { name, color, seed ->
                viewModel.save(name, color, seed)
                onNavigateBack()
            },
            onNavigateBack = onNavigateBack,
        )
    }
}
