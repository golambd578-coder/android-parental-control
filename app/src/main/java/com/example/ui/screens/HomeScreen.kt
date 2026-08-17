package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildDeviceEntity
import com.example.data.model.DeviceAlertEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppNavDestination

@Composable
fun HomeScreen(
    selectedDevice: ChildDeviceEntity?,
    allDevices: List<ChildDeviceEntity>,
    recentAlerts: List<DeviceAlertEntity>,
    isTestMode: Boolean,
    onSelectDevice: (String) -> Unit,
    onNavigate: (AppNavDestination) -> Unit,
    onRefreshLocation: () -> Unit,
    onSimulateLowBattery: () -> Unit,
    onTriggerSosSimulation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Child Device Selector Tabs (if multiple children exist)
        if (allDevices.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(allDevices) { dev ->
                    val isSelected = selectedDevice?.id == dev.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) RoyalBlue else SoftBlue,
                        border = BorderStroke(1.dp, if (isSelected) RoyalBlue else CardBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectDevice(dev.id) }
                            .testTag("device_chip_${dev.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (dev.isOnline) SafeGreen else AlertRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = dev.childName,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                            )
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { onNavigate(AppNavDestination.ADD_DEVICE) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp).testTag("add_device_chip_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Device", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Device", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Selected Child Card
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            if (selectedDevice != null) {
                ChildDeviceCard(
                    device = selectedDevice,
                    isSelected = true,
                    onFixPermissionsClick = { onNavigate(AppNavDestination.PERMISSION_CENTER) },
                    onRefreshLocationClick = onRefreshLocation
                )
            } else {
                EmptyStateView(
                    icon = Icons.Default.PhoneAndroid,
                    title = "No Child Device Connected",
                    description = "Pair your child's smartphone to start monitoring screen time, location, and safety.",
                    buttonText = "Add Child Device",
                    onButtonClick = { onNavigate(AppNavDestination.ADD_DEVICE) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Today's Activity Summary Metrics
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Today's Activity",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricStatCard(
                    title = "Screen Time",
                    value = "${(selectedDevice?.screenTimeMinutesToday ?: 0) / 60}h ${(selectedDevice?.screenTimeMinutesToday ?: 0) % 60}m",
                    subtitle = "Limit: 3h 00m",
                    icon = Icons.Default.Timer,
                    iconColor = RoyalBlue,
                    modifier = Modifier.weight(1f)
                )

                MetricStatCard(
                    title = "Safety Alerts",
                    value = "${recentAlerts.size}",
                    subtitle = "0 Critical",
                    icon = Icons.Default.Shield,
                    iconColor = SafeGreen,
                    modifier = Modifier.weight(1f)
                )

                MetricStatCard(
                    title = "Location",
                    value = "Safe Zone",
                    subtitle = "School",
                    icon = Icons.Default.LocationOn,
                    iconColor = AccentTeal,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Remote Controls & Safety Tools Grid
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Safety & Remote Controls",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Row 1: Remote Camera & Screen Mirroring
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    FeatureGridCard(
                        title = "Remote Camera",
                        subtitle = "Transparent live camera preview",
                        icon = Icons.Default.Videocam,
                        accentColor = RoyalBlue,
                        tag = "Live",
                        testTag = "feature_remote_camera",
                        onClick = { onNavigate(AppNavDestination.REMOTE_CAMERA) }
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    FeatureGridCard(
                        title = "Screen Mirror",
                        subtitle = "Live child screen sharing",
                        icon = Icons.Default.Cast,
                        accentColor = SecondaryBlue,
                        tag = "Live",
                        testTag = "feature_screen_mirror",
                        onClick = { onNavigate(AppNavDestination.SCREEN_MIRROR) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Row 2: One-Way Audio & Screen Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    FeatureGridCard(
                        title = "One-Way Audio",
                        subtitle = "Live ambient audio streaming",
                        icon = Icons.Default.Mic,
                        accentColor = AccentTeal,
                        tag = "Live",
                        testTag = "feature_one_way_audio",
                        onClick = { onNavigate(AppNavDestination.AUDIO_STREAM) }
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    FeatureGridCard(
                        title = "Screen Time",
                        subtitle = "Usage charts & daily limits",
                        icon = Icons.Default.BarChart,
                        accentColor = RoyalBlue,
                        tag = null,
                        testTag = "feature_screen_time",
                        onClick = { onNavigate(AppNavDestination.SCREEN_TIME) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Row 3: Instant Block & Downtime Schedules
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    FeatureGridCard(
                        title = "Instant Block",
                        subtitle = "Quickly restrict installed apps",
                        icon = Icons.Default.Block,
                        accentColor = AlertRed,
                        tag = null,
                        testTag = "feature_instant_block",
                        onClick = { onNavigate(AppNavDestination.APP_MANAGEMENT) }
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    FeatureGridCard(
                        title = "Downtime",
                        subtitle = "Bedtime & school schedules",
                        icon = Icons.Default.Bedtime,
                        accentColor = DeepNavy,
                        tag = null,
                        testTag = "feature_downtime",
                        onClick = { onNavigate(AppNavDestination.DOWNTIME) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Row 4: Safe Browsing & Content Safety
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    FeatureGridCard(
                        title = "Safe Browsing",
                        subtitle = "Website categories & blocklist",
                        icon = Icons.Default.Language,
                        accentColor = RoyalBlue,
                        tag = null,
                        testTag = "feature_safe_browsing",
                        onClick = { onNavigate(AppNavDestination.SAFE_BROWSING) }
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    FeatureGridCard(
                        title = "Content Safety",
                        subtitle = "Notification & social shield",
                        icon = Icons.Default.SecurityUpdateGood,
                        accentColor = SafeGreen,
                        tag = null,
                        testTag = "feature_content_safety",
                        onClick = { onNavigate(AppNavDestination.CONTENT_SAFETY) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Row 5: Device Location & Calls & SMS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    FeatureGridCard(
                        title = "Device Location",
                        subtitle = "Live GPS map & safe zones",
                        icon = Icons.Default.Place,
                        accentColor = AccentTeal,
                        tag = null,
                        testTag = "feature_device_location",
                        onClick = { onNavigate(AppNavDestination.LOCATION_MAP) }
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    FeatureGridCard(
                        title = "Calls & SMS",
                        subtitle = "Call logs & safety telemetry",
                        icon = Icons.Default.Call,
                        accentColor = RoyalBlueDark,
                        tag = null,
                        testTag = "feature_calls_sms",
                        onClick = { onNavigate(AppNavDestination.CALLS_SMS) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Developer Test Simulation Box (if in test mode)
        if (isTestMode) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WarningAmberContainer.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.BugReport,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Developer Test Simulation Triggers",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = WarningAmber
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Trigger simulated events on the test device to verify alert flows, emergency SOS banners, and battery warnings.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontSize = 11.sp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onTriggerSosSimulation,
                            colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).height(34.dp).testTag("simulate_sos_button")
                        ) {
                            Text("Simulate SOS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onSimulateLowBattery,
                            colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).height(34.dp).testTag("simulate_battery_button")
                        ) {
                            Text("Low Battery (14%)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Recent Alerts Section
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Alerts",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )

                TextButton(
                    onClick = { onNavigate(AppNavDestination.MAIN) },
                    modifier = Modifier.testTag("view_all_alerts_button")
                ) {
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = RoyalBlue,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (recentAlerts.isEmpty()) {
                Text(
                    text = "No recent safety alerts. Everything is safe.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                recentAlerts.take(3).forEach { alert ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (alert.severity) {
                                            "CRITICAL" -> AlertRedContainer
                                            "WARNING" -> WarningAmberContainer
                                            else -> SoftBlue
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (alert.alertType) {
                                        "SOS" -> Icons.Default.Warning
                                        "LOW_BATTERY" -> Icons.Default.BatteryAlert
                                        "APP_BLOCKED" -> Icons.Default.Block
                                        else -> Icons.Default.Notifications
                                    },
                                    contentDescription = null,
                                    tint = when (alert.severity) {
                                        "CRITICAL" -> AlertRed
                                        "WARNING" -> WarningAmber
                                        else -> RoyalBlue
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = alert.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                )
                                Text(
                                    text = alert.description,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
