package com.klaudjoshkurta.fishbowl.domain.model

data class WaterEntry(
    val id: Long = 0L,
    val amountMl: Int,
    val timestampMillis: Long,
    /** Both container fields are null for a manually entered amount. */
    val container: DrinkContainer? = null,
    val customContainerId: String? = null,
)
