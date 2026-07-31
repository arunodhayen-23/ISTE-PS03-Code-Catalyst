package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun SyncStatusChip(
    isOnline: Boolean,
    pendingSyncCount: Int,
    isSyncing: Boolean,
    onToggleOnline: () -> Unit,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chipBg = if (isOnline) StatusOperationalContainer else FlameOrangeContainer
    val contentColor = if (isOnline) StatusOperational else FlameOrangeSecondary

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = chipBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, contentColor.copy(alpha = 0.3f)),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onToggleOnline() }
            .testTag("sync_status_chip")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(contentColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = contentColor
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = if (isOnline) "Cloud Sync" else "Field Offline",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = contentColor
            )
            if (pendingSyncCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Badge(
                    containerColor = StatusPendingSync,
                    contentColor = Color.White
                ) {
                    Text("$pendingSyncCount", fontSize = 10.sp)
                }
            }
            if (isSyncing) {
                Spacer(modifier = Modifier.width(6.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    strokeWidth = 2.dp,
                    color = contentColor
                )
            }
        }
    }
}

