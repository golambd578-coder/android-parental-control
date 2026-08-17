package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyGuardDao {

    // Families & Users
    @Query("SELECT * FROM families LIMIT 1")
    fun getActiveFamily(): Flow<FamilyEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamily(family: FamilyEntity)

    @Query("SELECT * FROM users WHERE familyId = :familyId")
    fun getUsersByFamily(familyId: String): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    // Child Devices
    @Query("SELECT * FROM child_devices WHERE familyId = :familyId")
    fun getDevicesByFamily(familyId: String): Flow<List<ChildDeviceEntity>>

    @Query("SELECT * FROM child_devices WHERE id = :deviceId LIMIT 1")
    fun getDeviceById(deviceId: String): Flow<ChildDeviceEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: ChildDeviceEntity)

    @Update
    suspend fun updateDevice(device: ChildDeviceEntity)

    @Query("DELETE FROM child_devices WHERE id = :deviceId")
    suspend fun deleteDeviceById(deviceId: String)

    @Query("UPDATE child_devices SET isOnline = :isOnline, lastSyncTime = :syncTime WHERE id = :deviceId")
    suspend fun updateDeviceOnlineStatus(deviceId: String, isOnline: Boolean, syncTime: Long)

    @Query("UPDATE child_devices SET batteryLevel = :battery, isCharging = :isCharging WHERE id = :deviceId")
    suspend fun updateDeviceBattery(deviceId: String, battery: Int, isCharging: Boolean)

    @Query("UPDATE child_devices SET currentLocationLat = :lat, currentLocationLng = :lng, locationAddress = :address, locationAccuracy = :accuracy, locationLastUpdated = :updated WHERE id = :deviceId")
    suspend fun updateDeviceLocation(deviceId: String, lat: Double, lng: Double, address: String, accuracy: Float, updated: Long)

    @Query("UPDATE child_devices SET screenTimeMinutesToday = :minutes WHERE id = :deviceId")
    suspend fun updateScreenTime(deviceId: String, minutes: Int)

    // Device Alerts
    @Query("SELECT * FROM device_alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<DeviceAlertEntity>>

    @Query("SELECT * FROM device_alerts WHERE deviceId = :deviceId ORDER BY timestamp DESC")
    fun getAlertsForDevice(deviceId: String): Flow<List<DeviceAlertEntity>>

    @Query("SELECT COUNT(*) FROM device_alerts WHERE isRead = 0")
    fun getUnreadAlertsCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: DeviceAlertEntity)

    @Query("UPDATE device_alerts SET isRead = 1 WHERE id = :alertId")
    suspend fun markAlertAsRead(alertId: Long)

    @Query("UPDATE device_alerts SET isRead = 1")
    suspend fun markAllAlertsAsRead()

    @Query("DELETE FROM device_alerts WHERE id = :alertId")
    suspend fun deleteAlert(alertId: Long)

    @Query("DELETE FROM device_alerts")
    suspend fun clearAllAlerts()

    // App Usages
    @Query("SELECT * FROM app_usages WHERE deviceId = :deviceId ORDER BY usageMinutesToday DESC")
    fun getAppUsagesForDevice(deviceId: String): Flow<List<AppUsageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppUsages(usages: List<AppUsageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppUsage(usage: AppUsageEntity)

    @Query("UPDATE app_usages SET isBlocked = :isBlocked, blockStatus = :blockStatus WHERE deviceId = :deviceId AND packageName = :pkg")
    suspend fun updateAppBlockStatus(deviceId: String, pkg: String, isBlocked: Boolean, blockStatus: String)

    // Downtime Schedules
    @Query("SELECT * FROM downtime_schedules WHERE deviceId = :deviceId")
    fun getDowntimeSchedules(deviceId: String): Flow<List<DowntimeScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDowntimeSchedule(schedule: DowntimeScheduleEntity)

    @Query("UPDATE downtime_schedules SET isEnabled = :isEnabled WHERE id = :id")
    suspend fun updateDowntimeEnabled(id: Long, isEnabled: Boolean)

    @Query("DELETE FROM downtime_schedules WHERE id = :id")
    suspend fun deleteDowntimeSchedule(id: Long)

    // Safe Browsing Rules
    @Query("SELECT * FROM safe_browsing_rules WHERE deviceId = :deviceId ORDER BY addedTimestamp DESC")
    fun getSafeBrowsingRules(deviceId: String): Flow<List<SafeBrowsingRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafeBrowsingRule(rule: SafeBrowsingRuleEntity)

    @Query("DELETE FROM safe_browsing_rules WHERE id = :id")
    suspend fun deleteSafeBrowsingRule(id: Long)

    // Call Logs
    @Query("SELECT * FROM call_logs WHERE deviceId = :deviceId ORDER BY timestamp DESC")
    fun getCallLogs(deviceId: String): Flow<List<CallLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLogs(logs: List<CallLogEntity>)

    // Notification Logs
    @Query("SELECT * FROM notification_logs WHERE deviceId = :deviceId ORDER BY timestamp DESC")
    fun getNotificationLogs(deviceId: String): Flow<List<NotificationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotificationLog(log: NotificationLogEntity)
}
