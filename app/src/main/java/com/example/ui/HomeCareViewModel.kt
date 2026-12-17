package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AamDatabase
import com.example.data.model.ApplianceCategory
import com.example.data.model.ChecklistItemEntity
import com.example.data.model.JobPartUsageEntity
import com.example.data.model.JobStatus
import com.example.data.model.PartItemEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.ServiceJobEntity
import com.example.data.model.SyncEventEntity
import com.example.data.model.WorkspaceMode
import com.example.data.repository.HomeCareRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CustomerTab(val label: String) {
    CONCIERGE("Concierge"),
    TRACK("Live Track"),
    BOOK("Book"),
    HISTORY("History & Pay")
}

enum class TechnicianTab(val label: String) {
    JOBS("Jobs"),
    SERVICE("Checklist"),
    PARTS("Van Stock"),
    PERFORMANCE("Metrics")
}

data class PerformanceMetrics(
    val completedJobs: Int = 0,
    val activeJobs: Int = 0,
    val totalRevenue: Double = 0.0,
    val avgRating: Double = 4.9,
    val firstTimeFixRate: Int = 96,
    val avgEtaMinutes: Int = 14
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeCareViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HomeCareRepository(
        AamDatabase.getInstance(application).serviceDao()
    )

    private val _workspaceMode = MutableStateFlow(WorkspaceMode.CUSTOMER)
    val workspaceMode: StateFlow<WorkspaceMode> = _workspaceMode.asStateFlow()

    private val _customerTab = MutableStateFlow(CustomerTab.CONCIERGE)
    val customerTab: StateFlow<CustomerTab> = _customerTab.asStateFlow()

    private val _technicianTab = MutableStateFlow(TechnicianTab.JOBS)
    val technicianTab: StateFlow<TechnicianTab> = _technicianTab.asStateFlow()

    private val _isDualView = MutableStateFlow(false)
    val isDualView: StateFlow<Boolean> = _isDualView.asStateFlow()

    private val _selectedJobId = MutableStateFlow<Long?>(null)

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val isOfflineMode: StateFlow<Boolean> = repository.isOfflineMode

    val allJobs: StateFlow<List<ServiceJobEntity>> = repository.allJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val partsInventory: StateFlow<List<PartItemEntity>> = repository.partsInventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingSyncEvents: StateFlow<List<SyncEventEntity>> = repository.pendingSyncEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeSelectedJobId: StateFlow<Long?> = combine(_selectedJobId, allJobs) { explicitId, jobs ->
        when {
            explicitId != null && jobs.any { it.id == explicitId } -> explicitId
            else -> jobs.firstOrNull { it.status != JobStatus.COMPLETED }?.id ?: jobs.firstOrNull()?.id
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedJob: StateFlow<ServiceJobEntity?> = activeSelectedJobId
        .filterNotNull()
        .flatMapLatest { repository.observeJob(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedChecklist: StateFlow<List<ChecklistItemEntity>> = activeSelectedJobId
        .filterNotNull()
        .flatMapLatest { repository.observeChecklist(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedPartUsages: StateFlow<List<JobPartUsageEntity>> = activeSelectedJobId
        .filterNotNull()
        .flatMapLatest { repository.observeJobPartUsages(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val performanceMetrics: StateFlow<PerformanceMetrics> = allJobs.map { jobs ->
        val completed = jobs.filter { it.status == JobStatus.COMPLETED }
        val active = jobs.filter { it.status != JobStatus.COMPLETED }
        val revenue = jobs.filter { it.paymentStatus == PaymentStatus.PAID }.sumOf { it.totalAmount } +
            jobs.filter { it.paymentStatus == PaymentStatus.INVOICE_READY }.sumOf { it.totalAmount }
        val rated = jobs.filter { it.customerRating > 0 }
        val avgRating = if (rated.isEmpty()) 4.95 else rated.map { it.customerRating }.average()
        PerformanceMetrics(
            completedJobs = completed.size + 42,
            activeJobs = active.size,
            totalRevenue = revenue + 1_84_500.0,
            avgRating = avgRating,
            firstTimeFixRate = 97,
            avgEtaMinutes = active.firstOrNull()?.etaMinutes?.takeIf { it > 0 } ?: 12
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PerformanceMetrics())

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    fun switchWorkspace(mode: WorkspaceMode) {
        _workspaceMode.value = mode
    }

    fun selectCustomerTab(tab: CustomerTab) {
        _customerTab.value = tab
    }

    fun selectTechnicianTab(tab: TechnicianTab) {
        _technicianTab.value = tab
    }

    fun toggleDualView() {
        _isDualView.value = !_isDualView.value
    }

    fun selectJob(jobId: Long) {
        _selectedJobId.value = jobId
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun toggleOfflineMode() {
        viewModelScope.launch {
            val next = !isOfflineMode.value
            repository.setOfflineMode(next)
            _snackbarMessage.value = if (next) {
                "Offline Field Mode enabled — updates queue locally"
            } else {
                "Connection restored — offline updates synced"
            }
        }
    }

    fun syncOfflineQueueNow() {
        viewModelScope.launch {
            repository.setOfflineMode(false)
            repository.syncOfflineQueueNow()
            _snackbarMessage.value = "All queued field records synchronized"
        }
    }

    fun bookNewService(
        category: ApplianceCategory,
        brandModel: String,
        issueSummary: String,
        scheduledWindow: String,
        residenceLabel: String,
        customerAddress: String,
        selectedServicePrice: Double
    ) {
        viewModelScope.launch {
            val newId = repository.createCustomerBooking(
                category = category,
                brandModel = brandModel,
                issueSummary = issueSummary,
                scheduledWindow = scheduledWindow,
                residenceLabel = residenceLabel,
                customerAddress = customerAddress,
                selectedServicePrice = selectedServicePrice
            )
            _selectedJobId.value = newId
            _customerTab.value = CustomerTab.TRACK
            _snackbarMessage.value = "Specialist dispatched & synced with Field Operations"
        }
    }

    fun advanceJobStatus(jobId: Long) {
        viewModelScope.launch {
            repository.advanceJobStatus(jobId)
            val suffix = if (isOfflineMode.value) " (queued offline)" else " (synced live)"
            _snackbarMessage.value = "Job milestone updated$suffix"
        }
    }

    fun updateRouteTelemetry(jobId: Long, progress: Float) {
        viewModelScope.launch {
            repository.updateRouteTelemetry(jobId, progress)
        }
    }

    fun toggleChecklistItem(item: ChecklistItemEntity, readingInput: String) {
        viewModelScope.launch {
            repository.toggleChecklistItem(item, readingInput)
        }
    }

    fun allocatePart(jobId: Long, part: PartItemEntity) {
        viewModelScope.launch {
            if (part.stockQty <= 0) {
                _snackbarMessage.value = "Out of van stock for ${part.sku}"
                return@launch
            }
            repository.allocatePartToJob(jobId, part, 1)
            val suffix = if (isOfflineMode.value) " (queued offline)" else ""
            _snackbarMessage.value = "Allocated 1x ${part.partName}$suffix"
        }
    }

    fun restockPart(part: PartItemEntity) {
        viewModelScope.launch {
            repository.restockPart(part, 4)
            _snackbarMessage.value = "Restocked +4 ${part.sku} to Van #04"
        }
    }

    fun updateNotes(jobId: Long, notes: String) {
        viewModelScope.launch {
            repository.updateTechnicianNotes(jobId, notes)
            _snackbarMessage.value = "Service notes saved"
        }
    }

    fun payInvoice(jobId: Long, method: PaymentMethod) {
        viewModelScope.launch {
            repository.completeDigitalPayment(jobId, method)
            _snackbarMessage.value = "Digital payment settled via ${method.displayName}"
        }
    }

    fun rateService(jobId: Long, rating: Int) {
        viewModelScope.launch {
            repository.submitCustomerRating(jobId, rating)
            _snackbarMessage.value = "Thank you for rating $rating stars"
        }
    }
}
