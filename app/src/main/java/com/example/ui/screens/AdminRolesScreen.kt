package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.theme.StatusOperational
import com.example.viewmodel.FireSafetyViewModel
import com.example.viewmodel.PermissionState
import com.example.viewmodel.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminRolesScreen(
    viewModel: FireSafetyViewModel,
    currentRole: UserRole,
    permissions: PermissionState,
    isBiometricEnabled: Boolean,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Oversight & Security RBAC", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_from_admin")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier.testTag("admin_roles_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Role Switcher Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Active Role Authentication", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        UserRole.entries.forEach { role ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = currentRole == role,
                                    onClick = { viewModel.switchRole(role) },
                                    modifier = Modifier.testTag("select_role_${role.name}")
                                )
                                Column {
                                    Text(role.displayName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        when (role) {
                                            UserRole.INSPECTOR -> "Field Technician - Conducts audits & reports floor hazards"
                                            UserRole.SAFETY_OFFICER -> "Safety Officer - Resolves hazards & escalates alerts"
                                            UserRole.ADMIN -> "System Admin - Full permission access & staff management"
                                        },
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Custom Staff Permissions Matrix Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Role-Based Access Control (RBAC) Matrix", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Custom permission levels for active staff member", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(modifier = Modifier.height(12.dp))

                        PermissionToggleRow("Perform Safety Inspections", permissions.canPerformInspection) {
                            viewModel.togglePermission("canPerformInspection", it)
                        }
                        PermissionToggleRow("Escalate Emergency Hazards", permissions.canEscalateHazard) {
                            viewModel.togglePermission("canEscalateHazard", it)
                        }
                        PermissionToggleRow("Manage Staff Roles & RBAC", permissions.canManageStaffRoles) {
                            viewModel.togglePermission("canManageStaffRoles", it)
                        }
                        PermissionToggleRow("Export PDF/CSV Audit Reports", permissions.canExportReports) {
                            viewModel.togglePermission("canExportReports", it)
                        }
                        PermissionToggleRow("Resolve Offline Sync Conflicts", permissions.canResolveConflicts) {
                            viewModel.togglePermission("canResolveConflicts", it)
                        }
                    }
                }
            }

            // Biometric & OAuth Security Settings Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null, tint = StatusOperational)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Biometric Security & OAuth Protection", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Biometric Login Protection", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Require fingerprint / face unlock for field audits", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = isBiometricEnabled,
                                onCheckedChange = { viewModel.toggleBiometrics(it) },
                                modifier = Modifier.testTag("toggle_biometric_switch")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { viewModel.authenticateBiometrics(false) },
                            modifier = Modifier.fillMaxWidth().testTag("lock_app_biometric_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test Lock & Biometric Challenge")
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
fun PermissionToggleRow(
    title: String,
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Switch(
            checked = isEnabled,
            onCheckedChange = onToggle
        )
    }
}
