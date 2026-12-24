package com.yourname.archiveapp.feature.capture

import android.app.usage.UsageStatsManager
import android.content.Context
import com.yourname.archiveapp.core.data.local.ArchiveDao
import com.yourname.archiveapp.core.model.ArchiveRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageStatsTracker @Inject constructor(
    @ApplicationContext context: Context,
    private val archiveDao: ArchiveDao
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    fun trackAppUsage(windowStartMs: Long, windowEndMs: Long) {
        scope.launch {
            try {
                val stats = usageStatsManager.queryUsageStats(
                    UsageStatsManager.INTERVAL_BEST, windowStartMs, windowEndMs
                )
                for (stat in stats) {
                    if (stat.packageName == "com.android.systemui") continue
                    archiveDao.insertRecord(
                        ArchiveRecord(
                            id = "use_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}",
                            timestamp = java.time.OffsetDateTime.now().toString(),
                            app = stat.packageName,
                            sender = "UsageStats",
                            direction = "system",
                            type = "app_usage",
                            body = "App ${stat.packageName}: fg=${stat.totalTimeInForeground}ms, lastUsed=${stat.lastTimeUsed}ms",
                            mediaPath = null,
                            simSlot = null,
                            durationSec = null,
                            urgent = false,
                            sha256 = "",
                            syncStatus = "pending"
                        )
                    )
                }
            } catch (e: SecurityException) {
                // PACKAGE_USAGE_STATS not granted yet
            }
        }
    }
}
