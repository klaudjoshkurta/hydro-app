package com.klaudjoshkurta.hydro.domain.model

data class WaterEntry(
    val id: Long = 0L,
    val amountMl: Int,
    val timestampMillis: Long
)
