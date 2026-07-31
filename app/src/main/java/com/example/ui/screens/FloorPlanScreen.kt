package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.data.local.entities.FloorPlanEquipmentEntity
import com.example.ui.components.FloorCanvas
import com.example.ui.theme.*
import com.example.viewmodel.FireSafetyViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloorPlanScreen(
    viewModel: FireSafetyViewModel,
    selectedFloor: String,
    equipmentList: List<FloorPlanEquipmentEntity>,
    selectedEquipment: FloorPlanEquipmentEntity?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isAddMode by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var newPinX by remember { mutableFloatStateOf(0f) }
    var newPinY by remember { mutableFloatStateOf(0f) }

    var newEquipmentType by remember { mutableStateOf("Extinguisher") }
    var newSerialNo by remember { mutableStateOf("") }

    val floors = listOf("Floor 1", "Floor 2", "Basement", "Roof")

    Scaffold(
        containerColor = MinimalBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MinimalBackground),
                title = {
                    Column {
                        Text("Real-Time Floor Plan Mapping", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate900)
                        Text("Interactive Equipment & Hazard Markers", fontSize = 12.sp, color = Slate500)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_from_floor_plan")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Slate800)
                    }
                },
                actions = {
                    FilterChip(
                        selected = isAddMode,
                        onClick = { isAddMode = !isAddMode },
                        label = { Text(if (isAddMode) "Drop Pin Mode ON" else "Add Pin Mode", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        leadingIcon = { Icon(imageVector = Icons.Default.AddLocation, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FireRedPrimary,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White,
                            containerColor = MinimalSurface,
                            labelColor = Slate800
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isAddMode,
                            borderColor = MinimalBorder,
                            selectedBorderColor = FireRedPrimary
                        ),
                        modifier = Modifier.padding(end = 12.dp).testTag("toggle_add_pin_mode")
                    )
                }
            )
        },
        modifier = modifier.testTag("floor_plan_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Floor Selector Tabs
            ScrollableTabRow(
                selectedTabIndex = floors.indexOf(selectedFloor).coerceAtLeast(0),
                edgePadding = 0.dp,
                containerColor = MinimalBackground,
                contentColor = Slate900,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                floors.forEach { floor ->
                    Tab(
                        selected = selectedFloor == floor,
                        onClick = { viewModel.setFloor(floor) },
                        text = { Text(floor, fontWeight = if (selectedFloor == floor) FontWeight.Bold else FontWeight.Medium, fontSize = 13.sp) },
                        icon = { Icon(imageVector = Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        selectedContentColor = FireRedPrimary,
                        unselectedContentColor = Slate500
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Floor Blueprint Canvas
            FloorCanvas(
                floorLevel = selectedFloor,
                equipmentList = equipmentList,
                selectedEquipment = selectedEquipment,
                isAddMode = isAddMode,
                onEquipmentSelected = { viewModel.selectEquipment(it) },
                onAddPinLocationSelected = { x, y ->
                    newPinX = x
                    newPinY = y
                    showAddDialog = true
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Selected Equipment Details Sheet / Card
            AnimatedVisibility(visible = selectedEquipment != null) {
                selectedEquipment?.let { eq ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MinimalBorder),
                        modifier = Modifier.fillMaxWidth().testTag("equipment_details_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .border(1.dp, MinimalBorder, RoundedCornerShape(10.dp))
                                            .background(TileIndigoBG),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            tint = TileIndigoIcon,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(text = eq.equipmentType, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                                        Text(text = "Serial: ${eq.serialNumber}", fontSize = 12.sp, color = Slate500)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when (eq.status) {
                                        "Operational" -> StatusOperationalContainer
                                        "Needs Service" -> FlameOrangeContainer
                                        else -> FireRedContainer
                                    },
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        when (eq.status) {
                                            "Operational" -> StatusOperational.copy(alpha = 0.3f)
                                            "Needs Service" -> FlameOrangeSecondary.copy(alpha = 0.3f)
                                            else -> FireRedBorder
                                        }
                                    )
                                ) {
                                    Text(
                                        text = eq.status,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (eq.status) {
                                            "Operational" -> StatusOperational
                                            "Needs Service" -> FlameOrangeSecondary
                                            else -> FireRedPrimary
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.US) }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Last Inspected", fontSize = 11.sp, color = Slate500)
                                    Text(dateFormat.format(Date(eq.lastInspectionDate)), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate900)
                                }
                                Column {
                                    Text("Next Due Date", fontSize = 11.sp, color = Slate500)
                                    Text(dateFormat.format(Date(eq.nextInspectionDue)), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate900)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.updateEquipmentStatus(eq, "Operational") },
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusOperational),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("mark_operational_btn")
                                ) {
                                    Text("Operational", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { viewModel.updateEquipmentStatus(eq, "Needs Service") },
                                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrangeSecondary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("mark_service_btn")
                                ) {
                                    Text("Needs Service", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { viewModel.updateEquipmentStatus(eq, "Hazard Present") },
                                    colors = ButtonDefaults.buttonColors(containerColor = FireRedPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("mark_hazard_btn")
                                ) {
                                    Text("Flag Hazard", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            if (selectedEquipment == null) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text(
                        text = " Tap any equipment icon on the floor plan above to view details or update service status.",
                        fontSize = 12.sp,
                        color = Slate500,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }

    // Add New Pin Modal Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = MinimalSurface,
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addEquipmentPin(newEquipmentType, newSerialNo, newPinX, newPinY)
                        showAddDialog = false
                        isAddMode = false
                        newSerialNo = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("confirm_add_equipment_pin")
                ) {
                    Text("Save Equipment Pin", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = Slate500)
                }
            },
            title = { Text("Add Safety Equipment Pin", fontWeight = FontWeight.Bold, color = Slate900) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Selected Location: X: ${newPinX.toInt()}%, Y: ${newPinY.toInt()}% on $selectedFloor", fontSize = 12.sp, color = Slate500)

                    Text("Equipment Type:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                    val types = listOf("Extinguisher", "Smoke Detector", "Fire Hydrant", "Emergency Exit", "Alarm Panel", "Sprinkler")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(types) { type ->
                            FilterChip(
                                selected = newEquipmentType == type,
                                onClick = { newEquipmentType = type },
                                label = { Text(type, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FireRedPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = newSerialNo,
                        onValueChange = { newSerialNo = it },
                        label = { Text("Serial / Asset Tag #") },
                        placeholder = { Text("e.g., FE-990422") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("new_pin_serial_input")
                    )
                }
            }
        )
    }
}

