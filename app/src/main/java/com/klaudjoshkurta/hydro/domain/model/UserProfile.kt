package com.klaudjoshkurta.hydro.domain.model

data class UserProfile(
    val name: String = "",
    val dailyGoalMl: Int = DEFAULT_DAILY_GOAL_ML,
    val unit: WaterUnit = WaterUnit.ML,
    val onboardingCompleted: Boolean = false
) {
    companion object {
        const val DEFAULT_DAILY_GOAL_ML = 2000
        const val MIN_DAILY_GOAL_ML = 500
        const val MAX_DAILY_GOAL_ML = 10_000
    }
}
