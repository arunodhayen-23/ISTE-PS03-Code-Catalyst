package com.example.data.repository

import com.example.data.local.dao.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FireSafetyRepository(
    private val inspectionDao: InspectionDao,
    private val floorPlanDao: FloorPlanDao,
    private val hazardDao: HazardDao,
    private val maintenanceDao: MaintenanceDao,
    private val syncDao: SyncDao,
    private val notificationDao: NotificationDao
) {
    val allInspections: Flow<List<InspectionEntity>> = inspectionDao.getAllInspections()
    val allHazards: Flow<List<HazardReportEntity>> = hazardDao.getAllHazards()
    val allEquipment: Flow<List<FloorPlanEquipmentEntity>> = floorPlanDao.getAllEquipment()
    val allMaintenanceLogs: Flow<List<MaintenanceLogEntity>> = maintenanceDao.getAllLogs()
    val syncQueue: Flow<List<SyncQueueEntity>> = syncDao.getSyncQueue()
    val allNotifications: Flow<List<NotificationAlertEntity>> = notificationDao.getAllNotifications()

    fun getEquipmentForFloor(floorLevel: String): Flow<List<FloorPlanEquipmentEntity>> {
        return floorPlanDao.getEquipmentForFloor(floorLevel)
    }

    suspend fun saveInspection(inspection: InspectionEntity, isOnline: Boolean): Long {
        val id = inspectionDao.insertInspection(inspection)
        if (!isOnline) {
            syncDao.enqueueSyncItem(
                SyncQueueEntity(
                    entityType = "Inspection",
                    entityId = id,
                    action = "INSERT",
                    payloadSummary = "Facility: ${inspection.facilityName}, Score: ${inspection.complianceScore}%",
                    conflictStatus = "Clean"
                )
            )
        }
        return id
    }

    suspend fun reportHazard(hazard: HazardReportEntity, isOnline: Boolean): Long {
        val id = hazardDao.insertHazard(hazard)
        if (hazard.severity == "Critical" || hazard.severity == "High") {
            // Trigger rapid incident escalation notification
            notificationDao.insertNotification(
                NotificationAlertEntity(
                    title = "🚨 Escalated Hazard Reported!",
                    message = "${hazard.severity} severity hazard at ${hazard.facilityName} (${hazard.floorLevel}): ${hazard.title}",
                    severity = "Urgent",
                    targetRole = "Safety Officer"
                )
            )
        }
        if (!isOnline) {
            syncDao.enqueueSyncItem(
                SyncQueueEntity(
                    entityType = "Hazard",
                    entityId = id,
                    action = "INSERT",
                    payloadSummary = "Hazard: ${hazard.title} (${hazard.severity})",
                    conflictStatus = "Clean"
                )
            )
        }
        return id
    }

    suspend fun addEquipment(equipment: FloorPlanEquipmentEntity) {
        floorPlanDao.insertEquipment(equipment)
    }

    suspend fun updateEquipmentStatus(equipment: FloorPlanEquipmentEntity) {
        floorPlanDao.updateEquipment(equipment)
    }

    suspend fun logMaintenance(log: MaintenanceLogEntity) {
        maintenanceDao.insertLog(log)
        // Also update last inspection date on equipment if found
        val eq = floorPlanDao.getEquipmentBySerial(log.equipmentSerialNumber)
        if (eq != null) {
            floorPlanDao.updateEquipment(
                eq.copy(
                    status = "Operational",
                    lastInspectionDate = System.currentTimeMillis(),
                    nextInspectionDue = log.nextDueDate
                )
            )
        }
    }

    suspend fun resolveConflictAndSync(syncItem: SyncQueueEntity, resolutionMode: String) {
        // Resolution mode: "CLIENT_WINS", "SERVER_WINS", "SMART_MERGE"
        syncDao.removeSyncItem(syncItem)
        notificationDao.insertNotification(
            NotificationAlertEntity(
                title = "Sync Resolved ($resolutionMode)",
                message = "Synced '${syncItem.payloadSummary}' to central cloud database.",
                severity = "Info"
            )
        )
    }

    suspend fun clearSyncQueue() {
        syncDao.clearSyncQueue()
    }

    suspend fun markNotificationAsRead(id: Long) {
        notificationDao.markAsRead(id)
    }

    suspend fun seedInitialDataIfEmpty() {
        val currentEquipment = floorPlanDao.getAllEquipment().first()
        if (currentEquipment.isEmpty()) {
            // Seed sample equipment pins for Floor Plans
            val sampleEquipment = listOf(
                FloorPlanEquipmentEntity(
                    facilityId = "Headquarters Building A",
                    floorLevel = "Floor 1",
                    equipmentType = "Extinguisher",
                    serialNumber = "FE-100293",
                    xPosPercent = 25f,
                    yPosPercent = 35f,
                    status = "Operational"
                ),
                FloorPlanEquipmentEntity(
                    facilityId = "Headquarters Building A",
                    floorLevel = "Floor 1",
                    equipmentType = "Smoke Detector",
                    serialNumber = "SD-882012",
                    xPosPercent = 65f,
                    yPosPercent = 20f,
                    status = "Operational"
                ),
                FloorPlanEquipmentEntity(
                    facilityId = "Headquarters Building A",
                    floorLevel = "Floor 1",
                    equipmentType = "Fire Hydrant",
                    serialNumber = "FH-309110",
                    xPosPercent = 80f,
                    yPosPercent = 75f,
                    status = "Needs Service"
                ),
                FloorPlanEquipmentEntity(
                    facilityId = "Headquarters Building A",
                    floorLevel = "Floor 1",
                    equipmentType = "Emergency Exit",
                    serialNumber = "EX-001001",
                    xPosPercent = 12f,
                    yPosPercent = 88f,
                    status = "Operational"
                ),
                FloorPlanEquipmentEntity(
                    facilityId = "Headquarters Building A",
                    floorLevel = "Floor 2",
                    equipmentType = "Extinguisher",
                    serialNumber = "FE-100455",
                    xPosPercent = 40f,
                    yPosPercent = 50f,
                    status = "Expired"
                ),
                FloorPlanEquipmentEntity(
                    facilityId = "Headquarters Building A",
                    floorLevel = "Floor 2",
                    equipmentType = "Alarm Panel",
                    serialNumber = "AP-990112",
                    xPosPercent = 55f,
                    yPosPercent = 15f,
                    status = "Operational"
                )
            )
            sampleEquipment.forEach { floorPlanDao.insertEquipment(it) }

            // Seed initial inspection records
            val sampleInspections = listOf(
                InspectionEntity(
                    facilityName = "Headquarters Building A",
                    buildingName = "Main Tower",
                    floorLevel = "Floor 1",
                    inspectorName = "Alex Mercer",
                    inspectorRole = "Field Inspector",
                    complianceScore = 92,
                    status = "Synced",
                    notes = "All extinguishers verified, hydrants pressure gauge nominal. Minor obstruction cleared at East staircase.",
                    hazardCount = 1
                ),
                InspectionEntity(
                    facilityName = "Logistics Hub Warehouse B",
                    buildingName = "Storage Bay 3",
                    floorLevel = "Ground Floor",
                    inspectorName = "Sarah Connor",
                    inspectorRole = "Safety Officer",
                    complianceScore = 78,
                    status = "Pending Sync",
                    notes = "Blocked emergency exit aisle detected. Escalated for immediate warehouse clearing.",
                    hazardCount = 2
                )
            )
            sampleInspections.forEach { inspectionDao.insertInspection(it) }

            // Seed initial hazards
            val sampleHazards = listOf(
                HazardReportEntity(
                    facilityName = "Logistics Hub Warehouse B",
                    floorLevel = "Ground Floor",
                    title = "Blocked Emergency Exit Door #4",
                    description = "Stack of heavy wooden pallets placed directly in front of primary fire exit route.",
                    severity = "Critical",
                    status = "Escalated",
                    reportedBy = "Sarah Connor",
                    actionRequired = "Immediate pallet relocation by forklift crew.",
                    isSynced = false
                ),
                HazardReportEntity(
                    facilityName = "Headquarters Building A",
                    floorLevel = "Floor 2",
                    title = "Expired CO2 Fire Extinguisher",
                    description = "Hydrostatic test date passed by 3 months. Pressure needle in red zone.",
                    severity = "High",
                    status = "In Progress",
                    reportedBy = "Alex Mercer",
                    actionRequired = "Replace extinguisher unit with certified FE-4402.",
                    isSynced = true
                )
            )
            sampleHazards.forEach { hazardDao.insertHazard(it) }

            // Seed initial maintenance logs
            val sampleLogs = listOf(
                MaintenanceLogEntity(
                    equipmentSerialNumber = "FE-100293",
                    equipmentType = "Extinguisher",
                    serviceType = "Routine Inspection",
                    servicedBy = "Tech Service Team 1",
                    notes = "Pressure gauge checked, seal unbroken.",
                    nextDueDate = System.currentTimeMillis() + 90L * 24 * 60 * 60 * 1000
                ),
                MaintenanceLogEntity(
                    equipmentSerialNumber = "FH-309110",
                    equipmentType = "Fire Hydrant",
                    serviceType = "Hydrostatic Test",
                    servicedBy = "City Fire Dept Inspector",
                    notes = "Flushed line, gasket replacement scheduled.",
                    nextDueDate = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
                )
            )
            sampleLogs.forEach { maintenanceDao.insertLog(it) }

            // Seed notifications
            val sampleAlerts = listOf(
                NotificationAlertEntity(
                    title = "🚨 Emergency Alert Escalated",
                    message = "Critical hazard at Warehouse B: Blocked fire exit door #4.",
                    severity = "Urgent",
                    targetRole = "Safety Officer"
                ),
                NotificationAlertEntity(
                    title = "Cloud Data Sync Completed",
                    message = "4 inspection logs synchronized successfully with Central Cloud Storage.",
                    severity = "Info",
                    targetRole = "All"
                )
            )
            sampleAlerts.forEach { notificationDao.insertNotification(it) }
        }
    }
}
