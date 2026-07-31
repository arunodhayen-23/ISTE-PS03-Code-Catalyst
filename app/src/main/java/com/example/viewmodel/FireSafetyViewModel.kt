package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entities.*
import com.example.data.repository.FireSafetyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class UserRole(val displayName: String) {
    INSPECTOR("Field Inspector"),
    SAFETY_OFFICER("Safety Officer"),
    ADMIN("System Admin")
}

data class PermissionState(
    val canPerformInspection: Boolean = true,
    val canEscalateHazard: Boolean = true,
    val canManageStaffRoles: Boolean = false,
    val canExportReports: Boolean = true,
    val canResolveConflicts: Boolean = true,
    val canConfigureCloud: Boolean = false
)

class FireSafetyViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = FireSafetyRepository(
        inspectionDao = db.inspectionDao(),
        floorPlanDao = db.floorPlanDao(),
        hazardDao = db.hazardDao(),
        maintenanceDao = db.maintenanceDao(),
        syncDao = db.syncDao(),
        notificationDao = db.notificationDao()
    )

    // Active User Role & Biometrics State
    private val _currentRole = MutableStateFlow(UserRole.INSPECTOR)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _permissions = MutableStateFlow(PermissionState())
    val permissions: StateFlow<PermissionState> = _permissions.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(true)
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    private val _isBiometricAuthenticated = MutableStateFlow(true)
    val isBiometricAuthenticated: StateFlow<Boolean> = _isBiometricAuthenticated.asStateFlow()

    // Offline & Sync Engine State
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _conflictResolutionMode = MutableStateFlow("CLIENT_WINS") // CLIENT_WINS, SERVER_WINS, SMART_MERGE
    val conflictResolutionMode: StateFlow<String> = _conflictResolutionMode.asStateFlow()

    // Floor Plan Interactive State
    private val _selectedFloor = MutableStateFlow("Floor 1")
    val selectedFloor: StateFlow<String> = _selectedFloor.asStateFlow()

    private val _selectedEquipment = MutableStateFlow<FloorPlanEquipmentEntity?>(null)
    val selectedEquipment: StateFlow<FloorPlanEquipmentEntity?> = _selectedEquipment.asStateFlow()

    // Push Notifications & Urgent Banner State
    private val _pushNotificationsEnabled = MutableStateFlow(true)
    val pushNotificationsEnabled: StateFlow<Boolean> = _pushNotificationsEnabled.asStateFlow()

    private val _soundAlertsEnabled = MutableStateFlow(true)
    val soundAlertsEnabled: StateFlow<Boolean> = _soundAlertsEnabled.asStateFlow()

    private val _vibrationAlertsEnabled = MutableStateFlow(true)
    val vibrationAlertsEnabled: StateFlow<Boolean> = _vibrationAlertsEnabled.asStateFlow()

    // Repository Flows
    val inspections: StateFlow<List<InspectionEntity>> = repository.allInspections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hazards: StateFlow<List<HazardReportEntity>> = repository.allHazards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEquipment: StateFlow<List<FloorPlanEquipmentEntity>> = repository.allEquipment
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val floorEquipment: StateFlow<List<FloorPlanEquipmentEntity>> = _selectedFloor.flatMapLatest { floor ->
        repository.getEquipmentForFloor(floor)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val maintenanceLogs: StateFlow<List<MaintenanceLogEntity>> = repository.allMaintenanceLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncQueue: StateFlow<List<SyncQueueEntity>> = repository.syncQueue
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationAlertEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
            updatePermissionsForRole(_currentRole.value)
        }
    }

    fun switchRole(role: UserRole) {
        _currentRole.value = role
        updatePermissionsForRole(role)
    }

    private fun updatePermissionsForRole(role: UserRole) {
        _permissions.value = when (role) {
            UserRole.INSPECTOR -> PermissionState(
                canPerformInspection = true,
                canEscalateHazard = true,
                canManageStaffRoles = false,
                canExportReports = true,
                canResolveConflicts = false,
                canConfigureCloud = false
            )
            UserRole.SAFETY_OFFICER -> PermissionState(
                canPerformInspection = true,
                canEscalateHazard = true,
                canManageStaffRoles = false,
                canExportReports = true,
                canResolveConflicts = true,
                canConfigureCloud = true
            )
            UserRole.ADMIN -> PermissionState(
                canPerformInspection = true,
                canEscalateHazard = true,
                canManageStaffRoles = true,
                canExportReports = true,
                canResolveConflicts = true,
                canConfigureCloud = true
            )
        }
    }

    fun togglePermission(permissionKey: String, enabled: Boolean) {
        val current = _permissions.value
        _permissions.value = when (permissionKey) {
            "canPerformInspection" -> current.copy(canPerformInspection = enabled)
            "canEscalateHazard" -> current.copy(canEscalateHazard = enabled)
            "canManageStaffRoles" -> current.copy(canManageStaffRoles = enabled)
            "canExportReports" -> current.copy(canExportReports = enabled)
            "canResolveConflicts" -> current.copy(canResolveConflicts = enabled)
            "canConfigureCloud" -> current.copy(canConfigureCloud = enabled)
            else -> current
        }
    }

    fun setFloor(floor: String) {
        _selectedFloor.value = floor
        _selectedEquipment.value = null
    }

    fun selectEquipment(equipment: FloorPlanEquipmentEntity?) {
        _selectedEquipment.value = equipment
    }

    fun toggleOnlineMode() {
        _isOnline.value = !_isOnline.value
        if (_isOnline.value) {
            triggerSyncAll()
        }
    }

    fun setConflictResolutionMode(mode: String) {
        _conflictResolutionMode.value = mode
    }

    fun toggleBiometrics(enabled: Boolean) {
        _isBiometricEnabled.value = enabled
        if (!enabled) _isBiometricAuthenticated.value = true
    }

    fun authenticateBiometrics(success: Boolean) {
        _isBiometricAuthenticated.value = success
    }

    fun togglePushNotifications(enabled: Boolean) {
        _pushNotificationsEnabled.value = enabled
    }

    fun toggleSoundAlerts(enabled: Boolean) {
        _soundAlertsEnabled.value = enabled
    }

    fun toggleVibrationAlerts(enabled: Boolean) {
        _vibrationAlertsEnabled.value = enabled
    }

    fun triggerSyncAll() {
        viewModelScope.launch {
            _isSyncing.value = true
            val queue = syncQueue.value
            for (item in queue) {
                repository.resolveConflictAndSync(item, _conflictResolutionMode.value)
            }
            _isSyncing.value = false
        }
    }

    fun submitNewInspection(
        facilityName: String,
        buildingName: String,
        floorLevel: String,
        complianceScore: Int,
        notes: String,
        hazardTitle: String?,
        hazardSeverity: String?
    ) {
        viewModelScope.launch {
            val hazardCount = if (!hazardTitle.isNullOrBlank()) 1 else 0
            val inspection = InspectionEntity(
                facilityName = facilityName.ifBlank { "Main Facility" },
                buildingName = buildingName.ifBlank { "Building A" },
                floorLevel = floorLevel,
                inspectorName = "Inspector (" + _currentRole.value.displayName + ")",
                inspectorRole = _currentRole.value.displayName,
                complianceScore = complianceScore,
                status = if (_isOnline.value) "Synced" else "Pending Sync",
                notes = notes,
                hazardCount = hazardCount,
                isSynced = _isOnline.value
            )
            val inspId = repository.saveInspection(inspection, _isOnline.value)

            if (!hazardTitle.isNullOrBlank() && !hazardSeverity.isNullOrBlank()) {
                val hazard = HazardReportEntity(
                    inspectionId = inspId,
                    facilityName = facilityName.ifBlank { "Main Facility" },
                    floorLevel = floorLevel,
                    title = hazardTitle,
                    description = notes,
                    severity = hazardSeverity,
                    status = if (hazardSeverity == "Critical") "Escalated" else "Open",
                    reportedBy = _currentRole.value.displayName,
                    actionRequired = "Urgent inspection remediation required.",
                    isSynced = _isOnline.value
                )
                repository.reportHazard(hazard, _isOnline.value)
            }
        }
    }

    fun reportNewHazard(hazard: HazardReportEntity) {
        viewModelScope.launch {
            repository.reportHazard(hazard, _isOnline.value)
        }
    }

    fun escalateHazard(hazard: HazardReportEntity) {
        viewModelScope.launch {
            repository.reportHazard(
                hazard.copy(status = "Escalated", severity = "Critical"),
                _isOnline.value
            )
        }
    }

    fun resolveHazard(hazard: HazardReportEntity) {
        viewModelScope.launch {
            repository.reportHazard(
                hazard.copy(status = "Resolved"),
                _isOnline.value
            )
        }
    }

    fun clearSyncQueue() {
        viewModelScope.launch {
            repository.clearSyncQueue()
        }
    }

    fun resolveConflictItem(syncItem: SyncQueueEntity) {
        viewModelScope.launch {
            repository.resolveConflictAndSync(syncItem, _conflictResolutionMode.value)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.markNotificationAsRead(-1) // or clear implementation
        }
    }

    fun addEquipmentPin(
        equipmentType: String,
        serialNumber: String,
        xPercent: Float,
        yPercent: Float
    ) {
        viewModelScope.launch {
            val newEquipment = FloorPlanEquipmentEntity(
                facilityId = "Main Facility",
                floorLevel = _selectedFloor.value,
                equipmentType = equipmentType,
                serialNumber = serialNumber.ifBlank { "EQ-" + (100000..999999).random() },
                xPosPercent = xPercent.coerceIn(5f, 95f),
                yPosPercent = yPercent.coerceIn(5f, 95f),
                status = "Operational"
            )
            repository.addEquipment(newEquipment)
        }
    }

    fun updateEquipmentStatus(equipment: FloorPlanEquipmentEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateEquipmentStatus(equipment.copy(status = newStatus))
            _selectedEquipment.value = equipment.copy(status = newStatus)
        }
    }

    fun addMaintenanceLog(serialNumber: String, equipmentType: String, serviceType: String, notes: String) {
        viewModelScope.launch {
            val log = MaintenanceLogEntity(
                equipmentSerialNumber = serialNumber,
                equipmentType = equipmentType,
                serviceType = serviceType,
                servicedBy = _currentRole.value.displayName,
                notes = notes,
                nextDueDate = System.currentTimeMillis() + 90L * 24 * 60 * 60 * 1000
            )
            repository.logMaintenance(log)
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }
}
