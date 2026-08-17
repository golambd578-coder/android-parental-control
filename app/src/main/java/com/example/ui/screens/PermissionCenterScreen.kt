package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.SystemPermissionHelper
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionCenterScreen(
    hasCamera: Boolean,
    hasMic: Boolean,
    hasLocation: Boolean,
    hasNotification: Boolean,
    hasUsage: Boolean,
    onRequestPermissions: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("System Permission Center", fontWeight = FontWeight.Bold)
                        Text("Granular Android Capabilities", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("permission_center_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Overview Banner
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftBlue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "FamilyGuard requires explicit permissions to monitor screen time, sync GPS coordinates, and enable safety tools. Tap 'Fix' to grant any missing permission.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DeepNavy,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        )
                    }
                }
            }

            // Camera Permission
            item {
                PermissionStatusCard(
                    title = "Camera Preview Access",
                    subtitle = "Required for transparent live remote safety check",
                    isGranted = hasCamera,
                    icon = Icons.Default.Videocam,
                    onFixClick = onRequestPermissions
                )
            }

            // Microphone Permission
            item {
                PermissionStatusCard(
                    title = "Microphone & Ambient Audio",
                    subtitle = "Required for one-way ambient sound stream and decibel monitoring",
                    isGranted = hasMic,
                    icon = Icons.Default.Mic,
                    onFixClick = onRequestPermissions
                )
            }

            // GPS Location Permission
            item {
                PermissionStatusCard(
                    title = "Precise GPS Location",
                    subtitle = "Enables real-time pinpointing and safe zone geofencing",
                    isGranted = hasLocation,
                    icon = Icons.Default.LocationOn,
                    onFixClick = {
                        if (!hasLocation) onRequestPermissions() else SystemPermissionHelper.openLocationSettings(context)
                    }
                )
            }

            // Usage Access Permission
            item {
                PermissionStatusCard(
                    title = "App Usage Stats Access",
                    subtitle = "Allows daily app screen time tracking and instant app block enforcement",
                    isGranted = hasUsage,
                    icon = Icons.Default.QueryStats,
                    onFixClick = {
                        SystemPermissionHelper.openUsageAccessSettings(context)
                    }
                )
            }

            // Notifications Permission
            item {
                PermissionStatusCard(
                    title = "Safety Push Notifications",
                    subtitle = "Receives high-priority SOS emergency and battery alerts",
                    isGranted = hasNotification,
                    icon = Icons.Default.NotificationsActive,
                    onFixClick = onRequestPermissions
                )
            }

            // App Settings Deep-link Card
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { SystemPermissionHelper.openAppSettings(context) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("open_system_app_settings_button")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Android System App Settings", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PermissionStatusCard(
    title: String,
    subtitle: String,
    isGranted: Boolean,
    icon: ImageVector,
    onFixClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(
            1.dp,
            if (isGranted) CardBorder else WarningAmber.copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isGranted) SafeGreenContainer else WarningAmberContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isGranted) SafeGreen else WarningAmber,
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

            if (isGranted) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SafeGreenContainer
                ) {
                    Text(
                        text = "Active",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SafeGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            } else {
                Button(
                    onClick = onFixClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp).testTag("fix_permission_button")
                ) {
                    Text("Fix", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
