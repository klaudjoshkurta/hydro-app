package com.klaudjoshkurta.hydro.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterEntry
import com.klaudjoshkurta.hydro.domain.repository.DayBoundaryRepository
import com.klaudjoshkurta.hydro.domain.usecases.DeleteWaterEntryUseCase
import com.klaudjoshkurta.hydro.domain.usecases.ObserveIntakeHistoryUseCase
import com.klaudjoshkurta.hydro.domain.usecases.ObserveUserProfileUseCase
import com.klaudjoshkurta.hydro.domain.usecases.UpdateWaterEntryUseCase
import com.klaudjoshkurta.hydro.utils.localDayKey
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

internal data class HistoryUiState(
    /** Local day keys, see [localDayKey]. */
    val today: Long = 0L,
    val firstDay: Long = 0L,
    val history: Map<Long, List<IntakeEntry>> = emptyMap(),
    val goalMl: Int = UserProfile.DEFAULT_DAILY_GOAL_ML,
    val loaded: Boolean = false,
)

@HiltViewModel
internal class HistoryViewModel @Inject constructor(
    observeIntakeHistory: ObserveIntakeHistoryUseCase,
    observeUserProfile: ObserveUserProfileUseCase,
    private val dayBoundary: DayBoundaryRepository,
    private val updateWaterEntry: UpdateWaterEntryUseCase,
    private val deleteWaterEntry: DeleteWaterEntryUseCase,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = combine(
        observeIntakeHistory(),
        observeUserProfile().map { it.dailyGoalMl }.distinctUntilChanged(),
        dayBoundary.observeToday(),
    ) { entries, goalMl, todayRange ->
        val zone = dayBoundary.timeZone()
        val today = localDayKey(todayRange.startMillis, zone)
        // Oldest first within a day, like the order they were logged in.
        val history = entries
            .sortedBy { it.timestampMillis }
            .groupBy(keySelector = { localDayKey(it.timestampMillis, zone) }, valueTransform = { it.toIntakeEntry() })
        HistoryUiState(
            today = today,
            firstDay = minOf(history.keys.minOrNull() ?: today, today),
            history = history,
            goalMl = goalMl,
            loaded = true,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun updateEntry(entry: IntakeEntry) {
        viewModelScope.launch { updateWaterEntry(entry.toWaterEntry()) }
    }

    fun deleteEntry(entry: IntakeEntry) {
        viewModelScope.launch { deleteWaterEntry(entry.id) }
    }
}

private fun WaterEntry.toIntakeEntry() = IntakeEntry(
    amountMl = amountMl,
    container = container,
    timeMillis = timestampMillis,
    id = id,
)

private fun IntakeEntry.toWaterEntry() = WaterEntry(
    id = id,
    amountMl = amountMl,
    timestampMillis = timeMillis,
    container = container,
)
