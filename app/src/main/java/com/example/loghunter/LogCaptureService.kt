package com.loghunter

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import com.loghunter.data.local.FileLogRepository
import com.loghunter.domain.model.LogEntry
import com.loghunter.domain.model.LogLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LogCaptureService : Service() {

    private val repository = FileLogRepository()

    companion object {
        private const val CHANNEL_ID = "log_capture_channel"
        private const val NOTIFICATION_ID = 1
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startLogging()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Log Capture Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun startLogging() {
        val scope = CoroutineScope(Dispatchers.IO)
        scope.launch {
            while (true) {
                val entry = LogEntry(
                    id = System.currentTimeMillis().toString(),
                    timestampMillis = System.currentTimeMillis(),
                    level = LogLevel.INFO,
                    tag = "CaptureService",
                    message = "Test log entry from LogCaptureService",
                    source = null,
                    attributes = emptyMap()
                )
                repository.append(entry)
                delay(5000)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}