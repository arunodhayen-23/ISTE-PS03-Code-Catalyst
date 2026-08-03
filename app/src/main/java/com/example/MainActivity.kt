package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.BiometricAuthModal
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.FireSafetyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FireSafetyApp()
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object FloorPlan : Screen("floor_plan", "Floor Plan", Icons.Default.Map)
    object Inspection : Screen("inspection", "Inspect", Icons.Default.Assignment)
    object Hazards : Screen("hazards", "Hazards", Icons.Default.Warning)
    object Maintenance : Screen("maintenance", "Maintenance", Icons.Default.Build)
    object Sync : Screen("sync", "Sync", Icons.Default.CloudSync)
    object Analytics : Screen("analytics", "Analytics", Icons.Default.BarChart)
    object Admin : Screen("admin", "Admin", Icons.Default.AdminPanelSettings)
    object Notifications : Screen("notifications", "Notifications", Icons.Default.Notifications)
    object Export : Screen("export", "Export", Icons.Default.PictureAsPdf)
    object EmergencyResponse : Screen("emergency_response", "Emergency", Icons.Default.Shield)
}

@Composable
fun FireSafetyApp() {
    val viewModel: FireSafetyViewModel = viewModel()
    val navController = rememberNavController()

    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val isBiometricAuthenticated by viewModel.isBiometricAuthenticated.collectAsStateWithLifecycle()

    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val conflictResolutionMode by viewModel.conflictResolutionMode.collectAsStateWithLifecycle()

    val selectedFloor by viewModel.selectedFloor.collectAsStateWithLifecycle()
    val selectedEquipment by viewModel.selectedEquipment.collectAsStateWithLifecycle()

    val inspections by viewModel.inspections.collectAsStateWithLifecycle()
    val hazards by viewModel.hazards.collectAsStateWithLifecycle()
    val floorEquipment by viewModel.floorEquipment.collectAsStateWithLifecycle()
    val maintenanceLogs by viewModel.maintenanceLogs.collectAsStateWithLifecycle()
    val syncQueue by viewModel.syncQueue.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    val pushEnabled by viewModel.pushNotificationsEnabled.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundAlertsEnabled.collectAsStateWithLifecycle()
    val vibrationEnabled by viewModel.vibrationAlertsEnabled.collectAsStateWithLifecycle()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()

    val openHazardsCount = hazards.count { it.status != "Resolved" }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.FloorPlan,
        Screen.Inspection,
        Screen.Hazards,
        Screen.Sync
    )

    // Biometric Security Check Overlay Modal
    BiometricAuthModal(
        isAuthenticated = isBiometricAuthenticated,
        onAuthenticate = { viewModel.authenticateBiometrics(it) }
    )

    Scaffold(
        bottomBar = {
            if (bottomNavItems.any { it.route == currentRoute }) {
                NavigationBar(modifier = Modifier.testTag("bottom_navigation_bar")) {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (screen == Screen.Sync && syncQueue.isNotEmpty()) {
                                            Badge { Text("${syncQueue.size}") }
                                        } else if (screen == Screen.Hazards && openHazardsCount > 0) {
                                            Badge { Text("$openHazardsCount") }
                                        }
                                    }
                                ) {
                                    Icon(imageVector = screen.icon, contentDescription = screen.title)
                                }
                            },
                            label = { Text(screen.title) },
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    isOnline = isOnline,
                    pendingSyncCount = syncQueue.size,
                    isSyncing = isSyncing,
                    inspections = inspections,
                    openHazardsCount = openHazardsCount,
                    currentRole = currentRole,
                    onNavigateToFloorPlan = { navController.navigate(Screen.FloorPlan.route) },
                    onNavigateToInspection = { navController.navigate(Screen.Inspection.route) },
                    onNavigateToHazards = { navController.navigate(Screen.Hazards.route) },
                    onNavigateToMaintenance = { navController.navigate(Screen.Maintenance.route) },
                    onNavigateToSync = { navController.navigate(Screen.Sync.route) },
                    onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                    onNavigateToExport = { navController.navigate(Screen.Export.route) },
                    onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) },
                    onNavigateToAdmin = { navController.navigate(Screen.Admin.route) },
                    onNavigateToEmergencyResponse = { navController.navigate(Screen.EmergencyResponse.route) }
                )
            }

            composable(Screen.EmergencyResponse.route) {
                EmergencyResponseDashboardScreen(
                    viewModel = viewModel,
                    hazards = hazards,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToFloorPlan = { navController.navigate(Screen.FloorPlan.route) }
                )
            }

            composable(Screen.FloorPlan.route) {
                FloorPlanScreen(
                    viewModel = viewModel,
                    selectedFloor = selectedFloor,
                    equipmentList = floorEquipment,
                    selectedEquipment = selectedEquipment,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Inspection.route) {
                InspectionScreen(
                    viewModel = viewModel,
                    isOnline = isOnline,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Hazards.route) {
                HazardManagementScreen(
                    viewModel = viewModel,
                    hazards = hazards,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Maintenance.route) {
                MaintenanceScreen(
                    viewModel = viewModel,
                    logs = maintenanceLogs,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Sync.route) {
                SyncDashboardScreen(
                    viewModel = viewModel,
                    isOnline = isOnline,
                    isSyncing = isSyncing,
                    syncQueue = syncQueue,
                    conflictResolutionMode = conflictResolutionMode,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Analytics.route) {
                AnalyticsScreen(
                    viewModel = viewModel,
                    onNavigateToExport = { navController.navigate(Screen.Export.route) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Admin.route) {
                AdminRolesScreen(
                    viewModel = viewModel,
                    currentRole = currentRole,
                    permissions = permissions,
                    isBiometricEnabled = isBiometricEnabled,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Notifications.route) {
                NotificationSettingsScreen(
                    viewModel = viewModel,
                    notifications = notifications,
                    pushEnabled = pushEnabled,
                    soundEnabled = soundEnabled,
                    vibrationEnabled = vibrationEnabled,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Export.route) {
                ReportExportScreen(
                    viewModel = viewModel,
                    inspections = inspections,
                    hazards = hazards,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
