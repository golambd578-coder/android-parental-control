package com.example.data.repository

import com.example.data.local.FamilyGuardDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class FamilyGuardRepository(private val dao: FamilyGuardDao) {

    val activeFamily: Flow<FamilyEntity?> = dao.getActiveFamily()
    val allAlerts: Flow<List<DeviceAlertEntity>> = dao.getAllAlerts()
    val unreadAlertsCount: Flow<Int> = dao.getUnreadAlertsCount()

    fun getDevices(familyId: String): Flow<List<ChildDeviceEntity>> = dao.getDevicesByFamily(familyId)
    fun getDevice(deviceId: String): Flow<ChildDeviceEntity?> = dao.getDeviceById(deviceId)
    fun getAppUsages(deviceId: String): Flow<List<AppUsageEntity>> = dao.getAppUsagesForDevice(deviceId)
    fun getDowntimeSchedules(deviceId: String): Flow<List<DowntimeScheduleEntity>> = dao.getDowntimeSchedules(deviceId)
    fun getSafeBrowsingRules(deviceId: String): Flow<List<SafeBrowsingRuleEntity>> = dao.getSafeBrowsingRules(deviceId)
    fun getCallLogs(deviceId: String): Flow<List<CallLogEntity>> = dao.getCallLogs(deviceId)
    fun getNotificationLogs(deviceId: String): Flow<List<NotificationLogEntity>> = dao.getNotificationLogs(deviceId)
    fun getFamilyMembers(familyId: String): Flow<List<UserEntity>> = dao.getUsersByFamily(familyId)

    suspend fun seedInitialDataIfEmpty() {
        val familyId = "fam_guard_001"
        val family = FamilyEntity(
            id = familyId,
            name = "The Johnson Family",
            pairingCode = "FG-849204"
        )
        dao.insertFamily(family)

        val parentUser = UserEntity(
            id = "usr_parent_1",
            email = "parent@familyguard.com",
            name = "Sarah Johnson",
            role = "PARENT",
            familyId = familyId,
            avatar = "avatar_sarah"
        )
        dao.insertUser(parentUser)

        val childUser = UserEntity(
            id = "usr_child_1",
            email = "alex@familyguard.com",
            name = "Alex Johnson",
            role = "CHILD",
            familyId = familyId,
            avatar = "avatar_alex"
        )
        dao.insertUser(childUser)

        val childDevice1 = ChildDeviceEntity(
            id = "dev_alex_pixel",
            familyId = familyId,
            childName = "Alex",
            deviceName = "Alex's Pixel 8",
            deviceModel = "Google Pixel 8 Pro",
            androidVersion = "Android 14 (API 34)",
            isOnline = true,
            batteryLevel = 78,
            isCharging = false,
            lastSyncTime = System.currentTimeMillis() - 60_000,
            screenTimeMinutesToday = 134, // 2h 14m
            screenTimeLimitMinutes = 180, // 3h
            currentLocationLat = 37.7749,
            currentLocationLng = -122.4194,
            locationAddress = "Lincoln High School, 2162 24th Ave, San Francisco, CA",
            locationAccuracy = 8.5f,
            locationLastUpdated = System.currentTimeMillis() - 120_000,
            isCameraPermitted = true,
            isMicPermitted = true,
            isLocationPermitted = true,
            isNotificationPermitted = true,
            isUsagePermitted = true,
            isScreenCapturePermitted = true,
            isBackgroundServiceRunning = true,
            isTestDevice = true
        )
        dao.insertDevice(childDevice1)

        val childDevice2 = ChildDeviceEntity(
            id = "dev_emma_galaxy",
            familyId = familyId,
            childName = "Emma",
            deviceName = "Emma's Galaxy S23",
            deviceModel = "Samsung Galaxy S23",
            androidVersion = "Android 14 (API 34)",
            isOnline = true,
            batteryLevel = 92,
            isCharging = true,
            lastSyncTime = System.currentTimeMillis() - 180_000,
            screenTimeMinutesToday = 85, // 1h 25m
            screenTimeLimitMinutes = 150,
            currentLocationLat = 37.7833,
            currentLocationLng = -122.4167,
            locationAddress = "Home, 450 Main St, San Francisco, CA",
            locationAccuracy = 5.0f,
            locationLastUpdated = System.currentTimeMillis() - 300_000,
            isCameraPermitted = true,
            isMicPermitted = true,
            isLocationPermitted = true,
            isNotificationPermitted = true,
            isUsagePermitted = true,
            isScreenCapturePermitted = true,
            isBackgroundServiceRunning = true,
            isTestDevice = false
        )
        dao.insertDevice(childDevice2)

        // Seed App Usages for Alex
        val apps = listOf(
            AppUsageEntity(deviceId = childDevice1.id, packageName = "com.google.android.youtube", appName = "YouTube", category = "Video", usageMinutesToday = 48, isBlocked = false, blockStatus = "UNBLOCKED"),
            AppUsageEntity(deviceId = childDevice1.id, packageName = "com.roblox.client", appName = "Roblox", category = "Games", usageMinutesToday = 42, isBlocked = false, blockStatus = "UNBLOCKED"),
            AppUsageEntity(deviceId = childDevice1.id, packageName = "com.duolingo", appName = "Duolingo", category = "Education", usageMinutesToday = 25, isBlocked = false, blockStatus = "UNBLOCKED"),
            AppUsageEntity(deviceId = childDevice1.id, packageName = "com.android.chrome", appName = "Chrome Browser", category = "Browsing", usageMinutesToday = 12, isBlocked = false, blockStatus = "UNBLOCKED"),
            AppUsageEntity(deviceId = childDevice1.id, packageName = "com.zhiliaoapp.musically", appName = "TikTok", category = "Social", usageMinutesToday = 7, isBlocked = true, blockStatus = "BLOCKED")
        )
        dao.insertAppUsages(apps)

        // Seed App Usages for Emma
        val emmaApps = listOf(
            AppUsageEntity(deviceId = childDevice2.id, packageName = "com.google.android.youtube.kids", appName = "YouTube Kids", category = "Video", usageMinutesToday = 35, isBlocked = false, blockStatus = "UNBLOCKED"),
            AppUsageEntity(deviceId = childDevice2.id, packageName = "com.khanacademy.kids", appName = "Khan Academy Kids", category = "Education", usageMinutesToday = 30, isBlocked = false, blockStatus = "UNBLOCKED"),
            AppUsageEntity(deviceId = childDevice2.id, packageName = "com.tocaboca.tocalifeworld", appName = "Toca Life World", category = "Games", usageMinutesToday = 20, isBlocked = false, blockStatus = "UNBLOCKED")
        )
        dao.insertAppUsages(emmaApps)

        // Seed Downtime Schedules
        dao.insertDowntimeSchedule(
            DowntimeScheduleEntity(
                deviceId = childDevice1.id,
                title = "School Hours",
                startHour = 8,
                startMinute = 30,
                endHour = 14,
                endMinute = 30,
                daysOfWeek = "Mon, Tue, Wed, Thu, Fri",
                isEnabled = true
            )
        )
        dao.insertDowntimeSchedule(
            DowntimeScheduleEntity(
                deviceId = childDevice1.id,
                title = "Bedtime Downtime",
                startHour = 21,
                startMinute = 30,
                endHour = 7,
                endMinute = 0,
                daysOfWeek = "Every Day",
                isEnabled = true
            )
        )

        // Seed Safe Browsing Rules
        val browsingRules = listOf(
            SafeBrowsingRuleEntity(deviceId = childDevice1.id, urlOrDomain = "adult-content-filter.internal", isAllowed = false, category = "Adult"),
            SafeBrowsingRuleEntity(deviceId = childDevice1.id, urlOrDomain = "gambling-blocklist.internal", isAllowed = false, category = "Gambling"),
            SafeBrowsingRuleEntity(deviceId = childDevice1.id, urlOrDomain = "malware-protection.internal", isAllowed = false, category = "Malware"),
            SafeBrowsingRuleEntity(deviceId = childDevice1.id, urlOrDomain = "phishing-shield.internal", isAllowed = false, category = "Phishing"),
            SafeBrowsingRuleEntity(deviceId = childDevice1.id, urlOrDomain = "violence-filter.internal", isAllowed = false, category = "Violence"),
            SafeBrowsingRuleEntity(deviceId = childDevice1.id, urlOrDomain = "tiktok.com", isAllowed = false, category = "Social"),
            SafeBrowsingRuleEntity(deviceId = childDevice1.id, urlOrDomain = "khanacademy.org", isAllowed = true, category = "Education"),
            SafeBrowsingRuleEntity(deviceId = childDevice1.id, urlOrDomain = "wikipedia.org", isAllowed = true, category = "Education")
        )
        browsingRules.forEach { dao.insertSafeBrowsingRule(it) }

        // Seed Device Alerts
        val alerts = listOf(
            DeviceAlertEntity(
                deviceId = childDevice1.id,
                childName = "Alex",
                title = "Device Online",
                description = "Alex's Pixel 8 connected to FamilyGuard Cloud successfully.",
                alertType = "ONLINE",
                severity = "INFO",
                timestamp = System.currentTimeMillis() - (15 * 60_000),
                isRead = false,
                category = "System"
            ),
            DeviceAlertEntity(
                deviceId = childDevice1.id,
                childName = "Alex",
                title = "App Limit Reached",
                description = "YouTube exceeded the daily allowed limit (45 mins).",
                alertType = "APP_BLOCKED",
                severity = "WARNING",
                timestamp = System.currentTimeMillis() - (45 * 60_000),
                isRead = false,
                category = "Alerts"
            ),
            DeviceAlertEntity(
                deviceId = childDevice1.id,
                childName = "Alex",
                title = "Entered Safe Zone",
                description = "Alex arrived at Lincoln High School (Safe Zone).",
                alertType = "ONLINE",
                severity = "INFO",
                timestamp = System.currentTimeMillis() - (2 * 3600_000),
                isRead = true,
                category = "Alerts"
            )
        )
        alerts.forEach { dao.insertAlert(it) }

        // Seed Notification Logs
        val notificationLogs = listOf(
            NotificationLogEntity(
                deviceId = childDevice1.id,
                appName = "WhatsApp",
                packageName = "com.whatsapp",
                title = "Mom",
                text = "Remember your math homework before dinner!",
                timestamp = System.currentTimeMillis() - (10 * 60_000),
                isFlagged = false
            ),
            NotificationLogEntity(
                deviceId = childDevice1.id,
                appName = "Discord",
                packageName = "com.discord",
                title = "Gaming Squad",
                text = "Join voice channel for match tournament",
                timestamp = System.currentTimeMillis() - (35 * 60_000),
                isFlagged = false
            ),
            NotificationLogEntity(
                deviceId = childDevice1.id,
                appName = "Chrome",
                packageName = "com.android.chrome",
                title = "Safe Browsing Shield",
                text = "Blocked attempt to visit restricted URL.",
                timestamp = System.currentTimeMillis() - (90 * 60_000),
                isFlagged = true,
                flagReason = "Restricted Website Blocked"
            )
        )
        notificationLogs.forEach { dao.insertNotificationLog(it) }

        // Seed Call Logs
        val callLogs = listOf(
            CallLogEntity(deviceId = childDevice1.id, contactName = "Mom (Sarah)", phoneNumber = "+1 (555) 234-5678", callType = "INCOMING", durationSeconds = 142, timestamp = System.currentTimeMillis() - 3600_000),
            CallLogEntity(deviceId = childDevice1.id, contactName = "Dad", phoneNumber = "+1 (555) 876-5432", callType = "OUTGOING", durationSeconds = 65, timestamp = System.currentTimeMillis() - 7200_000),
            CallLogEntity(deviceId = childDevice1.id, contactName = "Grandma Rose", phoneNumber = "+1 (555) 345-9876", callType = "MISSED", durationSeconds = 0, timestamp = System.currentTimeMillis() - 86400_000)
        )
        dao.insertCallLogs(callLogs)
    }

    suspend fun insertFamily(family: FamilyEntity) = dao.insertFamily(family)
    suspend fun insertUser(user: UserEntity) = dao.insertUser(user)
    suspend fun deleteUser(user: UserEntity) = dao.deleteUser(user)
    suspend fun insertDevice(device: ChildDeviceEntity) = dao.insertDevice(device)
    suspend fun getDeviceById(deviceId: String): ChildDeviceEntity? = dao.getDeviceById(deviceId).firstOrNull()
    suspend fun updateDevice(device: ChildDeviceEntity) = dao.updateDevice(device)
    suspend fun deleteDevice(deviceId: String) = dao.deleteDeviceById(deviceId)
    suspend fun updateDeviceOnlineStatus(deviceId: String, isOnline: Boolean) = dao.updateDeviceOnlineStatus(deviceId, isOnline, System.currentTimeMillis())
    suspend fun updateDeviceBattery(deviceId: String, battery: Int, isCharging: Boolean) = dao.updateDeviceBattery(deviceId, battery, isCharging)
    suspend fun updateDeviceLocation(deviceId: String, lat: Double, lng: Double, address: String, accuracy: Float) = dao.updateDeviceLocation(deviceId, lat, lng, address, accuracy, System.currentTimeMillis())
    suspend fun updateScreenTime(deviceId: String, minutes: Int) = dao.updateScreenTime(deviceId, minutes)

    suspend fun insertAlert(alert: DeviceAlertEntity) = dao.insertAlert(alert)
    suspend fun markAlertAsRead(alertId: Long) = dao.markAlertAsRead(alertId)
    suspend fun markAllAlertsAsRead() = dao.markAllAlertsAsRead()
    suspend fun deleteAlert(alertId: Long) = dao.deleteAlert(alertId)
    suspend fun clearAllAlerts() = dao.clearAllAlerts()

    suspend fun insertAppUsages(usages: List<AppUsageEntity>) = dao.insertAppUsages(usages)
    suspend fun updateAppBlockStatus(deviceId: String, packageName: String, isBlocked: Boolean, blockStatus: String) =
        dao.updateAppBlockStatus(deviceId, packageName, isBlocked, blockStatus)

    suspend fun insertDowntimeSchedule(schedule: DowntimeScheduleEntity) = dao.insertDowntimeSchedule(schedule)
    suspend fun updateDowntimeEnabled(id: Long, isEnabled: Boolean) = dao.updateDowntimeEnabled(id, isEnabled)
    suspend fun deleteDowntimeSchedule(id: Long) = dao.deleteDowntimeSchedule(id)

    suspend fun insertSafeBrowsingRule(rule: SafeBrowsingRuleEntity) = dao.insertSafeBrowsingRule(rule)
    suspend fun deleteSafeBrowsingRule(id: Long) = dao.deleteSafeBrowsingRule(id)

    suspend fun insertNotificationLog(log: NotificationLogEntity) = dao.insertNotificationLog(log)

    suspend fun pairNewChildDevice(familyId: String, childName: String, deviceName: String): ChildDeviceEntity {
        val newDevice = ChildDeviceEntity(
            id = "dev_" + UUID.randomUUID().toString().take(8),
            familyId = familyId,
            childName = childName,
            deviceName = deviceName,
            deviceModel = "Android Smartphone",
            androidVersion = "Android 14 (API 34)",
            isOnline = true,
            batteryLevel = 88,
            isCharging = false,
            lastSyncTime = System.currentTimeMillis(),
            screenTimeMinutesToday = 0,
            screenTimeLimitMinutes = 180,
            currentLocationLat = 37.7749,
            currentLocationLng = -122.4194,
            locationAddress = "Market St, San Francisco, CA",
            locationAccuracy = 10f,
            locationLastUpdated = System.currentTimeMillis(),
            isCameraPermitted = true,
            isMicPermitted = true,
            isLocationPermitted = true,
            isNotificationPermitted = true,
            isUsagePermitted = true,
            isScreenCapturePermitted = true,
            isBackgroundServiceRunning = true,
            isTestDevice = false
        )
        dao.insertDevice(newDevice)

        // Add confirmation alert
        dao.insertAlert(
            DeviceAlertEntity(
                deviceId = newDevice.id,
                childName = childName,
                title = "Device Connected",
                description = "$deviceName ($childName) paired successfully with FamilyGuard.",
                alertType = "ONLINE",
                severity = "INFO",
                category = "System"
            )
        )
        return newDevice
    }

    suspend fun triggerSosAlert(deviceId: String, childName: String, lat: Double, lng: Double, address: String) {
        val alert = DeviceAlertEntity(
            deviceId = deviceId,
            childName = childName,
            title = "EMERGENCY SOS TRIGGERED",
            description = "$childName pressed the Emergency SOS button at $address (Lat: ${"%.4f".format(lat)}, Lng: ${"%.4f".format(lng)}).",
            alertType = "SOS",
            severity = "CRITICAL",
            timestamp = System.currentTimeMillis(),
            isRead = false,
            category = "Alerts"
        )
        dao.insertAlert(alert)
    }
}
