package com.klaudjoshkurta.fishbowl.data.mapper

import com.klaudjoshkurta.fishbowl.data.local.WaterEntryEntity
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry

fun WaterEntryEntity.toDomain(): WaterEntry = WaterEntry(
    id = id,
    amountMl = amountMl,
    timestampMillis = timestampMillis,
    customContainerId = container?.takeIf { it.startsWith("photo:") }?.removePrefix("photo:"),
    container = container?.let { name -> DrinkContainer.entries.firstOrNull { it.name == name } },
)

fun WaterEntry.toEntity(): WaterEntryEntity = WaterEntryEntity(
    id = id,
    amountMl = amountMl,
    timestampMillis = timestampMillis,
    container = container?.name ?: customContainerId?.let { "photo:$it" },
)
