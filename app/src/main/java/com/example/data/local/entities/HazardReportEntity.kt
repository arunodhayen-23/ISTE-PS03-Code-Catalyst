package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hazard_reports")
data class HazardReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inspectionId: Long? = null,
    val facilityName: String,
    val floorLevel: String,
    val title: String,
    val description: String,
    val severity: String, // Critical, High, Medium, Low
    val status: String, // Open, Escalated, In Progress, Resolved
    val reportedBy: String,
    val timestamp: Long = System.currentTimeMillis(),
    val actionRequired: String,
    val isSynced: Boolean = false
)
