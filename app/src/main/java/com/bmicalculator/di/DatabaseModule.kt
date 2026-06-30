package com.bmicalculator.di

import android.content.Context
import androidx.room.Room
import com.bmicalculator.data.local.database.BMICalculatorDatabase
import com.bmicalculator.data.local.database.dao.BmiLogDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BMICalculatorDatabase =
        Room.databaseBuilder(context, BMICalculatorDatabase::class.java, "bmicalculator.db")
            .fallbackToDestructiveMigration().build()

    @Provides fun provideBmiLogDao(db: BMICalculatorDatabase): BmiLogDao = db.bmiLogDao()
}
