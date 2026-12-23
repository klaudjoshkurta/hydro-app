package com.klaudjoshkurta.fishbowl.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.fishbowl.di.ApplicationScope
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.domain.model.DailyIntake
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.domain.model.UserProfile
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import com.klaudjoshkurta.fishbowl.domain.usecases.AddWaterEntryUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.ObserveTodayIntakeUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.ObserveUserProfileUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.UpdateSelectedFishUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    // Editors can close the sheet while Home has no collectors. Read the saved value
    // directly on return instead of replaying the last combined database snapshot.
    val addSheetVisible = savedStateHandle.getStateFlow(KEY_ADD_SHEET, false)
    private val pendingCelebration = MutableStateFlow(false)
    val celebrateGoal = pendingCelebration.asStateFlow()

    // Kept outside the flow so a goal reached while Home was unsubscribed (for example from the
    // custom amount screen) still celebrates when Home comes back.
    private var lastIntake: DailyIntake? = null

    val uiState: StateFlow<HomeUiState> = combine(
        observeTodayIntake().onEach(::detectGoalReached),
        observeUserProfile(),
    ) { intake, profile ->
        HomeUiState(
            waterMl = intake.totalMl,
            goalMl = intake.goalMl,
            unit = profile.unit,
            selectedFish = profile.selectedFish,
            fishMessages = profile.fishMessages,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun addWater(container: DrinkContainer) {
        appScope.launch { addWaterEntry(amountMl = container.amountMl, container = container) }
    }

    fun addPhotoContainer(container: PhotoContainer) {
        appScope.launch { addWaterEntry(container.amountMl, customContainerId = container.id) }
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
        pendingCelebration.value = false
    }

    private fun detectGoalReached(intake: DailyIntake) {
        val previous = lastIntake
        lastIntake = intake
        if (previous == null || previous.dayStartMillis != intake.dayStartMillis) return
        if (previous.totalMl < intake.goalMl && intake.isGoalReached && intake.totalMl > previous.totalMl) {
            pendingCelebration.value = true
        }
    }

    private companion object {
        const val KEY_ADD_SHEET = "show_add_sheet"
    }
}
