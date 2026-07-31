package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String, // Inspection, Hazard, Maintenance
    val entityId: Long,
    val action: String, // INSERT, UPDATE, DELETE
    val payloadSummary: String,
    val conflictStatus: String, // Clean, Pending Resolution, Resolved
    val clientTimestamp: Long = System.currentTimeMillis()
)
