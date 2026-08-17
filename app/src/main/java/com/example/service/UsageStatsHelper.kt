package com.example.service

import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import com.example.data.model.AppUsageEntity
import java.util.Calendar

object UsageStatsHelper {

    fun getTodayAppUsages(context: Context, deviceId: String): List<AppUsageEntity> {
        if (!SystemPermissionHelper.hasUsageAccessPermission(context)) {
            return emptyList()
        }

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return emptyList()
        val pm = context.packageManager

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()

        val usageStatsList: List<UsageStats> = usm.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        ) ?: emptyList()

        val results = mutableListOf<AppUsageEntity>()

        for (stats in usageStatsList) {
            val totalTimeInForeground = stats.totalTimeInForeground
            if (totalTimeInForeground > 60000) { // More than 1 minute
                val minutes = (totalTimeInForeground / (1000 * 60)).toInt()
                val pkgName = stats.packageName
                val appName = try {
                    val appInfo = pm.getApplicationInfo(pkgName, 0)
                    pm.getApplicationLabel(appInfo).toString()
                } catch (e: Exception) {
                    pkgName.substringAfterLast('.')
                }

                val category = guessCategory(pkgName, appName)

                results.add(
                    AppUsageEntity(
                        deviceId = deviceId,
                        packageName = pkgName,
                        appName = appName,
                        category = category,
                        usageMinutesToday = minutes,
                        lastUsedTimestamp = stats.lastTimeUsed,
                        isBlocked = false,
                        blockStatus = "UNBLOCKED"
                    )
                )
            }
        }

        return results.sortedByDescending { it.usageMinutesToday }
    }

    private fun guessCategory(packageName: String, appName: String): String {
        val lower = (packageName + " " + appName).lowercase()
        return when {
            lower.contains("youtube") || lower.contains("netflix") || lower.contains("video") || lower.contains("tiktok") -> "Video"
            lower.contains("facebook") || lower.contains("instagram") || lower.contains("chat") || lower.contains("whatsapp") || lower.contains("messenger") -> "Social"
            lower.contains("game") || lower.contains("roblox") || lower.contains("minecraft") || lower.contains("candy") -> "Games"
            lower.contains("chrome") || lower.contains("browser") || lower.contains("firefox") || lower.contains("edge") -> "Browsing"
            lower.contains("math") || lower.contains("duolingo") || lower.contains("learn") || lower.contains("school") -> "Education"
            else -> "Tools"
        }
    }
}
