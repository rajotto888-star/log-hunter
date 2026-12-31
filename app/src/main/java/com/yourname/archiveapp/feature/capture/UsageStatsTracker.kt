package com.yourname.archiveapp.feature.capture

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.yourname.archiveapp.core.data.ArchiveRepository
import com.yourname.archiveapp.core.model.ArchiveRecord
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageStatsTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val archiveRepository: ArchiveRepository
) {
    private val usageStatsManager by lazy {
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    }

    suspend fun trackAppUsage(windowStartMs: Long, windowEndMs: Long): Int = withContext(Dispatchers.IO) {
        var savedCount = 0
        try {
            val events = usageStatsManager.queryEvents(windowStartMs, windowEndMs)
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val pkg = event.packageName ?: continue
                if (pkg == "com.android.systemui" || pkg == context.packageName) continue

                val action = when (event.eventType) {
                    UsageEvents.Event.ACTIVITY_RESUMED -> "opened"
                    UsageEvents.Event.ACTIVITY_PAUSED -> "closed"
                    else -> null
                } ?: continue

                val ts = OffsetDateTime.ofInstant(
                    Instant.ofEpochMilli(event.timeStamp),
                    ZoneId.systemDefault()
                ).toString()

                val record = ArchiveRecord(
                    id = "use_${pkg}_${event.eventType}_${event.timeStamp}",
                    timestamp = ts,
                    app = pkg,
                    sender = "UsageStats",
                    direction = "system",
                    type = "app_usage",
                    body = "App $pkg $action",
                    mediaPath = null,
                    simSlot = null,
                    durationSec = null,
                    urgent = false,
                    sha256 = "",
                    syncStatus = "pending"
                )
                if (archiveRepository.saveRecord(record)) {
                    savedCount++
                }
            }
        } catch (_: SecurityException) {
            // PACKAGE_USAGE_STATS not granted yet
        }
        savedCount
    }
}
