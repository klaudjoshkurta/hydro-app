package com.klaudjoshkurta.fishbowl.ui.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.domain.model.ThemeMode
import com.klaudjoshkurta.fishbowl.domain.usecases.ObserveUserProfileUseCase
import com.klaudjoshkurta.fishbowl.ui.navigation.HomeRoute
import com.klaudjoshkurta.fishbowl.ui.navigation.OnboardingRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class FishbowlAppUiState(
    /** Null until the saved profile has been read. */
    val startDestination: NavKey? = null,
    val themeMode: ThemeMode = ThemeMode.System,
    val haptics: Boolean = true,
    val selectedFish: BowlFish = BowlFish.GOLDFISH,
)

@HiltViewModel
class FishbowlAppViewModel @Inject constructor(
    observeUserProfile: ObserveUserProfileUseCase,
) : ViewModel() {

    // Decided once: finishing onboarding replaces the back stack instead of changing the root.
    private var startDestination: NavKey? = null

    val uiState: StateFlow<FishbowlAppUiState> = observeUserProfile()
        .map { profile ->
            val start = startDestination
                ?: (if (profile.onboardingCompleted) HomeRoute else OnboardingRoute)
                    .also { startDestination = it }
            FishbowlAppUiState(
                startDestination = start,
                themeMode = profile.theme,
                haptics = profile.haptics,
                selectedFish = profile.selectedFish,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FishbowlAppUiState())
}
