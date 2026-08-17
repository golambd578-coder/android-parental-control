package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FamilyGuardDatabase
import com.example.data.model.*
import com.example.data.repository.FamilyGuardRepository
import com.example.service.AudioStreamHelper
import com.example.service.LocationHelper
import com.example.service.SystemPermissionHelper
import com.example.service.UsageStatsHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppNavDestination {
    SPLASH,
    ONBOARDING,
    AUTH,
    MAIN,
    REMOTE_CAMERA,
    SCREEN_MIRROR,
    AUDIO_STREAM,
    SCREEN_TIME,
    APP_MANAGEMENT,
    DOWNTIME,
    CONTENT_SAFETY,
    SAFE_BROWSING,
    LOCATION_MAP,
    CALLS_SMS,
    PERMISSION_CENTER,
    CHILD_COMPANION,
    ADD_DEVICE,
    SETTINGS
}

data class AuthUiState(
    val isLoggedIn: Boolean = true,
    val userRole: String = "PARENT", // "PARENT" or "CHILD"
    val email: String = "parent@familyguard.com",
    val name: String = "Sarah Johnson",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isGoogleSignInLoading: Boolean = false
)

class FamilyGuardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FamilyGuardRepository
    val audioHelper: AudioStreamHelper

    private val _currentDestination = MutableStateFlow(AppNavDestination.SPLASH)
    val currentDestination: StateFlow<AppNavDestination> = _currentDestination.asStateFlow()

    private val _currentTab = MutableStateFlow("Home") // Home, Family, Alerts, Profile
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _selectedDeviceId = MutableStateFlow<String?>("dev_alex_pixel")
    val selectedDeviceId: StateFlow<String?> = _selectedDeviceId.asStateFlow()

    private val _isDeveloperTestMode = MutableStateFlow(true)
    val isDeveloperTestMode: StateFlow<Boolean> = _isDeveloperTestMode.asStateFlow()

    // Remote camera state
    private val _isCameraStreaming = MutableStateFlow(false)
    val isCameraStreaming: StateFlow<Boolean> = _isCameraStreaming.asStateFlow()
    private val _isFrontCamera = MutableStateFlow(false)
    val isFrontCamera: StateFlow<Boolean> = _isFrontCamera.asStateFlow()

    // Screen mirror state
    private val _isScreenMirroring = MutableStateFlow(false)
    val isScreenMirroring: StateFlow<Boolean> = _isScreenMirroring.asStateFlow()

    // SOS Banner state
    private val _activeSosAlert = MutableStateFlow<DeviceAlertEntity?>(null)
    val activeSosAlert: StateFlow<DeviceAlertEntity?> = _activeSosAlert.asStateFlow()

    // Messages filter tab
    private val _alertsFilterTab = MutableStateFlow("All") // All, Alerts, Requests, System
    val alertsFilterTab: StateFlow<String> = _alertsFilterTab.asStateFlow()

    // Security PIN Lock
    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()
    private val _appPin = MutableStateFlow("1234")
    val appPin: StateFlow<String> = _appPin.asStateFlow()

    // System Permissions status observed in real-time
    private val _hasCameraPermission = MutableStateFlow(false)
    val hasCameraPermission: StateFlow<Boolean> = _hasCameraPermission.asStateFlow()

    private val _hasRecordAudioPermission = MutableStateFlow(false)
    val hasRecordAudioPermission: StateFlow<Boolean> = _hasRecordAudioPermission.asStateFlow()

    private val _hasLocationPermission = MutableStateFlow(false)
    val hasLocationPermission: StateFlow<Boolean> = _hasLocationPermission.asStateFlow()

    private val _hasNotificationPermission = MutableStateFlow(false)
    val hasNotificationPermission: StateFlow<Boolean> = _hasNotificationPermission.asStateFlow()

    private val _hasUsageAccessPermission = MutableStateFlow(false)
    val hasUsageAccessPermission: StateFlow<Boolean> = _hasUsageAccessPermission.asStateFlow()

    val activeFamily: StateFlow<FamilyEntity?>
    val childDevices: StateFlow<List<ChildDeviceEntity>>
    val allAlerts: StateFlow<List<DeviceAlertEntity>>
    val unreadAlertsCount: StateFlow<Int>

    init {
        val db = FamilyGuardDatabase.getDatabase(application)
        repository = FamilyGuardRepository(db.familyGuardDao())
        audioHelper = AudioStreamHelper(application)

        activeFamily = repository.activeFamily
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

        childDevices = repository.getDevices("fam_guard_001")
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        allAlerts = repository.allAlerts
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        unreadAlertsCount = repository.unreadAlertsCount
            .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

        // Seed initial data
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedInitialDataIfEmpty()
        }

        refreshPermissions()
    }

    fun refreshPermissions() {
        val ctx = getApplication<Application>()
        _hasCameraPermission.value = SystemPermissionHelper.hasCameraPermission(ctx)
        _hasRecordAudioPermission.value = SystemPermissionHelper.hasRecordAudioPermission(ctx)
        _hasLocationPermission.value = SystemPermissionHelper.hasLocationPermission(ctx)
        _hasNotificationPermission.value = SystemPermissionHelper.hasNotificationPermission(ctx)
        _hasUsageAccessPermission.value = SystemPermissionHelper.hasUsageAccessPermission(ctx)
    }

    fun navigateTo(destination: AppNavDestination) {
        _currentDestination.value = destination
    }

    fun setBottomTab(tab: String) {
        _currentTab.value = tab
        _currentDestination.value = AppNavDestination.MAIN
    }

    fun selectChildDevice(deviceId: String) {
        _selectedDeviceId.value = deviceId
    }

    fun toggleDeveloperTestMode() {
        val newMode = !_isDeveloperTestMode.value
        _isDeveloperTestMode.value = newMode
        if (newMode) {
            viewModelScope.launch(Dispatchers.IO) {
                // Ensure at least default mock child devices exist
                val current = repository.getDevices("fam_guard_001").first()
                if (current.isEmpty()) {
                    repository.seedInitialDataIfEmpty()
                }
            }
        }
    }

    // Developer Test Mode Mock Data Injectors
    fun updateMockBattery(deviceId: String, batteryLevel: Int, isCharging: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDeviceBattery(deviceId, batteryLevel.coerceIn(1, 100), isCharging)
            if (batteryLevel <= 15 && !isCharging) {
                repository.insertAlert(
                    DeviceAlertEntity(
                        deviceId = deviceId,
                        childName = getChildName(deviceId),
                        title = "Low Battery Alert ($batteryLevel%)",
                        description = "${getChildName(deviceId)}'s device battery is low ($batteryLevel%).",
                        alertType = "LOW_BATTERY",
                        severity = if (batteryLevel <= 10) "CRITICAL" else "WARNING",
                        category = "Alerts"
                    )
                )
            }
        }
    }

    fun updateMockLocation(deviceId: String, lat: Double, lng: Double, address: String, accuracy: Float = 6.0f) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDeviceLocation(deviceId, lat, lng, address, accuracy)
        }
    }

    fun updateMockScreenTime(deviceId: String, minutes: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateScreenTime(deviceId, minutes.coerceAtLeast(0))
            if (minutes >= 180) {
                repository.insertAlert(
                    DeviceAlertEntity(
                        deviceId = deviceId,
                        childName = getChildName(deviceId),
                        title = "Daily Screen Time Limit Exceeded",
                        description = "${getChildName(deviceId)} has spent ${minutes / 60}h ${minutes % 60}m on screen today (limit: 3h).",
                        alertType = "APP_BLOCKED",
                        severity = "WARNING",
                        category = "Alerts"
                    )
                )
            }
        }
    }

    fun updateMockOnlineStatus(deviceId: String, isOnline: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDeviceOnlineStatus(deviceId, isOnline)
            repository.insertAlert(
                DeviceAlertEntity(
                    deviceId = deviceId,
                    childName = getChildName(deviceId),
                    title = if (isOnline) "Device Online" else "Device Offline",
                    description = "${getChildName(deviceId)}'s device is now ${if (isOnline) "connected" else "disconnected"}.",
                    alertType = if (isOnline) "ONLINE" else "OFFLINE",
                    severity = if (isOnline) "INFO" else "WARNING",
                    category = "System"
                )
            )
        }
    }

    fun applyMockPreset(deviceId: String, preset: String) {
        val child = getChildName(deviceId)
        viewModelScope.launch(Dispatchers.IO) {
            when (preset) {
                "SCHOOL" -> {
                    repository.updateDeviceBattery(deviceId, 84, false)
                    repository.updateDeviceLocation(
                        deviceId,
                        37.7749,
                        -122.4194,
                        "Lincoln High School, 2162 24th Ave, San Francisco, CA",
                        6.5f
                    )
                    repository.updateScreenTime(deviceId, 68)
                    repository.updateDeviceOnlineStatus(deviceId, true)
                }
                "HOME" -> {
                    repository.updateDeviceBattery(deviceId, 98, true)
                    repository.updateDeviceLocation(
                        deviceId,
                        37.7833,
                        -122.4167,
                        "Home, 450 Main St, San Francisco, CA",
                        4.0f
                    )
                    repository.updateScreenTime(deviceId, 142)
                    repository.updateDeviceOnlineStatus(deviceId, true)
                }
                "LOW_BATTERY" -> {
                    repository.updateDeviceBattery(deviceId, 12, false)
                    repository.updateDeviceLocation(
                        deviceId,
                        37.7650,
                        -122.4196,
                        "Mission St & 16th St, San Francisco, CA",
                        12.0f
                    )
                    repository.updateScreenTime(deviceId, 185)
                    repository.insertAlert(
                        DeviceAlertEntity(
                            deviceId = deviceId,
                            childName = child,
                            title = "Critical Battery (12%)",
                            description = "$child's device is at 12% battery. Battery saver activated.",
                            alertType = "CRITICAL_BATTERY",
                            severity = "CRITICAL",
                            category = "Alerts"
                        )
                    )
                }
                "PARK" -> {
                    repository.updateDeviceBattery(deviceId, 67, false)
                    repository.updateDeviceLocation(
                        deviceId,
                        37.7694,
                        -122.4862,
                        "Golden Gate Park, San Francisco, CA",
                        8.0f
                    )
                    repository.updateScreenTime(deviceId, 35)
                    repository.updateDeviceOnlineStatus(deviceId, true)
                }
                "TRANSIT" -> {
                    repository.updateDeviceBattery(deviceId, 48, false)
                    repository.updateDeviceLocation(
                        deviceId,
                        37.7766,
                        -122.3949,
                        "4th & King Caltrain Station, San Francisco, CA",
                        10.0f
                    )
                    repository.updateScreenTime(deviceId, 110)
                    repository.updateDeviceOnlineStatus(deviceId, true)
                }
            }
        }
    }

    fun cycleRandomMockTelemetry(deviceId: String) {
        val randomBatt = (15..98).random()
        val randomCharging = (0..10).random() > 7
        val locations = listOf(
            Triple(37.7749, -122.4194, "Lincoln High School, 2162 24th Ave, San Francisco, CA"),
            Triple(37.7833, -122.4167, "Home, 450 Main St, San Francisco, CA"),
            Triple(37.7694, -122.4862, "Golden Gate Park, San Francisco, CA"),
            Triple(37.7841, -122.4074, "Westfield SF Centre, 865 Market St, San Francisco, CA"),
            Triple(37.7766, -122.3949, "4th & King Caltrain Station, San Francisco, CA"),
            Triple(37.7793, -122.4160, "SF Public Library, 100 Larkin St, San Francisco, CA")
        )
        val loc = locations.random()
        val randomMinutes = (25..240).random()

        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDeviceBattery(deviceId, randomBatt, randomCharging)
            repository.updateDeviceLocation(deviceId, loc.first, loc.second, loc.third, (4..15).random().toFloat())
            repository.updateScreenTime(deviceId, randomMinutes)
            repository.updateDeviceOnlineStatus(deviceId, true)
        }
    }

    fun simulateGeofenceEvent(deviceId: String, isArrival: Boolean, locationName: String) {
        val child = getChildName(deviceId)
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAlert(
                DeviceAlertEntity(
                    deviceId = deviceId,
                    childName = child,
                    title = if (isArrival) "Arrived at $locationName" else "Left $locationName",
                    description = if (isArrival) "$child has arrived safely at $locationName (Safe Zone)." else "$child has exited the $locationName geofence boundary.",
                    alertType = "ONLINE",
                    severity = if (isArrival) "INFO" else "WARNING",
                    category = "Alerts"
                )
            )
        }
    }

    fun simulateBlockedAppAttempt(deviceId: String, appName: String) {
        val child = getChildName(deviceId)
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAlert(
                DeviceAlertEntity(
                    deviceId = deviceId,
                    childName = child,
                    title = "Blocked App Launch Prevented",
                    description = "$child attempted to open restricted app: $appName.",
                    alertType = "APP_BLOCKED",
                    severity = "WARNING",
                    category = "Alerts"
                )
            )
        }
    }

    fun resetAllMockData() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedInitialDataIfEmpty()
            // Reset Alex
            repository.updateDeviceBattery("dev_alex_pixel", 78, false)
            repository.updateDeviceLocation("dev_alex_pixel", 37.7749, -122.4194, "Lincoln High School, 2162 24th Ave, San Francisco, CA", 8.5f)
            repository.updateScreenTime("dev_alex_pixel", 134)
            repository.updateDeviceOnlineStatus("dev_alex_pixel", true)
            // Reset Emma
            repository.updateDeviceBattery("dev_emma_galaxy", 92, true)
            repository.updateDeviceLocation("dev_emma_galaxy", 37.7833, -122.4167, "Home, 450 Main St, San Francisco, CA", 5.0f)
            repository.updateScreenTime("dev_emma_galaxy", 85)
            repository.updateDeviceOnlineStatus("dev_emma_galaxy", true)
        }
    }

    private fun getChildName(deviceId: String): String {
        return if (deviceId.contains("emma", ignoreCase = true)) "Emma" else "Alex"
    }

    fun setAlertsFilterTab(tab: String) {
        _alertsFilterTab.value = tab
    }

    fun markAlertAsRead(alertId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.markAlertAsRead(alertId)
        }
    }

    fun clearAllAlerts() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAllAlerts()
        }
    }

    fun dismissSosDialog() {
        _activeSosAlert.value = null
    }

    // App Usages for current device
    fun getAppUsagesForSelectedDevice(): Flow<List<AppUsageEntity>> {
        val deviceId = _selectedDeviceId.value ?: "dev_alex_pixel"
        return repository.getAppUsages(deviceId)
    }

    // Downtime for current device
    fun getDowntimesForSelectedDevice(): Flow<List<DowntimeScheduleEntity>> {
        val deviceId = _selectedDeviceId.value ?: "dev_alex_pixel"
        return repository.getDowntimeSchedules(deviceId)
    }

    // Safe browsing for current device
    fun getSafeBrowsingForSelectedDevice(): Flow<List<SafeBrowsingRuleEntity>> {
        val deviceId = _selectedDeviceId.value ?: "dev_alex_pixel"
        return repository.getSafeBrowsingRules(deviceId)
    }

    // Notification logs for current device
    fun getNotificationLogsForSelectedDevice(): Flow<List<NotificationLogEntity>> {
        val deviceId = _selectedDeviceId.value ?: "dev_alex_pixel"
        return repository.getNotificationLogs(deviceId)
    }

    // Call logs for current device
    fun getCallLogsForSelectedDevice(): Flow<List<CallLogEntity>> {
        val deviceId = _selectedDeviceId.value ?: "dev_alex_pixel"
        return repository.getCallLogs(deviceId)
    }

    fun getFamilyMembers(): Flow<List<UserEntity>> {
        return repository.getFamilyMembers("fam_guard_001")
    }

    // Instant App Blocking
    fun toggleAppBlock(packageName: String, currentBlocked: Boolean) {
        val deviceId = _selectedDeviceId.value ?: "dev_alex_pixel"
        val newBlocked = !currentBlocked
        val status = if (newBlocked) "BLOCKED" else "UNBLOCKED"
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateAppBlockStatus(deviceId, packageName, newBlocked, status)
            val appUsageList = repository.getAppUsages(deviceId).first()
            val app = appUsageList.find { it.packageName == packageName }
            val appName = app?.appName ?: packageName
            repository.insertAlert(
                DeviceAlertEntity(
                    deviceId = deviceId,
                    childName = "Alex",
                    title = if (newBlocked) "App Blocked" else "App Unblocked",
                    description = "$appName has been ${if (newBlocked) "blocked" else "unblocked"} by parent.",
                    alertType = "APP_BLOCKED",
                    severity = "INFO",
                    category = "Requests"
                )
            )
        }
    }

    // Add Downtime
    fun addDowntimeSchedule(title: String, startHour: Int, startMinute: Int, endHour: Int, endMinute: Int, days: String) {
        val deviceId = _selectedDeviceId.value ?: "dev_alex_pixel"
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertDowntimeSchedule(
                DowntimeScheduleEntity(
                    deviceId = deviceId,
                    title = title,
                    startHour = startHour,
                    startMinute = startMinute,
                    endHour = endHour,
                    endMinute = endMinute,
                    daysOfWeek = days,
                    isEnabled = true
                )
            )
        }
    }

    fun toggleDowntimeEnabled(id: Long, currentEnabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDowntimeEnabled(id, !currentEnabled)
        }
    }

    fun deleteDowntimeSchedule(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteDowntimeSchedule(id)
        }
    }

    // Safe Browsing
    fun addBlockedWebsite(url: String, category: String) {
        val deviceId = _selectedDeviceId.value ?: "dev_alex_pixel"
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertSafeBrowsingRule(
                SafeBrowsingRuleEntity(
                    deviceId = deviceId,
                    urlOrDomain = url.trim(),
                    isAllowed = false,
                    category = category
                )
            )
        }
    }

    fun removeSafeBrowsingRule(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSafeBrowsingRule(id)
        }
    }

    // Remote Camera
    fun startCameraStream() {
        _isCameraStreaming.value = true
    }

    fun stopCameraStream() {
        _isCameraStreaming.value = false
    }

    fun toggleCameraLens() {
        _isFrontCamera.value = !_isFrontCamera.value
    }

    // Screen Mirroring
    fun startScreenMirroring() {
        _isScreenMirroring.value = true
    }

    fun stopScreenMirroring() {
        _isScreenMirroring.value = false
    }

    // Audio Stream
    fun startAudioStreaming() {
        audioHelper.startStreaming(viewModelScope)
    }

    fun stopAudioStreaming() {
        audioHelper.stopStreaming()
    }

    // Refresh real location
    fun refreshCurrentLocation() {
        val deviceId = _selectedDeviceId.value ?: "dev_alex_pixel"
        viewModelScope.launch(Dispatchers.IO) {
            val loc = LocationHelper.getCurrentLocation(getApplication())
            if (loc != null) {
                repository.updateDeviceLocation(
                    deviceId = deviceId,
                    lat = loc.latitude,
                    lng = loc.longitude,
                    address = loc.address,
                    accuracy = loc.accuracy
                )
            } else {
                // If location is disabled or not yet fetched, retain last known or mark updated
                val dev = repository.getDeviceById(deviceId)
                if (dev != null) {
                    repository.updateDeviceLocation(
                        deviceId = deviceId,
                        lat = dev.currentLocationLat,
                        lng = dev.currentLocationLng,
                        address = dev.locationAddress.ifBlank { "GPS Location Pending / Waiting for Child GPS Sync" },
                        accuracy = dev.locationAccuracy
                    )
                }
            }
        }
    }

    // Pair new child device
    fun pairChildDevice(childName: String, deviceName: String, onComplete: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val created = repository.pairNewChildDevice("fam_guard_001", childName, deviceName)
            _selectedDeviceId.value = created.id
            launch(Dispatchers.Main) {
                onComplete()
            }
        }
    }

    // Remove child device
    fun removeChildDevice(deviceId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteDevice(deviceId)
            val remaining = repository.getDevices("fam_guard_001").first()
            _selectedDeviceId.value = remaining.firstOrNull()?.id
        }
    }

    // Trigger Emergency SOS
    fun triggerSosEmergency(childName: String, deviceName: String) {
        val deviceId = _selectedDeviceId.value ?: "dev_alex_pixel"
        viewModelScope.launch(Dispatchers.IO) {
            val realLoc = LocationHelper.getCurrentLocation(getApplication())
            val lat = realLoc?.latitude ?: 37.7749
            val lng = realLoc?.longitude ?: -122.4194
            val addr = realLoc?.address ?: "Current Child Device Coordinates"

            repository.triggerSosAlert(
                deviceId = deviceId,
                childName = childName,
                lat = lat,
                lng = lng,
                address = addr
            )
            val sosAlert = DeviceAlertEntity(
                deviceId = deviceId,
                childName = childName,
                title = "EMERGENCY SOS TRIGGERED",
                description = "$childName ($deviceName) has requested urgent family assistance!",
                alertType = "SOS",
                severity = "CRITICAL",
                timestamp = System.currentTimeMillis(),
                isRead = false,
                category = "Alerts"
            )
            _activeSosAlert.value = sosAlert
        }
    }

    // Simulate Low Battery Alert
    fun simulateLowBattery() {
        val deviceId = _selectedDeviceId.value ?: "dev_alex_pixel"
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDeviceBattery(deviceId, 14, false)
            repository.insertAlert(
                DeviceAlertEntity(
                    deviceId = deviceId,
                    childName = "Alex",
                    title = "Low Battery Warning (14%)",
                    description = "Alex's Pixel 8 battery is below 15%. Please remind them to charge.",
                    alertType = "LOW_BATTERY",
                    severity = "WARNING",
                    category = "Alerts"
                )
            )
        }
    }

    // Authentication simulation
    fun login(email: String, pass: String, role: String, onSuccess: () -> Unit) {
        if (email.isBlank() || !email.contains("@")) {
            _authState.value = _authState.value.copy(errorMessage = "Please enter a valid email address.")
            return
        }
        if (pass.length < 6) {
            _authState.value = _authState.value.copy(errorMessage = "Password must be at least 6 characters.")
            return
        }

        _authState.value = _authState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            kotlinx.coroutines.delay(600)
            _authState.value = AuthUiState(
                isLoggedIn = true,
                userRole = role,
                email = email,
                name = if (role == "PARENT") "Sarah Johnson" else "Alex Johnson",
                isLoading = false,
                errorMessage = null
            )
            if (role == "CHILD") {
                _currentDestination.value = AppNavDestination.CHILD_COMPANION
            } else {
                _currentDestination.value = AppNavDestination.MAIN
            }
            onSuccess()
        }
    }

    fun signUp(name: String, email: String, pass: String, confirmPass: String, role: String, onSuccess: () -> Unit) {
        if (name.isBlank()) {
            _authState.value = _authState.value.copy(errorMessage = "Please enter your full name.")
            return
        }
        if (email.isBlank() || !email.contains("@")) {
            _authState.value = _authState.value.copy(errorMessage = "Please enter a valid email address.")
            return
        }
        if (pass.length < 6) {
            _authState.value = _authState.value.copy(errorMessage = "Password must be at least 6 characters.")
            return
        }
        if (pass != confirmPass) {
            _authState.value = _authState.value.copy(errorMessage = "Passwords do not match.")
            return
        }

        _authState.value = _authState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            kotlinx.coroutines.delay(800)
            _authState.value = AuthUiState(
                isLoggedIn = true,
                userRole = role,
                email = email,
                name = name,
                isLoading = false,
                errorMessage = null
            )
            if (role == "CHILD") {
                _currentDestination.value = AppNavDestination.CHILD_COMPANION
            } else {
                _currentDestination.value = AppNavDestination.MAIN
            }
            onSuccess()
        }
    }

    fun googleSignIn(onSuccess: () -> Unit) {
        _authState.value = _authState.value.copy(isGoogleSignInLoading = true, errorMessage = null)
        viewModelScope.launch {
            kotlinx.coroutines.delay(700)
            _authState.value = AuthUiState(
                isLoggedIn = true,
                userRole = "PARENT",
                email = "sarah.johnson@gmail.com",
                name = "Sarah Johnson",
                isGoogleSignInLoading = false,
                errorMessage = null
            )
            _currentDestination.value = AppNavDestination.MAIN
            onSuccess()
        }
    }

    fun signOut() {
        _authState.value = AuthUiState(isLoggedIn = false)
        _currentDestination.value = AppNavDestination.AUTH
    }

    fun switchRole(newRole: String) {
        _authState.value = _authState.value.copy(userRole = newRole)
        if (newRole == "CHILD") {
            _currentDestination.value = AppNavDestination.CHILD_COMPANION
        } else {
            _currentDestination.value = AppNavDestination.MAIN
        }
    }
}
