package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "service_jobs")
data class ServiceJobEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobCode: String,
    val customerName: String,
    val residenceLabel: String,
    val customerAddress: String,
    val applianceCategory: ApplianceCategory,
    val applianceBrandModel: String,
    val issueSummary: String,
    val scheduledWindow: String,
    val status: JobStatus,
    val technicianName: String,
    val technicianTitle: String,
    val etaMinutes: Int,
    val routeProgress: Float,
    val diagnosticFee: Double,
    val laborFee: Double,
    val partsTotal: Double,
    val paymentStatus: PaymentStatus,
    val paymentMethod: PaymentMethod? = null,
    val customerRating: Int = 0,
    val technicianNotes: String = "",
    val syncPending: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val totalAmount: Double
        get() = diagnosticFee + laborFee + partsTotal
}

@Entity(
    tableName = "checklist_items",
    foreignKeys = [
        ForeignKey(
            entity = ServiceJobEntity::class,
            parentColumns = ["id"],
            childColumns = ["jobId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("jobId")]
)
data class ChecklistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: Long,
    val stepOrder: Int,
    val title: String,
    val specification: String,
    val isCompleted: Boolean = false,
    val measuredReading: String = "",
    val updatedOffline: Boolean = false
)

@Entity(tableName = "parts_inventory")
data class PartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sku: String,
    val partName: String,
    val category: ApplianceCategory,
    val unitPrice: Double,
    val stockQty: Int,
    val minThreshold: Int
)

@Entity(
    tableName = "job_part_usages",
    foreignKeys = [
        ForeignKey(
            entity = ServiceJobEntity::class,
            parentColumns = ["id"],
            childColumns = ["jobId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("jobId")]
)
data class JobPartUsageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: Long,
    val partId: Long,
    val sku: String,
    val partName: String,
    val quantity: Int,
    val unitPrice: Double,
    val addedOffline: Boolean = false
)

@Entity(tableName = "sync_events")
data class SyncEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: Long,
    val jobCode: String,
    val actionSummary: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFlushed: Boolean = false
)
