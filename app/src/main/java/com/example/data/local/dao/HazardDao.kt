package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.HazardReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HazardDao {
    @Query("SELECT * FROM hazard_reports ORDER BY timestamp DESC")
    fun getAllHazards(): Flow<List<HazardReportEntity>>

    @Query("SELECT * FROM hazard_reports WHERE severity = :severity ORDER BY timestamp DESC")
    fun getHazardsBySeverity(severity: String): Flow<List<HazardReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHazard(hazard: HazardReportEntity): Long

    @Update
    suspend fun updateHazard(hazard: HazardReportEntity)

    @Delete
    suspend fun deleteHazard(hazard: HazardReportEntity)
}
