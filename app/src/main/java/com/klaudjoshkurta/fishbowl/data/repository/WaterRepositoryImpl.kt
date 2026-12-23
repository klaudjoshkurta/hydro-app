package com.klaudjoshkurta.fishbowl.data.repository

import com.klaudjoshkurta.fishbowl.data.local.WaterEntryDao
import com.klaudjoshkurta.fishbowl.data.mapper.toDomain
import com.klaudjoshkurta.fishbowl.data.mapper.toEntity
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import com.klaudjoshkurta.fishbowl.domain.repository.WaterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class WaterRepositoryImpl @Inject constructor(
    private val dao: WaterEntryDao,
) : WaterRepository {

    override fun observeEntriesBetween(startMillis: Long, endMillis: Long): Flow<List<WaterEntry>> =
        dao.observeEntriesBetween(startMillis, endMillis).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeAllEntries(): Flow<List<WaterEntry>> =
        dao.observeAllEntries().map { list -> list.map { it.toDomain() } }

    override suspend fun addEntry(amountMl: Int, timestampMillis: Long, container: DrinkContainer?, customContainerId: String?) {
        dao.insert(
            WaterEntry(
                amountMl = amountMl,
                timestampMillis = timestampMillis,
                container = container,
                customContainerId = customContainerId,
            ).toEntity()
        )
    }

    override suspend fun updateEntry(entry: WaterEntry) {
        dao.update(entry.toEntity())
    }

    override suspend fun deleteEntry(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun deleteEntriesBetween(startMillis: Long, endMillis: Long) {
        dao.deleteBetween(startMillis, endMillis)
    }
}
