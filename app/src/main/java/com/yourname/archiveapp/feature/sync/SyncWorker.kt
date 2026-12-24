package com.yourname.archiveapp.feature.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkerParameters
import com.yourname.archiveapp.core.data.local.ArchiveDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

import androidx.hilt.work.HiltWorker
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val archiveDao: ArchiveDao,
    private val cloudSync: CloudSyncService
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val pendingRecords = archiveDao.getPendingSyncRecords()

        // No endpoint configured: stay pending locally and retry later.
        if (!cloudSync.isConfigured()) {
            if (pendingRecords.isNotEmpty()) Result.retry() else Result.success()
        } else {
            // push() uploads pending records + a device heartbeat; on a 2xx it marks
            // the uploaded ids "synced". Returns false when the write failed.
            val ok = runCatching { cloudSync.push() }.getOrDefault(false)
            if (ok) Result.success() else Result.retry()
        }
    }

    companion object {
        const val PERIODIC_WORK_NAME = "periodic_sync"
        private const val SYNC_INTERVAL_MINUTES = 15L

        fun createPeriodicWorkRequest(): PeriodicWorkRequest {
            return PeriodicWorkRequestBuilder<SyncWorker>(SYNC_INTERVAL_MINUTES, TimeUnit.MINUTES)
                .setBackoffCriteria(BackoffPolicy.LINEAR, 30, TimeUnit.MINUTES)
                .build()
        }
    }
}