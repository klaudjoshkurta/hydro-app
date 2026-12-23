package com.klaudjoshkurta.fishbowl.ui.achievements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.fishbowl.domain.usecases.ObserveStreakUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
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
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AchievementsUiState())
}
