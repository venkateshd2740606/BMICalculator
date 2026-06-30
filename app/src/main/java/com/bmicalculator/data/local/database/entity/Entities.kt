package com.bmicalculator.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bmi_logs")
data class BmiLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val heightCm: Double,
    val weightKg: Double,
    val age: Int,
    val gender: String,
    val activityLevel: String,
    val bmi: Double,
    val category: String,
    val timestamp: Long
)
