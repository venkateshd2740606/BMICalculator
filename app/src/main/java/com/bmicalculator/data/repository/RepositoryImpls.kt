package com.bmicalculator.data.repository

import com.bmicalculator.data.local.PreferencesDataStore
import com.bmicalculator.data.local.database.dao.BmiLogDao
import com.bmicalculator.data.local.database.entity.BmiLogEntity
import com.bmicalculator.domain.model.ActivityLevel
import com.bmicalculator.domain.model.BmiCategory
import com.bmicalculator.domain.model.BmiLog
import com.bmicalculator.domain.model.Gender
import com.bmicalculator.domain.model.UserPreferences
import com.bmicalculator.domain.repository.BmiLogRepository
import com.bmicalculator.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BmiLogRepositoryImpl @Inject constructor(private val dao: BmiLogDao) : BmiLogRepository {
    override fun observeLogs(): Flow<List<BmiLog>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun saveLog(log: BmiLog): Long = dao.insert(log.toEntity())
    override suspend fun deleteLog(id: Long) = dao.delete(id)
}

@Singleton
class PreferencesRepositoryImpl @Inject constructor(private val dataStore: PreferencesDataStore) : PreferencesRepository {
    override fun getUserPreferences(): Flow<UserPreferences> = dataStore.preferencesFlow
    override suspend fun updatePreferences(transform: (UserPreferences) -> UserPreferences) = dataStore.update(transform)
}

private fun BmiLogEntity.toDomain() = BmiLog(
    id, heightCm, weightKg, age,
    Gender.valueOf(gender), ActivityLevel.valueOf(activityLevel),
    bmi, BmiCategory.valueOf(category), timestamp
)
private fun BmiLog.toEntity() = BmiLogEntity(
    id, heightCm, weightKg, age, gender.name, activityLevel.name, bmi, category.name, timestamp
)
