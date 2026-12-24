package com.yourname.archiveapp.feature.capture

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.room.Room
import com.yourname.archiveapp.core.data.local.AppDatabase
import com.yourname.archiveapp.core.data.local.ArchiveDao
import com.yourname.archiveapp.core.model.ArchiveRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

/**
 * NotificationListenerService is bound by system_server. It must NOT rely on
 * the app-process Hilt singleton (Room DB), otherwise cross-process singleton
 * access throws IllegalStateException. So we open our own Room instance here.
 */
class NotificationArchiverService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private var archiveDao: ArchiveDao? = null

    override fun onCreate() {
        super.onCreate()
        val db = Room.databaseBuilder(this, AppDatabase::class.java, "archive_vault.db").build()
        archiveDao = db.archiveDao()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        try {
            val packageName = sbn.packageName
            val extras = sbn.notification.extras
            val title = extras.getString("android.title") ?: "Unknown"
            val text = extras.getCharSequence("android.text")?.toString() ?: ""

            val allowedApps = listOf("com.whatsapp", "org.telegram.messenger", "com.facebook.orca")

            if (packageName in allowedApps && text.isNotEmpty()) {
                archiveNotification(packageName, title, text)
            }
        } catch (e: Exception) {
            // A malformed notification from any app must never crash the listener
            Log.e("ArchiveApp", "onNotificationPosted failed: ${e.message}")
        }
    }

    private fun archiveNotification(app: String, sender: String, body: String) {
        val dao = archiveDao ?: return
        serviceScope.launch {
            val record = ArchiveRecord(
                id = "evt_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}",
                timestamp = java.time.OffsetDateTime.now().toString(),
                app = app,
                sender = sender,
                direction = "incoming",
                type = "text",
                body = body,
                mediaPath = null,
                simSlot = null,
                durationSec = null,
                urgent = false,
                sha256 = "",
                syncStatus = "pending"
            )
            dao.insertRecord(record)
            Log.d("ArchiveApp", "Archived notification from $sender via $app")
        }
    }
}
