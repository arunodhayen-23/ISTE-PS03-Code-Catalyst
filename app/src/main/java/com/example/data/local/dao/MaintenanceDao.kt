package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.MaintenanceLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM maintenance_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<MaintenanceLogEntity>>

    @Query("SELECT * FROM maintenance_logs WHERE equipmentSerialNumber = :serialNumber ORDER BY timestamp DESC")
    fun getLogsBySerial(serialNumber: String): Flow<List<MaintenanceLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: MaintenanceLogEntity): Long
}
