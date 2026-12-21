package com.klaudjoshkurta.hydro.data.mapper

import com.klaudjoshkurta.hydro.data.local.WaterEntryEntity
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.WaterEntry

fun WaterEntryEntity.toDomain(): WaterEntry = WaterEntry(
    id = id,
    amountMl = amountMl,
    timestampMillis = timestampMillis,
    container = container?.let { name -> DrinkContainer.entries.firstOrNull { it.name == name } },
)

fun WaterEntry.toEntity(): WaterEntryEntity = WaterEntryEntity(
    id = id,
    amountMl = amountMl,
    timestampMillis = timestampMillis,
    container = container?.name,
)
