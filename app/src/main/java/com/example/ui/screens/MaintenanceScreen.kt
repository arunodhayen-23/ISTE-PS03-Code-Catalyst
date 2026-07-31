package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.MaintenanceLogEntity
import com.example.ui.theme.StatusOperational
import com.example.viewmodel.FireSafetyViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceScreen(
    viewModel: FireSafetyViewModel,
    logs: List<MaintenanceLogEntity>,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showNewLogDialog by remember { mutableStateOf(false) }

    var serialNo by remember { mutableStateOf("") }
    var equipmentType by remember { mutableStateOf("Extinguisher") }
    var serviceType by remember { mutableStateOf("Routine Inspection") }
    var notes by remember { mutableStateOf("") }

    val filteredLogs = logs.filter {
        it.equipmentSerialNumber.contains(searchQuery, ignoreCase = true) ||
        it.equipmentType.contains(searchQuery, ignoreCase = true) ||
        it.servicedBy.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historical Maintenance & Equipment Audits", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_from_maintenance")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewLogDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("add_maintenance_log_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Log Service")
            }
        },
        modifier = modifier.testTag("maintenance_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Serial Lookup Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search Serial #, Type, or Technician") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).testTag("maintenance_search_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Maintenance Audit Log List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredLogs) { log ->
                    MaintenanceLogCard(log = log)
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    if (showNewLogDialog) {
        AlertDialog(
            onDismissRequest = { showNewLogDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (serialNo.isNotBlank()) {
                            viewModel.addMaintenanceLog(serialNo, equipmentType, serviceType, notes)
                            showNewLogDialog = false
                            serialNo = ""
                            notes = ""
                        }
                    },
                    modifier = Modifier.testTag("save_maintenance_log_btn")
                ) {
                    Text("Save Service Record")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewLogDialog = false }) { Text("Cancel") }
            },
            title = { Text("Log Equipment Maintenance Service") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = serialNo,
                        onValueChange = { serialNo = it },
                        label = { Text("Equipment Serial Number #") },
                        placeholder = { Text("e.g., FE-100293") },
                        modifier = Modifier.fillMaxWidth().testTag("service_serial_input")
                    )

                    Text("Equipment Type:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val types = listOf("Extinguisher", "Fire Hydrant", "Smoke Detector", "Alarm Panel")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        types.take(3).forEach { t ->
                            FilterChip(
                                selected = equipmentType == t,
                                onClick = { equipmentType = t },
                                label = { Text(t, fontSize = 10.sp) }
                            )
                        }
                    }

                    Text("Service Performed:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val services = listOf("Routine Inspection", "Refill", "Hydrostatic Test", "Repair")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        services.take(2).forEach { s ->
                            FilterChip(
                                selected = serviceType == s,
                                onClick = { serviceType = s },
                                label = { Text(s, fontSize = 10.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Service Notes & Readings") },
                        modifier = Modifier.fillMaxWidth().height(80.dp)
                    )
                }
            }
        )
    }
}

@Composable
fun MaintenanceLogCard(log: MaintenanceLogEntity) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.US) }
    val dueFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.US) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Serial: ${log.equipmentSerialNumber}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = StatusOperational.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = log.serviceType,
                        color = StatusOperational,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Type: ${log.equipmentType} • Serviced By: ${log.servicedBy}", fontSize = 12.sp)

            if (log.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Notes: ${log.notes}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Serviced: ${dateFormat.format(Date(log.timestamp))}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Next Inspection Due: ${dueFormat.format(Date(log.nextDueDate))}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
