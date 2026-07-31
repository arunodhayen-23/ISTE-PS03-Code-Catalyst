package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.NotificationAlertEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notification_alerts ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationAlertEntity): Long

    @Query("UPDATE notification_alerts SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("DELETE FROM notification_alerts")
    suspend fun clearAll()
}
