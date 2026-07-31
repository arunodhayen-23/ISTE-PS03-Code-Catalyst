package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.SyncQueueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncDao {
    @Query("SELECT * FROM sync_queue ORDER BY clientTimestamp ASC")
    fun getSyncQueue(): Flow<List<SyncQueueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueSyncItem(item: SyncQueueEntity): Long

    @Delete
    suspend fun removeSyncItem(item: SyncQueueEntity)

    @Query("DELETE FROM sync_queue")
    suspend fun clearSyncQueue()
}
