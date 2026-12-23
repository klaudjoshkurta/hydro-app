package com.klaudjoshkurta.fishbowl.domain.fakes

import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.domain.model.DayRange
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.domain.model.ThemeMode
import com.klaudjoshkurta.fishbowl.domain.model.UserProfile
import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import com.klaudjoshkurta.fishbowl.domain.repository.DayBoundaryRepository
import com.klaudjoshkurta.fishbowl.domain.repository.UserPreferencesRepository
import com.klaudjoshkurta.fishbowl.domain.repository.WaterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.TimeZone

class FakeWaterRepository(initial: List<WaterEntry> = emptyList()) : WaterRepository {
    val entries = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1

    override fun observeEntriesBetween(startMillis: Long, endMillis: Long): Flow<List<WaterEntry>> =
        entries.map { list ->
            list.filter { it.timestampMillis in startMillis until endMillis }
                .sortedByDescending { it.timestampMillis }
        }

    override fun observeAllEntries(): Flow<List<WaterEntry>> =
        entries.map { list -> list.sortedByDescending { it.timestampMillis } }

    override suspend fun addEntry(amountMl: Int, timestampMillis: Long, container: DrinkContainer?, customContainerId: String?) {
        entries.update { it + WaterEntry(nextId++, amountMl, timestampMillis, container, customContainerId) }
    }

    override suspend fun updateEntry(entry: WaterEntry) {
        entries.update { list -> list.map { if (it.id == entry.id) entry else it } }
    }

    override suspend fun deleteEntry(id: Long) {
        entries.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun deleteEntriesBetween(startMillis: Long, endMillis: Long) {
        entries.update { list -> list.filterNot { it.timestampMillis in startMillis until endMillis } }
    }
}

class FakeUserPreferencesRepository(initial: UserProfile = UserProfile()) : UserPreferencesRepository {
    val profile = MutableStateFlow(initial)

    override fun observeUserProfile(): Flow<UserProfile> = profile

    override suspend fun saveOnboardingProfile(name: String, dailyGoalMl: Int, unit: WaterUnit, fish: BowlFish) =
        profile.update {
            it.copy(name = name, dailyGoalMl = dailyGoalMl, unit = unit, selectedFish = fish, onboardingCompleted = true)
        }

    override suspend fun updateName(name: String) = profile.update { it.copy(name = name) }
    override suspend fun updateDailyGoal(goalMl: Int) = profile.update { it.copy(dailyGoalMl = goalMl) }
    override suspend fun updateUnit(unit: WaterUnit) = profile.update { it.copy(unit = unit) }
    override suspend fun updateSelectedFish(fish: BowlFish) = profile.update { it.copy(selectedFish = fish) }
    override suspend fun updateTheme(theme: ThemeMode) = profile.update { it.copy(theme = theme) }
    override suspend fun updateHaptics(enabled: Boolean) = profile.update { it.copy(haptics = enabled) }
    override suspend fun updateFishMessages(enabled: Boolean) = profile.update { it.copy(fishMessages = enabled) }
    override suspend fun updateAvatarColor(color: String) = profile.update { it.copy(avatarColor = color) }

    override suspend fun updateAvatarSeed(seed: String) = profile.update { it.copy(avatarSeed = seed) }
}

/** A day boundary the test moves by hand, in UTC so day maths is easy to read. */
class FakeDayBoundaryRepository(day: DayRange) : DayBoundaryRepository {
    val current = MutableStateFlow(day)

    override fun today(): DayRange = current.value
    override fun timeZone(): TimeZone = UTC
    override fun observeToday(): Flow<DayRange> = current

    fun advanceToNextDay() {
        current.update { DayRange(it.endMillis, it.endMillis + DAY_MS) }
    }

    companion object {
        val UTC: TimeZone = TimeZone.getTimeZone("UTC")
        const val DAY_MS = 86_400_000L
        const val HOUR_MS = 3_600_000L

        /** Day number [day] since the epoch, as a UTC range. */
        fun utcDay(day: Long) = DayRange(day * DAY_MS, (day + 1) * DAY_MS)
    }
}
