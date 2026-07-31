package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.StatusOperational

@Composable
fun ComplianceChart(
    complianceRates: List<Pair<String, Int>>, // Facility & score
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("compliance_analytics_chart")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Facility Compliance Trend (%)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Centralized real-time compliance metrics across facilities",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Custom Canvas Bar Chart
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val w = size.width
                val h = size.height
                val barWidth = w / (complianceRates.size * 2f)

                complianceRates.forEachIndexed { idx, (facility, score) ->
                    val barHeight = (score / 100f) * h
                    val x = (idx * 2 + 0.5f) * barWidth
                    val y = h - barHeight

                    val barColor = when {
                        score >= 85 -> StatusOperational
                        score >= 70 -> SeverityHigh
                        else -> SeverityCritical
                    }

                    // Draw Bar
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
                    )

                    // Baseline Grid
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.3f),
                        start = Offset(0f, h),
                        end = Offset(w, h),
                        strokeWidth = 2f
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Legend Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                complianceRates.forEach { (facility, score) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = facility,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$score%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (score >= 85) StatusOperational else SeverityCritical
                        )
                    }
                }
            }
        }
    }
}
