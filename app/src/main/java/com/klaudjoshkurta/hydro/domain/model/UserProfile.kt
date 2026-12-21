package com.klaudjoshkurta.hydro.domain.model

data class UserProfile(
    val name: String = "",
    val dailyGoalMl: Int = DEFAULT_DAILY_GOAL_ML,
    val unit: WaterUnit = WaterUnit.ML,
    val onboardingCompleted: Boolean = false,
    val selectedFish: BowlFish = BowlFish.GOLDFISH,
    val theme: ThemeMode = ThemeMode.System,
    val haptics: Boolean = true,
    val fishMessages: Boolean = true,
    /** Name of the initials avatar palette entry; the UI maps unknown names to its default. */
    val avatarColor: String = DEFAULT_AVATAR_COLOR,
    /** Absolute path of the saved selfie sticker PNG, or null when the initials avatar is used. */
    val avatarPath: String? = null,
) {
    companion object {
        const val DEFAULT_DAILY_GOAL_ML = 2000
        const val MIN_DAILY_GOAL_ML = 500
        const val MAX_DAILY_GOAL_ML = 10_000
        const val DEFAULT_AVATAR_COLOR = "Lavender"
    }
}
