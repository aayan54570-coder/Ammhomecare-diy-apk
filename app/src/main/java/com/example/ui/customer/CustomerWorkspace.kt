package com.example.ui.customer

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.LocalLaundryService
import androidx.compose.material.icons.outlined.Microwave
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ApplianceCategory
import com.example.data.model.ChecklistItemEntity
import com.example.data.model.JobPartUsageEntity
import com.example.data.model.JobStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.ServiceJobEntity
import com.example.data.model.ServiceOffering
import com.example.data.model.ServiceOfferingCatalog
import com.example.ui.CustomerTab
import com.example.ui.components.JobStatusBadge
import com.example.ui.components.LiveTelemetryMapCanvas
import com.example.ui.components.LuxuryGlassCard
import com.example.ui.components.PaymentBadge
import com.example.ui.components.StatusMilestoneBar
import com.example.ui.components.formatCurrency
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSurface

private fun categoryIcon(category: ApplianceCategory): ImageVector = when (category) {
    ApplianceCategory.AC_REPAIR -> Icons.Outlined.AcUnit
    ApplianceCategory.FRIDGE_REPAIR -> Icons.Outlined.Kitchen
    ApplianceCategory.WASHING_MACHINE -> Icons.Outlined.LocalLaundryService
    ApplianceCategory.WATER_PURIFIER -> Icons.Outlined.WaterDrop
    ApplianceCategory.KITCHEN_APPLIANCES -> Icons.Outlined.Microwave
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerWorkspace(
    currentTab: CustomerTab,
    jobs: List<ServiceJobEntity>,
    selectedJob: ServiceJobEntity?,
    selectedChecklist: List<ChecklistItemEntity>,
    selectedPartUsages: List<JobPartUsageEntity>,
    onSelectTab: (CustomerTab) -> Unit,
    onSelectJob: (Long) -> Unit,
    onBookService: (
        category: ApplianceCategory,
        brandModel: String,
        issueSummary: String,
        scheduledWindow: String,
        residenceLabel: String,
        customerAddress: String,
        selectedServicePrice: Double
    ) -> Unit,
    onPayInvoice: (Long, PaymentMethod) -> Unit,
    onRateService: (Long, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var preselectedCategory by remember { mutableStateOf(ApplianceCategory.AC_REPAIR) }
    var preselectedOffering by remember { mutableStateOf<ServiceOffering?>(null) }
    var paymentTargetJob by remember { mutableStateOf<ServiceJobEntity?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedContent(
            targetState = currentTab,
            label = "customer_tab_transition",
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) { tab ->
            when (tab) {
                CustomerTab.CONCIERGE -> ConciergeHomeScreen(
                    jobs = jobs,
                    onSelectJobForTrack = { jobId ->
                        onSelectJob(jobId)
                        onSelectTab(CustomerTab.TRACK)
                    },
                    onQuickBookCategory = { cat, offering ->
                        preselectedCategory = cat
                        preselectedOffering = offering
                        onSelectTab(CustomerTab.BOOK)
                    },
                    onOpenPayment = { job ->
                        paymentTargetJob = job
                    },
                    onOpenHistory = { onSelectTab(CustomerTab.HISTORY) }
                )

                CustomerTab.TRACK -> LiveTrackingScreen(
                    jobs = jobs,
                    selectedJob = selectedJob,
                    checklist = selectedChecklist,
                    partUsages = selectedPartUsages,
                    onSelectJob = onSelectJob,
                    onOpenPayment = { job -> paymentTargetJob = job }
                )

                CustomerTab.BOOK -> BookServiceScreen(
                    initialCategory = preselectedCategory,
                    initialOffering = preselectedOffering,
                    onSubmitBooking = onBookService
                )

                CustomerTab.HISTORY -> ServiceHistoryAndPaymentsScreen(
                    jobs = jobs,
                    onOpenPayment = { job -> paymentTargetJob = job },
                    onRateService = onRateService,
                    onInspectLive = { jobId ->
                        onSelectJob(jobId)
                        onSelectTab(CustomerTab.TRACK)
                    }
                )
            }
        }
    }

    paymentTargetJob?.let { job ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        DigitalPaymentSheet(
            job = job,
            sheetState = sheetState,
            onDismiss = { paymentTargetJob = null },
            onConfirmPayment = { method ->
                onPayInvoice(job.id, method)
                paymentTargetJob = null
            }
        )
    }
}

@Composable
private fun ConciergeHomeScreen(
    jobs: List<ServiceJobEntity>,
    onSelectJobForTrack: (Long) -> Unit,
    onQuickBookCategory: (ApplianceCategory, ServiceOffering?) -> Unit,
    onOpenPayment: (ServiceJobEntity) -> Unit,
    onOpenHistory: () -> Unit
) {
    val activeJob = jobs.firstOrNull { it.status != JobStatus.COMPLETED }
    val pendingInvoice = jobs.firstOrNull { it.paymentStatus == PaymentStatus.INVOICE_READY }
    var featuredCatalogCategory by remember { mutableStateOf(ApplianceCategory.AC_REPAIR) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Luxury Hero Residence Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(235.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_concierge),
                    contentDescription = stringResource(id = R.string.cd_hero_residence),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.25f),
                                    ObsidianBlack.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianBlack.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "THE CAMELLIAS • RESIDENCE 4B",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Column {
                        Text(
                            text = stringResource(id = R.string.hero_welcome),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(id = R.string.hero_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { onQuickBookCategory(ApplianceCategory.AC_REPAIR, null) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("cta_request_specialist")
                        ) {
                            Text(
                                text = stringResource(id = R.string.action_book_concierge),
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        if (activeJob != null) {
            item {
                LuxuryGlassCard(
                    accentBorder = true,
                    onClick = { onSelectJobForTrack(activeJob.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("active_dispatch_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACTIVE DISPATCH • ${activeJob.jobCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = activeJob.applianceBrandModel,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        JobStatusBadge(status = activeJob.status, syncPending = activeJob.syncPending)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    StatusMilestoneBar(currentStatus = activeJob.status)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (activeJob.etaMinutes > 0) {
                                "${activeJob.technicianName} • Arriving in ${activeJob.etaMinutes} min"
                            } else {
                                "${activeJob.technicianName} • ${activeJob.status.label}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Track Live →",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrightGold
                        )
                    }
                }
            }
        }

        if (pendingInvoice != null) {
            item {
                LuxuryGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenPayment(pendingInvoice) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "INVOICE READY • ${pendingInvoice.jobCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = pendingInvoice.applianceBrandModel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Total due: ${formatCurrency(pendingInvoice.totalAmount)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldLive
                            )
                        }
                        Button(
                            onClick = { onOpenPayment(pendingInvoice) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldContainer,
                                contentColor = EmeraldLive
                            ),
                            border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("concierge_pay_invoice_btn")
                        ) {
                            Text("Settle", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AC, Fridge & Washing Repair",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "All History",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenHistory() }
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                )
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ApplianceCategory.entries) { category ->
                    LuxuryGlassCard(
                        accentBorder = featuredCatalogCategory == category,
                        onClick = { featuredCatalogCategory = category },
                        modifier = Modifier
                            .width(176.dp)
                            .testTag("category_card_${category.name.lowercase()}")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = GoldContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = categoryIcon(category),
                                    contentDescription = category.displayName,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = category.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "From ${formatCurrency(category.baseDiagnosticFee)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold
                        )
                    }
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
                            text = featuredCatalogCategory.displayName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                        Text(
                            text = featuredCatalogCategory.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                ServiceOfferingCatalog.offeringsFor(featuredCatalogCategory).forEach { offering ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SlateSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onQuickBookCategory(featuredCatalogCategory, offering) }
                            .testTag("home_offering_${offering.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = offering.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = offering.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatCurrency(offering.priceInr),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrightGold
                                )
                                Text(
                                    text = "Book →",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            // Featured Craftsmanship Card
            LuxuryGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_appliance_suite),
                        contentDescription = stringResource(id = R.string.cd_appliance_suite),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PREVENTATIVE CALIBRATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Biannual Culinary & Climate Protection",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Factory-certified parts stocked on every dispatch vehicle.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveTrackingScreen(
    jobs: List<ServiceJobEntity>,
    selectedJob: ServiceJobEntity?,
    checklist: List<ChecklistItemEntity>,
    partUsages: List<JobPartUsageEntity>,
    onSelectJob: (Long) -> Unit,
    onOpenPayment: (ServiceJobEntity) -> Unit
) {
    if (selectedJob == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No active dispatches yet. Book a concierge visit to begin tracking.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (jobs.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(jobs.take(5), key = { it.id }) { job ->
                        FilterChip(
                            selected = job.id == selectedJob.id,
                            onClick = { onSelectJob(job.id) },
                            label = {
                                Text(
                                    text = "${job.jobCode} • ${job.applianceCategory.shortLabel}",
                                    style = MaterialTheme.typography.labelMedium
                                )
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
        }

        if (selectedJob.syncPending) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AmberContainer,
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Specialist in low-signal service area — local field logs will synchronize automatically.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmberWarning,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        item {
            LiveTelemetryMapCanvas(
                routeProgress = selectedJob.routeProgress,
                etaMinutes = selectedJob.etaMinutes,
                status = selectedJob.status,
                residenceLabel = selectedJob.residenceLabel
            )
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
                            text = "${selectedJob.jobCode} • ${selectedJob.scheduledWindow}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = selectedJob.applianceBrandModel,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    JobStatusBadge(status = selectedJob.status, syncPending = selectedJob.syncPending)
                }

                Spacer(modifier = Modifier.height(14.dp))
                StatusMilestoneBar(currentStatus = selectedJob.status)
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_tech_avatar),
                        contentDescription = stringResource(id = R.string.cd_tech_avatar),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = selectedJob.technicianName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified specialist",
                                tint = ChampagneGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = selectedJob.technicianTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (selectedJob.technicianNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SlateSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Field Log: ${selectedJob.technicianNotes}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        item {
            val doneCount = checklist.count { it.isCompleted }
            LuxuryGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Diagnostic Checklist",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$doneCount / ${checklist.size} VERIFIED",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (doneCount == checklist.size && checklist.isNotEmpty()) EmeraldLive else ChampagneGold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                checklist.forEach { step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (step.isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = if (step.isCompleted) EmeraldLive else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (step.isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (step.measuredReading.isNotBlank()) {
                            Text(
                                text = step.measuredReading,
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold
                            )
                        }
                    }
                }
            }
        }

        if (partUsages.isNotEmpty() || selectedJob.paymentStatus == PaymentStatus.INVOICE_READY) {
            item {
                LuxuryGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Running Service Ledger",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    partUsages.forEach { usage ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${usage.quantity}x ${usage.partName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = formatCurrency(usage.unitPrice * usage.quantity),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    HorizontalDivider(
                        color = HairlineBorder,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Estimated Total",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatCurrency(selectedJob.totalAmount),
                                style = MaterialTheme.typography.headlineSmall,
                                color = BrightGold
                            )
                        }
                        if (selectedJob.paymentStatus != PaymentStatus.PAID && selectedJob.status == JobStatus.COMPLETED) {
                            Button(
                                onClick = { onOpenPayment(selectedJob) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = ObsidianBlack
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("track_pay_now_button")
                            ) {
                                Text("Pay Invoice", style = MaterialTheme.typography.labelLarge)
                            }
                        } else {
                            PaymentBadge(status = selectedJob.paymentStatus)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookServiceScreen(
    initialCategory: ApplianceCategory,
    initialOffering: ServiceOffering?,
    onSubmitBooking: (
        category: ApplianceCategory,
        brandModel: String,
        issueSummary: String,
        scheduledWindow: String,
        residenceLabel: String,
        customerAddress: String,
        selectedServicePrice: Double
    ) -> Unit
) {
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    val availableOfferings = remember(selectedCategory) {
        ServiceOfferingCatalog.offeringsFor(selectedCategory)
    }
    var selectedOffering by remember(initialCategory, initialOffering) {
        mutableStateOf(
            initialOffering?.takeIf { o -> availableOfferings.any { it.id == o.id } }
                ?: availableOfferings.first()
        )
    }
    var brandModel by remember(initialCategory) {
        mutableStateOf(initialCategory.sampleBrands.first())
    }
    var issueSummary by remember(selectedOffering) {
        mutableStateOf("${selectedOffering.title} — ${selectedOffering.description}")
    }
    val timeSlots = listOf(
        "Today • 3:00 PM – 4:30 PM",
        "Priority • 90-Min Express Visit",
        "Tomorrow • 9:30 AM – 11:00 AM"
    )
    var selectedWindow by remember { mutableStateOf(timeSlots.first()) }
    var residenceLabel by remember { mutableStateOf("The Camellias • PH 4B") }
    var customerAddress by remember { mutableStateOf("DLF Golf Links, Sector 42, Gurugram") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ChampagneGold,
        unfocusedBorderColor = HairlineBorder,
        focusedLabelColor = ChampagneGold,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        cursorColor = ChampagneGold
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Book Appliance Service & Repair",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "AC, Fridge, Washing Machine & home appliance specialists with transparent INR pricing.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            LuxuryGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "1. Select Appliance",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ApplianceCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = cat
                                brandModel = cat.sampleBrands.first()
                                selectedOffering = ServiceOfferingCatalog.offeringsFor(cat).first()
                            },
                            label = { Text(cat.shortLabel, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = BrightGold
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("book_cat_${cat.name.lowercase()}")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "2. Select Service / Repair Type",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                availableOfferings.forEach { offering ->
                    val isSelected = selectedOffering.id == offering.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) GoldContainer else SlateSurface,
                        border = BorderStroke(1.dp, if (isSelected) ChampagneGold else HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedOffering = offering }
                            .testTag("book_offering_${offering.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = offering.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) BrightGold else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = offering.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatCurrency(offering.priceInr),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) BrightGold else ChampagneGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "3. Brand & Model",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(selectedCategory.sampleBrands) { preset ->
                        FilterChip(
                            selected = brandModel == preset,
                            onClick = { brandModel = preset },
                            label = { Text(preset, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = brandModel,
                    onValueChange = { brandModel = it },
                    label = { Text("Make & Model") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("book_brand_input")
                )
            }
        }

        item {
            LuxuryGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "4. Problem Details & Residence",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = issueSummary,
                    onValueChange = { issueSummary = it },
                    label = { Text("Observed symptoms or repair details") },
                    minLines = 2,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("book_issue_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = residenceLabel,
                    onValueChange = { residenceLabel = it },
                    label = { Text("Residence / Flat / Villa") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = customerAddress,
                    onValueChange = { customerAddress = it },
                    label = { Text("Street Address") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            LuxuryGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "5. Arrival Window",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(10.dp))
                timeSlots.forEach { slot ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedWindow == slot) GoldContainer else SlateSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selectedWindow == slot) ChampagneGold else HairlineBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedWindow = slot }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = slot,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedWindow == slot) BrightGold else MaterialTheme.colorScheme.onSurface
                            )
                            if (selectedWindow == slot) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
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
                            text = selectedOffering.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formatCurrency(selectedOffering.priceInr),
                            style = MaterialTheme.typography.headlineMedium,
                            color = BrightGold
                        )
                    }
                    Button(
                        onClick = {
                            if (brandModel.isNotBlank() && issueSummary.isNotBlank()) {
                                onSubmitBooking(
                                    selectedCategory,
                                    brandModel.trim(),
                                    issueSummary.trim(),
                                    selectedWindow,
                                    residenceLabel.trim(),
                                    customerAddress.trim(),
                                    selectedOffering.priceInr
                                )
                            }
                        },
                        enabled = brandModel.isNotBlank() && issueSummary.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("book_confirm_button")
                    ) {
                        Text("Confirm Booking", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceHistoryAndPaymentsScreen(
    jobs: List<ServiceJobEntity>,
    onOpenPayment: (ServiceJobEntity) -> Unit,
    onRateService: (Long, Int) -> Unit,
    onInspectLive: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Service Ledger & Payments",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Verified concierge maintenance history, itemized parts, and digital settlement.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(jobs, key = { it.id }) { job ->
            LuxuryGlassCard(
                accentBorder = job.paymentStatus == PaymentStatus.INVOICE_READY,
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
                            text = job.applianceBrandModel,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = job.applianceCategory.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    PaymentBadge(status = job.paymentStatus)
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = job.issueSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Diagnostic", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatCurrency(job.diagnosticFee), style = MaterialTheme.typography.labelMedium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Precision Labor", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatCurrency(job.laborFee), style = MaterialTheme.typography.labelMedium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("OEM Parts", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatCurrency(job.partsTotal), style = MaterialTheme.typography.labelMedium)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatCurrency(job.totalAmount),
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrightGold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (job.status == JobStatus.COMPLETED && job.paymentStatus != PaymentStatus.PAID) {
                        Button(
                            onClick = { onOpenPayment(job) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianBlack
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("history_pay_btn_${job.jobCode}")
                        ) {
                            Icon(Icons.Rounded.CreditCard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(id = R.string.action_pay_now), style = MaterialTheme.typography.labelLarge)
                        }
                    } else if (job.paymentStatus == PaymentStatus.PAID) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Settled via ${job.paymentMethod?.displayName ?: "Digital Pay"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldLive
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                (1..5).forEach { star ->
                                    IconButton(
                                        onClick = { onRateService(job.id, star) },
                                        modifier = Modifier.testTag("rate_${job.jobCode}_$star")
                                    ) {
                                        Icon(
                                            imageVector = if (star <= job.customerRating) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                                            contentDescription = "Rate $star stars",
                                            tint = if (star <= job.customerRating) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onInspectLive(job.id) },
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("View Live Progress", color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DigitalPaymentSheet(
    job: ServiceJobEntity,
    sheetState: androidx.compose.material3.SheetState,
    onDismiss: () -> Unit,
    onConfirmPayment: (PaymentMethod) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(PaymentMethod.GOOGLE_PAY) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ElevatedCard,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DIGITAL SETTLEMENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                    Text(
                        text = "${job.jobCode} • ${job.applianceBrandModel}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = formatCurrency(job.totalAmount),
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrightGold
                )
            }

            HorizontalDivider(color = HairlineBorder)

            PaymentMethod.entries.forEach { method ->
                val isSelected = selectedMethod == method
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) GoldContainer else SlateSurface,
                    border = BorderStroke(1.dp, if (isSelected) ChampagneGold else HairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedMethod = method }
                        .testTag("payment_method_${method.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = method.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) BrightGold else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = method.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = "Selected payment method",
                                tint = ChampagneGold
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onConfirmPayment(selectedMethod) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("pay_confirm_button")
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Authorize ${formatCurrency(job.totalAmount)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
