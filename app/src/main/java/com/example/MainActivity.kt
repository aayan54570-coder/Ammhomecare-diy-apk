package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.BuildCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.WorkspaceMode
import com.example.ui.CustomerTab
import com.example.ui.HomeCareViewModel
import com.example.ui.TechnicianTab
import com.example.ui.components.WorkspaceTopHeader
import com.example.ui.customer.CustomerWorkspace
import com.example.ui.technician.TechnicianWorkspace
import com.example.ui.theme.AamHomeCareTheme
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSurface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            AamHomeCareTheme(darkTheme = true) {
                AamHomeCareRoot()
            }
        }
    }
}

private data class NavEntry<T>(
    val tab: T,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun AamHomeCareRoot(
    viewModel: HomeCareViewModel = viewModel()
) {
    val workspaceMode by viewModel.workspaceMode.collectAsStateWithLifecycle()
    val customerTab by viewModel.customerTab.collectAsStateWithLifecycle()
    val technicianTab by viewModel.technicianTab.collectAsStateWithLifecycle()
    val isDualView by viewModel.isDualView.collectAsStateWithLifecycle()
    val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()
    val allJobs by viewModel.allJobs.collectAsStateWithLifecycle()
    val selectedJob by viewModel.selectedJob.collectAsStateWithLifecycle()
    val selectedChecklist by viewModel.selectedChecklist.collectAsStateWithLifecycle()
    val selectedPartUsages by viewModel.selectedPartUsages.collectAsStateWithLifecycle()
    val partsInventory by viewModel.partsInventory.collectAsStateWithLifecycle()
    val pendingSyncEvents by viewModel.pendingSyncEvents.collectAsStateWithLifecycle()
    val performanceMetrics by viewModel.performanceMetrics.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Return to primary home tab on system back before exiting app
    val shouldHandleBack = (!isDualView) && (
        (workspaceMode == WorkspaceMode.CUSTOMER && customerTab != CustomerTab.CONCIERGE) ||
            (workspaceMode == WorkspaceMode.TECHNICIAN && technicianTab != TechnicianTab.JOBS)
        )
    BackHandler(enabled = shouldHandleBack) {
        if (workspaceMode == WorkspaceMode.CUSTOMER) {
            viewModel.selectCustomerTab(CustomerTab.CONCIERGE)
        } else {
            viewModel.selectTechnicianTab(TechnicianTab.JOBS)
        }
    }

    val customerEntries = remember {
        listOf(
            NavEntry(CustomerTab.CONCIERGE, "Concierge", Icons.Rounded.Home, Icons.Outlined.Home, "nav_customer_concierge"),
            NavEntry(CustomerTab.TRACK, "Live Track", Icons.Rounded.LocationOn, Icons.Outlined.LocationOn, "nav_customer_track"),
            NavEntry(CustomerTab.BOOK, "Book", Icons.Rounded.AddCircle, Icons.Outlined.AddCircleOutline, "nav_customer_book"),
            NavEntry(CustomerTab.HISTORY, "History", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_customer_history")
        )
    }

    val technicianEntries = remember {
        listOf(
            NavEntry(TechnicianTab.JOBS, "Jobs", Icons.Rounded.BuildCircle, Icons.Outlined.BuildCircle, "nav_tech_jobs"),
            NavEntry(TechnicianTab.SERVICE, "Checklist", Icons.Rounded.Checklist, Icons.Outlined.Checklist, "nav_tech_checklist"),
            NavEntry(TechnicianTab.PARTS, "Van Stock", Icons.Rounded.Inventory2, Icons.Outlined.Inventory2, "nav_tech_parts"),
            NavEntry(TechnicianTab.PERFORMANCE, "Metrics", Icons.Rounded.Assessment, Icons.Outlined.Assessment, "nav_tech_metrics")
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val isWideScreen = maxWidth >= 600.dp
        val supportsDualView = maxWidth >= 840.dp
        val showDualActive = supportsDualView && isDualView

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ElevatedCard,
                        contentColor = BrightGold
                    )
                }
            },
            topBar = {
                Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    WorkspaceTopHeader(
                        workspaceMode = workspaceMode,
                        isOfflineMode = isOfflineMode,
                        pendingSyncCount = pendingSyncEvents.size,
                        showDualToggle = supportsDualView,
                        isDualView = showDualActive,
                        onSwitchWorkspace = viewModel::switchWorkspace,
                        onToggleDualView = viewModel::toggleDualView,
                        onSyncNow = {
                            if (pendingSyncEvents.isNotEmpty() || isOfflineMode) {
                                viewModel.syncOfflineQueueNow()
                            } else {
                                viewModel.toggleOfflineMode()
                            }
                        }
                    )
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.65f))
                }
            },
            bottomBar = {
                if (!isWideScreen) {
                    Column(
                        modifier = Modifier
                            .background(SlateSurface)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        HorizontalDivider(color = HairlineBorder.copy(alpha = 0.65f))
                        NavigationBar(
                            containerColor = SlateSurface,
                            tonalElevation = 0.dp
                        ) {
                            if (workspaceMode == WorkspaceMode.CUSTOMER) {
                                customerEntries.forEach { entry ->
                                    val selected = customerTab == entry.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectCustomerTab(entry.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
                                                contentDescription = entry.label
                                            )
                                        },
                                        label = {
                                            Text(entry.label, style = MaterialTheme.typography.labelSmall)
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ChampagneGold,
                                            selectedTextColor = BrightGold,
                                            indicatorColor = GoldContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(entry.testTag)
                                    )
                                }
                            } else {
                                technicianEntries.forEach { entry ->
                                    val selected = technicianTab == entry.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTechnicianTab(entry.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
                                                contentDescription = entry.label
                                            )
                                        },
                                        label = {
                                            Text(entry.label, style = MaterialTheme.typography.labelSmall)
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ChampagneGold,
                                            selectedTextColor = BrightGold,
                                            indicatorColor = GoldContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(entry.testTag)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showDualActive) {
                    // Expanded tablet / foldable side-by-side Customer & Technician live sync view
                    Row(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            CustomerSubTabRow(
                                entries = customerEntries,
                                currentTab = customerTab,
                                onSelect = viewModel::selectCustomerTab
                            )
                            CustomerWorkspace(
                                currentTab = customerTab,
                                jobs = allJobs,
                                selectedJob = selectedJob,
                                selectedChecklist = selectedChecklist,
                                selectedPartUsages = selectedPartUsages,
                                onSelectTab = viewModel::selectCustomerTab,
                                onSelectJob = viewModel::selectJob,
                                onBookService = viewModel::bookNewService,
                                onPayInvoice = viewModel::payInvoice,
                                onRateService = viewModel::rateService,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        VerticalDivider(
                            color = ChampagneGold.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxHeight().width(1.dp)
                        )
                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            TechnicianSubTabRow(
                                entries = technicianEntries,
                                currentTab = technicianTab,
                                onSelect = viewModel::selectTechnicianTab
                            )
                            TechnicianWorkspace(
                                currentTab = technicianTab,
                                jobs = allJobs,
                                selectedJob = selectedJob,
                                selectedChecklist = selectedChecklist,
                                selectedPartUsages = selectedPartUsages,
                                partsInventory = partsInventory,
                                pendingSyncEvents = pendingSyncEvents,
                                isOfflineMode = isOfflineMode,
                                performanceMetrics = performanceMetrics,
                                onSelectTab = viewModel::selectTechnicianTab,
                                onSelectJob = viewModel::selectJob,
                                onToggleOfflineMode = viewModel::toggleOfflineMode,
                                onSyncNow = viewModel::syncOfflineQueueNow,
                                onAdvanceJobStatus = viewModel::advanceJobStatus,
                                onUpdateRouteTelemetry = viewModel::updateRouteTelemetry,
                                onToggleChecklistItem = viewModel::toggleChecklistItem,
                                onAllocatePart = viewModel::allocatePart,
                                onRestockPart = viewModel::restockPart,
                                onUpdateNotes = viewModel::updateNotes,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (isWideScreen) {
                            NavigationRail(
                                containerColor = SlateSurface,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                if (workspaceMode == WorkspaceMode.CUSTOMER) {
                                    customerEntries.forEach { entry ->
                                        val selected = customerTab == entry.tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { viewModel.selectCustomerTab(entry.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
                                                    contentDescription = entry.label
                                                )
                                            },
                                            label = { Text(entry.label, style = MaterialTheme.typography.labelSmall) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = ChampagneGold,
                                                selectedTextColor = BrightGold,
                                                indicatorColor = GoldContainer
                                            )
                                        )
                                    }
                                } else {
                                    technicianEntries.forEach { entry ->
                                        val selected = technicianTab == entry.tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTechnicianTab(entry.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
                                                    contentDescription = entry.label
                                                )
                                            },
                                            label = { Text(entry.label, style = MaterialTheme.typography.labelSmall) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = ChampagneGold,
                                                selectedTextColor = BrightGold,
                                                indicatorColor = GoldContainer
                                            )
                                        )
                                    }
                                }
                            }
                            VerticalDivider(color = HairlineBorder.copy(alpha = 0.6f))
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .then(
                                    if (isWideScreen) {
                                        Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            if (workspaceMode == WorkspaceMode.CUSTOMER) {
                                CustomerWorkspace(
                                    currentTab = customerTab,
                                    jobs = allJobs,
                                    selectedJob = selectedJob,
                                    selectedChecklist = selectedChecklist,
                                    selectedPartUsages = selectedPartUsages,
                                    onSelectTab = viewModel::selectCustomerTab,
                                    onSelectJob = viewModel::selectJob,
                                    onBookService = viewModel::bookNewService,
                                    onPayInvoice = viewModel::payInvoice,
                                    onRateService = viewModel::rateService
                                )
                            } else {
                                TechnicianWorkspace(
                                    currentTab = technicianTab,
                                    jobs = allJobs,
                                    selectedJob = selectedJob,
                                    selectedChecklist = selectedChecklist,
                                    selectedPartUsages = selectedPartUsages,
                                    partsInventory = partsInventory,
                                    pendingSyncEvents = pendingSyncEvents,
                                    isOfflineMode = isOfflineMode,
                                    performanceMetrics = performanceMetrics,
                                    onSelectTab = viewModel::selectTechnicianTab,
                                    onSelectJob = viewModel::selectJob,
                                    onToggleOfflineMode = viewModel::toggleOfflineMode,
                                    onSyncNow = viewModel::syncOfflineQueueNow,
                                    onAdvanceJobStatus = viewModel::advanceJobStatus,
                                    onUpdateRouteTelemetry = viewModel::updateRouteTelemetry,
                                    onToggleChecklistItem = viewModel::toggleChecklistItem,
                                    onAllocatePart = viewModel::allocatePart,
                                    onRestockPart = viewModel::restockPart,
                                    onUpdateNotes = viewModel::updateNotes
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerSubTabRow(
    entries: List<NavEntry<CustomerTab>>,
    currentTab: CustomerTab,
    onSelect: (CustomerTab) -> Unit
) {
    NavigationBar(containerColor = Color.Transparent, tonalElevation = 0.dp) {
        entries.forEach { entry ->
            val selected = currentTab == entry.tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(entry.tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
                        contentDescription = entry.label
                    )
                },
                label = { Text(entry.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ChampagneGold,
                    selectedTextColor = BrightGold,
                    indicatorColor = GoldContainer
                )
            )
        }
    }
}

@Composable
private fun TechnicianSubTabRow(
    entries: List<NavEntry<TechnicianTab>>,
    currentTab: TechnicianTab,
    onSelect: (TechnicianTab) -> Unit
) {
    NavigationBar(containerColor = Color.Transparent, tonalElevation = 0.dp) {
        entries.forEach { entry ->
            val selected = currentTab == entry.tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(entry.tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
                        contentDescription = entry.label
                    )
                },
                label = { Text(entry.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ChampagneGold,
                    selectedTextColor = BrightGold,
                    indicatorColor = GoldContainer
                )
            )
        }
    }
}
