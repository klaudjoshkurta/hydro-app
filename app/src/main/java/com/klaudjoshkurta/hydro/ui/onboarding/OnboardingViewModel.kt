package com.klaudjoshkurta.hydro.ui.onboarding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.hydro.di.ApplicationScope
import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.domain.usecases.SaveOnboardingProfileUseCase
import com.klaudjoshkurta.hydro.ui.profile.AvatarStickerCache
import com.klaudjoshkurta.hydro.ui.profile.ProfilePhoto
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
    private val avatarStickers: AvatarStickerCache,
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

    fun complete(name: String, goalMl: Int, fish: BowlFish, photo: ProfilePhoto?) {
        selectFish(fish)
        // Finish in the app scope: a configuration change mustn't lose the answers.
        appScope.launch {
            if (photo != null) avatarStickers.save(photo)
            saveOnboardingProfile(name = name, dailyGoalMl = goalMl, unit = WaterUnit.ML, fish = fish)
            savedStateHandle[KEY_COMPLETED] = true
        }
    }

    private companion object {
        const val KEY_FISH = "selected_fish"
        const val KEY_COMPLETED = "completed"
    }
}
