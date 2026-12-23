package com.klaudjoshkurta.fishbowl.domain.model

/** A local calendar day as `[startMillis, endMillis)`. */
data class DayRange(val startMillis: Long, val endMillis: Long) {
    operator fun contains(millis: Long): Boolean = millis in startMillis until endMillis
}
