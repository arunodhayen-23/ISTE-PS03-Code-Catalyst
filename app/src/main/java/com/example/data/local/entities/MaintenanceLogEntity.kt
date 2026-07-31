package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "maintenance_logs")
data class MaintenanceLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipmentSerialNumber: String,
    val equipmentType: String,
    val serviceType: String, // Routine Inspection, Refill, Battery Replacement, Hydrostatic Test, Repair
    val servicedBy: String,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String,
    val nextDueDate: Long
)
