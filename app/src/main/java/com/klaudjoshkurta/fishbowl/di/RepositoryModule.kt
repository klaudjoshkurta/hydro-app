package com.klaudjoshkurta.fishbowl.di

import com.klaudjoshkurta.fishbowl.data.repository.UserPreferencesRepositoryImpl
import com.klaudjoshkurta.fishbowl.data.repository.WaterRepositoryImpl
import com.klaudjoshkurta.fishbowl.data.system.SystemDayBoundaryRepository
import com.klaudjoshkurta.fishbowl.domain.repository.DayBoundaryRepository
import com.klaudjoshkurta.fishbowl.domain.repository.UserPreferencesRepository
import com.klaudjoshkurta.fishbowl.domain.repository.WaterRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindWaterRepository(impl: WaterRepositoryImpl): WaterRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl,
    ): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindDayBoundaryRepository(
        impl: SystemDayBoundaryRepository,
    ): DayBoundaryRepository
}
