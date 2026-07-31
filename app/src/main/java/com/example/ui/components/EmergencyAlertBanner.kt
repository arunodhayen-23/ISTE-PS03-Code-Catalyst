package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.NotificationAlertEntity
import com.example.ui.theme.*

@Composable
fun EmergencyAlertBanner(
    urgentAlerts: List<NotificationAlertEntity>,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val unreadUrgent = urgentAlerts.firstOrNull { it.severity == "Urgent" && !it.isRead }

    AnimatedVisibility(
        visible = unreadUrgent != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        unreadUrgent?.let { alert ->
            Card(
                colors = CardDefaults.cardColors(containerColor = FireRedContainer),
                border = androidx.compose.foundation.BorderStroke(1.dp, FireRedBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("emergency_alert_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .border(1.dp, FireRedBorder, RoundedCornerShape(10.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Critical Alert",
                            tint = FireRedPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = FireRedPrimary,
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = "URGENT",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                text = alert.title,
                                color = FireRedOnContainer,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = alert.message,
                            color = FireRedOnContainer.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                    }
                    IconButton(
                        onClick = { onDismiss(alert.id) },
                        modifier = Modifier.testTag("dismiss_urgent_alert_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Acknowledge Alert",
                            tint = FireRedPrimary
                        )
                    }
                }
            }
        }
    }
}

