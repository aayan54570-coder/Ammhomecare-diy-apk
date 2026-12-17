package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.ChecklistItemEntity
import com.example.data.model.JobPartUsageEntity
import com.example.data.model.PartItemEntity
import com.example.data.model.ServiceJobEntity
import com.example.data.model.SyncEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceDao {

    @Query("SELECT * FROM service_jobs ORDER BY updatedAt DESC")
    fun observeAllJobs(): Flow<List<ServiceJobEntity>>

    @Query("SELECT * FROM service_jobs WHERE id = :jobId")
    fun observeJobById(jobId: Long): Flow<ServiceJobEntity?>

    @Query("SELECT * FROM service_jobs WHERE id = :jobId")
    suspend fun getJobById(jobId: Long): ServiceJobEntity?

    @Query("SELECT COUNT(*) FROM service_jobs")
    suspend fun getJobCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: ServiceJobEntity): Long

    @Update
    suspend fun updateJob(job: ServiceJobEntity)

    @Query("SELECT * FROM checklist_items WHERE jobId = :jobId ORDER BY stepOrder ASC")
    fun observeChecklistForJob(jobId: Long): Flow<List<ChecklistItemEntity>>

    @Query("SELECT * FROM checklist_items WHERE jobId = :jobId ORDER BY stepOrder ASC")
    suspend fun getChecklistForJob(jobId: Long): List<ChecklistItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklistItems(items: List<ChecklistItemEntity>)

    @Update
    suspend fun updateChecklistItem(item: ChecklistItemEntity)

    @Query("SELECT * FROM parts_inventory ORDER BY partName ASC")
    fun observePartsInventory(): Flow<List<PartItemEntity>>

    @Query("SELECT * FROM parts_inventory WHERE id = :partId")
    suspend fun getPartById(partId: Long): PartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParts(parts: List<PartItemEntity>)

    @Update
    suspend fun updatePart(part: PartItemEntity)

    @Query("SELECT * FROM job_part_usages WHERE jobId = :jobId ORDER BY id DESC")
    fun observePartUsagesForJob(jobId: Long): Flow<List<JobPartUsageEntity>>

    @Query("SELECT * FROM job_part_usages WHERE jobId = :jobId")
    suspend fun getPartUsagesForJob(jobId: Long): List<JobPartUsageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartUsage(usage: JobPartUsageEntity): Long

    @Query("SELECT * FROM sync_events WHERE isFlushed = 0 ORDER BY timestamp DESC")
    fun observePendingSyncEvents(): Flow<List<SyncEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncEvent(event: SyncEventEntity)

    @Query("UPDATE sync_events SET isFlushed = 1 WHERE isFlushed = 0")
    suspend fun markAllSyncEventsFlushed()

    @Query("UPDATE service_jobs SET syncPending = 0 WHERE syncPending = 1")
    suspend fun clearAllJobSyncPending()

    @Query("UPDATE checklist_items SET updatedOffline = 0 WHERE updatedOffline = 1")
    suspend fun clearAllChecklistOfflineFlags()

    @Query("UPDATE job_part_usages SET addedOffline = 0 WHERE addedOffline = 1")
    suspend fun clearAllPartUsageOfflineFlags()

    @Transaction
    suspend fun flushOfflineQueue() {
        markAllSyncEventsFlushed()
        clearAllJobSyncPending()
        clearAllChecklistOfflineFlags()
        clearAllPartUsageOfflineFlags()
    }
}
