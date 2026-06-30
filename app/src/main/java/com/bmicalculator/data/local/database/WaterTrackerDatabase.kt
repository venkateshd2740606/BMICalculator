package com.bmicalculator.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bmicalculator.data.local.database.dao.BmiLogDao
import com.bmicalculator.data.local.database.entity.BmiLogEntity

@Database(entities = [BmiLogEntity::class], version = 1, exportSchema = false)
abstract class BMICalculatorDatabase : RoomDatabase() {
    abstract fun bmiLogDao(): BmiLogDao
}
