package com.klaudjoshkurta.fishbowl.ui.onboarding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.fishbowl.di.ApplicationScope
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.domain.model.UserProfile
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import com.klaudjoshkurta.fishbowl.domain.usecases.SaveOnboardingProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

internal data class OnboardingUiState(
    val selectedFish: BowlFish = BowlFish.GOLDFISH,
    val goalMl: Int = UserProfile.DEFAULT_DAILY_GOAL_ML,
    /** True once the profile is saved, so the app can leave onboarding. */
    val completed: Boolean = false,
)

@HiltViewModel
internal class OnboardingViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val saveOnboardingProfile: SaveOnboardingProfileUseCase,
    private val preferences: com.klaudjoshkurta.fishbowl.domain.repository.UserPreferencesRepository,
    @param:ApplicationScope private val appScope: CoroutineScope,
) : ViewModel() {

    val uiState: StateFlow<OnboardingUiState> = combine(
        savedStateHandle.getStateFlow(KEY_FISH, BowlFish.GOLDFISH),
        savedStateHandle.getStateFlow(KEY_COMPLETED, false),
    ) { fish, completed ->
        OnboardingUiState(selectedFish = fish, completed = completed)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OnboardingUiState())

    fun selectFish(fish: BowlFish) {
        savedStateHandle[KEY_FISH] = fish
    }

    fun complete(name: String, goalMl: Int, fish: BowlFish, seed: String) {
        selectFish(fish)
        // Finish in the app scope: a configuration change mustn't lose the answers.
        appScope.launch {
            preferences.updateAvatarSeed(seed)
            saveOnboardingProfile(name = name, dailyGoalMl = goalMl, unit = WaterUnit.ML, fish = fish)
            savedStateHandle[KEY_COMPLETED] = true
        }
    }

    private companion object {
        const val KEY_FISH = "selected_fish"
        const val KEY_COMPLETED = "completed"
    }
}
