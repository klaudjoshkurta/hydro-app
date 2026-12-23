package com.klaudjoshkurta.fishbowl.ui.history

import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer

/** A logged drink as History shows it. [id] is the Room row id, or 0 for preview data. */
internal data class IntakeEntry(
    val amountMl: Int,
    val container: DrinkContainer?,
    val timeMillis: Long = System.currentTimeMillis(),
    val id: Long = 0L,
    val customContainerId: String? = null,
)
