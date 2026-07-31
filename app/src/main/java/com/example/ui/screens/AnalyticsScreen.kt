package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ComplianceChart
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.StatusOperational
import com.example.viewmodel.FireSafetyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: FireSafetyViewModel,
    onNavigateToExport: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val complianceRates = listOf(
        "HQ Bldg A" to 94,
        "Hub Whse B" to 78,
        "Annex C" to 88,
        "Data Ctr D" to 98
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detailed Usage Analytics", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_from_analytics")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToExport, modifier = Modifier.testTag("export_analytics_btn")) {
                        Icon(imageVector = Icons.Default.IosShare, contentDescription = "Export")
                    }
                }
            )
        },
        modifier = modifier.testTag("analytics_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Compliance Chart Component
            item {
                ComplianceChart(complianceRates = complianceRates)
            }

            // High Level Metrics Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = StatusOperational)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Operational Rate", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("92.4%", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = StatusOperational)
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = SeverityHigh)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Service Due Rate", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("7.6%", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = SeverityHigh)
                        }
                    }
                }
            }

            // Hazard Severity Distribution Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Hazard Severity Breakdown", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Incident resolution efficiency & field response times", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(modifier = Modifier.height(12.dp))

                        MetricBar(label = "Critical Severity Hazards", percentage = 0.15f, color = SeverityCritical, valueStr = "1 Active")
                        Spacer(modifier = Modifier.height(8.dp))
                        MetricBar(label = "High Severity Hazards", percentage = 0.30f, color = SeverityHigh, valueStr = "2 Active")
                        Spacer(modifier = Modifier.height(8.dp))
                        MetricBar(label = "Resolved Hazards", percentage = 0.85f, color = StatusOperational, valueStr = "12 Cleared")
                    }
                }
            }

            // Export PDF / CSV Banner
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Export Executive Compliance Report", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Download formatted CSV or PDF audit report", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                        }
                        Button(onClick = onNavigateToExport, modifier = Modifier.testTag("export_analytics_action_btn")) {
                            Text("Export")
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun MetricBar(
    label: String,
    percentage: Float,
    color: androidx.compose.ui.graphics.Color,
    valueStr: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(valueStr, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { percentage },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = color,
            trackColor = color.copy(alpha = 0.15f)
        )
    }
}
