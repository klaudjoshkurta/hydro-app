package com.klaudjoshkurta.fishbowl.domain.model

data class DailyIntake(
    val totalMl: Int,
    val goalMl: Int,
    val entries: List<WaterEntry>,
    /** Start of the local day these entries belong to. */
    val dayStartMillis: Long = 0L,
) {
    val progress: Float
        get() = if (goalMl <= 0) 0f else (totalMl.toFloat() / goalMl).coerceIn(0f, 1f)

    val remainingMl: Int
        get() = (goalMl - totalMl).coerceAtLeast(0)

    val isGoalReached: Boolean
        get() = goalMl > 0 && totalMl >= goalMl
}
