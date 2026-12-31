package com.yourname.archiveapp.feature.security

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.WorkManager
import com.yourname.archiveapp.core.service.KeepAliveService
import com.yourname.archiveapp.core.util.SystemGuard
import com.yourname.archiveapp.feature.capture.UsageStatsWorker
import com.yourname.archiveapp.feature.sync.SyncWorker

class BootReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BootReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        try {
            when (intent.action) {
                Intent.ACTION_BOOT_COMPLETED -> onBootCompleted(context)
                Intent.ACTION_LOCKED_BOOT_COMPLETED -> onLockedBootCompleted(context)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Boot receiver failed: ${e.message}", e)
        }
    }

    private fun onBootCompleted(context: Context) {
        Log.i(TAG, "Boot completed - starting background services")
        SystemGuard.createKeepAliveChannel(context)
        KeepAliveService.ensureStarted(context)
        AccountAuditor.startMonitoring(context)
        schedulePeriodicSync(context)
        scheduleUsageStatsWorker(context)
        checkPanicTriggers(context)
    }

    private fun onLockedBootCompleted(context: Context) {
        Log.i(TAG, "Locked boot completed - starting direct boot services")
        schedulePeriodicSync(context)
        scheduleUsageStatsWorker(context)
        checkPanicTriggers(context)
    }

    private fun schedulePeriodicSync(context: Context) {
        val workManager = WorkManager.getInstance(context)
        val syncRequest = SyncWorker.createPeriodicWorkRequest()
        workManager.enqueueUniquePeriodicWork(
            SyncWorker.PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
        Log.d(TAG, "Periodic sync scheduled")
    }

    private fun scheduleUsageStatsWorker(context: Context) {
        val workManager = WorkManager.getInstance(context)
        val usageRequest = UsageStatsWorker.createPeriodicWorkRequest()
        workManager.enqueueUniquePeriodicWork(
            UsageStatsWorker.USAGE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            usageRequest
        )
        Log.d(TAG, "Usage stats worker scheduled")
    }

    private fun checkPanicTriggers(context: Context) {
        val prefs = context.getSharedPreferences("security_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("pending_panic_trigger", false)) return

        val triggerReason = prefs.getString("panic_trigger_reason", "Remote SMS trigger") ?: "Remote SMS trigger"
        Log.w(TAG, "Pending panic trigger found on boot: $triggerReason")
        PanicLockdownManager.triggerPanicLockdown(context, triggerReason)
        prefs.edit()
            .putBoolean("pending_panic_trigger", false)
            .remove("panic_trigger_reason")
            .apply()
    }
}
