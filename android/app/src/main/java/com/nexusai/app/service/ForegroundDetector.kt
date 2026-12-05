package com.nexusai.app.service

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build

class ForegroundDetector(context: Context) {
    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    fun foregroundPackage(): String? {
        val end = System.currentTimeMillis()
        return try {
            val events = usageStatsManager.queryEvents(end - 60_000L, end)
            val event = UsageEvents.Event()
            var latest = 0L
            var packageName: String? = null

            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val resumed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    event.eventType == UsageEvents.Event.ACTIVITY_RESUMED
                } else {
                    @Suppress("DEPRECATION")
                    event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
                }
                if (resumed && event.timeStamp >= latest) {
                    latest = event.timeStamp
                    packageName = event.packageName
                }
            }
            packageName
        } catch (t: Throwable) {
            null
        }
    }
}
