package com.klaudjoshkurta.hydro.data.repository

import com.klaudjoshkurta.hydro.data.local.WaterEntryDao
import com.klaudjoshkurta.hydro.data.local.WaterEntryEntity
import com.klaudjoshkurta.hydro.data.mapper.toDomain
import com.klaudjoshkurta.hydro.domain.model.WaterEntry
import com.klaudjoshkurta.hydro.domain.repository.WaterRepository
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

    override suspend fun addEntry(amountMl: Int, timestampMillis: Long) {
        dao.insert(
            WaterEntryEntity(
                amountMl = amountMl,
                timestampMillis = timestampMillis,
            )
        )
    }

    override suspend fun deleteEntry(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun deleteEntriesBetween(startMillis: Long, endMillis: Long) {
        dao.deleteBetween(startMillis, endMillis)
    }
}