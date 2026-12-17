package com.example.ui.technician

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BuildCircle
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ChecklistItemEntity
import com.example.data.model.JobPartUsageEntity
import com.example.data.model.JobStatus
import com.example.data.model.PartItemEntity
import com.example.data.model.ServiceJobEntity
import com.example.data.model.SyncEventEntity
import com.example.ui.PerformanceMetrics
import com.example.ui.TechnicianTab
import com.example.ui.components.JobStatusBadge
import com.example.ui.components.LuxuryGlassCard
import com.example.ui.components.PaymentBadge
import com.example.ui.components.formatCurrency
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SapphireTracking
import com.example.ui.theme.SlateSurface
import java.util.Locale

@Composable
fun TechnicianWorkspace(
    currentTab: TechnicianTab,
    jobs: List<ServiceJobEntity>,
    selectedJob: ServiceJobEntity?,
    selectedChecklist: List<ChecklistItemEntity>,
    selectedPartUsages: List<JobPartUsageEntity>,
    partsInventory: List<PartItemEntity>,
    pendingSyncEvents: List<SyncEventEntity>,
    isOfflineMode: Boolean,
    performanceMetrics: PerformanceMetrics,
    onSelectTab: (TechnicianTab) -> Unit,
    onSelectJob: (Long) -> Unit,
    onToggleOfflineMode: () -> Unit,
    onSyncNow: () -> Unit,
    onAdvanceJobStatus: (Long) -> Unit,
    onUpdateRouteTelemetry: (Long, Float) -> Unit,
    onToggleChecklistItem: (ChecklistItemEntity, String) -> Unit,
    onAllocatePart: (Long, PartItemEntity) -> Unit,
    onRestockPart: (PartItemEntity) -> Unit,
    onUpdateNotes: (Long, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedContent(
            targetState = currentTab,
            label = "technician_tab_transition",
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) { tab ->
            when (tab) {
                TechnicianTab.JOBS -> TechnicianJobsScreen(
                    jobs = jobs,
                    isOfflineMode = isOfflineMode,
                    pendingSyncEvents = pendingSyncEvents,
                    onToggleOfflineMode = onToggleOfflineMode,
                    onSyncNow = onSyncNow,
                    onAdvanceJobStatus = onAdvanceJobStatus,
                    onUpdateRouteTelemetry = onUpdateRouteTelemetry,
                    onOpenChecklist = { jobId ->
                        onSelectJob(jobId)
                        onSelectTab(TechnicianTab.SERVICE)
                    }
                )

                TechnicianTab.SERVICE -> TechnicianChecklistScreen(
                    jobs = jobs,
                    selectedJob = selectedJob,
                    checklist = selectedChecklist,
                    partUsages = selectedPartUsages,
                    partsInventory = partsInventory,
                    onSelectJob = onSelectJob,
                    onAdvanceJobStatus = onAdvanceJobStatus,
                    onToggleChecklistItem = onToggleChecklistItem,
                    onAllocatePart = onAllocatePart,
                    onUpdateNotes = onUpdateNotes
                )

                TechnicianTab.PARTS -> VanInventoryScreen(
                    parts = partsInventory,
                    onRestockPart = onRestockPart
                )

                TechnicianTab.PERFORMANCE -> PerformanceScreen(
                    metrics = performanceMetrics,
                    jobs = jobs
                )
            }
        }
    }
}

@Composable
private fun TechnicianJobsScreen(
    jobs: List<ServiceJobEntity>,
    isOfflineMode: Boolean,
    pendingSyncEvents: List<SyncEventEntity>,
    onToggleOfflineMode: () -> Unit,
    onSyncNow: () -> Unit,
    onAdvanceJobStatus: (Long) -> Unit,
    onUpdateRouteTelemetry: (Long, Float) -> Unit,
    onOpenChecklist: (Long) -> Unit
) {
    var filter by remember { mutableStateOf("Active") }
    val filteredJobs = remember(jobs, filter) {
        when (filter) {
            "Active" -> jobs.filter { it.status != JobStatus.COMPLETED }
            "Completed" -> jobs.filter { it.status == JobStatus.COMPLETED }
            else -> jobs
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LuxuryGlassCard(
                accentBorder = isOfflineMode || pendingSyncEvents.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isOfflineMode) Icons.Outlined.CloudOff else Icons.Outlined.Sync,
                            contentDescription = null,
                            tint = if (isOfflineMode) AmberWarning else EmeraldLive,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isOfflineMode) "Offline Field Mode Active" else "Real-Time Sync Connected",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isOfflineMode) {
                                    "Checklist & status changes queue locally until reconnected."
                                } else {
                                    "Every field update syncs instantaneously with Customer view."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = isOfflineMode,
                        onCheckedChange = { onToggleOfflineMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = AmberWarning,
                            uncheckedThumbColor = EmeraldLive,
                            uncheckedTrackColor = EmeraldContainer
                        ),
                        modifier = Modifier.testTag("tech_offline_switch")
                    )
                }

                if (pendingSyncEvents.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = HairlineBorder)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${pendingSyncEvents.size} QUEUED FIELD EVENTS",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberWarning
                            )
                            pendingSyncEvents.take(2).forEach { ev ->
                                Text(
                                    text = "• ${ev.jobCode}: ${ev.actionSummary}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = onSyncNow,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberWarning,
                                contentColor = ObsidianBlack
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("tech_sync_now_btn")
                        ) {
                            Text("Sync Now", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Active", "All", "Completed").forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { filter = option },
                        label = { Text(option, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = BrightGold
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        items(filteredJobs, key = { it.id }) { job ->
            LuxuryGlassCard(
                accentBorder = job.status != JobStatus.COMPLETED,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${job.jobCode} • ${job.scheduledWindow}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${job.residenceLabel} — ${job.customerName}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = job.customerAddress,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    JobStatusBadge(status = job.status, syncPending = job.syncPending)
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SlateSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${job.applianceBrandModel} (${job.applianceCategory.displayName})",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = job.issueSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (job.status == JobStatus.EN_ROUTE || job.status == JobStatus.ASSIGNED) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Live GPS Dispatch Progress",
                            style = MaterialTheme.typography.labelSmall,
                            color = SapphireTracking
                        )
                        Text(
                            text = "${(job.routeProgress * 100).toInt()}% • ETA ${job.etaMinutes}m",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold
                        )
                    }
                    Slider(
                        value = job.routeProgress,
                        onValueChange = { onUpdateRouteTelemetry(job.id, it) },
                        valueRange = 0.1f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = BrightGold,
                            activeTrackColor = ChampagneGold,
                            inactiveTrackColor = HairlineBorder
                        ),
                        modifier = Modifier.testTag("route_slider_${job.jobCode}")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onOpenChecklist(job.id) },
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_checklist_${job.jobCode}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BuildCircle,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Checklist & Parts", color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
                    }

                    val nextStatus = job.status.nextStatus()
                    if (nextStatus != null) {
                        Button(
                            onClick = { onAdvanceJobStatus(job.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianBlack
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("advance_status_${job.jobCode}")
                        ) {
                            Text(nextStatus.label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TechnicianChecklistScreen(
    jobs: List<ServiceJobEntity>,
    selectedJob: ServiceJobEntity?,
    checklist: List<ChecklistItemEntity>,
    partUsages: List<JobPartUsageEntity>,
    partsInventory: List<PartItemEntity>,
    onSelectJob: (Long) -> Unit,
    onAdvanceJobStatus: (Long) -> Unit,
    onToggleChecklistItem: (ChecklistItemEntity, String) -> Unit,
    onAllocatePart: (Long, PartItemEntity) -> Unit,
    onUpdateNotes: (Long, String) -> Unit
) {
    if (selectedJob == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Select a job to inspect its appliance checklist.")
        }
        return
    }

    val readingInputs = remember(selectedJob.id) { mutableStateMapOf<Long, String>() }
    var noteDraft by remember(selectedJob.id, selectedJob.technicianNotes) {
        mutableStateOf(selectedJob.technicianNotes)
    }

    val compatibleParts = remember(partsInventory, selectedJob.applianceCategory) {
        val exact = partsInventory.filter { it.category == selectedJob.applianceCategory }
        if (exact.isNotEmpty()) exact else partsInventory
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(jobs.take(6), key = { it.id }) { job ->
                    FilterChip(
                        selected = job.id == selectedJob.id,
                        onClick = { onSelectJob(job.id) },
                        label = {
                            Text("${job.jobCode} • ${job.applianceCategory.shortLabel}", style = MaterialTheme.typography.labelMedium)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = BrightGold
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        item {
            LuxuryGlassCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedJob.jobCode} • ${selectedJob.applianceCategory.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                        Text(
                            text = selectedJob.applianceBrandModel,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    JobStatusBadge(status = selectedJob.status, syncPending = selectedJob.syncPending)
                }

                val nextStatus = selectedJob.status.nextStatus()
                if (nextStatus != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onAdvanceJobStatus(selectedJob.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianBlack
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("checklist_advance_btn")
                    ) {
                        Text("Mark ${nextStatus.label}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            val done = checklist.count { it.isCompleted }
            Text(
                text = "Appliance Calibration Checklist ($done/${checklist.size})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(checklist, key = { it.id }) { item ->
            val currentReading = readingInputs[item.id] ?: item.measuredReading
            LuxuryGlassCard(
                accentBorder = item.isCompleted,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggleChecklistItem(item, currentReading) }
                        .padding(vertical = 4.dp)
                        .testTag("checklist_step_${item.stepOrder}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (item.isCompleted) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                        contentDescription = if (item.isCompleted) "Completed" else "Incomplete",
                        tint = if (item.isCompleted) EmeraldLive else ChampagneGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.stepOrder}. ${item.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.specification,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (item.updatedOffline) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AmberContainer
                        ) {
                            Text(
                                text = "LOCAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberWarning,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = currentReading,
                    onValueChange = { readingInputs[item.id] = it },
                    label = { Text("Measured Telemetry / Reading") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = ChampagneGold,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            LuxuryGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Parts Allocated to ${selectedJob.jobCode}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (partUsages.isEmpty()) {
                    Text(
                        text = "No replacement parts logged yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    partUsages.forEach { usage ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${usage.quantity}x ${usage.partName} (${usage.sku})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = formatCurrency(usage.unitPrice * usage.quantity),
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Quick-Log Van #04 OEM Parts",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                compatibleParts.forEach { part ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = part.partName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${part.sku} • ${part.stockQty} in van • ${formatCurrency(part.unitPrice)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onAllocatePart(selectedJob.id, part) },
                            enabled = part.stockQty > 0,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldContainer,
                                contentColor = BrightGold
                            ),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("allocate_part_${part.sku}")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Use 1", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item {
            LuxuryGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Technician Field Notes",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    minLines = 2,
                    label = { Text("Diagnostic summary for customer") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = HairlineBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onUpdateNotes(selectedJob.id, noteDraft) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianBlack
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_field_note_btn")
                ) {
                    Text("Save & Sync Notes", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun VanInventoryScreen(
    parts: List<PartItemEntity>,
    onRestockPart: (PartItemEntity) -> Unit
) {
    val lowStockCount = parts.count { it.stockQty <= it.minThreshold }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Van #04 OEM Parts Inventory",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "$lowStockCount items at or below restock threshold • Real-time deduction on job allocation.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (lowStockCount > 0) AmberWarning else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(parts, key = { it.id }) { part ->
            val isLow = part.stockQty <= part.minThreshold
            LuxuryGlassCard(
                accentBorder = isLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isLow) AmberContainer else GoldContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Inventory2,
                                    contentDescription = null,
                                    tint = if (isLow) AmberWarning else ChampagneGold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = part.sku,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                            Text(
                                text = part.partName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${part.category.shortLabel} • ${formatCurrency(part.unitPrice)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${part.stockQty} QTY",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isLow) AmberWarning else EmeraldLive
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { onRestockPart(part) },
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("restock_part_${part.sku}")
                        ) {
                            Text("+4 Restock", color = BrightGold, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PerformanceScreen(
    metrics: PerformanceMetrics,
    jobs: List<ServiceJobEntity>
) {
    val monthlyCompletions = listOf(14f, 18f, 16f, 22f, 25f, metrics.completedJobs.toFloat().coerceAtMost(36f))
    val monthLabels = listOf("JUL", "AUG", "SEP", "OCT", "NOV", "DEC")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Technician Performance",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Rohan Kulkarni • Master Thermal & Culinary Engineer",
                style = MaterialTheme.typography.bodyMedium,
                color = ChampagneGold
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LuxuryGlassCard(accentBorder = true, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldLive)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${metrics.completedJobs}",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "COMPLETED VISITS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LuxuryGlassCard(accentBorder = true, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = ChampagneGold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = String.format(Locale.US, "%.2f", metrics.avgRating),
                        style = MaterialTheme.typography.displayMedium,
                        color = BrightGold
                    )
                    Text(
                        text = "CONCIERGE CSAT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LuxuryGlassCard(modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = SapphireTracking)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${metrics.firstTimeFixRate}%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "FIRST-VISIT RESOLUTION",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LuxuryGlassCard(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MTD",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = formatCurrency(metrics.totalRevenue),
                        style = MaterialTheme.typography.headlineMedium,
                        color = EmeraldLive
                    )
                    Text(
                        text = "BILLABLE REVENUE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            LuxuryGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "6-Month Dispatch Volume",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(14.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val maxVal = (monthlyCompletions.maxOrNull() ?: 30f).coerceAtLeast(1f)
                    val count = monthlyCompletions.size
                    val slotWidth = size.width / count
                    val barWidth = slotWidth * 0.45f

                    monthlyCompletions.forEachIndexed { idx, value ->
                        val barHeight = (value / maxVal) * (size.height - 16.dp.toPx())
                        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val top = size.height - barHeight
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(BrightGold, ChampagneGold.copy(alpha = 0.35f))
                            ),
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    monthLabels.forEach { month ->
                        Text(
                            text = month,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Recent Synced Field Records",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(jobs.take(5), key = { it.id }) { job ->
            LuxuryGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${job.jobCode} • ${job.residenceLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                        Text(
                            text = job.applianceBrandModel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = formatCurrency(job.totalAmount),
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold
                        )
                    }
                    PaymentBadge(status = job.paymentStatus)
                }
            }
        }
    }
}
