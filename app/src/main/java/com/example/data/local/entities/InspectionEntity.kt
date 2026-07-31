package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inspections")
data class InspectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val facilityName: String,
    val buildingName: String,
    val floorLevel: String,
    val inspectorName: String,
    val inspectorRole: String,
    val complianceScore: Int,
    val status: String, // Draft, Completed, Pending Sync, Synced, Escalated
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String,
    val hazardCount: Int,
    val pdfExportPath: String? = null,
    val isSynced: Boolean = false
)
