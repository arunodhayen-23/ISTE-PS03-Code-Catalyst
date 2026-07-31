package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.StatusOperational
import com.example.viewmodel.FireSafetyViewModel

data class InspectionCheckItem(
    val title: String,
    val category: String,
    var isPassed: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspectionScreen(
    viewModel: FireSafetyViewModel,
    isOnline: Boolean,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var facilityName by remember { mutableStateOf("Headquarters Building A") }
    var buildingName by remember { mutableStateOf("Main Tower") }
    var floorLevel by remember { mutableStateOf("Floor 1") }

    var checkList by remember {
        mutableStateOf(
            listOf(
                InspectionCheckItem("Fire Extinguishers Charged & Unobstructed", "Extinguishers"),
                InspectionCheckItem("Emergency Exit Doors Unlocked & Unblocked", "Egress"),
                InspectionCheckItem("Exit Sign Illumination Functional", "Emergency Lighting"),
                InspectionCheckItem("Fire Hydrant Water Pressure Gauge Nominal", "Water Systems"),
                InspectionCheckItem("Smoke Detectors & Alarm Panel Tested", "Detection"),
                InspectionCheckItem("Sprinkler Clearance Minimum 18 Inches Met", "Suppression"),
                InspectionCheckItem("Electrical Panels Clear of Combustibles", "Electrical Safety")
            )
        )
    }

    var notes by remember { mutableStateOf("") }
    var reportHazard by remember { mutableStateOf(false) }
    var hazardTitle by remember { mutableStateOf("") }
    var hazardSeverity by remember { mutableStateOf("High") }

    val passedCount = checkList.count { it.isPassed }
    val calculatedScore = if (checkList.isNotEmpty()) ((passedCount.toFloat() / checkList.size) * 100).toInt() else 100

    var showSuccessDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Field Inspection Checklist", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_from_inspection")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.submitNewInspection(
                                facilityName = facilityName,
                                buildingName = buildingName,
                                floorLevel = floorLevel,
                                complianceScore = calculatedScore,
                                notes = notes,
                                hazardTitle = if (reportHazard) hazardTitle else null,
                                hazardSeverity = if (reportHazard) hazardSeverity else null
                            )
                            showSuccessDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_inspection_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isOnline) "Submit Final Audit ($calculatedScore%)" else "Save Offline Draft ($calculatedScore%)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        },
        modifier = modifier.testTag("inspection_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Facility Header Input
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Audit Target & Location", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        OutlinedTextField(
                            value = facilityName,
                            onValueChange = { facilityName = it },
                            label = { Text("Facility Name") },
                            modifier = Modifier.fillMaxWidth().testTag("facility_name_input")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = buildingName,
                                onValueChange = { buildingName = it },
                                label = { Text("Building") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = floorLevel,
                                onValueChange = { floorLevel = it },
                                label = { Text("Floor") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Calculated Compliance Score Banner
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (calculatedScore >= 85) StatusOperational.copy(alpha = 0.15f)
                        else SeverityCritical.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(
                                    color = if (calculatedScore >= 85) StatusOperational else SeverityCritical,
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$calculatedScore%",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = if (calculatedScore >= 85) "COMPLIANCE LEVEL: PASSED" else "COMPLIANCE LEVEL: AUDIT REQUIRED",
                                fontWeight = FontWeight.Bold,
                                color = if (calculatedScore >= 85) StatusOperational else SeverityCritical
                            )
                            Text(
                                text = "$passedCount of ${checkList.size} safety items verified compliant.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Checklist Header
            item {
                Text(
                    text = "Safety Verification Checklist",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                )
            }

            // Interactive Checklist Items
            itemsIndexed(checkList) { index, item ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isPassed,
                            onCheckedChange = { checked ->
                                checkList = checkList.toMutableList().also {
                                    it[index] = it[index].copy(isPassed = checked)
                                }
                            },
                            colors = CheckboxDefaults.colors(checkedColor = StatusOperational)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(text = "Category: ${item.category}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Notes & Hazard Logging Toggle
            item {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Inspector Notes & Remediations") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("inspection_notes_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = reportHazard,
                        onCheckedChange = { reportHazard = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = SeverityCritical)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Flag / Report Hazard for Escalation", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                if (reportHazard) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SeverityCritical.copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Automated Hazard Reporting Details", fontWeight = FontWeight.Bold, color = SeverityCritical)

                            OutlinedTextField(
                                value = hazardTitle,
                                onValueChange = { hazardTitle = it },
                                label = { Text("Hazard Summary / Title") },
                                placeholder = { Text("e.g. Blocked Emergency Exit Door") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Severity Level:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Critical", "High", "Medium", "Low").forEach { sev ->
                                    FilterChip(
                                        selected = hazardSeverity == sev,
                                        onClick = { hazardSeverity = sev },
                                        label = { Text(sev, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onNavigateBack()
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onNavigateBack()
                    }
                ) {
                    Text("Return to Dashboard")
                }
            },
            icon = {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = StatusOperational, modifier = Modifier.size(48.dp))
            },
            title = { Text("Inspection Record Saved") },
            text = {
                Text(
                    if (isOnline) "Inspection score ($calculatedScore%) synchronized to Central Cloud Database."
                    else "Inspection saved locally in Field Offline Queue. Will auto-sync once connection is restored."
                )
            }
        )
    }
}
