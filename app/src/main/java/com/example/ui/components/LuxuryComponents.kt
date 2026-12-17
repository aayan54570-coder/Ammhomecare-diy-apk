package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Splitscreen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.JobStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.WorkspaceMode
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
import com.example.ui.theme.SapphireContainer
import com.example.ui.theme.SapphireTracking
import com.example.ui.theme.SlateSurface
import java.text.NumberFormat
import java.util.Locale

fun formatCurrency(amount: Double): String {
    val indiaLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()
    return NumberFormat.getCurrencyInstance(indiaLocale).apply {
        maximumFractionDigits = 0
    }.format(amount)
}

@Composable
fun LuxuryGlassCard(
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = if (accentBorder) {
        ChampagneGold.copy(alpha = 0.45f)
    } else {
        HairlineBorder.copy(alpha = 0.7f)
    }
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = ElevatedCard,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun WorkspaceTopHeader(
    workspaceMode: WorkspaceMode,
    isOfflineMode: Boolean,
    pendingSyncCount: Int,
    showDualToggle: Boolean,
    isDualView: Boolean,
    onSwitchWorkspace: (WorkspaceMode) -> Unit,
    onToggleDualView: () -> Unit,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianBlack, ObsidianBlack.copy(alpha = 0.92f))
                )
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AAM HOMECARE",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = ChampagneGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "RESIDENCE & FIELD CONCIERGE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SyncStatusPill(
                    isOfflineMode = isOfflineMode,
                    pendingCount = pendingSyncCount,
                    onClick = onSyncNow
                )
                if (showDualToggle) {
                    IconButton(
                        onClick = onToggleDualView,
                        modifier = Modifier.testTag("toggle_dual_view_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Splitscreen,
                            contentDescription = "Toggle dual workspace view",
                            tint = if (isDualView) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (!isDualView) {
            Spacer(modifier = Modifier.height(10.dp))
            WorkspaceSegmentedSwitch(
                currentMode = workspaceMode,
                onSwitch = onSwitchWorkspace
            )
        }
    }
}

@Composable
fun WorkspaceSegmentedSwitch(
    currentMode: WorkspaceMode,
    onSwitch: (WorkspaceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SlateSurface,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WorkspaceModeTab(
                label = "Customer App",
                icon = Icons.Rounded.Home,
                selected = currentMode == WorkspaceMode.CUSTOMER,
                testTag = "switch_customer_workspace",
                onClick = { onSwitch(WorkspaceMode.CUSTOMER) },
                modifier = Modifier.weight(1f)
            )
            WorkspaceModeTab(
                label = "Technician App",
                icon = Icons.Rounded.Build,
                selected = currentMode == WorkspaceMode.TECHNICIAN,
                testTag = "switch_technician_workspace",
                onClick = { onSwitch(WorkspaceMode.TECHNICIAN) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun WorkspaceModeTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) ChampagneGold else Color.Transparent,
        animationSpec = spring(),
        label = "workspace_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) ObsidianBlack else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(),
        label = "workspace_fg"
    )
    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SyncStatusPill(
    isOfflineMode: Boolean,
    pendingCount: Int,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sync_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val containerColor = if (isOfflineMode || pendingCount > 0) AmberContainer else EmeraldContainer
    val accentColor = if (isOfflineMode || pendingCount > 0) AmberWarning else EmeraldLive
    val label = when {
        isOfflineMode && pendingCount > 0 -> "OFFLINE ($pendingCount)"
        isOfflineMode -> "OFFLINE"
        pendingCount > 0 -> "SYNC ($pendingCount)"
        else -> "LIVE SYNC"
    }

    Surface(
        modifier = Modifier
            .height(48.dp)
            .testTag("sync_status_pill")
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        color = Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = containerColor,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isOfflineMode) {
                        Icon(
                            imageVector = Icons.Outlined.CloudOff,
                            contentDescription = "Offline mode active",
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = pulseAlpha))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.Sync,
                            contentDescription = "Synced live",
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                }
            }
        }
    }
}

@Composable
fun JobStatusBadge(status: JobStatus, syncPending: Boolean = false) {
    val (bg, fg) = when (status) {
        JobStatus.BOOKED, JobStatus.ASSIGNED -> GoldContainer to BrightGold
        JobStatus.EN_ROUTE, JobStatus.ON_SITE -> SapphireContainer to SapphireTracking
        JobStatus.DIAGNOSING, JobStatus.IN_PROGRESS -> AmberContainer to AmberWarning
        JobStatus.COMPLETED -> EmeraldContainer to EmeraldLive
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = bg,
            border = BorderStroke(1.dp, fg.copy(alpha = 0.45f))
        ) {
            Text(
                text = status.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }
        if (syncPending) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = AmberContainer,
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "QUEUED",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberWarning,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun PaymentBadge(status: PaymentStatus) {
    val (bg, fg) = when (status) {
        PaymentStatus.PENDING -> SlateSurface to MaterialTheme.colorScheme.onSurfaceVariant
        PaymentStatus.INVOICE_READY -> GoldContainer to ChampagneGold
        PaymentStatus.PAID -> EmeraldContainer to EmeraldLive
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f))
    ) {
        Text(
            text = status.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StatusMilestoneBar(currentStatus: JobStatus, modifier: Modifier = Modifier) {
    val milestones = listOf(
        "Booked" to 0,
        "Assigned" to 1,
        "En Route" to 2,
        "On Site" to 3,
        "Service" to 5,
        "Done" to 6
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        milestones.forEachIndexed { index, (label, stepTarget) ->
            val reached = currentStatus.stepIndex >= stepTarget
            val isCurrent = when (currentStatus) {
                JobStatus.DIAGNOSING, JobStatus.IN_PROGRESS -> stepTarget == 5
                else -> currentStatus.stepIndex == stepTarget
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isCurrent) 14.dp else 10.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> BrightGold
                                reached -> EmeraldLive
                                else -> HairlineBorder
                            }
                        )
                        .then(
                            if (isCurrent) Modifier.border(2.dp, GoldContainer, CircleShape) else Modifier
                        )
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun LiveTelemetryMapCanvas(
    routeProgress: Float,
    etaMinutes: Int,
    status: JobStatus,
    residenceLabel: String,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = routeProgress.coerceIn(0.05f, 1f),
        animationSpec = spring(stiffness = 180f),
        label = "route_progress"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = 36f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_ring"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1A2436), ObsidianBlack),
                    radius = 650f
                )
            )
            .border(1.dp, ChampagneGold.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle architectural street grid
            val gridStep = 44.dp.toPx()
            var x = 0f
            while (x < w) {
                drawLine(
                    color = Color(0xFF232E42).copy(alpha = 0.55f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f
                )
                x += gridStep
            }
            var y = 0f
            while (y < h) {
                drawLine(
                    color = Color(0xFF232E42).copy(alpha = 0.55f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
                y += gridStep
            }

            // Route endpoints & cubic path
            val startPt = Offset(w * 0.14f, h * 0.72f)
            val ctrl1 = Offset(w * 0.35f, h * 0.25f)
            val ctrl2 = Offset(w * 0.62f, h * 0.78f)
            val endPt = Offset(w * 0.85f, h * 0.34f)

            val fullPath = Path().apply {
                moveTo(startPt.x, startPt.y)
                cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, endPt.x, endPt.y)
            }

            // Dashed un-traveled route
            drawPath(
                path = fullPath,
                color = HairlineBorder,
                style = Stroke(
                    width = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
                )
            )

            // Sample point along cubic Bezier for technician beacon
            val t = animatedProgress
            val omt = 1f - t
            val techX = omt * omt * omt * startPt.x +
                3 * omt * omt * t * ctrl1.x +
                3 * omt * t * t * ctrl2.x +
                t * t * t * endPt.x
            val techY = omt * omt * omt * startPt.y +
                3 * omt * omt * t * ctrl1.y +
                3 * omt * t * t * ctrl2.y +
                t * t * t * endPt.y
            val techPt = Offset(techX, techY)

            // Traveled golden arc segments
            val steps = 36
            val traveledPath = Path().apply {
                moveTo(startPt.x, startPt.y)
                val maxStep = (steps * t).toInt().coerceAtLeast(1)
                for (i in 1..maxStep) {
                    val st = (i.toFloat() / steps) * t / (maxStep.toFloat() / steps)
                    val s = (i.toFloat() / steps) * t
                    val os = 1f - s
                    val px = os * os * os * startPt.x +
                        3 * os * os * s * ctrl1.x +
                        3 * os * s * s * ctrl2.x +
                        s * s * s * endPt.x
                    val py = os * os * os * startPt.y +
                        3 * os * os * s * ctrl1.y +
                        3 * os * s * s * ctrl2.y +
                        s * s * s * endPt.y
                    lineTo(px, py)
                    if (st < 0f) break
                }
            }
            drawPath(
                path = traveledPath,
                color = ChampagneGold,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Hub origin marker
            drawCircle(
                color = SapphireTracking.copy(alpha = 0.7f),
                radius = 6.dp.toPx(),
                center = startPt
            )

            // Residence destination marker
            drawCircle(
                color = EmeraldLive.copy(alpha = 0.25f),
                radius = 16.dp.toPx(),
                center = endPt
            )
            drawCircle(
                color = EmeraldLive,
                radius = 7.dp.toPx(),
                center = endPt
            )

            // Live Technician Beacon with radar pulse
            drawCircle(
                color = ChampagneGold.copy(alpha = pulseAlpha),
                radius = pulseRadius.dp.toPx(),
                center = techPt
            )
            drawCircle(
                color = ObsidianBlack,
                radius = 10.dp.toPx(),
                center = techPt
            )
            drawCircle(
                color = BrightGold,
                radius = 7.dp.toPx(),
                center = techPt
            )
        }

        // Top-left live telemetry readout
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            shape = RoundedCornerShape(12.dp),
            color = ObsidianBlack.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(EmeraldLive)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (etaMinutes > 0) "ETA $etaMinutes MIN • ${(animatedProgress * 100).toInt()}%" else status.label.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = BrightGold
                )
            }
        }

        // Bottom-right destination tag
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
            shape = RoundedCornerShape(10.dp),
            color = ObsidianBlack.copy(alpha = 0.82f),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Text(
                text = residenceLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}
