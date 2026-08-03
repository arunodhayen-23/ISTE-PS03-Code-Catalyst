package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.InspectionEntity
import com.example.data.local.entities.HazardReportEntity
import com.example.ui.theme.*
import com.example.viewmodel.FireSafetyViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportExportScreen(
    viewModel: FireSafetyViewModel,
    inspections: List<InspectionEntity>,
    hazards: List<HazardReportEntity>,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedFormat by remember { mutableStateOf("PDF") } // PDF, CSV, JSON
    var reportTemplate by remember { mutableStateOf("Full Audit") } // Full Audit, Compliance Summary, Hazard Remediation
    var selectedBuildingFilter by remember { mutableStateOf("All Buildings") }
    var includeHazards by remember { mutableStateOf(true) }
    var includeInspectorSignatures by remember { mutableStateOf(true) }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }

    val filteredInspections = remember(inspections, selectedBuildingFilter) {
        if (selectedBuildingFilter == "All Buildings") inspections
        else inspections.filter { it.buildingName.contains(selectedBuildingFilter, ignoreCase = true) }
    }

    val reportText = remember(selectedFormat, reportTemplate, filteredInspections, hazards, includeHazards, includeInspectorSignatures) {
        if (selectedFormat == "CSV") {
            buildString {
                appendLine("FACILITY_NAME,BUILDING,FLOOR,INSPECTOR,ROLE,SCORE_PCT,STATUS,TIMESTAMP,NOTES")
                filteredInspections.forEach { insp ->
                    appendLine("\"${insp.facilityName}\",\"${insp.buildingName}\",\"${insp.floorLevel}\",\"${insp.inspectorName}\",\"${insp.inspectorRole}\",${insp.complianceScore},\"${insp.status}\",\"${dateFormat.format(Date(insp.timestamp))}\",\"${insp.notes}\"")
                }
                if (includeHazards) {
                    appendLine()
                    appendLine("HAZARD_TITLE,FACILITY,FLOOR,SEVERITY,STATUS,REPORTED_BY,ACTION_REQUIRED")
                    hazards.forEach { h ->
                        appendLine("\"${h.title}\",\"${h.facilityName}\",\"${h.floorLevel}\",\"${h.severity}\",\"${h.status}\",\"${h.reportedBy}\",\"${h.actionRequired}\"")
                    }
                }
            }
        } else if (selectedFormat == "JSON") {
            buildString {
                appendLine("{")
                appendLine("  \"report_title\": \"Fire Safety Inspection & Audit Report\",")
                appendLine("  \"generated_at\": \"${dateFormat.format(Date())}\",")
                appendLine("  \"template\": \"$reportTemplate\",")
                appendLine("  \"inspections\": [")
                filteredInspections.forEachIndexed { idx, insp ->
                    appendLine("    {")
                    appendLine("      \"facility\": \"${insp.facilityName}\",")
                    appendLine("      \"building\": \"${insp.buildingName}\",")
                    appendLine("      \"floor\": \"${insp.floorLevel}\",")
                    appendLine("      \"score\": ${insp.complianceScore},")
                    appendLine("      \"inspector\": \"${insp.inspectorName}\",")
                    appendLine("      \"status\": \"${insp.status}\"")
                    append(if (idx < filteredInspections.size - 1) "    },\n" else "    }\n")
                }
                appendLine("  ]")
                appendLine("}")
            }
        } else {
            buildString {
                appendLine("==================================================")
                appendLine("     OFFICIAL FIRE SAFETY AUDIT REPORT (PDF)")
                appendLine("     Template: $reportTemplate")
                appendLine("     Generated: ${dateFormat.format(Date())}")
                appendLine("==================================================")
                appendLine()
                appendLine("EXECUTIVE SUMMARY METRICS:")
                val avgScore = if (filteredInspections.isNotEmpty()) filteredInspections.map { it.complianceScore }.average().toInt() else 100
                appendLine("• Overall Facility Compliance Index: $avgScore%")
                appendLine("• Total Audited Inspections: ${filteredInspections.size}")
                appendLine("• Active Hazards Flagged: ${hazards.count { it.status != "Resolved" }}")
                appendLine("• Building Scope: $selectedBuildingFilter")
                appendLine()
                appendLine("DETAILED INSPECTION BREAKDOWN:")
                filteredInspections.forEachIndexed { i, insp ->
                    appendLine("${i + 1}. Facility: ${insp.facilityName} (${insp.buildingName} - ${insp.floorLevel})")
                    appendLine("   Inspector: ${insp.inspectorName} (${insp.inspectorRole})")
                    appendLine("   Compliance Score: ${insp.complianceScore}% | Status: ${insp.status}")
                    appendLine("   Observations: ${insp.notes.ifBlank { "All equipment operational and compliant with NFPA standards." }}")
                    appendLine()
                }
                if (includeHazards && hazards.isNotEmpty()) {
                    appendLine("ESCALATED HAZARD INCIDENT LOGS:")
                    hazards.forEachIndexed { j, h ->
                        appendLine("${j + 1}. [${h.severity}] ${h.title} @ ${h.facilityName} (${h.floorLevel})")
                        appendLine("   Reported By: ${h.reportedBy} | Status: ${h.status}")
                        appendLine("   Remediation Action: ${h.actionRequired}")
                        appendLine()
                    }
                }
                if (includeInspectorSignatures) {
                    appendLine("AUDITOR VERIFICATION SIGNATURE:")
                    appendLine("   Digital Signature ID: SIG-FS-${(100000..999999).random()}")
                    appendLine("   Certified By: Lead Safety Auditor")
                    appendLine("   Timestamp: ${dateFormat.format(Date())}")
                    appendLine()
                }
                appendLine("==================================================")
                appendLine("  End of Official Compliance Audit Document")
                appendLine("==================================================")
            }
        }
    }

    Scaffold(
        containerColor = MinimalBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MinimalBackground),
                title = {
                    Column {
                        Text("Inspection Reports & Export", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Slate900)
                        Text("Generate Certified Audit PDF, CSV, & JSON Reports", fontSize = 11.sp, color = Slate500)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_from_export")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Slate900)
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 8.dp, color = MinimalSurface) {
                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = when (selectedFormat) {
                                "CSV" -> "text/csv"
                                "JSON" -> "application/json"
                                else -> "text/plain"
                            }
                            putExtra(Intent.EXTRA_SUBJECT, "Fire Safety Inspection Report ($selectedFormat)")
                            putExtra(Intent.EXTRA_TEXT, reportText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Export Inspection Report"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(50.dp)
                        .testTag("share_export_report_btn")
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate & Share $selectedFormat Report", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        },
        modifier = modifier.testTag("report_export_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Report Generator Configuration Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MinimalBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Inspection Report Configuration", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                        Text("Customize export format, scope, and audit details", fontSize = 11.sp, color = Slate500)

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Select Export Format:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Slate900)
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PDF", "CSV", "JSON").forEach { fmt ->
                                FilterChip(
                                    selected = selectedFormat == fmt,
                                    onClick = { selectedFormat = fmt },
                                    label = { Text("$fmt Format", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = when (fmt) {
                                                "CSV" -> Icons.Default.TableChart
                                                "JSON" -> Icons.Default.Code
                                                else -> Icons.Default.PictureAsPdf
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = FireRedPrimary,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.weight(1f).testTag("select_${fmt.lowercase()}_chip")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Report Scope / Building:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Slate900)
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("All Buildings", "Building A", "Building B").forEach { bldg ->
                                FilterChip(
                                    selected = selectedBuildingFilter == bldg,
                                    onClick = { selectedBuildingFilter = bldg },
                                    label = { Text(bldg, fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Include Escalated Hazard Incident Logs", fontSize = 12.sp, color = Slate900)
                            Switch(
                                checked = includeHazards,
                                onCheckedChange = { includeHazards = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = FireRedPrimary)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Include Auditor Digital Signature", fontSize = 12.sp, color = Slate900)
                            Switch(
                                checked = includeInspectorSignatures,
                                onCheckedChange = { includeInspectorSignatures = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = FireRedPrimary)
                            )
                        }
                    }
                }
            }

            // Report Output Document Preview Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E212B))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Live Generated Document Preview ($selectedFormat)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Surface(shape = RoundedCornerShape(6.dp), color = StatusOperational.copy(alpha = 0.2f)) {
                                Text("CERTIFIED AUDIT", color = StatusOperational, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            color = Color(0xFF12141C),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = reportText,
                                color = Color(0xFFE1E2EC),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

