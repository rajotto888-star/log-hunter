package com.yourname.archiveapp.feature.capture

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import javax.inject.Inject
import javax.inject.Singleton
import java.util.concurrent.TimeUnit

/**
 * Periodic usage-stats worker — archives app open/close signals in a rolling
 * window even while the app UI is closed. Survives OEM background killers
 * because it rides WorkManager (not a self-managed timer).
 *
 * Window state: [KEY_LAST_TRACKED_MS] is persisted in work data so a restart
 * never re-archives the same span twice.
 */
@HiltWorker
class UsageStatsWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted private val workerParams: WorkerParameters,
    private val usageStatsTracker: UsageStatsTracker
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        // Persist window state in SharedPreferences (durable across WorkManager
        // output-data resets / OEM kills). A restart never re-archives the same span.
        val prefs = context.getSharedPreferences("usage_stats_state", Context.MODE_PRIVATE)
        val lastTrackedMs = prefs.getLong(KEY_LAST_TRACKED_MS, 0L)
        val now = System.currentTimeMillis()
        val windowStart = if (lastTrackedMs == 0L) now - FIRST_RUN_LOOKBACK_MS else lastTrackedMs
        if (now > windowStart) {
            usageStatsTracker.trackAppUsage(windowStart, now)
            prefs.edit().putLong(KEY_LAST_TRACKED_MS, now).apply()
        }
        return Result.success()
    }

    companion object {
        private const val KEY_LAST_TRACKED_MS = "last_tracked_ms"
        private const val FIRST_RUN_LOOKBACK_MS = 30L * 60 * 1000 // 30 min
        const val USAGE_WORK_NAME = "usage_stats_periodic"
        private const val INTERVAL_MINUTES = 15L

        fun createPeriodicWorkRequest(): PeriodicWorkRequest {
            val builder = PeriodicWorkRequestBuilder<UsageStatsWorker>(INTERVAL_MINUTES, TimeUnit.MINUTES)
                .setBackoffCriteria(BackoffPolicy.LINEAR, 30, TimeUnit.MINUTES)
                .setInitialDelay(INTERVAL_MINUTES, TimeUnit.MINUTES)
            return builder.build()
        }
    }
}
