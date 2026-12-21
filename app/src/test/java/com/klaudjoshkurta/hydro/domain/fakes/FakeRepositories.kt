package com.klaudjoshkurta.hydro.domain.fakes

import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.domain.model.DayRange
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.ThemeMode
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterEntry
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.domain.repository.DayBoundaryRepository
import com.klaudjoshkurta.hydro.domain.repository.UserPreferencesRepository
import com.klaudjoshkurta.hydro.domain.repository.WaterRepository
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

    override suspend fun addEntry(amountMl: Int, timestampMillis: Long, container: DrinkContainer?) {
        entries.update { it + WaterEntry(nextId++, amountMl, timestampMillis, container) }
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
    val stickers = mutableMapOf<String, ByteArray>()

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

    override suspend fun saveAvatarSticker(png: ByteArray): String {
        stickers[STICKER_PATH] = png
        profile.update { it.copy(avatarPath = STICKER_PATH) }
        return STICKER_PATH
    }

    override suspend fun clearAvatarSticker() {
        stickers.clear()
        profile.update { it.copy(avatarPath = null) }
    }

    override suspend fun readAvatarSticker(path: String): ByteArray? = stickers[path]

    companion object {
        const val STICKER_PATH = "/files/avatar_sticker.png"
    }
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
