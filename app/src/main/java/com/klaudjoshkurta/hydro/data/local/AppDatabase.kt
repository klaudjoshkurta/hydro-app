package com.klaudjoshkurta.hydro.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [WaterEntryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun waterEntryDao(): WaterEntryDao
}