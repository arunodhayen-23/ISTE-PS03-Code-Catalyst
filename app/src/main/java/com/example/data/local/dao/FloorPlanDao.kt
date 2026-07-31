package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.FloorPlanEquipmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FloorPlanDao {
    @Query("SELECT * FROM floor_plan_equipment WHERE floorLevel = :floorLevel ORDER BY id ASC")
    fun getEquipmentForFloor(floorLevel: String): Flow<List<FloorPlanEquipmentEntity>>

    @Query("SELECT * FROM floor_plan_equipment ORDER BY id ASC")
    fun getAllEquipment(): Flow<List<FloorPlanEquipmentEntity>>

    @Query("SELECT * FROM floor_plan_equipment WHERE serialNumber = :serialNumber LIMIT 1")
    suspend fun getEquipmentBySerial(serialNumber: String): FloorPlanEquipmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipment(equipment: FloorPlanEquipmentEntity): Long

    @Update
    suspend fun updateEquipment(equipment: FloorPlanEquipmentEntity)

    @Delete
    suspend fun deleteEquipment(equipment: FloorPlanEquipmentEntity)
}
