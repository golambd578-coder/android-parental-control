package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeviceAlertEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AlertsScreen(
    alerts: List<DeviceAlertEntity>,
    selectedTab: String,
    onTabSelect: (String) -> Unit,
    onMarkAsRead: (Long) -> Unit,
    onClearAll: () -> Unit
) {
    val tabs = listOf("All", "Alerts", "Requests", "System")

    val filteredAlerts = alerts.filter { alert ->
        when (selectedTab) {
            "All" -> true
            "Alerts" -> alert.category == "Alerts" || alert.severity == "CRITICAL" || alert.severity == "WARNING"
            "Requests" -> alert.category == "Requests"
            "System" -> alert.category == "System"
            else -> true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Top Header Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Message Center",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            )

            if (alerts.isNotEmpty()) {
                TextButton(
                    onClick = onClearAll,
                    modifier = Modifier.testTag("clear_all_alerts_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = RoyalBlue
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear All", color = RoyalBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Filter Tabs Row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { tab ->
                val isSelected = selectedTab == tab
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) RoyalBlue else SoftBlue,
                    border = BorderStroke(1.dp, if (isSelected) RoyalBlue else CardBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTabSelect(tab) }
                        .testTag("alert_tab_$tab")
                ) {
                    Text(
                        text = tab,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else TextPrimary
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Alerts List
        if (filteredAlerts.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.NotificationsNone,
                title = "No Notifications",
                description = "You're all caught up! New alerts, app requests, and device updates will appear here."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredAlerts) { alert ->
                    val dateStr = SimpleDateFormat("h:mm a, MMM d", Locale.getDefault()).format(Date(alert.timestamp))

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (alert.isRead) SurfaceWhite else Color(0xFFF1F5F9)
                        ),
                        border = BorderStroke(
                            width = if (!alert.isRead) 1.5.dp else 1.dp,
                            color = if (!alert.isRead) RoyalBlue.copy(alpha = 0.5f) else CardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onMarkAsRead(alert.id) }
                            .testTag("alert_item_${alert.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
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
                                        "LOW_BATTERY", "CRITICAL_BATTERY" -> Icons.Default.BatteryAlert
                                        "APP_BLOCKED" -> Icons.Default.Block
                                        "ONLINE", "OFFLINE" -> Icons.Default.PermDeviceInformation
                                        else -> Icons.Default.Notifications
                                    },
                                    contentDescription = null,
                                    tint = when (alert.severity) {
                                        "CRITICAL" -> AlertRed
                                        "WARNING" -> WarningAmber
                                        else -> RoyalBlue
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = alert.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (!alert.isRead) FontWeight.Bold else FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                    )

                                    if (!alert.isRead) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(RoyalBlue)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = alert.description,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSecondary,
                                        lineHeight = 16.sp
                                    )
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SoftBlue
                                    ) {
                                        Text(
                                            text = alert.childName,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = RoyalBlue,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    Text(
                                        text = dateStr,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextMuted,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
