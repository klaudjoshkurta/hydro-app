package com.klaudjoshkurta.hydro.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.hydro.di.ApplicationScope
import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.domain.model.DailyIntake
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.domain.usecases.AddWaterEntryUseCase
import com.klaudjoshkurta.hydro.domain.usecases.ObserveTodayIntakeUseCase
import com.klaudjoshkurta.hydro.domain.usecases.ObserveUserProfileUseCase
import com.klaudjoshkurta.hydro.domain.usecases.UpdateSelectedFishUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val waterMl: Int = 0,
    val goalMl: Int = UserProfile.DEFAULT_DAILY_GOAL_ML,
    val unit: WaterUnit = WaterUnit.ML,
    val selectedFish: BowlFish = BowlFish.GOLDFISH,
    val fishMessages: Boolean = true,
    val showAddSheet: Boolean = false,
    /** A one-off request to play the goal celebration. */
    val celebrateGoal: Boolean = false,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    observeTodayIntake: ObserveTodayIntakeUseCase,
    observeUserProfile: ObserveUserProfileUseCase,
    private val addWaterEntry: AddWaterEntryUseCase,
    private val updateSelectedFish: UpdateSelectedFishUseCase,
    @param:ApplicationScope private val appScope: CoroutineScope,
) : ViewModel() {

    private val celebrateGoal = MutableStateFlow(false)

    // Kept outside the flow so a goal reached while Home was unsubscribed (for example from the
    // custom amount screen) still celebrates when Home comes back.
    private var lastIntake: DailyIntake? = null

    val uiState: StateFlow<HomeUiState> = combine(
        observeTodayIntake().onEach(::detectGoalReached),
        observeUserProfile(),
        savedStateHandle.getStateFlow(KEY_ADD_SHEET, false),
        celebrateGoal,
    ) { intake, profile, showAddSheet, celebrate ->
        HomeUiState(
            waterMl = intake.totalMl,
            goalMl = intake.goalMl,
            unit = profile.unit,
            selectedFish = profile.selectedFish,
            fishMessages = profile.fishMessages,
            showAddSheet = showAddSheet,
            celebrateGoal = celebrate,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun addWater(container: DrinkContainer) {
        appScope.launch { addWaterEntry(amountMl = container.amountMl, container = container) }
    }

    fun addCustomAmount(amountMl: Int) {
        if (amountMl <= 0) return
        showAddSheet(false)
        appScope.launch { addWaterEntry(amountMl = amountMl, container = null) }
    }

    fun showAddSheet(show: Boolean) {
        savedStateHandle[KEY_ADD_SHEET] = show
    }

    fun selectFish(fish: BowlFish) {
        appScope.launch { updateSelectedFish(fish) }
    }

    fun onCelebrationStarted() {
        celebrateGoal.value = false
    }

    private fun detectGoalReached(intake: DailyIntake) {
        val previous = lastIntake
        lastIntake = intake
        if (previous == null || previous.dayStartMillis != intake.dayStartMillis) return
        if (previous.totalMl < intake.goalMl && intake.isGoalReached && intake.totalMl > previous.totalMl) {
            celebrateGoal.value = true
        }
    }

    private companion object {
        const val KEY_ADD_SHEET = "show_add_sheet"
    }
}
