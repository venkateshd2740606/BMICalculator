package com.bmicalculator.di

import com.bmicalculator.data.repository.BmiLogRepositoryImpl
import com.bmicalculator.data.repository.PreferencesRepositoryImpl
import com.bmicalculator.domain.repository.BmiLogRepository
import com.bmicalculator.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindBmiLogRepository(impl: BmiLogRepositoryImpl): BmiLogRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
