package com.klaudjoshkurta.hydro.domain.usecases

import com.klaudjoshkurta.hydro.domain.fakes.FakeUserPreferencesRepository
import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.domain.model.ThemeMode
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class UserProfileUseCasesTest {

    private val prefs = FakeUserPreferencesRepository()

    @Test
    fun onboardingCompletesTheProfile() = runTest {
        SaveOnboardingProfileUseCase(prefs)(name = "  Alex  ", dailyGoalMl = 2500, unit = WaterUnit.ML, fish = BowlFish.AXOLOTL)

        val profile = prefs.profile.value
        assertTrue(profile.onboardingCompleted)
        assertEquals("Alex", profile.name)
        assertEquals(2500, profile.dailyGoalMl)
        assertEquals(BowlFish.AXOLOTL, profile.selectedFish)
    }

    @Test
    fun onboardingAllowsSkippingTheName() = runTest {
        SaveOnboardingProfileUseCase(prefs)(name = "   ", dailyGoalMl = 2000, unit = WaterUnit.ML, fish = BowlFish.GOLDFISH)

        assertTrue(prefs.profile.value.onboardingCompleted)
        assertEquals("", prefs.profile.value.name)
    }

    @Test
    fun onboardingRejectsAGoalOutOfRange() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                SaveOnboardingProfileUseCase(prefs)("Alex", UserProfile.MAX_DAILY_GOAL_ML + 1, WaterUnit.ML, BowlFish.GOLDFISH)
            }
        }
        assertEquals(false, prefs.profile.value.onboardingCompleted)
    }

    @Test
    fun preferencesAreSaved() = runTest {
        UpdateThemeUseCase(prefs)(ThemeMode.Dark)
        UpdateHapticsUseCase(prefs)(false)
        UpdateFishMessagesUseCase(prefs)(false)
        UpdateSelectedFishUseCase(prefs)(BowlFish.BETTA)
        UpdateAvatarColorUseCase(prefs)("Mint")
        UpdateUserNameUseCase(prefs)(" Sam ")

        val profile = prefs.profile.value
        assertEquals(ThemeMode.Dark, profile.theme)
        assertEquals(false, profile.haptics)
        assertEquals(false, profile.fishMessages)
        assertEquals(BowlFish.BETTA, profile.selectedFish)
        assertEquals("Mint", profile.avatarColor)
        assertEquals("Sam", profile.name)
    }

    @Test
    fun avatarStickerIsSavedLoadedAndCleared() = runTest {
        val png = byteArrayOf(1, 2, 3)

        val path = SaveAvatarStickerUseCase(prefs)(png)
        assertEquals(path, prefs.profile.value.avatarPath)
        assertArrayEquals(png, LoadAvatarStickerUseCase(prefs)(path))

        ClearAvatarStickerUseCase(prefs)()
        assertNull(prefs.profile.value.avatarPath)
        assertNull(LoadAvatarStickerUseCase(prefs)(path))
    }
}
