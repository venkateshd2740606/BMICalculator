package com.bmicalculator.domain.repository

import com.bmicalculator.domain.model.BmiLog
import com.bmicalculator.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface BmiLogRepository {
    fun observeLogs(): Flow<List<BmiLog>>
    suspend fun saveLog(log: BmiLog): Long
    suspend fun deleteLog(id: Long)
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<UserPreferences>
    suspend fun updatePreferences(transform: (UserPreferences) -> UserPreferences)
}
