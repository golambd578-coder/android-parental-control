package com.example.service

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

data class BatteryStatusData(
    val level: Int,
    val isCharging: Boolean,
    val isAvailable: Boolean = true,
    val temperature: Float = 0f,
    val statusText: String = ""
)

object BatteryHelper {

    fun getCurrentBatteryStatus(context: Context): BatteryStatusData {
        return try {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryStatus: Intent? = context.registerReceiver(null, filter)
            if (batteryStatus != null) {
                val level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val plugged = batteryStatus.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)
                val temp = batteryStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f

                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL ||
                        plugged == BatteryManager.BATTERY_PLUGGED_AC ||
                        plugged == BatteryManager.BATTERY_PLUGGED_USB ||
                        plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS

                val batteryPct = if (level >= 0 && scale > 0) {
                    ((level.toFloat() / scale.toFloat()) * 100).toInt().coerceIn(0, 100)
                } else {
                    75
                }

                val statusText = when (status) {
                    BatteryManager.BATTERY_STATUS_CHARGING -> "Charging ⚡"
                    BatteryManager.BATTERY_STATUS_FULL -> "Fully Charged"
                    BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
                    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
                    else -> "Normal"
                }

                BatteryStatusData(
                    level = batteryPct,
                    isCharging = isCharging,
                    isAvailable = true,
                    temperature = temp,
                    statusText = statusText
                )
            } else {
                BatteryStatusData(
                    level = 75,
                    isCharging = false,
                    isAvailable = false,
                    statusText = "Hardware telemetry unavailable"
                )
            }
        } catch (e: Exception) {
            BatteryStatusData(
                level = 75,
                isCharging = false,
                isAvailable = false,
                statusText = "Hardware telemetry unavailable"
            )
        }
    }
}
