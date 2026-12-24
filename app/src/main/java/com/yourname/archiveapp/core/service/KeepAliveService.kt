package com.yourname.archiveapp.core.service

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log

/**
 * Minimal-cost keep-alive: a silent IMPORTANCE_MIN foreground notification so OEM
 * background killers cannot treat Log Hunter as a normal background app.
 * Performs zero work — capture is driven by the notification listener + WorkManager
 * periodic sync, so battery drain stays near zero.
 */
class KeepAliveService : Service() {

    @Volatile
    private var isRunning = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            try {
                val nm = getSystemService(Context.NOTIFICATION_SERVICE)
                startForeground(
                    1,
                    Notification.Builder(this, CHANNEL_ID)
                        .setContentTitle("Log Hunter active")
                        .setOngoing(true)
                        .build()
                )
                isRunning = true
            } catch (e: Exception) {
                Log.w("KeepAlive", "Failed to start foreground", e)
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        isRunning = false
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "keep_alive"

        fun ensureStarted(context: Context) {
            try {
                val intent = Intent(context, KeepAliveService::class.java)
                if (android.os.Build.VERSION.SDK_INT >= 26) {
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
