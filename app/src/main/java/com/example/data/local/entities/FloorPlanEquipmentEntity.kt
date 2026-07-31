package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "floor_plan_equipment")
data class FloorPlanEquipmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val facilityId: String,
    val floorLevel: String, // Floor 1, Floor 2, Basement, Roof
    val equipmentType: String, // Extinguisher, Smoke Detector, Fire Hydrant, Emergency Exit, Alarm Panel, Sprinkler
    val serialNumber: String,
    val xPosPercent: Float, // 0 to 100
    val yPosPercent: Float, // 0 to 100
    val status: String, // Operational, Needs Service, Expired, Hazard Present, Missing
    val lastInspectionDate: Long = System.currentTimeMillis(),
    val nextInspectionDue: Long = System.currentTimeMillis() + 90L * 24 * 60 * 60 * 1000 // 90 days
)
