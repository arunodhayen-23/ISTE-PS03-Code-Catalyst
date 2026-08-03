package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.MaintenanceLogEntity
import com.example.ui.theme.*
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
    var selectedTab by remember { mutableStateOf(0) } // 0: Upcoming Reminders, 1: Service Audit History
    var searchQuery by remember { mutableStateOf("") }
    var filterCategory by remember { mutableStateOf("All") } // All, Overdue, Due Soon
    var showNewLogDialog by remember { mutableStateOf(false) }
    var showScheduleReminderDialog by remember { mutableStateOf(false) }

    // Form inputs for new service / reminder
    var serialNo by remember { mutableStateOf("") }
    var equipmentType by remember { mutableStateOf("Extinguisher") }
    var serviceType by remember { mutableStateOf("Routine Inspection") }
    var notes by remember { mutableStateOf("") }
    var reminderDaysAhead by remember { mutableStateOf("30") }

    val filteredLogs = logs.filter {
        it.equipmentSerialNumber.contains(searchQuery, ignoreCase = true) ||
        it.equipmentType.contains(searchQuery, ignoreCase = true) ||
        it.servicedBy.contains(searchQuery, ignoreCase = true)
    }

    val now = System.currentTimeMillis()
    val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000

    val overdueCount = logs.count { it.nextDueDate < now }
    val dueSoonCount = logs.count { it.nextDueDate >= now && it.nextDueDate <= now + thirtyDaysMs }

    Scaffold(
        containerColor = MinimalBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MinimalBackground),
                title = {
                    Column {
                        Text("Maintenance & Service Schedule", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Slate900)
                        Text("Equipment Service Reminders & Serial Audit Trail", fontSize = 11.sp, color = Slate500)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_from_maintenance")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Slate900)
                    }
                },
                actions = {
                    IconButton(onClick = { showScheduleReminderDialog = true }) {
                        Icon(imageVector = Icons.Default.AddAlarm, contentDescription = "Schedule Reminder", tint = FireRedPrimary)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewLogDialog = true },
                containerColor = Slate900,
                contentColor = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("add_maintenance_log_fab")
            ) {
                Row(modifier = Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Build, contentDescription = "Log Service", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Service", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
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
            // Main Navigation Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MinimalBackground,
                contentColor = Slate900,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Maintenance Reminders", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            if (overdueCount > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Badge(containerColor = FireRedPrimary, contentColor = Color.White) {
                                    Text("$overdueCount")
                                }
                            }
                        }
                    },
                    selectedContentColor = FireRedPrimary,
                    unselectedContentColor = Slate500
                )

                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Service History", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    },
                    selectedContentColor = FireRedPrimary,
                    unselectedContentColor = Slate500
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == 0) {
                // Maintenance Reminders & Schedule View
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReminderSummaryCard(
                        title = "Overdue Service",
                        count = "$overdueCount Equipment",
                        bgColor = FireRedContainer,
                        borderColor = FireRedBorder,
                        textColor = FireRedPrimary,
                        icon = Icons.Default.Warning,
                        onClick = { filterCategory = "Overdue" },
                        modifier = Modifier.weight(1f)
                    )

                    ReminderSummaryCard(
                        title = "Due within 30 Days",
                        count = "$dueSoonCount Equipment",
                        bgColor = FlameOrangeContainer,
                        borderColor = FlameOrangeSecondary.copy(alpha = 0.3f),
                        textColor = FlameOrangeSecondary,
                        icon = Icons.Default.Schedule,
                        onClick = { filterCategory = "Due Soon" },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("All", "Overdue", "Due Soon").forEach { cat ->
                        FilterChip(
                            selected = filterCategory == cat,
                            onClick = { filterCategory = cat },
                            label = { Text(cat, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Slate900,
                                selectedLabelColor = Color.White,
                                containerColor = MinimalSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = filterCategory == cat, borderColor = MinimalBorder)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val reminderList = remember(logs, filterCategory) {
                    when (filterCategory) {
                        "Overdue" -> logs.filter { it.nextDueDate < now }
                        "Due Soon" -> logs.filter { it.nextDueDate >= now && it.nextDueDate <= now + thirtyDaysMs }
                        else -> logs
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(reminderList) { item ->
                        MaintenanceReminderCard(
                            log = item,
                            onPerformService = {
                                serialNo = item.equipmentSerialNumber
                                equipmentType = item.equipmentType
                                showNewLogDialog = true
                            }
                        )
                    }

                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }

            } else {
                // Service History Audit Logs View
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search Serial #, Type, or Technician") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Slate500) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("maintenance_search_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredLogs) { log ->
                        MaintenanceLogCard(log = log)
                    }

                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // Schedule Maintenance Reminder Dialog
    if (showScheduleReminderDialog) {
        AlertDialog(
            onDismissRequest = { showScheduleReminderDialog = false },
            containerColor = MinimalSurface,
            confirmButton = {
                Button(
                    onClick = {
                        if (serialNo.isNotBlank()) {
                            val days = reminderDaysAhead.toIntOrNull() ?: 30
                            val futureDueDate = System.currentTimeMillis() + (days * 24L * 60 * 60 * 1000)
                            viewModel.addMaintenanceLog(
                                serialNumber = serialNo,
                                equipmentType = equipmentType,
                                serviceType = "Scheduled Maintenance Reminder",
                                notes = "Automated reminder scheduled for $serviceType ($notes)"
                            )
                            showScheduleReminderDialog = false
                            serialNo = ""
                            notes = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("save_scheduled_reminder_btn")
                ) {
                    Text("Schedule Reminder", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showScheduleReminderDialog = false }) { Text("Cancel", color = Slate500) }
            },
            title = { Text("Schedule Maintenance Reminder", fontWeight = FontWeight.Bold, color = Slate900) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = serialNo,
                        onValueChange = { serialNo = it },
                        label = { Text("Equipment Serial #") },
                        placeholder = { Text("e.g., EXT-99104") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("reminder_serial_input")
                    )

                    Text("Equipment Type:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Slate900)
                    val types = listOf("Extinguisher", "Smoke Detector", "Hydrant", "Alarm Panel")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        types.forEach { t ->
                            FilterChip(
                                selected = equipmentType == t,
                                onClick = { equipmentType = t },
                                label = { Text(t, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = FireRedPrimary, selectedLabelColor = Color.White)
                            )
                        }
                    }

                    Text("Reminder Interval:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Slate900)
                    val intervals = listOf("15 Days", "30 Days", "90 Days", "180 Days")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        intervals.forEach { inv ->
                            val daysStr = inv.split(" ")[0]
                            FilterChip(
                                selected = reminderDaysAhead == daysStr,
                                onClick = { reminderDaysAhead = daysStr },
                                label = { Text(inv, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Reminder Notes / Instructions") },
                        placeholder = { Text("e.g. Annual hydrostatic pressure test due.") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }

    // Log Completed Service Dialog
    if (showNewLogDialog) {
        AlertDialog(
            onDismissRequest = { showNewLogDialog = false },
            containerColor = MinimalSurface,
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
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("save_maintenance_log_btn")
                ) {
                    Text("Save Service Record", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewLogDialog = false }) { Text("Cancel", color = Slate500) }
            },
            title = { Text("Log Equipment Service Action", fontWeight = FontWeight.Bold, color = Slate900) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = serialNo,
                        onValueChange = { serialNo = it },
                        label = { Text("Equipment Serial Number #") },
                        placeholder = { Text("e.g., FE-100293") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("service_serial_input")
                    )

                    Text("Equipment Type:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Slate900)
                    val types = listOf("Extinguisher", "Fire Hydrant", "Smoke Detector", "Alarm Panel")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        types.take(3).forEach { t ->
                            FilterChip(
                                selected = equipmentType == t,
                                onClick = { equipmentType = t },
                                label = { Text(t, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) }
                            )
                        }
                    }

                    Text("Service Performed:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Slate900)
                    val services = listOf("Routine Inspection", "Refill", "Hydrostatic Test", "Repair")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        services.take(2).forEach { s ->
                            FilterChip(
                                selected = serviceType == s,
                                onClick = { serviceType = s },
                                label = { Text(s, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Service Notes & Tech Observations") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(80.dp)
                    )
                }
            }
        )
    }
}

@Composable
private fun ReminderSummaryCard(
    title: String,
    count: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = textColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Slate500)
                Text(count, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textColor)
            }
        }
    }
}

@Composable
fun MaintenanceReminderCard(
    log: MaintenanceLogEntity,
    onPerformService: () -> Unit
) {
    val dueFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.US) }
    val isOverdue = log.nextDueDate < System.currentTimeMillis()

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isOverdue) FireRedBorder else MinimalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isOverdue) FireRedContainer else TileOrangeBG),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isOverdue) Icons.Default.Warning else Icons.Default.Schedule,
                            contentDescription = null,
                            tint = if (isOverdue) FireRedPrimary else FlameOrangeSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Serial: ${log.equipmentSerialNumber}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                        Text("${log.equipmentType} • ${log.serviceType}", fontSize = 12.sp, color = Slate500)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isOverdue) FireRedPrimary else FlameOrangeSecondary
                ) {
                    Text(
                        text = if (isOverdue) "OVERDUE" else "DUE SOON",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Next Scheduled Due Date:", fontSize = 11.sp, color = Slate500)
                    Text(dueFormat.format(Date(log.nextDueDate)), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isOverdue) FireRedPrimary else Slate900)
                }

                Button(
                    onClick = onPerformService,
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Complete Service", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MaintenanceLogCard(log: MaintenanceLogEntity) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.US) }
    val dueFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.US) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MinimalBorder),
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
                    fontSize = 14.sp,
                    color = Slate900
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = StatusOperationalContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, StatusOperational.copy(alpha = 0.3f))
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
            Text(text = "Type: ${log.equipmentType} • Serviced By: ${log.servicedBy}", fontSize = 12.sp, color = Slate500)

            if (log.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Notes: ${log.notes}", fontSize = 12.sp, color = Slate700)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Serviced: ${dateFormat.format(Date(log.timestamp))}", fontSize = 11.sp, color = Slate500)
                Text("Next Inspection Due: ${dueFormat.format(Date(log.nextDueDate))}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate900)
            }
        }
    }
}

