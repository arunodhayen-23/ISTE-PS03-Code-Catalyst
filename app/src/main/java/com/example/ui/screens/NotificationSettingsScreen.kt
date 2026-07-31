package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.NotificationAlertEntity
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.StatusOperational
import com.example.viewmodel.FireSafetyViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    viewModel: FireSafetyViewModel,
    notifications: List<NotificationAlertEntity>,
    pushEnabled: Boolean,
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Push Alert Center & Customization", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_from_notifications")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier.testTag("notification_settings_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Notification Customization Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Customizable Push Notification Controls", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Cross-platform alert delivery preferences", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Real-Time Push Notifications", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Switch(checked = pushEnabled, onCheckedChange = { viewModel.togglePushNotifications(it) })
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("High-Priority Alarm Sound", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Switch(checked = soundEnabled, onCheckedChange = { viewModel.toggleSoundAlerts(it) })
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Emergency Haptic Vibration", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Switch(checked = vibrationEnabled, onCheckedChange = { viewModel.toggleVibrationAlerts(it) })
                        }
                    }
                }
            }

            // Real-Time Alert Feed Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Emergency & Audit Alerts Feed", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (notifications.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clearAllNotifications() }) {
                            Text("Clear All")
                        }
                    }
                }
            }

            // Notification Feed Items
            if (notifications.isEmpty()) {
                item {
                    Text("No active alerts in notification feed.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(notifications) { alert ->
                    NotificationCard(
                        alert = alert,
                        onRead = { viewModel.markNotificationRead(alert.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun NotificationCard(
    alert: NotificationAlertEntity,
    onRead: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd • HH:mm", Locale.US) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (alert.isRead) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (alert.severity == "Urgent") Icons.Default.Warning else Icons.Default.Notifications,
                contentDescription = null,
                tint = if (alert.severity == "Urgent") SeverityCritical else StatusOperational,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = alert.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = alert.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = dateFormat.format(Date(alert.timestamp)), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!alert.isRead) {
                IconButton(onClick = onRead, modifier = Modifier.testTag("mark_alert_read_btn")) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Mark Read", tint = StatusOperational)
                }
            }
        }
    }
}
