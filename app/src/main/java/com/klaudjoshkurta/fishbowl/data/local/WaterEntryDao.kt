package com.klaudjoshkurta.fishbowl.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterEntryDao {
    @Query(
        """
        SELECT * FROM water_entries
        WHERE timestamp_millis >= :startMillis AND timestamp_millis < :endMillis
        ORDER BY timestamp_millis DESC
        """
    )
    fun observeEntriesBetween(startMillis: Long, endMillis: Long): Flow<List<WaterEntryEntity>>

    @Query("SELECT * FROM water_entries ORDER BY timestamp_millis DESC")
    fun observeAllEntries(): Flow<List<WaterEntryEntity>>

    // Insertion order survives edits to the amount or time. Manual amounts don't select a container.
    @Query("SELECT container FROM water_entries WHERE container IS NOT NULL ORDER BY id DESC LIMIT 1")
    fun observeLastContainer(): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WaterEntryEntity)

    @Update
    suspend fun update(entry: WaterEntryEntity)

    @Query("DELETE FROM water_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query(
        """
        DELETE FROM water_entries
        WHERE timestamp_millis >= :startMillis AND timestamp_millis < :endMillis
        """
    )
    suspend fun deleteBetween(startMillis: Long, endMillis: Long)
}
