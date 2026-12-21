package com.klaudjoshkurta.hydro.di

import com.klaudjoshkurta.hydro.data.repository.UserPreferencesRepositoryImpl
import com.klaudjoshkurta.hydro.data.repository.WaterRepositoryImpl
import com.klaudjoshkurta.hydro.data.system.SystemDayBoundaryRepository
import com.klaudjoshkurta.hydro.domain.repository.DayBoundaryRepository
import com.klaudjoshkurta.hydro.domain.repository.UserPreferencesRepository
import com.klaudjoshkurta.hydro.domain.repository.WaterRepository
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
