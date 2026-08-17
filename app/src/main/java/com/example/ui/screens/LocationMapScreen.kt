package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildDeviceEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationMapScreen(
    device: ChildDeviceEntity?,
    onRefreshLocation: () -> Unit,
    onBack: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pinpoint_pulse")
    val pulseRadius = infiniteTransition.animateFloat(
        initialValue = 20f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    val updatedTimeStr = remember(device?.locationLastUpdated) {
        SimpleDateFormat("h:mm:ss a", Locale.getDefault()).format(Date(device?.locationLastUpdated ?: System.currentTimeMillis()))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Device Location & GPS", fontWeight = FontWeight.Bold)
                        Text("${device?.childName ?: "Child"}'s Current Location", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("location_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onRefreshLocation, modifier = Modifier.testTag("refresh_location_top_button")) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = RoyalBlue)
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
        ) {
            // Map Canvas Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFE2E8F0)),
                contentAlignment = Alignment.Center
            ) {
                // Custom stylized Map with Roads, Safe Zone, and Child Pinpoint
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Background map terrain
                    drawRect(color = Color(0xFFF1F5F9))

                    // Green Parks / Safe Zone area
                    drawCircle(
                        color = SafeGreenContainer.copy(alpha = 0.6f),
                        radius = 160f,
                        center = Offset(w * 0.5f, h * 0.45f)
                    )

                    // Secondary Safe Zone (School)
                    drawCircle(
                        color = SoftBlue.copy(alpha = 0.8f),
                        radius = 90f,
                        center = Offset(w * 0.75f, h * 0.25f)
                    )

                    // Streets & Grid Lines
                    // Main avenue
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, h * 0.45f),
                        end = Offset(w, h * 0.45f),
                        strokeWidth = 24f
                    )
                    drawLine(
                        color = Color(0xFFCBD5E1),
                        start = Offset(0f, h * 0.45f),
                        end = Offset(w, h * 0.45f),
                        strokeWidth = 2f
                    )

                    // Cross street
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.5f, 0f),
                        end = Offset(w * 0.5f, h),
                        strokeWidth = 24f
                    )
                    drawLine(
                        color = Color(0xFFCBD5E1),
                        start = Offset(w * 0.5f, 0f),
                        end = Offset(w * 0.5f, h),
                        strokeWidth = 2f
                    )

                    // Diagonal Boulevard
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, h * 0.15f),
                        end = Offset(w, h * 0.75f),
                        strokeWidth = 18f
                    )

                    // Pulsing pinpoint radar circle
                    drawCircle(
                        color = RoyalBlue.copy(alpha = (1f - (pulseRadius.value / 60f)).coerceIn(0f, 1f)),
                        radius = pulseRadius.value,
                        center = Offset(w * 0.5f, h * 0.45f)
                    )

                    // GPS Pinpoint center point
                    drawCircle(
                        color = RoyalBlue,
                        radius = 14f,
                        center = Offset(w * 0.5f, h * 0.45f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 6f,
                        center = Offset(w * 0.5f, h * 0.45f)
                    )
                }

                // Map Pin Floating Chip
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = RoyalBlue,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-45).dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SafeGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${device?.childName ?: "Alex"} (Now)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                // Map Controls Float Button
                IconButton(
                    onClick = onRefreshLocation,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SurfaceWhite)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "My Location",
                        tint = RoyalBlue
                    )
                }
            }

            // Bottom Location Details Card
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = SurfaceWhite,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = RoyalBlue,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Current Street Location",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SafeGreenContainer
                        ) {
                            Text(
                                text = "Inside Safe Zone",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SafeGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = device?.locationAddress ?: "2162 24th Ave, San Francisco, CA",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "GPS: Lat ${"%.4f".format(device?.currentLocationLat ?: 37.7749)}, Lng ${"%.4f".format(device?.currentLocationLng ?: -122.4194)} • Accuracy: ±${device?.locationAccuracy?.toInt() ?: 8}m",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Updated: $updatedTimeStr",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onRefreshLocation,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("refresh_live_gps_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Refresh Live GPS Location", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
