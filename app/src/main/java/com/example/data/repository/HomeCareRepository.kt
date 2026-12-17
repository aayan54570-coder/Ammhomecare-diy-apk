package com.example.data.repository

import com.example.data.local.ServiceDao
import com.example.data.model.ApplianceCategory
import com.example.data.model.ApplianceChecklistCatalog
import com.example.data.model.ChecklistItemEntity
import com.example.data.model.JobPartUsageEntity
import com.example.data.model.JobStatus
import com.example.data.model.PartItemEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.ServiceJobEntity
import com.example.data.model.SyncEventEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

class HomeCareRepository(private val dao: ServiceDao) {

    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    val allJobs: Flow<List<ServiceJobEntity>> = dao.observeAllJobs()
    val partsInventory: Flow<List<PartItemEntity>> = dao.observePartsInventory()
    val pendingSyncEvents: Flow<List<SyncEventEntity>> = dao.observePendingSyncEvents()

    fun observeJob(jobId: Long): Flow<ServiceJobEntity?> = dao.observeJobById(jobId)

    fun observeChecklist(jobId: Long): Flow<List<ChecklistItemEntity>> =
        dao.observeChecklistForJob(jobId)

    fun observeJobPartUsages(jobId: Long): Flow<List<JobPartUsageEntity>> =
        dao.observePartUsagesForJob(jobId)

    suspend fun setOfflineMode(offline: Boolean) {
        _isOfflineMode.value = offline
        if (!offline) {
            dao.flushOfflineQueue()
        }
    }

    suspend fun syncOfflineQueueNow() {
        dao.flushOfflineQueue()
    }

    suspend fun seedInitialDataIfEmpty() {
        if (dao.getJobCount() > 0) return

        val parts = listOf(
            PartItemEntity(
                sku = "AC-R32-GAS",
                partName = "R32 / R410A Refrigerant Full Charge",
                category = ApplianceCategory.AC_REPAIR,
                unitPrice = 1850.0,
                stockQty = 7,
                minThreshold = 2
            ),
            PartItemEntity(
                sku = "AC-CAP-45",
                partName = "Inverter Outdoor Dual Capacitor & Relay",
                category = ApplianceCategory.AC_REPAIR,
                unitPrice = 1450.0,
                stockQty = 5,
                minThreshold = 2
            ),
            PartItemEntity(
                sku = "AC-DRN-KIT",
                partName = "Copper Flare Nut & Drain Hose Assembly",
                category = ApplianceCategory.AC_REPAIR,
                unitPrice = 490.0,
                stockQty = 10,
                minThreshold = 3
            ),
            PartItemEntity(
                sku = "FR-RLY-220",
                partName = "Fridge Compressor Relay & Overload Kit",
                category = ApplianceCategory.FRIDGE_REPAIR,
                unitPrice = 1150.0,
                stockQty = 6,
                minThreshold = 2
            ),
            PartItemEntity(
                sku = "FR-BIM-08",
                partName = "Defrost Bimetal Thermostat & Sensor",
                category = ApplianceCategory.FRIDGE_REPAIR,
                unitPrice = 680.0,
                stockQty = 8,
                minThreshold = 3
            ),
            PartItemEntity(
                sku = "FR-GSK-PRO",
                partName = "Magnetic Refrigerator Door Gasket",
                category = ApplianceCategory.FRIDGE_REPAIR,
                unitPrice = 1490.0,
                stockQty = 2,
                minThreshold = 2
            ),
            PartItemEntity(
                sku = "WM-DRN-PMP",
                partName = "Front-Load Drain Pump Motor",
                category = ApplianceCategory.WASHING_MACHINE,
                unitPrice = 1350.0,
                stockQty = 5,
                minThreshold = 2
            ),
            PartItemEntity(
                sku = "WM-INL-VLV",
                partName = "Dual Water Inlet Solenoid Valve",
                category = ApplianceCategory.WASHING_MACHINE,
                unitPrice = 790.0,
                stockQty = 6,
                minThreshold = 2
            ),
            PartItemEntity(
                sku = "WM-SHK-PR",
                partName = "Heavy-Duty Drum Shock Absorber Pair",
                category = ApplianceCategory.WASHING_MACHINE,
                unitPrice = 1250.0,
                stockQty = 2,
                minThreshold = 3
            ),
            PartItemEntity(
                sku = "RO-KIT-40",
                partName = "Sediment + Carbon + RO Membrane Kit",
                category = ApplianceCategory.WATER_PURIFIER,
                unitPrice = 1650.0,
                stockQty = 4,
                minThreshold = 2
            )
        )
        dao.insertParts(parts)

        val now = System.currentTimeMillis()

        // Job 1: Live En Route AC Service & Gas Refill
        val job1Id = dao.insertJob(
            ServiceJobEntity(
                jobCode = "AAM-4092",
                customerName = "Aarav Mehta",
                residenceLabel = "The Camellias • PH 4B",
                customerAddress = "DLF Golf Links, Sector 42, Gurugram",
                applianceCategory = ApplianceCategory.AC_REPAIR,
                applianceBrandModel = "Daikin Split Inverter 1.5T",
                issueSummary = "Foam-Jet AC Deep Service + cooling drop check in master bedroom.",
                scheduledWindow = "Today • 1:30 PM – 3:00 PM",
                status = JobStatus.EN_ROUTE,
                technicianName = "Rohan Kulkarni",
                technicianTitle = "Senior HVAC & Appliance Specialist",
                etaMinutes = 8,
                routeProgress = 0.72f,
                diagnosticFee = 599.0,
                laborFee = 0.0,
                partsTotal = 0.0,
                paymentStatus = PaymentStatus.PENDING,
                technicianNotes = "Carrying foam-jet pump, R32 manifold & drain pressure kit in Van #04.",
                createdAt = now - 3600_000L,
                updatedAt = now - 120_000L
            )
        )
        insertTemplateChecklist(job1Id, ApplianceCategory.AC_REPAIR, completedCount = 0)

        // Job 2: Active In-Progress Washing Machine Repair
        val job2Id = dao.insertJob(
            ServiceJobEntity(
                jobCode = "AAM-4087",
                customerName = "Meera Kapoor",
                residenceLabel = "Worli Sea Face • Villa 12",
                customerAddress = "Khan Abdul Gaffar Khan Rd, Mumbai",
                applianceCategory = ApplianceCategory.WASHING_MACHINE,
                applianceBrandModel = "LG Front Load Direct Drive",
                issueSummary = "OE Drain error during spin cycle & drum descaling service.",
                scheduledWindow = "Today • 11:00 AM – 12:30 PM",
                status = JobStatus.IN_PROGRESS,
                technicianName = "Rohan Kulkarni",
                technicianTitle = "Senior HVAC & Appliance Specialist",
                etaMinutes = 0,
                routeProgress = 1.0f,
                diagnosticFee = 499.0,
                laborFee = 650.0,
                partsTotal = 1350.0,
                paymentStatus = PaymentStatus.PENDING,
                technicianNotes = "Replaced clogged drain pump motor; running 1200 RPM spin test.",
                createdAt = now - 10_800_000L,
                updatedAt = now - 600_000L
            )
        )
        insertTemplateChecklist(job2Id, ApplianceCategory.WASHING_MACHINE, completedCount = 3)
        dao.insertPartUsage(
            JobPartUsageEntity(
                jobId = job2Id,
                partId = 7L,
                sku = "WM-DRN-PMP",
                partName = "Front-Load Drain Pump Motor",
                quantity = 1,
                unitPrice = 1350.0
            )
        )

        // Job 3: Completed Fridge Repair & Invoice Ready
        val job3Id = dao.insertJob(
            ServiceJobEntity(
                jobCode = "AAM-4064",
                customerName = "Aarav Mehta",
                residenceLabel = "The Camellias • PH 4B",
                customerAddress = "DLF Golf Links, Sector 42, Gurugram",
                applianceCategory = ApplianceCategory.FRIDGE_REPAIR,
                applianceBrandModel = "Samsung Convertible Frost-Free",
                issueSummary = "Lower compartment not cooling + compressor relay & defrost inspection.",
                scheduledWindow = "Yesterday • 2:00 PM",
                status = JobStatus.COMPLETED,
                technicianName = "Rohan Kulkarni",
                technicianTitle = "Senior HVAC & Appliance Specialist",
                etaMinutes = 0,
                routeProgress = 1.0f,
                diagnosticFee = 499.0,
                laborFee = 650.0,
                partsTotal = 1150.0,
                paymentStatus = PaymentStatus.INVOICE_READY,
                technicianNotes = "Installed new relay & overload kit; fresh zone holding 3°C.",
                createdAt = now - 86_400_000L,
                updatedAt = now - 43_200_000L
            )
        )
        insertTemplateChecklist(job3Id, ApplianceCategory.FRIDGE_REPAIR, completedCount = 5)
        dao.insertPartUsage(
            JobPartUsageEntity(
                jobId = job3Id,
                partId = 4L,
                sku = "FR-RLY-220",
                partName = "Fridge Compressor Relay & Overload Kit",
                quantity = 1,
                unitPrice = 1150.0
            )
        )

        // Job 4: Paid historical AC Gas Refill record
        val job4Id = dao.insertJob(
            ServiceJobEntity(
                jobCode = "AAM-3998",
                customerName = "Aarav Mehta",
                residenceLabel = "The Camellias • PH 4B",
                customerAddress = "DLF Golf Links, Sector 42, Gurugram",
                applianceCategory = ApplianceCategory.AC_REPAIR,
                applianceBrandModel = "LG Dual Inverter 1.5T",
                issueSummary = "AC Gas Refill (R32) & outdoor condenser coil cleaning.",
                scheduledWindow = "Dec 04 • 10:00 AM",
                status = JobStatus.COMPLETED,
                technicianName = "Rohan Kulkarni",
                technicianTitle = "Senior HVAC & Appliance Specialist",
                etaMinutes = 0,
                routeProgress = 1.0f,
                diagnosticFee = 599.0,
                laborFee = 650.0,
                partsTotal = 1850.0,
                paymentStatus = PaymentStatus.PAID,
                paymentMethod = PaymentMethod.GOOGLE_PAY,
                customerRating = 5,
                technicianNotes = "Suction steady at 124 PSI; 14°C grill temperature drop.",
                createdAt = now - 900_000_000L,
                updatedAt = now - 860_000_000L
            )
        )
        insertTemplateChecklist(job4Id, ApplianceCategory.AC_REPAIR, completedCount = 5)
    }

    private suspend fun insertTemplateChecklist(
        jobId: Long,
        category: ApplianceCategory,
        completedCount: Int
    ) {
        val templates = ApplianceChecklistCatalog.templatesFor(category)
        val entities = templates.mapIndexed { index, item ->
            ChecklistItemEntity(
                jobId = jobId,
                stepOrder = index + 1,
                title = item.title,
                specification = item.specification,
                isCompleted = index < completedCount,
                measuredReading = if (index < completedCount) item.defaultReading else ""
            )
        }
        dao.insertChecklistItems(entities)
    }

    suspend fun createCustomerBooking(
        category: ApplianceCategory,
        brandModel: String,
        issueSummary: String,
        scheduledWindow: String,
        residenceLabel: String,
        customerAddress: String,
        selectedServicePrice: Double
    ): Long {
        val codeNum = Random.nextInt(4100, 4999)
        val now = System.currentTimeMillis()
        val jobId = dao.insertJob(
            ServiceJobEntity(
                jobCode = "AAM-$codeNum",
                customerName = "Aarav Mehta",
                residenceLabel = residenceLabel,
                customerAddress = customerAddress,
                applianceCategory = category,
                applianceBrandModel = brandModel,
                issueSummary = issueSummary,
                scheduledWindow = scheduledWindow,
                status = JobStatus.ASSIGNED,
                technicianName = "Rohan Kulkarni",
                technicianTitle = "Senior HVAC & Appliance Specialist",
                etaMinutes = 18,
                routeProgress = 0.18f,
                diagnosticFee = selectedServicePrice,
                laborFee = 0.0,
                partsTotal = 0.0,
                paymentStatus = PaymentStatus.PENDING,
                createdAt = now,
                updatedAt = now
            )
        )
        insertTemplateChecklist(jobId, category, completedCount = 0)
        return jobId
    }

    suspend fun advanceJobStatus(jobId: Long) {
        val job = dao.getJobById(jobId) ?: return
        val next = job.status.nextStatus() ?: return
        val isOffline = _isOfflineMode.value
        val newEta = when (next) {
            JobStatus.BOOKED -> 30
            JobStatus.ASSIGNED -> 24
            JobStatus.EN_ROUTE -> 12
            JobStatus.ON_SITE, JobStatus.DIAGNOSING, JobStatus.IN_PROGRESS, JobStatus.COMPLETED -> 0
        }
        val newProgress = when (next) {
            JobStatus.BOOKED -> 0.05f
            JobStatus.ASSIGNED -> 0.18f
            JobStatus.EN_ROUTE -> 0.52f
            JobStatus.ON_SITE, JobStatus.DIAGNOSING, JobStatus.IN_PROGRESS, JobStatus.COMPLETED -> 1.0f
        }
        val newLabor = if (next == JobStatus.COMPLETED && job.laborFee == 0.0) 450.0 else job.laborFee
        val newPayStatus = if (next == JobStatus.COMPLETED && job.paymentStatus == PaymentStatus.PENDING) {
            PaymentStatus.INVOICE_READY
        } else {
            job.paymentStatus
        }

        dao.updateJob(
            job.copy(
                status = next,
                etaMinutes = newEta,
                routeProgress = newProgress,
                laborFee = newLabor,
                paymentStatus = newPayStatus,
                syncPending = job.syncPending || isOffline,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (isOffline) {
            dao.insertSyncEvent(
                SyncEventEntity(
                    jobId = jobId,
                    jobCode = job.jobCode,
                    actionSummary = "Status updated to ${next.label}"
                )
            )
        }
    }

    suspend fun updateRouteTelemetry(jobId: Long, progress: Float) {
        val job = dao.getJobById(jobId) ?: return
        val clamped = progress.coerceIn(0.05f, 1.0f)
        val eta = ((1.0f - clamped) * 24f).toInt().coerceAtLeast(1)
        val isOffline = _isOfflineMode.value
        val nextStatus = if (clamped >= 0.99f && job.status == JobStatus.EN_ROUTE) {
            JobStatus.ON_SITE
        } else {
            job.status
        }
        dao.updateJob(
            job.copy(
                routeProgress = clamped,
                etaMinutes = if (nextStatus == JobStatus.ON_SITE) 0 else eta,
                status = nextStatus,
                syncPending = job.syncPending || isOffline,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (isOffline) {
            dao.insertSyncEvent(
                SyncEventEntity(
                    jobId = jobId,
                    jobCode = job.jobCode,
                    actionSummary = "Telemetry updated (${(clamped * 100).toInt()}%)"
                )
            )
        }
    }

    suspend fun toggleChecklistItem(item: ChecklistItemEntity, readingInput: String) {
        val isOffline = _isOfflineMode.value
        val updated = item.copy(
            isCompleted = !item.isCompleted,
            measuredReading = readingInput.ifBlank { item.measuredReading },
            updatedOffline = item.updatedOffline || isOffline
        )
        dao.updateChecklistItem(updated)

        val job = dao.getJobById(item.jobId) ?: return
        val updatedNotes = if (updated.isCompleted && updated.measuredReading.isNotBlank()) {
            "${updated.title}: ${updated.measuredReading}"
        } else {
            job.technicianNotes
        }
        dao.updateJob(
            job.copy(
                technicianNotes = updatedNotes,
                syncPending = job.syncPending || isOffline,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (isOffline) {
            dao.insertSyncEvent(
                SyncEventEntity(
                    jobId = job.id,
                    jobCode = job.jobCode,
                    actionSummary = "Checklist: ${item.title}"
                )
            )
        }
    }

    suspend fun allocatePartToJob(jobId: Long, part: PartItemEntity, quantity: Int = 1) {
        if (part.stockQty < quantity) return
        val job = dao.getJobById(jobId) ?: return
        val isOffline = _isOfflineMode.value

        dao.updatePart(part.copy(stockQty = part.stockQty - quantity))
        dao.insertPartUsage(
            JobPartUsageEntity(
                jobId = jobId,
                partId = part.id,
                sku = part.sku,
                partName = part.partName,
                quantity = quantity,
                unitPrice = part.unitPrice,
                addedOffline = isOffline
            )
        )
        val usages = dao.getPartUsagesForJob(jobId)
        val newPartsTotal = usages.sumOf { it.unitPrice * it.quantity }
        dao.updateJob(
            job.copy(
                partsTotal = newPartsTotal,
                laborFee = if (job.laborFee == 0.0) 450.0 else job.laborFee,
                syncPending = job.syncPending || isOffline,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (isOffline) {
            dao.insertSyncEvent(
                SyncEventEntity(
                    jobId = jobId,
                    jobCode = job.jobCode,
                    actionSummary = "Used ${quantity}x ${part.sku}"
                )
            )
        }
    }

    suspend fun restockPart(part: PartItemEntity, addQty: Int = 4) {
        dao.updatePart(part.copy(stockQty = part.stockQty + addQty))
    }

    suspend fun updateTechnicianNotes(jobId: Long, notes: String) {
        val job = dao.getJobById(jobId) ?: return
        val isOffline = _isOfflineMode.value
        dao.updateJob(
            job.copy(
                technicianNotes = notes,
                syncPending = job.syncPending || isOffline,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun completeDigitalPayment(jobId: Long, method: PaymentMethod) {
        val job = dao.getJobById(jobId) ?: return
        dao.updateJob(
            job.copy(
                paymentStatus = PaymentStatus.PAID,
                paymentMethod = method,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun submitCustomerRating(jobId: Long, rating: Int) {
        val job = dao.getJobById(jobId) ?: return
        dao.updateJob(
            job.copy(
                customerRating = rating.coerceIn(1, 5),
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
