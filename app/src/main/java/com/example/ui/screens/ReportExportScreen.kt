package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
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
import com.example.ui.theme.StatusOperational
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
    var selectedFormat by remember { mutableStateOf("PDF") } // PDF or CSV
    var includeHazards by remember { mutableStateOf(true) }
    var includeMaintenance by remember { mutableStateOf(true) }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }

    val reportText = remember(selectedFormat, inspections, hazards, includeHazards) {
        if (selectedFormat == "CSV") {
            buildString {
                appendLine("FACILITY_NAME,BUILDING,FLOOR,INSPECTOR,SCORE_PCT,STATUS,TIMESTAMP")
                inspections.forEach { insp ->
                    appendLine("\"${insp.facilityName}\",\"${insp.buildingName}\",\"${insp.floorLevel}\",\"${insp.inspectorName}\",${insp.complianceScore},\"${insp.status}\",\"${dateFormat.format(Date(insp.timestamp))}\"")
                }
                if (includeHazards) {
                    appendLine()
                    appendLine("HAZARD_TITLE,FACILITY,FLOOR,SEVERITY,STATUS,REPORTED_BY")
                    hazards.forEach { h ->
                        appendLine("\"${h.title}\",\"${h.facilityName}\",\"${h.floorLevel}\",\"${h.severity}\",\"${h.status}\",\"${h.reportedBy}\"")
                    }
                }
            }
        } else {
            buildString {
                appendLine("==================================================")
                appendLine("  FIRE SAFETY COMPLIANCE & AUDIT REPORT (PDF)")
                appendLine("  Generated: ${dateFormat.format(Date())}")
                appendLine("==================================================")
                appendLine()
                appendLine("SUMMARY METRICS:")
                val avgScore = if (inspections.isNotEmpty()) inspections.map { it.complianceScore }.average().toInt() else 100
                appendLine("• Overall Facility Compliance Score: $avgScore%")
                appendLine("• Total Audited Inspections: ${inspections.size}")
                appendLine("• Active Hazards Flagged: ${hazards.count { it.status != "Resolved" }}")
                appendLine()
                appendLine("INSPECTION RECORDS:")
                inspections.forEachIndexed { i, insp ->
                    appendLine("${i + 1}. Facility: ${insp.facilityName} (${insp.buildingName} - ${insp.floorLevel})")
                    appendLine("   Inspector: ${insp.inspectorName} | Score: ${insp.complianceScore}% | Status: ${insp.status}")
                    appendLine("   Notes: ${insp.notes}")
                    appendLine()
                }
                if (includeHazards && hazards.isNotEmpty()) {
                    appendLine("HAZARD INCIDENT LOGS:")
                    hazards.forEachIndexed { j, h ->
                        appendLine("${j + 1}. [${h.severity}] ${h.title} @ ${h.facilityName}")
                        appendLine("   Action: ${h.actionRequired} | Status: ${h.status}")
                        appendLine()
                    }
                }
                appendLine("==================================================")
                appendLine("  End of Official Compliance Audit Document")
                appendLine("==================================================")
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Export Compliance PDF & CSV", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_from_export")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 8.dp) {
                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = if (selectedFormat == "CSV") "text/csv" else "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Fire Safety Compliance Report ($selectedFormat)")
                            putExtra(Intent.EXTRA_TEXT, reportText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Export Compliance Report"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(50.dp)
                        .testTag("share_export_report_btn")
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export & Share $selectedFormat Report", fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Options Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Export Configuration", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FilterChip(
                                selected = selectedFormat == "PDF",
                                onClick = { selectedFormat = "PDF" },
                                label = { Text("PDF Document Format") },
                                leadingIcon = { Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null) },
                                modifier = Modifier.weight(1f).testTag("select_pdf_format_chip")
                            )

                            FilterChip(
                                selected = selectedFormat == "CSV",
                                onClick = { selectedFormat = "CSV" },
                                label = { Text("CSV Matrix Format") },
                                leadingIcon = { Icon(imageVector = Icons.Default.TableChart, contentDescription = null) },
                                modifier = Modifier.weight(1f).testTag("select_csv_format_chip")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Include Escalated Hazard Logs", fontSize = 13.sp)
                            Switch(checked = includeHazards, onCheckedChange = { includeHazards = it })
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
                            Text("Formatted Audit Preview ($selectedFormat)", color = Color.White, fontWeight = FontWeight.Bold)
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
