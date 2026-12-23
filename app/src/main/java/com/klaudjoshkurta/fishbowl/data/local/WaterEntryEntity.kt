package com.klaudjoshkurta.fishbowl.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "water_entries",
    indices = [Index(value = ["timestamp_millis"])],
)
data class WaterEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "amount_ml")
    val amountMl: Int,
    @ColumnInfo(name = "timestamp_millis")
    val timestampMillis: Long,
    /** [com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer] name, photo:<id>, or null for a custom amount. */
    @ColumnInfo(name = "container")
    val container: String? = null,
)
