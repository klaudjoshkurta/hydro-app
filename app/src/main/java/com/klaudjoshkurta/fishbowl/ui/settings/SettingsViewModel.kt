package com.klaudjoshkurta.fishbowl.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.fishbowl.di.ApplicationScope
import com.klaudjoshkurta.fishbowl.domain.model.ThemeMode
import com.klaudjoshkurta.fishbowl.domain.model.UserProfile
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import com.klaudjoshkurta.fishbowl.domain.usecases.ObserveUserProfileUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.ResetTodayIntakeUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.UpdateDailyGoalUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.UpdateFishMessagesUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.UpdateHapticsUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.UpdateThemeUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.UpdateWaterUnitUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val goalMl: Int = UserProfile.DEFAULT_DAILY_GOAL_ML,
    val unit: WaterUnit = WaterUnit.ML,
    val theme: ThemeMode = ThemeMode.System,
    val haptics: Boolean = true,
    val fishMessages: Boolean = true,
    val loaded: Boolean = false,
)

/** Settings, and the daily goal editor reached from Home or Settings. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeUserProfile: ObserveUserProfileUseCase,
    private val updateDailyGoal: UpdateDailyGoalUseCase,
    private val updateWaterUnit: UpdateWaterUnitUseCase,
    private val updateTheme: UpdateThemeUseCase,
    private val updateHaptics: UpdateHapticsUseCase,
    private val updateFishMessages: UpdateFishMessagesUseCase,
    private val resetTodayIntake: ResetTodayIntakeUseCase,
    @param:ApplicationScope private val appScope: CoroutineScope,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = observeUserProfile()
        .map { profile ->
            SettingsUiState(
                goalMl = profile.dailyGoalMl,
                unit = profile.unit,
                theme = profile.theme,
                haptics = profile.haptics,
                fishMessages = profile.fishMessages,
                loaded = true,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    // Writes use the app scope so leaving the screen right after a change doesn't cancel them.
    fun setDailyGoal(goalMl: Int) = write { updateDailyGoal(goalMl) }

    fun setUnit(unit: WaterUnit) = write { updateWaterUnit(unit) }

    fun setTheme(theme: ThemeMode) = write { updateTheme(theme) }

    fun setHaptics(enabled: Boolean) = write { updateHaptics(enabled) }

    fun setFishMessages(enabled: Boolean) = write { updateFishMessages(enabled) }

    fun resetToday() = write { resetTodayIntake() }

    private fun write(block: suspend () -> Unit) {
        appScope.launch { block() }
    }
}
