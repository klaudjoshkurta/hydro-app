package com.klaudjoshkurta.hydro.domain.repository

import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.domain.model.ThemeMode
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    fun observeUserProfile(): Flow<UserProfile>
    suspend fun saveOnboardingProfile(name: String, dailyGoalMl: Int, unit: WaterUnit, fish: BowlFish)
    suspend fun updateName(name: String)
    suspend fun updateDailyGoal(goalMl: Int)
    suspend fun updateUnit(unit: WaterUnit)
    suspend fun updateSelectedFish(fish: BowlFish)
    suspend fun updateTheme(theme: ThemeMode)
    suspend fun updateHaptics(enabled: Boolean)
    suspend fun updateFishMessages(enabled: Boolean)
    suspend fun updateAvatarColor(color: String)

    /** Saves the sticker PNG, records its path, and returns it. Replaces any previous sticker. */
    suspend fun saveAvatarSticker(png: ByteArray): String

    /** Deletes the saved sticker file and clears its path. */
    suspend fun clearAvatarSticker()

    /** Reads the sticker PNG at [path], or null when it is missing. */
    suspend fun readAvatarSticker(path: String): ByteArray?
}
