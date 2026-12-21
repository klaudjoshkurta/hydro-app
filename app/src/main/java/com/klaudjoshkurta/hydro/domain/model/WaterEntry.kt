package com.klaudjoshkurta.hydro.domain.model

data class WaterEntry(
    val id: Long = 0L,
    val amountMl: Int,
    val timestampMillis: Long,
    /** The container that was tapped, or null for a custom amount. */
    val container: DrinkContainer? = null,
)
