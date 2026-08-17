package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildDeviceEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppNavDestination
import com.example.ui.viewmodel.AuthUiState

@Composable
fun ProfileScreen(
    authState: AuthUiState,
    isTestMode: Boolean,
    selectedDevice: ChildDeviceEntity? = null,
    allDevices: List<ChildDeviceEntity> = emptyList(),
    onToggleTestMode: () -> Unit,
    onSelectDevice: (String) -> Unit = {},
    onUpdateBattery: (deviceId: String, level: Int, charging: Boolean) -> Unit = { _, _, _ -> },
    onUpdateLocation: (deviceId: String, lat: Double, lng: Double, address: String) -> Unit = { _, _, _, _ -> },
    onUpdateScreenTime: (deviceId: String, minutes: Int) -> Unit = { _, _ -> },
    onUpdateOnlineStatus: (deviceId: String, isOnline: Boolean) -> Unit = { _, _ -> },
    onApplyPreset: (deviceId: String, preset: String) -> Unit = { _, _ -> },
    onCycleRandomMock: (deviceId: String) -> Unit = {},
    onSimulateGeofence: (deviceId: String, isArrival: Boolean, zoneName: String) -> Unit = { _, _, _ -> },
    onSimulateBlockedApp: (deviceId: String, appName: String) -> Unit = { _, _ -> },
    onResetMockData: () -> Unit = {},
    onTriggerSos: (childName: String) -> Unit = {},
    onNavigate: (AppNavDestination) -> Unit,
    onSignOut: () -> Unit,
    onSwitchToChildMode: () -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var pushNotificationsEnabled by remember { mutableStateOf(true) }
    var showMockControls by remember { mutableStateOf(true) }

    val activeDevice = selectedDevice ?: allDevices.firstOrNull()
    val targetDeviceId = activeDevice?.id ?: "dev_alex_pixel"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // User Profile Header Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(RoyalBlue, RoyalBlueDark)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = authState.name.take(1).uppercase(),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = authState.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = authState.email,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SoftBlue
                    ) {
                        Text(
                            text = "Parent Guardian Account",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = RoyalBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Developer & Testing Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DEVELOPER & TESTING",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isTestMode) WarningAmberContainer else SoftBlue
            ) {
                Text(
                    text = if (isTestMode) "MOCK TELEMETRY ACTIVE" else "LIVE DEVICE MODE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isTestMode) WarningAmber else RoyalBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    ),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, if (isTestMode) WarningAmber.copy(alpha = 0.5f) else CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Main Developer Test Mode Toggle Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isTestMode) WarningAmberContainer else SoftBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.BugReport,
                                contentDescription = null,
                                tint = if (isTestMode) WarningAmber else RoyalBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Developer Test Mode",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = if (isTestMode)
                                    "Mock data active for battery, location & activity"
                                else
                                    "Enable to test UI without real hardware pairing",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isTestMode) WarningAmber else TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Switch(
                        checked = isTestMode,
                        onCheckedChange = { onToggleTestMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = WarningAmber
                        ),
                        modifier = Modifier.testTag("developer_test_mode_switch")
                    )
                }

                // If Test Mode is ACTIVE, show interactive Mock Data Controllers
                if (isTestMode) {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = CardBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(14.dp))

                    // Title & Collapse Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMockControls = !showMockControls },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = RoyalBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Child Device Mock Telemetry Controls",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue
                                )
                            )
                        }

                        Icon(
                            imageVector = if (showMockControls) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    }

                    if (showMockControls) {
                        Spacer(modifier = Modifier.height(12.dp))

                        // Device Selection Chips (Alex vs Emma)
                        if (allDevices.isNotEmpty()) {
                            Text(
                                text = "TARGET TEST DEVICE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                allDevices.forEach { dev ->
                                    val isSelected = (activeDevice?.id == dev.id)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) RoyalBlue else SoftBlue,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onSelectDevice(dev.id) }
                                            .testTag("test_mock_device_${dev.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(if (dev.isOnline) SafeGreen else AlertRed)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = dev.childName,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) Color.White else TextPrimary
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // 1. MOCK BATTERY CONTROLS
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SoftBlue.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (activeDevice?.isCharging == true) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                                            contentDescription = null,
                                            tint = if ((activeDevice?.batteryLevel ?: 78) <= 20) AlertRed else SafeGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Mock Battery Status",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                        )
                                    }

                                    Text(
                                        text = "${activeDevice?.batteryLevel ?: 78}% ${if (activeDevice?.isCharging == true) "(Charging ⚡)" else ""}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if ((activeDevice?.batteryLevel ?: 78) <= 20) AlertRed else RoyalBlue
                                        )
                                    )
                                }

                                Slider(
                                    value = (activeDevice?.batteryLevel ?: 78).toFloat(),
                                    onValueChange = { newLevel ->
                                        onUpdateBattery(targetDeviceId, newLevel.toInt(), activeDevice?.isCharging ?: false)
                                    },
                                    valueRange = 1f..100f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = RoyalBlue,
                                        activeTrackColor = RoyalBlue
                                    ),
                                    modifier = Modifier.testTag("mock_battery_slider")
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Low Battery Preset
                                    OutlinedButton(
                                        onClick = { onUpdateBattery(targetDeviceId, 14, false) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.weight(1f).height(30.dp).testTag("mock_batt_low_14")
                                    ) {
                                        Text("Low 14%", fontSize = 10.sp, color = AlertRed, fontWeight = FontWeight.Bold)
                                    }

                                    // Half Battery Preset
                                    OutlinedButton(
                                        onClick = { onUpdateBattery(targetDeviceId, 55, false) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.weight(1f).height(30.dp)
                                    ) {
                                        Text("Half 55%", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Full Battery Preset
                                    OutlinedButton(
                                        onClick = { onUpdateBattery(targetDeviceId, 98, true) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.weight(1f).height(30.dp)
                                    ) {
                                        Text("Full 98%", fontSize = 10.sp, color = SafeGreen, fontWeight = FontWeight.Bold)
                                    }

                                    // Toggle Charging
                                    Button(
                                        onClick = {
                                            onUpdateBattery(targetDeviceId, activeDevice?.batteryLevel ?: 78, !(activeDevice?.isCharging ?: false))
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (activeDevice?.isCharging == true) SafeGreen else RoyalBlue
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.weight(1.1f).height(30.dp).testTag("mock_toggle_charging")
                                    ) {
                                        Text(
                                            text = if (activeDevice?.isCharging == true) "⚡ Charging" else "Plug In",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 2. MOCK LOCATION PRESETS & CONTROLS
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SoftBlue.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = AccentTeal,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Mock Location Preset",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Current: ${activeDevice?.locationAddress ?: "2162 24th Ave, San Francisco, CA"}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // School
                                    OutlinedButton(
                                        onClick = {
                                            onUpdateLocation(
                                                targetDeviceId,
                                                37.7749,
                                                -122.4194,
                                                "Lincoln High School, 2162 24th Ave, San Francisco, CA"
                                            )
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp).testTag("mock_loc_school")
                                    ) {
                                        Text("🏫 School (Safe Zone)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Home
                                    OutlinedButton(
                                        onClick = {
                                            onUpdateLocation(
                                                targetDeviceId,
                                                37.7833,
                                                -122.4167,
                                                "Home, 450 Main St, San Francisco, CA"
                                            )
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp).testTag("mock_loc_home")
                                    ) {
                                        Text("🏠 Home (Safe Zone)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Park
                                    OutlinedButton(
                                        onClick = {
                                            onUpdateLocation(
                                                targetDeviceId,
                                                37.7694,
                                                -122.4862,
                                                "Golden Gate Park, San Francisco, CA"
                                            )
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("🌳 Park", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Transit Hub
                                    OutlinedButton(
                                        onClick = {
                                            onUpdateLocation(
                                                targetDeviceId,
                                                37.7766,
                                                -122.3949,
                                                "4th & King Caltrain Station, San Francisco, CA"
                                            )
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("🚌 Transit Hub", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 3. MOCK SCREEN TIME & ACTIVITY
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SoftBlue.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Timer,
                                            contentDescription = null,
                                            tint = RoyalBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Mock Activity & Screen Time",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                        )
                                    }

                                    Text(
                                        text = "${(activeDevice?.screenTimeMinutesToday ?: 134) / 60}h ${(activeDevice?.screenTimeMinutesToday ?: 134) % 60}m",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = RoyalBlue
                                        )
                                    )
                                }

                                Slider(
                                    value = (activeDevice?.screenTimeMinutesToday ?: 134).toFloat(),
                                    onValueChange = { newMins ->
                                        onUpdateScreenTime(targetDeviceId, newMins.toInt())
                                    },
                                    valueRange = 0f..300f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = RoyalBlue,
                                        activeTrackColor = RoyalBlue
                                    ),
                                    modifier = Modifier.testTag("mock_screen_time_slider")
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onUpdateScreenTime(targetDeviceId, 45) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        modifier = Modifier.weight(1f).height(30.dp)
                                    ) {
                                        Text("45m (Low)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = { onUpdateScreenTime(targetDeviceId, 135) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        modifier = Modifier.weight(1f).height(30.dp)
                                    ) {
                                        Text("2h 15m (Avg)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = { onUpdateScreenTime(targetDeviceId, 195) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        modifier = Modifier.weight(1.2f).height(30.dp).testTag("mock_time_limit_exceed")
                                    ) {
                                        Text("3h 15m (Limit)", fontSize = 10.sp, color = AlertRed, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 4. QUICK SIMULATION EVENT TRIGGERS
                        Text(
                            text = "EVENT SIMULATION INJECTORS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onCycleRandomMock(targetDeviceId) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(34.dp).testTag("random_mock_shuffle_button")
                            ) {
                                Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Shuffle All", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { onTriggerSos(activeDevice?.childName ?: "Alex") },
                                colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(34.dp).testTag("trigger_sos_mock_button")
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("SOS Alert", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { onSimulateGeofence(targetDeviceId, true, "Lincoln High School") },
                                colors = ButtonDefaults.buttonColors(containerColor = SafeGreen),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1.1f).height(34.dp).testTag("simulate_geofence_arrival")
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Safe Zone", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSimulateBlockedApp(targetDeviceId, "TikTok") },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(32.dp).testTag("simulate_blocked_app_button")
                            ) {
                                Text("Block Attempt Alert", fontSize = 10.sp, color = AlertRed, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = onResetMockData,
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(32.dp).testTag("reset_mock_data_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset Mock Data", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = CardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // Switch to Child Mode Companion Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSwitchToChildMode() }
                        .padding(vertical = 4.dp)
                        .testTag("switch_to_child_companion_button"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SoftBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = RoyalBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Switch to Child Companion Mode",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = "View child-side interface & trigger emergency SOS",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Security & Notifications Section
        Text(
            text = "SECURITY & NOTIFICATIONS",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Permission Center
                ProfileSettingRow(
                    icon = Icons.Default.VerifiedUser,
                    iconColor = SafeGreen,
                    title = "System Permission Center",
                    subtitle = "Verify all sensitive Android capabilities",
                    onClick = { onNavigate(AppNavDestination.PERMISSION_CENTER) }
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = CardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // Security PIN Lock
                ProfileSettingRow(
                    icon = Icons.Default.Pin,
                    iconColor = RoyalBlue,
                    title = "Parental Security PIN",
                    subtitle = "PIN protection for settings & app blocking",
                    onClick = { showPinDialog = true }
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = CardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // Push Notifications
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SoftBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = RoyalBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Emergency Safety Push",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = "Instant high-priority device alerts",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Switch(
                        checked = pushNotificationsEnabled,
                        onCheckedChange = { pushNotificationsEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = RoyalBlue
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // About & Free Testing Guarantee
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SoftBlue),
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "100% Free Family Safety Guarantee",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlue
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "FamilyGuard is built with zero subscription fees, paid tiers, or hidden paywalls. All core safety, monitoring, and remote tools are completely free for all families.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = DeepNavy,
                        lineHeight = 16.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Sign Out Button
        OutlinedButton(
            onClick = { showSignOutDialog = true },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AlertRed),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("sign_out_button")
        ) {
            Icon(
                imageVector = Icons.Default.Logout,
                contentDescription = "Sign Out",
                tint = AlertRed,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Sign Out",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = AlertRed
                )
            )
        }
    }

    // PIN Dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Parental PIN Lock") },
            text = {
                Text("Your current master parental security PIN is 1234. This PIN is required when editing strict limits or changing app blocking rules.")
            },
            confirmButton = {
                Button(
                    onClick = { showPinDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("OK")
                }
            }
        )
    }

    // Sign Out Dialog
    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign Out") },
            text = { Text("Are you sure you want to sign out from FamilyGuard?") },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                ) {
                    Text("Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProfileSettingRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                )
            }
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = TextSecondary
        )
    }
}

