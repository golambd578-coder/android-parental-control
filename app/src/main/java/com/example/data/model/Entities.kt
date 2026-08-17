package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "families")
data class FamilyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val pairingCode: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val name: String,
    val role: String, // "PARENT" or "CHILD"
    val familyId: String,
    val avatar: String = "avatar_parent_1"
)

@Entity(tableName = "child_devices")
data class ChildDeviceEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val childName: String,
    val deviceName: String,
    val deviceModel: String,
    val androidVersion: String,
    val isOnline: Boolean,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val lastSyncTime: Long,
    val screenTimeMinutesToday: Int,
    val screenTimeLimitMinutes: Int = 180,
    val currentLocationLat: Double = 37.7749,
    val currentLocationLng: Double = -122.4194,
    val locationAddress: String = "Market St, San Francisco, CA",
    val locationAccuracy: Float = 12.5f,
    val locationLastUpdated: Long = System.currentTimeMillis(),
    val isCameraPermitted: Boolean = true,
    val isMicPermitted: Boolean = true,
    val isLocationPermitted: Boolean = true,
    val isNotificationPermitted: Boolean = true,
    val isUsagePermitted: Boolean = true,
    val isScreenCapturePermitted: Boolean = true,
    val isBackgroundServiceRunning: Boolean = true,
    val isTestDevice: Boolean = false
)

@Entity(tableName = "device_alerts")
data class DeviceAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: String,
    val childName: String,
    val title: String,
    val description: String,
    val alertType: String, // OFFLINE, ONLINE, LOW_BATTERY, CRITICAL_BATTERY, PERMISSION_DISABLED, SOS, DOWNTIME, APP_BLOCKED
    val severity: String, // INFO, WARNING, CRITICAL
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val category: String = "Alerts" // Alerts, Requests, System
)

@Entity(tableName = "app_usages")
data class AppUsageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: String,
    val packageName: String,
    val appName: String,
    val category: String, // Social, Games, Education, Video, Browsing, Tools
    val usageMinutesToday: Int,
    val lastUsedTimestamp: Long = System.currentTimeMillis(),
    val isBlocked: Boolean = false,
    val blockStatus: String = "UNBLOCKED" // UNBLOCKED, BLOCKED, PENDING
)

@Entity(tableName = "downtime_schedules")
data class DowntimeScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: String,
    val title: String,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val daysOfWeek: String, // e.g. "Mon, Tue, Wed, Thu, Fri"
    val isEnabled: Boolean = true
)

@Entity(tableName = "safe_browsing_rules")
data class SafeBrowsingRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: String,
    val urlOrDomain: String,
    val isAllowed: Boolean, // false = blocked, true = allowed
    val category: String, // Adult, Gambling, Malware, Phishing, Violence, Social, Gaming, Custom
    val addedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: String,
    val contactName: String,
    val phoneNumber: String,
    val callType: String, // INCOMING, OUTGOING, MISSED
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notification_logs")
data class NotificationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: String,
    val appName: String,
    val packageName: String,
    val title: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFlagged: Boolean = false,
    val flagReason: String = ""
)
