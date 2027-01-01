package com.yourname.archiveapp.core.service

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.yourname.archiveapp.R
import com.yourname.archiveapp.core.util.SystemGuard
import com.yourname.archiveapp.feature.capture.CallSmsObserver
import com.yourname.archiveapp.feature.capture.ClipboardTracker
import com.yourname.archiveapp.feature.capture.DownloadTracker
import com.yourname.archiveapp.feature.security.AccountAuditor
import com.yourname.archiveapp.feature.security.VaultController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Minimal-cost keep-alive: a silent IMPORTANCE_MIN foreground notification so OEM
 * background killers cannot treat Log Hunter as a normal background app.
 * Also initializes active background ContentObservers/listeners so offline capture
 * continues reliably even when MainActivity is closed or after device reboot.
 */
@AndroidEntryPoint
class KeepAliveService : Service() {

    @Inject lateinit var vaultController: VaultController
    @Inject lateinit var callSmsObserver: CallSmsObserver
    @Inject lateinit var clipboardTracker: ClipboardTracker
    @Inject lateinit var downloadTracker: DownloadTracker
    @Inject lateinit var accountAuditor: AccountAuditor

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var isRunning = false

    override fun onCreate() {
        super.onCreate()
        SystemGuard.createKeepAliveChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            try {
                SystemGuard.createKeepAliveChannel(this)
                val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Notification.Builder(this, CHANNEL_ID)
                } else {
                    @Suppress("DEPRECATION")
                    Notification.Builder(this)
                }
                val notification = builder
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("Log Hunter active")
                    .setContentText("Offline local vault monitoring active")
                    .setOngoing(true)
                    .build()
                startForeground(1, notification)
                isRunning = true
                isServiceRunning = true
            } catch (e: Exception) {
                Log.w("KeepAlive", "Failed to start foreground", e)
            }
        }
        startConfiguredTrackers()
        return START_STICKY
    }

    private fun startConfiguredTrackers() {
        serviceScope.launch {
            try {
                val settings = vaultController.getAllSettings()
                // Call & SMS observer runs automatically once permissions are granted (unless explicitly turned off)
                if (settings["call_sms_tracker"] != false) {
                    callSmsObserver.startMonitoring()
                }
                if (settings["clipboard_monitor"] == true) {
                    clipboardTracker.startMonitoring()
                }
                if (settings["download_tracker"] == true) {
                    downloadTracker.startMonitoring()
                }
                if (settings["account_auditor"] == true) {
                    accountAuditor.startAccountAudit()
                }
            } catch (e: Exception) {
                Log.w("KeepAlive", "Tracker initialization failed: ${e.message}", e)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        isRunning = false
        isServiceRunning = false
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "keep_alive"
        @Volatile
        var isServiceRunning = false
            private set

        fun ensureStarted(context: Context) {
            try {
                val intent = Intent(context, KeepAliveService::class.java)
                if (Build.VERSION.SDK_INT >= 26) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {
                Log.w("KeepAlive", "ensure start failed", e)
            }
        }
    }
}
