package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.entities.InspectionEntity
import com.example.ui.components.EmergencyAlertBanner
import com.example.ui.components.SyncStatusChip
import com.example.ui.theme.*
import com.example.viewmodel.FireSafetyViewModel
import com.example.viewmodel.UserRole

@Composable
fun HomeScreen(
    viewModel: FireSafetyViewModel,
    isOnline: Boolean,
    pendingSyncCount: Int,
    isSyncing: Boolean,
    inspections: List<InspectionEntity>,
    openHazardsCount: Int,
    currentRole: UserRole,
    onNavigateToFloorPlan: () -> Unit,
    onNavigateToInspection: () -> Unit,
    onNavigateToHazards: () -> Unit,
    onNavigateToMaintenance: () -> Unit,
    onNavigateToSync: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToExport: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToEmergencyResponse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val urgentAlerts = viewModel.notifications.value

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MinimalBackground)
            .testTag("home_screen_dashboard")
    ) {
        // Top Bar & Sync Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = Slate900,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text(
                                text = "PRO",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "FireSafe System",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                    }
                    Text(
                        text = "Role: ${currentRole.displayName}",
                        fontSize = 12.sp,
                        color = Slate500,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    SyncStatusChip(
                        isOnline = isOnline,
                        pendingSyncCount = pendingSyncCount,
                        isSyncing = isSyncing,
                        onToggleOnline = { viewModel.toggleOnlineMode() },
                        onSyncNow = { viewModel.triggerSyncAll() }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onNavigateToNotifications,
                        modifier = Modifier.testTag("notifications_icon_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                if (urgentAlerts.any { !it.isRead }) {
                                    Badge(containerColor = SeverityCritical)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = Slate800
                            )
                        }
                    }
                }
            }
        }

        // Emergency Alert Banner
        item {
            EmergencyAlertBanner(
                urgentAlerts = urgentAlerts,
                onDismiss = { viewModel.markNotificationRead(it) }
            )
        }

        // Hero Building Visual Card (Clean Minimalist styling)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MinimalBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("hero_building_card")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.hero_fire_safety_building_1785512779669),
                        contentDescription = "Building Blueprint Overview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Slate900.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Surface(
                            color = FireRedPrimary,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "RAPID EMERGENCY RESPONSE READY",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Central Command & Floor Mapping",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Real-time hazard monitoring & low-latency field sync",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Emergency Escalation Action Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onNavigateToEmergencyResponse,
                    colors = ButtonDefaults.buttonColors(containerColor = SeverityCritical),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("emergency_response_dashboard_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "EMERGENCY DASHBOARD",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = onNavigateToHazards,
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("rapid_incident_escalation_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "REPORT HAZARD",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Key Metrics Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Overall Compliance",
                    value = if (inspections.isNotEmpty()) "${inspections.map { it.complianceScore }.average().toInt()}%" else "94%",
                    subtitle = "Central Audit Target",
                    color = StatusOperational,
                    icon = Icons.Default.VerifiedUser,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Active Hazards",
                    value = "$openHazardsCount",
                    subtitle = "Action Required",
                    color = if (openHazardsCount > 0) SeverityCritical else StatusOperational,
                    icon = Icons.Default.ReportProblem,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // System Navigation Grid
        item {
            Text(
                text = "System Operations & Field Tools",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900,
                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 8.dp)
            )

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile(
                        title = "Floor Plan Map",
                        subtitle = "Interactive Pinning",
                        icon = Icons.Default.Map,
                        bgColor = TileIndigoBG,
                        borderColor = TileIndigoBorder,
                        iconColor = TileIndigoIcon,
                        onClick = onNavigateToFloorPlan,
                        modifier = Modifier.weight(1f)
                    )
                    ActionTile(
                        title = "New Inspection",
                        subtitle = "Field Checklist",
                        icon = Icons.Default.Assignment,
                        bgColor = TileOrangeBG,
                        borderColor = TileOrangeBorder,
                        iconColor = TileOrangeIcon,
                        onClick = onNavigateToInspection,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile(
                        title = "Hazard Control",
                        subtitle = "Escalations & Alerts",
                        icon = Icons.Default.Dangerous,
                        bgColor = FireRedContainer,
                        borderColor = FireRedBorder,
                        iconColor = SeverityCritical,
                        onClick = onNavigateToHazards,
                        modifier = Modifier.weight(1f)
                    )
                    ActionTile(
                        title = "Equipment Logs",
                        subtitle = "Serial Maintenance",
                        icon = Icons.Default.Build,
                        bgColor = TileTealBG,
                        borderColor = TileTealBorder,
                        iconColor = TileTealIcon,
                        onClick = onNavigateToMaintenance,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile(
                        title = "Cloud Sync",
                        subtitle = "Conflict Engine",
                        icon = Icons.Default.CloudSync,
                        bgColor = StatusPendingSyncContainer,
                        borderColor = MinimalBorder,
                        iconColor = StatusPendingSync,
                        onClick = onNavigateToSync,
                        modifier = Modifier.weight(1f)
                    )
                    ActionTile(
                        title = "Analytics",
                        subtitle = "Facility Metrics",
                        icon = Icons.Default.BarChart,
                        bgColor = MinimalSurfaceVariant,
                        borderColor = MinimalBorder,
                        iconColor = Slate800,
                        onClick = onNavigateToAnalytics,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile(
                        title = "Export PDF/CSV",
                        subtitle = "Compliance Audit",
                        icon = Icons.Default.PictureAsPdf,
                        bgColor = TileTealBG,
                        borderColor = TileTealBorder,
                        iconColor = TileTealIcon,
                        onClick = onNavigateToExport,
                        modifier = Modifier.weight(1f)
                    )
                    ActionTile(
                        title = "Admin & RBAC",
                        subtitle = "Biometrics & Roles",
                        icon = Icons.Default.AdminPanelSettings,
                        bgColor = Slate900,
                        borderColor = Slate800,
                        iconColor = Color.White,
                        titleColor = Color.White,
                        subtitleColor = Slate400,
                        onClick = onNavigateToAdmin,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Recent Field Inspections Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Inspection Audits",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                TextButton(onClick = onNavigateToInspection) {
                    Text(
                        text = "Start New",
                        color = FireRedPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Inspection Feed Items
        items(inspections.take(4)) { inspection ->
            InspectionItemCard(
                inspection = inspection,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MinimalBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = Slate500
                )
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = Slate500
            )
        }
    }
}

@Composable
fun ActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bgColor: Color,
    borderColor: Color,
    iconColor: Color,
    titleColor: Color = Slate900,
    subtitleColor: Color = Slate500,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MinimalBorder),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = titleColor
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = subtitleColor
                )
            }
        }
    }
}

@Composable
fun InspectionItemCard(
    inspection: InspectionEntity,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MinimalBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (inspection.complianceScore >= 85) StatusOperationalContainer
                        else FireRedContainer
                    )
                    .border(
                        1.dp,
                        if (inspection.complianceScore >= 85) StatusOperational.copy(alpha = 0.3f) else FireRedBorder,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${inspection.complianceScore}%",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (inspection.complianceScore >= 85) StatusOperational else FireRedPrimary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = inspection.facilityName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Slate900
                )
                Text(
                    text = "${inspection.floorLevel} • ${inspection.inspectorName}",
                    fontSize = 12.sp,
                    color = Slate500
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (inspection.isSynced) StatusOperationalContainer else FlameOrangeContainer,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (inspection.isSynced) StatusOperational.copy(alpha = 0.3f) else FlameOrangeSecondary.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text = inspection.status,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (inspection.isSynced) StatusOperational else FlameOrangeSecondary
                )
            }
        }
    }
}

