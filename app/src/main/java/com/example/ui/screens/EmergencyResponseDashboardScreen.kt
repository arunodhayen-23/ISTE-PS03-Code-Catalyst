package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.HazardReportEntity
import com.example.ui.theme.*
import com.example.viewmodel.FireSafetyViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyResponseDashboardScreen(
    viewModel: FireSafetyViewModel,
    hazards: List<HazardReportEntity>,
    onNavigateBack: () -> Unit,
    onNavigateToFloorPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isEmergencyActive by remember { mutableStateOf(true) }
    var evacuationStatus by remember { mutableStateOf("IN PROGRESS") } // IN PROGRESS, COMPLETE, STANDBY
    var activeSiren by remember { mutableStateOf(true) }
    var fireDeptNotified by remember { mutableStateOf(false) }

    val activeHazards = hazards.filter { it.status != "Resolved" }
    val dateFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }

    // SOP Checklist items state
    val sopItems = remember {
        mutableStateListOf(
            SopItem("1", "Sound Building Evacuation Siren Broadcast", true),
            SopItem("2", "Notify Municipal Fire Department (911/112)", false),
            SopItem("3", "Automated Gas Valve & HVAC Containment Shutdown", true),
            SopItem("4", "Dispatch First Responder Security Team to Floor 2", false),
            SopItem("5", "Verify Assembly Point A Personnel Attendance", false)
        )
    }

    Scaffold(
        containerColor = MinimalBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = if (isEmergencyActive) FireRedContainer else MinimalBackground),
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = if (isEmergencyActive) FireRedPrimary else StatusOperational,
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = if (isEmergencyActive) "CODE RED" else "STANDBY",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "Emergency Response Center",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = Slate900
                            )
                        }
                        Text(
                            text = "Real-Time Command & Evacuation Control",
                            fontSize = 11.sp,
                            color = Slate500
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_from_emergency_dashboard")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Slate900)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToFloorPlan) {
                        Icon(imageVector = Icons.Default.Map, contentDescription = "Floor Plan Map", tint = Slate900)
                    }
                }
            )
        },
        modifier = modifier.testTag("emergency_response_dashboard_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Master Emergency Alert Banner Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEmergencyActive) FireRedContainer else StatusOperationalContainer
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isEmergencyActive) FireRedBorder else StatusOperational.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("master_emergency_alert_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(if (isEmergencyActive) FireRedPrimary else StatusOperational),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isEmergencyActive) Icons.Default.Campaign else Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isEmergencyActive) "ACTIVE EVACUATION IN PROGRESS" else "SYSTEM ALL CLEAR",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (isEmergencyActive) FireRedOnContainer else StatusOperational
                                    )
                                    Text(
                                        text = "Facility: Main Headquarters • Floor 2 Alert",
                                        fontSize = 12.sp,
                                        color = Slate500
                                    )
                                }
                            }

                            Switch(
                                checked = isEmergencyActive,
                                onCheckedChange = {
                                    isEmergencyActive = it
                                    if (!it) evacuationStatus = "STANDBY" else evacuationStatus = "IN PROGRESS"
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = FireRedPrimary
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Evacuation Stats Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            EvacuationStatTile(
                                label = "Evacuation",
                                value = evacuationStatus,
                                color = if (evacuationStatus == "IN PROGRESS") FlameOrangeSecondary else StatusOperational,
                                modifier = Modifier.weight(1f)
                            )
                            EvacuationStatTile(
                                label = "Active Hazards",
                                value = "${activeHazards.size} Critical",
                                color = FireRedPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            EvacuationStatTile(
                                label = "Siren Sound",
                                value = if (activeSiren) "BROADCASTING" else "MUTED",
                                color = if (activeSiren) FireRedPrimary else Slate500,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Rapid Dispatch & First Responder Actions
            item {
                Text(
                    text = "First Responder & Dispatch Command",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Slate900
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            fireDeptNotified = true
                            val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:911"))
                            context.startActivity(callIntent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FireRedPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("dispatch_fire_dept_btn")
                    ) {
                        Icon(imageVector = Icons.Default.PhoneInTalk, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (fireDeptNotified) "911 Notified ✓" else "Call 911 / Fire", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { activeSiren = !activeSiren },
                        colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("toggle_siren_broadcast_btn")
                    ) {
                        Icon(
                            imageVector = if (activeSiren) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (activeSiren) "Mute Siren" else "Sound Alarm", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Floor-by-Floor Evacuation Status Grid
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Floor Evacuation & Safety Grid", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                            TextButton(onClick = onNavigateToFloorPlan) {
                                Text("View Map", color = FireRedPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val floorStatuses = listOf(
                            FloorSafetyStatus("Floor 2", "ACTIVE HAZARD & EVACUATING", FireRedPrimary, "Smoke Detector Alarm triggered in East Wing"),
                            FloorSafetyStatus("Floor 1", "EVACUATION COMPLETE", StatusOperational, "All 42 personnel reported at Assembly Point"),
                            FloorSafetyStatus("Basement", "CLEAR & SECURED", StatusOperational, "Fire doors sealed automatically"),
                            FloorSafetyStatus("Roof", "RESTRICTED ACCESS", Slate500, "HVAC exhaust fans locked out")
                        )

                        floorStatuses.forEach { floor ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(floor.floorName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = floor.statusColor.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = floor.statusText,
                                                color = floor.statusColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(floor.detail, fontSize = 11.sp, color = Slate500)
                                }
                            }
                            Divider(color = MinimalBorder, thickness = 0.5.dp)
                        }
                    }
                }
            }

            // Emergency Response SOP Checklist
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Emergency Standard Operating Procedure (SOP)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                        Text("Mandatory compliance steps during Code Red incidents", fontSize = 11.sp, color = Slate500)

                        Spacer(modifier = Modifier.height(10.dp))

                        sopItems.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { sopItems[idx] = item.copy(isCompleted = !item.isCompleted) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.isCompleted,
                                    onCheckedChange = { sopItems[idx] = item.copy(isCompleted = it) },
                                    colors = CheckboxDefaults.colors(checkedColor = FireRedPrimary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.title,
                                    fontSize = 13.sp,
                                    fontWeight = if (item.isCompleted) FontWeight.Normal else FontWeight.Medium,
                                    color = if (item.isCompleted) Slate500 else Slate900
                                )
                            }
                        }
                    }
                }
            }

            // Live Active Hazards Queue
            if (activeHazards.isNotEmpty()) {
                item {
                    Text("Active Flagged Emergency Hazards (${activeHazards.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                }

                items(activeHazards) { hazard ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, FireRedBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(FireRedContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = FireRedPrimary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(hazard.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                                Text("${hazard.facilityName} • ${hazard.floorLevel}", fontSize = 11.sp, color = Slate500)
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = FireRedPrimary
                            ) {
                                Text(
                                    text = hazard.severity.uppercase(),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(30.dp)) }
        }
    }
}

private data class EvacuationStatTileProps(
    val label: String,
    val value: String,
    val color: Color
)

@Composable
private fun EvacuationStatTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MinimalSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MinimalBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Slate500)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

private data class SopItem(
    val id: String,
    val title: String,
    val isCompleted: Boolean
)

private data class FloorSafetyStatus(
    val floorName: String,
    val statusText: String,
    val statusColor: Color,
    val detail: String
)
