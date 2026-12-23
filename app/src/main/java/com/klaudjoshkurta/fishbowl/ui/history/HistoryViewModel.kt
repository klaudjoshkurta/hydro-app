package com.klaudjoshkurta.fishbowl.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.fishbowl.domain.model.UserProfile
import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import com.klaudjoshkurta.fishbowl.domain.repository.DayBoundaryRepository
import com.klaudjoshkurta.fishbowl.domain.usecases.DeleteWaterEntryUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.ObserveIntakeHistoryUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.ObserveUserProfileUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.UpdateWaterEntryUseCase
import com.klaudjoshkurta.fishbowl.utils.localDayKey
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import java.util.TimeZone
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
    val totals: Map<Long, Int> = emptyMap(),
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

    private val calendar = combine(
        observeIntakeHistory(),
        dayBoundary.observeToday(),
    ) { entries, todayRange ->
        buildHistory(entries, todayRange.startMillis, dayBoundary.timeZone())
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<HistoryUiState> = combine(
        calendar,
        observeUserProfile().map { it.dailyGoalMl }.distinctUntilChanged(),
    ) { days, goalMl ->
        days.copy(goalMl = goalMl)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun updateEntry(entry: IntakeEntry) {
        viewModelScope.launch { updateWaterEntry(entry.toWaterEntry()) }
    }

    fun deleteEntry(entry: IntakeEntry) {
        viewModelScope.launch { deleteWaterEntry(entry.id) }
    }
}

// Room emits newest first. Appending in query order also preserves ties after time edits.
internal fun buildHistory(entries: List<WaterEntry>, todayMillis: Long, zone: TimeZone): HistoryUiState {
    val today = localDayKey(todayMillis, zone)
    var firstDay = today
    val history = mutableMapOf<Long, MutableList<IntakeEntry>>()
    val totals = mutableMapOf<Long, Int>()
    for (entry in entries) {
        val day = localDayKey(entry.timestampMillis, zone)
        firstDay = minOf(firstDay, day)
        history.getOrPut(day) { mutableListOf() }.add(entry.toIntakeEntry())
        totals[day] = (totals[day] ?: 0) + entry.amountMl
    }
    return HistoryUiState(today, firstDay, history, totals, loaded = true)
}

private fun WaterEntry.toIntakeEntry() = IntakeEntry(
    amountMl = amountMl,
    container = container,
    customContainerId = customContainerId,
    timeMillis = timestampMillis,
    id = id,
)

private fun IntakeEntry.toWaterEntry() = WaterEntry(
    id = id,
    amountMl = amountMl,
    timestampMillis = timeMillis,
    container = container,
    customContainerId = customContainerId,
)
