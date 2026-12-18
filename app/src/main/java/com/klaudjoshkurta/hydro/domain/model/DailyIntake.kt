package com.klaudjoshkurta.hydro.domain.model

data class DailyIntake(
    val totalMl: Int,
    val goalMl: Int,
    val entries: List<WaterEntry>
) {
    val progress: Float
        get() = if (goalMl <= 0) 0f else (totalMl.toFloat() / goalMl).coerceIn(0f, 1f)

    val remainingMl: Int
        get() = (goalMl - totalMl).coerceAtLeast(0)

    val isGoalReached: Boolean
        get() = goalMl > 0 && totalMl >= goalMl
}
