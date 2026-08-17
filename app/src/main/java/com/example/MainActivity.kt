package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FamilyGuardHeader
import com.example.ui.components.SosBannerDialog
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppNavDestination
import com.example.ui.viewmodel.FamilyGuardViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: FamilyGuardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FamilyGuardTheme {
                val permissionsToRequest = mutableListOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ).apply {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) {
                    viewModel.refreshPermissions()
                }

                LaunchedEffect(Unit) {
                    permissionLauncher.launch(permissionsToRequest.toTypedArray())
                }

                FamilyGuardApp(
                    viewModel = viewModel,
                    onRequestPermissions = {
                        permissionLauncher.launch(permissionsToRequest.toTypedArray())
                    },
                    onCallPhone = { phoneNumber ->
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:$phoneNumber")
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }
}

@Composable
fun FamilyGuardApp(
    viewModel: FamilyGuardViewModel,
    onRequestPermissions: () -> Unit,
    onCallPhone: (String) -> Unit
) {
    val destination by viewModel.currentDestination.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()
    val authState by viewModel.authState.collectAsState()
    val activeFamily by viewModel.activeFamily.collectAsState()
    val childDevices by viewModel.childDevices.collectAsState()
    val selectedDeviceId by viewModel.selectedDeviceId.collectAsState()
    val isTestMode by viewModel.isDeveloperTestMode.collectAsState()
    val allAlerts by viewModel.allAlerts.collectAsState()
    val unreadAlertsCount by viewModel.unreadAlertsCount.collectAsState()
    val activeSosAlert by viewModel.activeSosAlert.collectAsState()
    val alertsFilterTab by viewModel.alertsFilterTab.collectAsState()

    // Permissions
    val hasCamera by viewModel.hasCameraPermission.collectAsState()
    val hasMic by viewModel.hasRecordAudioPermission.collectAsState()
    val hasLocation by viewModel.hasLocationPermission.collectAsState()
    val hasNotification by viewModel.hasNotificationPermission.collectAsState()
    val hasUsage by viewModel.hasUsageAccessPermission.collectAsState()

    // Stream states
    val isCameraStreaming by viewModel.isCameraStreaming.collectAsState()
    val isFrontCamera by viewModel.isFrontCamera.collectAsState()
    val isScreenMirroring by viewModel.isScreenMirroring.collectAsState()

    val selectedDevice = childDevices.find { it.id == selectedDeviceId } ?: childDevices.firstOrNull()
    val appUsages by viewModel.getAppUsagesForSelectedDevice().collectAsState(initial = emptyList())
    val downtimes by viewModel.getDowntimesForSelectedDevice().collectAsState(initial = emptyList())
    val safeBrowsingRules by viewModel.getSafeBrowsingForSelectedDevice().collectAsState(initial = emptyList())
    val notificationLogs by viewModel.getNotificationLogsForSelectedDevice().collectAsState(initial = emptyList())
    val callLogs by viewModel.getCallLogsForSelectedDevice().collectAsState(initial = emptyList())
    val familyMembers by viewModel.getFamilyMembers().collectAsState(initial = emptyList())

    // SOS Emergency Alert Overlay Dialog
    SosBannerDialog(
        alert = activeSosAlert,
        onDismiss = { viewModel.dismissSosDialog() },
        onCallClick = {
            onCallPhone("+15552345678")
            viewModel.dismissSosDialog()
        },
        onNavigateClick = {
            viewModel.navigateTo(AppNavDestination.LOCATION_MAP)
            viewModel.dismissSosDialog()
        }
    )

    when (destination) {
        AppNavDestination.SPLASH -> {
            SplashScreen(
                onSplashComplete = {
                    viewModel.navigateTo(AppNavDestination.ONBOARDING)
                }
            )
        }

        AppNavDestination.ONBOARDING -> {
            OnboardingScreen(
                onFinishOnboarding = {
                    viewModel.navigateTo(AppNavDestination.AUTH)
                }
            )
        }

        AppNavDestination.AUTH -> {
            AuthScreen(
                authState = authState,
                onLogin = { email, pass, role ->
                    viewModel.login(email, pass, role) {}
                },
                onSignUp = { name, email, pass, confirm, role ->
                    viewModel.signUp(name, email, pass, confirm, role) {}
                },
                onGoogleSignIn = {
                    viewModel.googleSignIn {}
                }
            )
        }

        AppNavDestination.CHILD_COMPANION -> {
            ChildCompanionScreen(
                childName = if (authState.userRole == "CHILD") authState.name else (selectedDevice?.childName ?: "Alex"),
                familyName = activeFamily?.name ?: "The Johnson Family",
                onTriggerSos = {
                    viewModel.triggerSosEmergency(
                        childName = if (authState.userRole == "CHILD") authState.name else (selectedDevice?.childName ?: "Alex"),
                        deviceName = selectedDevice?.deviceName ?: "Pixel 8"
                    )
                },
                onSwitchToParentMode = {
                    viewModel.switchRole("PARENT")
                }
            )
        }

        AppNavDestination.REMOTE_CAMERA -> {
            RemoteCameraScreen(
                childName = selectedDevice?.childName ?: "Alex",
                isStreaming = isCameraStreaming,
                isFrontCamera = isFrontCamera,
                isTestMode = isTestMode,
                onStartStream = { viewModel.startCameraStream() },
                onStopStream = { viewModel.stopCameraStream() },
                onToggleLens = { viewModel.toggleCameraLens() },
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) }
            )
        }

        AppNavDestination.SCREEN_MIRROR -> {
            ScreenMirrorScreen(
                childName = selectedDevice?.childName ?: "Alex",
                isMirroring = isScreenMirroring,
                onStartMirroring = { viewModel.startScreenMirroring() },
                onStopMirroring = { viewModel.stopScreenMirroring() },
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) }
            )
        }

        AppNavDestination.AUDIO_STREAM -> {
            AudioStreamScreen(
                childName = selectedDevice?.childName ?: "Alex",
                audioHelper = viewModel.audioHelper,
                onStartStream = { viewModel.startAudioStreaming() },
                onStopStream = { viewModel.stopAudioStreaming() },
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) }
            )
        }

        AppNavDestination.SCREEN_TIME -> {
            ScreenTimeScreen(
                childName = selectedDevice?.childName ?: "Alex",
                totalMinutesToday = selectedDevice?.screenTimeMinutesToday ?: 134,
                apps = appUsages,
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) },
                onManageAppsClick = { viewModel.navigateTo(AppNavDestination.APP_MANAGEMENT) }
            )
        }

        AppNavDestination.APP_MANAGEMENT -> {
            AppManagementScreen(
                childName = selectedDevice?.childName ?: "Alex",
                apps = appUsages,
                onToggleBlock = { pkg, current -> viewModel.toggleAppBlock(pkg, current) },
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) }
            )
        }

        AppNavDestination.DOWNTIME -> {
            DowntimeScreen(
                childName = selectedDevice?.childName ?: "Alex",
                schedules = downtimes,
                onAddSchedule = { title, sh, sm, eh, em, days ->
                    viewModel.addDowntimeSchedule(title, sh, sm, eh, em, days)
                },
                onToggleSchedule = { id, enabled -> viewModel.toggleDowntimeEnabled(id, enabled) },
                onDeleteSchedule = { id -> viewModel.deleteDowntimeSchedule(id) },
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) }
            )
        }

        AppNavDestination.CONTENT_SAFETY -> {
            ContentSafetyScreen(
                childName = selectedDevice?.childName ?: "Alex",
                notificationLogs = notificationLogs,
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) }
            )
        }

        AppNavDestination.SAFE_BROWSING -> {
            SafeBrowsingScreen(
                childName = selectedDevice?.childName ?: "Alex",
                rules = safeBrowsingRules,
                onAddRule = { url, category -> viewModel.addBlockedWebsite(url, category) },
                onRemoveRule = { id -> viewModel.removeSafeBrowsingRule(id) },
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) }
            )
        }

        AppNavDestination.LOCATION_MAP -> {
            LocationMapScreen(
                device = selectedDevice,
                onRefreshLocation = { viewModel.refreshCurrentLocation() },
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) }
            )
        }

        AppNavDestination.CALLS_SMS -> {
            CallsSmsScreen(
                childName = selectedDevice?.childName ?: "Alex",
                callLogs = callLogs,
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) }
            )
        }

        AppNavDestination.PERMISSION_CENTER -> {
            PermissionCenterScreen(
                hasCamera = hasCamera,
                hasMic = hasMic,
                hasLocation = hasLocation,
                hasNotification = hasNotification,
                hasUsage = hasUsage,
                onRequestPermissions = onRequestPermissions,
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) }
            )
        }

        AppNavDestination.ADD_DEVICE -> {
            AddDeviceScreen(
                family = activeFamily,
                onPairDevice = { child, dev ->
                    viewModel.pairChildDevice(child, dev) {}
                },
                onBack = { viewModel.navigateTo(AppNavDestination.MAIN) }
            )
        }

        AppNavDestination.MAIN, AppNavDestination.SETTINGS -> {
            Scaffold(
                topBar = {
                    FamilyGuardHeader(
                        familyName = activeFamily?.name ?: "The Johnson Family",
                        unreadCount = unreadAlertsCount,
                        isTestMode = isTestMode,
                        onTestModeToggle = { viewModel.toggleDeveloperTestMode() },
                        onNotificationClick = { viewModel.setBottomTab("Alerts") },
                        onProfileClick = { viewModel.setBottomTab("Profile") }
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = SurfaceWhite,
                        tonalElevation = 6.dp,
                        modifier = Modifier.testTag("bottom_nav_bar")
                    ) {
                        NavigationBarItem(
                            selected = currentTab == "Home",
                            onClick = { viewModel.setBottomTab("Home") },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "Home") Icons.Filled.Home else Icons.Outlined.Home,
                                    contentDescription = "Home"
                                )
                            },
                            label = { Text("Home", fontWeight = if (currentTab == "Home") FontWeight.Bold else FontWeight.Normal) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RoyalBlue,
                                selectedTextColor = RoyalBlue,
                                indicatorColor = SoftBlue
                            ),
                            modifier = Modifier.testTag("nav_item_home")
                        )

                        NavigationBarItem(
                            selected = currentTab == "Family",
                            onClick = { viewModel.setBottomTab("Family") },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "Family") Icons.Filled.FamilyRestroom else Icons.Outlined.FamilyRestroom,
                                    contentDescription = "Family"
                                )
                            },
                            label = { Text("Family", fontWeight = if (currentTab == "Family") FontWeight.Bold else FontWeight.Normal) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RoyalBlue,
                                selectedTextColor = RoyalBlue,
                                indicatorColor = SoftBlue
                            ),
                            modifier = Modifier.testTag("nav_item_family")
                        )

                        NavigationBarItem(
                            selected = currentTab == "Alerts",
                            onClick = { viewModel.setBottomTab("Alerts") },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (unreadAlertsCount > 0) {
                                            Badge(containerColor = AlertRed, contentColor = Color.White) {
                                                Text(unreadAlertsCount.toString(), fontSize = 9.sp)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (currentTab == "Alerts") Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                        contentDescription = "Alerts"
                                    )
                                }
                            },
                            label = { Text("Alerts", fontWeight = if (currentTab == "Alerts") FontWeight.Bold else FontWeight.Normal) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RoyalBlue,
                                selectedTextColor = RoyalBlue,
                                indicatorColor = SoftBlue
                            ),
                            modifier = Modifier.testTag("nav_item_alerts")
                        )

                        NavigationBarItem(
                            selected = currentTab == "Profile",
                            onClick = { viewModel.setBottomTab("Profile") },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "Profile") Icons.Filled.Person else Icons.Outlined.Person,
                                    contentDescription = "Profile"
                                )
                            },
                            label = { Text("Profile", fontWeight = if (currentTab == "Profile") FontWeight.Bold else FontWeight.Normal) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RoyalBlue,
                                selectedTextColor = RoyalBlue,
                                indicatorColor = SoftBlue
                            ),
                            modifier = Modifier.testTag("nav_item_profile")
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentTab) {
                        "Home" -> {
                            HomeScreen(
                                selectedDevice = selectedDevice,
                                allDevices = childDevices,
                                recentAlerts = allAlerts,
                                isTestMode = isTestMode,
                                onSelectDevice = { id -> viewModel.selectChildDevice(id) },
                                onNavigate = { dest -> viewModel.navigateTo(dest) },
                                onRefreshLocation = { viewModel.refreshCurrentLocation() },
                                onSimulateLowBattery = { viewModel.simulateLowBattery() },
                                onTriggerSosSimulation = {
                                    viewModel.triggerSosEmergency(
                                        childName = selectedDevice?.childName ?: "Alex",
                                        deviceName = selectedDevice?.deviceName ?: "Pixel 8"
                                    )
                                }
                            )
                        }

                        "Family" -> {
                            FamilyScreen(
                                family = activeFamily,
                                members = familyMembers,
                                devices = childDevices,
                                onAddDeviceClick = { viewModel.navigateTo(AppNavDestination.ADD_DEVICE) },
                                onRemoveDeviceClick = { id -> viewModel.removeChildDevice(id) }
                            )
                        }

                        "Alerts" -> {
                            AlertsScreen(
                                alerts = allAlerts,
                                selectedTab = alertsFilterTab,
                                onTabSelect = { tab -> viewModel.setAlertsFilterTab(tab) },
                                onMarkAsRead = { id -> viewModel.markAlertAsRead(id) },
                                onClearAll = { viewModel.clearAllAlerts() }
                            )
                        }

                        "Profile" -> {
                            ProfileScreen(
                                authState = authState,
                                isTestMode = isTestMode,
                                selectedDevice = selectedDevice,
                                allDevices = childDevices,
                                onToggleTestMode = { viewModel.toggleDeveloperTestMode() },
                                onSelectDevice = { id -> viewModel.selectChildDevice(id) },
                                onUpdateBattery = { devId, level, charging -> viewModel.updateMockBattery(devId, level, charging) },
                                onUpdateLocation = { devId, lat, lng, addr -> viewModel.updateMockLocation(devId, lat, lng, addr) },
                                onUpdateScreenTime = { devId, mins -> viewModel.updateMockScreenTime(devId, mins) },
                                onUpdateOnlineStatus = { devId, online -> viewModel.updateMockOnlineStatus(devId, online) },
                                onApplyPreset = { devId, preset -> viewModel.applyMockPreset(devId, preset) },
                                onCycleRandomMock = { devId -> viewModel.cycleRandomMockTelemetry(devId) },
                                onSimulateGeofence = { devId, isArrival, zone -> viewModel.simulateGeofenceEvent(devId, isArrival, zone) },
                                onSimulateBlockedApp = { devId, app -> viewModel.simulateBlockedAppAttempt(devId, app) },
                                onResetMockData = { viewModel.resetAllMockData() },
                                onTriggerSos = { childName -> viewModel.triggerSosEmergency(childName, "Simulated Device") },
                                onNavigate = { dest -> viewModel.navigateTo(dest) },
                                onSignOut = { viewModel.signOut() },
                                onSwitchToChildMode = { viewModel.switchRole("CHILD") }
                            )
                        }
                    }
                }
            }
        }
    }
}
