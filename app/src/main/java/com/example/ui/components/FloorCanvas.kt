package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.FloorPlanEquipmentEntity
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.StatusOperational
import kotlin.math.pow
import kotlin.math.sqrt

@Composable
fun FloorCanvas(
    floorLevel: String,
    equipmentList: List<FloorPlanEquipmentEntity>,
    selectedEquipment: FloorPlanEquipmentEntity?,
    isAddMode: Boolean,
    onEquipmentSelected: (FloorPlanEquipmentEntity?) -> Unit,
    onAddPinLocationSelected: (xPercent: Float, yPercent: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var canvasSize by remember { mutableStateOf(Size.Zero) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(380.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF161920))
            .border(1.dp, Color(0xFF2C313E), RoundedCornerShape(16.dp))
            .pointerInput(equipmentList, isAddMode) {
                detectTapGestures { offset ->
                    if (canvasSize.width > 0 && canvasSize.height > 0) {
                        val xPercent = (offset.x / canvasSize.width) * 100f
                        val yPercent = (offset.y / canvasSize.height) * 100f

                        if (isAddMode) {
                            onAddPinLocationSelected(xPercent, yPercent)
                        } else {
                            // Find nearest equipment pin within touch radius
                            val clicked = equipmentList.minByOrNull { eq ->
                                val pinX = (eq.xPosPercent / 100f) * canvasSize.width
                                val pinY = (eq.yPosPercent / 100f) * canvasSize.height
                                sqrt((offset.x - pinX).pow(2) + (offset.y - pinY).pow(2))
                            }
                            if (clicked != null) {
                                val pinX = (clicked.xPosPercent / 100f) * canvasSize.width
                                val pinY = (clicked.yPosPercent / 100f) * canvasSize.height
                                val dist = sqrt((offset.x - pinX).pow(2) + (offset.y - pinY).pow(2))
                                if (dist < 80f) { // Touch target 80px radius
                                    onEquipmentSelected(clicked)
                                } else {
                                    onEquipmentSelected(null)
                                }
                            } else {
                                onEquipmentSelected(null)
                            }
                        }
                    }
                }
            }
            .testTag("floor_plan_canvas")
    ) {
        // Architectural Grid & Blueprint Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            canvasSize = size
            val w = size.width
            val h = size.height

            // Outer Building Perimeter
            drawRoundRect(
                color = Color(0xFF383E4E),
                topLeft = Offset(w * 0.05f, h * 0.05f),
                size = Size(w * 0.9f, h * 0.9f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
                style = Stroke(width = 4f)
            )

            // Room Walls
            val wallColor = Color(0xFF2A2F3D)
            // Vertical Wall 1
            drawLine(
                color = wallColor,
                start = Offset(w * 0.35f, h * 0.05f),
                end = Offset(w * 0.35f, h * 0.65f),
                strokeWidth = 3f
            )
            // Vertical Wall 2
            drawLine(
                color = wallColor,
                start = Offset(w * 0.70f, h * 0.35f),
                end = Offset(w * 0.70f, h * 0.95f),
                strokeWidth = 3f
            )
            // Horizontal Corridor Line
            drawLine(
                color = wallColor,
                start = Offset(w * 0.05f, h * 0.65f),
                end = Offset(w * 0.95f, h * 0.65f),
                strokeWidth = 3f
            )

            // Stairwell / Exit Path Indicators
            val exitPath = Path().apply {
                moveTo(w * 0.10f, h * 0.90f)
                lineTo(w * 0.10f, h * 0.70f)
                lineTo(w * 0.50f, h * 0.70f)
                lineTo(w * 0.90f, h * 0.70f)
            }
            drawPath(
                path = exitPath,
                color = Color(0xFF1E3A2B),
                style = Stroke(width = 6f)
            )
        }

        // Overlay Equipment Pins
        equipmentList.forEach { eq ->
            val isSelected = selectedEquipment?.id == eq.id
            val pinColor = when (eq.status) {
                "Operational" -> StatusOperational
                "Needs Service" -> SeverityHigh
                "Expired", "Hazard Present", "Missing" -> SeverityCritical
                else -> Color.Gray
            }

            Box(
                modifier = Modifier
                    .offset(
                        x = (eq.xPosPercent / 100f * 320).dp, // Dynamic positioning
                        y = (eq.yPosPercent / 100f * 320).dp
                    )
                    .size(if (isSelected) 44.dp else 36.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White else pinColor)
                    .border(
                        width = if (isSelected) 3.dp else 2.dp,
                        color = if (isSelected) pinColor else Color.White,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getEquipmentIcon(eq.equipmentType),
                    contentDescription = eq.equipmentType,
                    tint = if (isSelected) pinColor else Color.White,
                    modifier = Modifier.size(if (isSelected) 24.dp else 20.dp)
                )
            }
        }

        // Overlay Floor Tag
        Surface(
            color = Color.Black.copy(alpha = 0.7f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Layers,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$floorLevel Architectural Blueprint",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isAddMode) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
            ) {
                Text(
                    text = "📍 Tap anywhere on the floor plan to drop a safety equipment pin",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

fun getEquipmentIcon(equipmentType: String): ImageVector {
    return when (equipmentType) {
        "Extinguisher" -> Icons.Default.FireExtinguisher
        "Smoke Detector" -> Icons.Default.Sensors
        "Fire Hydrant" -> Icons.Default.WaterDrop
        "Emergency Exit" -> Icons.Default.ExitToApp
        "Alarm Panel" -> Icons.Default.NotificationsActive
        "Sprinkler" -> Icons.Default.InvertColors
        else -> Icons.Default.Shield
    }
}
