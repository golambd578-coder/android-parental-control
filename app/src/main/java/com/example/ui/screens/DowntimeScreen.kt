package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.model.DowntimeScheduleEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DowntimeScreen(
    childName: String = "Alex",
    schedules: List<DowntimeScheduleEntity>,
    onAddSchedule: (title: String, startHour: Int, startMin: Int, endHour: Int, endMin: Int, days: String) -> Unit,
    onToggleSchedule: (id: Long, isEnabled: Boolean) -> Unit,
    onDeleteSchedule: (id: Long) -> Unit,
    onBack: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Downtime Schedules", fontWeight = FontWeight.Bold)
                        Text("$childName's Device Rules", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("downtime_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_downtime_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Schedule", tint = RoyalBlue)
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
                .padding(16.dp)
        ) {
            // Explanation Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SoftBlue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Bedtime,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "During downtime, distracting apps and internet access are blocked except for emergency phone calls and parent contact.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = DeepNavy,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (schedules.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.BedtimeOff,
                    title = "No Downtime Schedules",
                    description = "Create scheduled downtime for bedtime, school hours, or study time.",
                    buttonText = "Add Schedule",
                    onButtonClick = { showAddDialog = true }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(schedules) { schedule ->
                        val startAmPm = if (schedule.startHour >= 12) "PM" else "AM"
                        val startHour12 = if (schedule.startHour % 12 == 0) 12 else schedule.startHour % 12
                        val startMinFormatted = "%02d".format(schedule.startMinute)

                        val endAmPm = if (schedule.endHour >= 12) "PM" else "AM"
                        val endHour12 = if (schedule.endHour % 12 == 0) 12 else schedule.endHour % 12
                        val endMinFormatted = "%02d".format(schedule.endMinute)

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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (schedule.isEnabled) RoyalBlue.copy(alpha = 0.12f) else SoftBlue
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AccessTime,
                                                contentDescription = null,
                                                tint = if (schedule.isEnabled) RoyalBlue else TextMuted,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = schedule.title,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary
                                                )
                                            )
                                            Text(
                                                text = schedule.daysOfWeek,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = TextSecondary,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                    }

                                    Switch(
                                        checked = schedule.isEnabled,
                                        onCheckedChange = { onToggleSchedule(schedule.id, schedule.isEnabled) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = RoyalBlue
                                        ),
                                        modifier = Modifier.testTag("downtime_switch_${schedule.id}")
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = CardBorder, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$startHour12:$startMinFormatted $startAmPm — $endHour12:$endMinFormatted $endAmPm",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = RoyalBlue
                                        )
                                    )

                                    IconButton(
                                        onClick = { onDeleteSchedule(schedule.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete",
                                            tint = AlertRed,
                                            modifier = Modifier.size(18.dp)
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

    // Add Schedule Dialog
    if (showAddDialog) {
        var title by remember { mutableStateOf("Homework Time") }
        var startHour by remember { mutableStateOf(16) }
        var startMin by remember { mutableStateOf(0) }
        var endHour by remember { mutableStateOf(18) }
        var endMin by remember { mutableStateOf(0) }
        var selectedDays by remember { mutableStateOf("Mon, Tue, Wed, Thu, Fri") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Downtime Schedule") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Schedule Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text(
                        "Time: 4:00 PM — 6:00 PM",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = RoyalBlue)
                    )

                    OutlinedTextField(
                        value = selectedDays,
                        onValueChange = { selectedDays = it },
                        label = { Text("Days of Week") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddSchedule(title, startHour, startMin, endHour, endMin, selectedDays)
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Save Schedule")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
