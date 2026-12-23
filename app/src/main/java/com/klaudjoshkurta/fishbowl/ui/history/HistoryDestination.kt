package com.klaudjoshkurta.fishbowl.ui.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun HistoryDestination(
    stickers: () -> List<ImageBitmap>?,
    onNavigateBack: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (state.loaded) {
        HistoryScreen(
            today = state.today,
            history = state.history,
            totals = state.totals,
            firstDay = state.firstDay,
            onUpdateEntry = viewModel::updateEntry,
            onDeleteEntry = viewModel::deleteEntry,
            stickers = stickers,
            goalMl = state.goalMl,
            onNavigateBack = onNavigateBack,
        )
    }
}
