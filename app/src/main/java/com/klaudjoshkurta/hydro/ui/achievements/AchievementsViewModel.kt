package com.klaudjoshkurta.hydro.ui.achievements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.hydro.domain.usecases.ObserveStreakUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AchievementsUiState(
    val streakDays: Int = 0,
    val loaded: Boolean = false,
)

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    observeStreak: ObserveStreakUseCase,
) : ViewModel() {

    val uiState: StateFlow<AchievementsUiState> = observeStreak()
        .map { AchievementsUiState(streakDays = it, loaded = true) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AchievementsUiState())
}
