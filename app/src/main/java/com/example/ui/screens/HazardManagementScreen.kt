package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.HazardReportEntity
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.SeverityLow
import com.example.ui.theme.SeverityMedium
import com.example.ui.theme.StatusOperational
import com.example.viewmodel.FireSafetyViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HazardManagementScreen(
    viewModel: FireSafetyViewModel,
    hazards: List<HazardReportEntity>,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var showNewHazardDialog by remember { mutableStateOf(false) }

    var newTitle by remember { mutableStateOf("") }
    var newFacility by remember { mutableStateOf("Main Facility") }
    var newFloor by remember { mutableStateOf("Floor 1") }
    var newDesc by remember { mutableStateOf("") }
    var newSeverity by remember { mutableStateOf("Critical") }

    val filteredHazards = when (selectedFilter) {
        "Critical" -> hazards.filter { it.severity == "Critical" }
        "High" -> hazards.filter { it.severity == "High" }
        "Escalated" -> hazards.filter { it.status == "Escalated" }
        else -> hazards
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hazard Control & Escalation", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_from_hazards")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showNewHazardDialog = true },
                containerColor = SeverityCritical,
                contentColor = Color.White,
                icon = { Icon(imageVector = Icons.Default.AddAlert, contentDescription = null) },
                text = { Text("Report Emergency Hazard", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("report_emergency_hazard_fab")
            )
        },
        modifier = modifier.testTag("hazard_management_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Severity Filter Bar
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                val filters = listOf("All", "Critical", "High", "Escalated")
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hazard List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredHazards) { hazard ->
                    HazardCard(
                        hazard = hazard,
                        onEscalate = { viewModel.escalateHazard(hazard) },
                        onResolve = { viewModel.resolveHazard(hazard) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    if (showNewHazardDialog) {
        AlertDialog(
            onDismissRequest = { showNewHazardDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        val h = HazardReportEntity(
                            facilityName = newFacility,
                            floorLevel = newFloor,
                            title = newTitle.ifBlank { "Emergency Field Hazard" },
                            description = newDesc,
                            severity = newSeverity,
                            status = if (newSeverity == "Critical") "Escalated" else "Open",
                            reportedBy = viewModel.currentRole.value.displayName,
                            actionRequired = "Urgent safety clearance required.",
                            isSynced = viewModel.isOnline.value
                        )
                        viewModel.reportNewHazard(h)
                        showNewHazardDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SeverityCritical)
                ) {
                    Text("Escalate & Dispatch Alert")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewHazardDialog = false }) { Text("Cancel") }
            },
            title = { Text("Report Rapid Incident Hazard") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Hazard Summary Title") },
                        placeholder = { Text("e.g. Blocked Fire Exit Door") },
                        modifier = Modifier.fillMaxWidth().testTag("hazard_title_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newFacility,
                            onValueChange = { newFacility = it },
                            label = { Text("Facility") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newFloor,
                            onValueChange = { newFloor = it },
                            label = { Text("Floor") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = newDesc,
                        onValueChange = { newDesc = it },
                        label = { Text("Detailed Observation") },
                        modifier = Modifier.fillMaxWidth().height(80.dp)
                    )

                    Text("Severity Rating:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Critical", "High", "Medium", "Low").forEach { sev ->
                            FilterChip(
                                selected = newSeverity == sev,
                                onClick = { newSeverity = sev },
                                label = { Text(sev, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun HazardCard(
    hazard: HazardReportEntity,
    onEscalate: () -> Unit,
    onResolve: () -> Unit,
    modifier: Modifier = Modifier
) {
    val severityColor = when (hazard.severity) {
        "Critical" -> SeverityCritical
        "High" -> SeverityHigh
        "Medium" -> SeverityMedium
        else -> SeverityLow
    }

    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.US) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = severityColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${hazard.severity} SEVERITY",
                        color = severityColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = dateFormat.format(Date(hazard.timestamp)),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = hazard.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(
                text = "${hazard.facilityName} (${hazard.floorLevel})",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = hazard.description,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Status: ${hazard.status}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (hazard.status == "Resolved") StatusOperational else severityColor
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hazard.status != "Resolved") {
                        Button(
                            onClick = onResolve,
                            colors = ButtonDefaults.buttonColors(containerColor = StatusOperational),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Mark Resolved", fontSize = 11.sp)
                        }
                    }

                    if (hazard.status != "Escalated") {
                        Button(
                            onClick = onEscalate,
                            colors = ButtonDefaults.buttonColors(containerColor = SeverityCritical),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Escalate Rapid Alert", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
