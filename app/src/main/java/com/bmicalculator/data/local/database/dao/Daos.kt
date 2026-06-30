package com.bmicalculator.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bmicalculator.data.local.database.entity.BmiLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BmiLogDao {
    @Query("SELECT * FROM bmi_logs ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<BmiLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BmiLogEntity): Long

    @Query("DELETE FROM bmi_logs WHERE id = :id")
    suspend fun delete(id: Long)
}
