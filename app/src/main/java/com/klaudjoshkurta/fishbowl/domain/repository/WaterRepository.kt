package com.klaudjoshkurta.fishbowl.domain.repository

import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import kotlinx.coroutines.flow.Flow

interface WaterRepository {
    fun observeEntriesBetween(startMillis: Long, endMillis: Long): Flow<List<WaterEntry>>
    fun observeAllEntries(): Flow<List<WaterEntry>>
    suspend fun addEntry(amountMl: Int, timestampMillis: Long, container: DrinkContainer?, customContainerId: String? = null)
    suspend fun updateEntry(entry: WaterEntry)
    suspend fun deleteEntry(id: Long)
    suspend fun deleteEntriesBetween(startMillis: Long, endMillis: Long)
}
