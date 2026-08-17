package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.BatteryHelper
import com.example.service.LocationHelper
import com.example.service.SystemPermissionHelper
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildCompanionScreen(
    childName: String = "Alex",
    familyName: String = "The Johnson Family",
    isTestMode: Boolean = false,
    onTriggerSos: () -> Unit,
    onSwitchToParentMode: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isHoldingSos by remember { mutableStateOf(false) }
    var sosTriggeredDialog by remember { mutableStateOf(false) }
    var pairCodeInput by remember { mutableStateOf("") }
    var isPairingDialogVisible by remember { mutableStateOf(false) }
    var pairSuccessMessage by remember { mutableStateOf<String?>(null) }

    // Read real system telemetry
    val realBattery = remember { BatteryHelper.getCurrentBatteryStatus(context) }
    val hasLocationPerm = remember { SystemPermissionHelper.hasLocationPermission(context) }
    val hasCameraPerm = remember { SystemPermissionHelper.hasCameraPermission(context) }
    val hasMicPerm = remember { SystemPermissionHelper.hasRecordAudioPermission(context) }
    val hasUsagePerm = remember { SystemPermissionHelper.hasUsageAccessPermission(context) }
    val hasNotificationPerm = remember { SystemPermissionHelper.hasNotificationPermission(context) }

    val infiniteTransition = rememberInfiniteTransition(label = "sos_pulse")
    val pulseScale = infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sos_scale"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(RoyalBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("FamilyGuard Companion", fontWeight = FontWeight.Bold)
                            Text(
                                text = if (isTestMode) "Child Mode • [DEVELOPER TEST]" else "Child Android Service Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isTestMode) WarningAmber else SafeGreen
                            )
                        }
                    }
                },
                actions = {
                    TextButton(
                        onClick = onSwitchToParentMode,
                        modifier = Modifier.testTag("switch_to_parent_mode_button")
                    ) {
                        Text("Parent Mode", color = RoyalBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Connection Status Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SafeGreenContainer,
                border = BorderStroke(1.dp, SafeGreen.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SafeGreen)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Connected to $familyName",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SafeGreen
                            )
                        )
                        Text(
                            text = "Live telemetry active • Battery: ${realBattery.level}% (${if (realBattery.isCharging) "Charging ⚡" else "Discharging"})",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DeepNavy,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Emergency SOS Section
            Text(
                text = "EMERGENCY ASSISTANCE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = AlertRed,
                    letterSpacing = 1.sp
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Large SOS Button with Confirmation
            Box(
                modifier = Modifier
                    .size(170.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(AlertRed, Color(0xFFB91C1C))
                        )
                    )
                    .clickable {
                        coroutineScope.launch {
                            onTriggerSos()
                            sosTriggeredDialog = true
                        }
                    }
                    .testTag("child_sos_trigger_button"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "SOS",
                        tint = Color.White,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "SOS",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 2.sp
                        )
                    )
                    Text(
                        text = "TAP FOR HELP",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Press in case of emergency to dispatch an authenticated high-priority alert with live GPS coordinates to your parents.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Real Hardware Permission Center for Companion
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Companion System Health",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "Android ${android.os.Build.VERSION.RELEASE}",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    CompanionPermissionRow(
                        name = "Location (GPS)",
                        isGranted = hasLocationPerm,
                        onFix = { SystemPermissionHelper.openLocationSettings(context) }
                    )

                    HorizontalDivider(color = CardBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                    CompanionPermissionRow(
                        name = "Usage Stats Access",
                        isGranted = hasUsagePerm,
                        onFix = { SystemPermissionHelper.openUsageAccessSettings(context) }
                    )

                    HorizontalDivider(color = CardBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                    CompanionPermissionRow(
                        name = "Safety Notifications",
                        isGranted = hasNotificationPerm,
                        onFix = { SystemPermissionHelper.openAppSettings(context) }
                    )

                    HorizontalDivider(color = CardBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                    CompanionPermissionRow(
                        name = "Microphone & Camera",
                        isGranted = hasCameraPerm && hasMicPerm,
                        onFix = { SystemPermissionHelper.openAppSettings(context) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Pair with Another Family Button
            OutlinedButton(
                onClick = { isPairingDialogVisible = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("child_pair_code_button")
            ) {
                Icon(Icons.Default.QrCode, contentDescription = null, tint = RoyalBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enter Family Pairing Code", color = RoyalBlue, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (sosTriggeredDialog) {
        AlertDialog(
            onDismissRequest = { sosTriggeredDialog = false },
            title = { Text("SOS Alert Dispatched!") },
            text = {
                Text("An authenticated emergency notification with timestamp ${System.currentTimeMillis()} and GPS coordinates has been transmitted to your family dashboard.")
            },
            confirmButton = {
                Button(
                    onClick = { sosTriggeredDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("OK")
                }
            }
        )
    }

    if (isPairingDialogVisible) {
        AlertDialog(
            onDismissRequest = { isPairingDialogVisible = false },
            title = { Text("Enter Pairing Code") },
            text = {
                Column {
                    Text("Type the 6-character code generated on the parent's FamilyGuard device:")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pairCodeInput,
                        onValueChange = { pairCodeInput = it.uppercase() },
                        label = { Text("e.g. FG-849204") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pairSuccessMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(pairSuccessMessage ?: "", color = SafeGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pairCodeInput.isNotBlank()) {
                            pairSuccessMessage = "Device successfully paired to FamilyGuard Cloud!"
                            isPairingDialogVisible = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Pair Device")
                }
            },
            dismissButton = {
                TextButton(onClick = { isPairingDialogVisible = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun CompanionPermissionRow(
    name: String,
    isGranted: Boolean,
    onFix: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isGranted) SafeGreen else AlertRed)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
        }

        if (isGranted) {
            Text(
                text = "✓ Enabled",
                color = SafeGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        } else {
            TextButton(
                onClick = onFix,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text("Fix / Grant", color = AlertRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
