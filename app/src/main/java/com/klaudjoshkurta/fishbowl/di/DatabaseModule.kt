package com.klaudjoshkurta.fishbowl.di

import android.content.Context
import androidx.room.Room
import com.klaudjoshkurta.fishbowl.data.local.AppDatabase
import com.klaudjoshkurta.fishbowl.data.local.WaterEntryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "water_tracker.db",
        )
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideWaterEntryDao(database: AppDatabase): WaterEntryDao =
        database.waterEntryDao()
}