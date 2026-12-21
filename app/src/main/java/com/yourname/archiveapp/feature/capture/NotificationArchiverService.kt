package com.yourname.archiveapp.feature.capture

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.yourname.archiveapp.core.model.ArchiveRecord
import com.yourname.archiveapp.core.data.local.ArchiveDao
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class NotificationArchiverService : NotificationListenerService() {

    @Inject
    lateinit var archiveDao: ArchiveDao

    private val serviceScope = CoroutineScope(Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName
        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: "Unknown"
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        
        // Basic filter for IM apps (WhatsApp, Telegram, etc.)
        val allowedApps = listOf("com.whatsapp", "org.telegram.messenger", "com.facebook.orca")
        
        if (packageName in allowedApps && text.isNotEmpty()) {
            archiveNotification(packageName, title, text)
        }
    }

    private fun archiveNotification(app: String, sender: String, body: String) {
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
                sha256 = "", // Will be implemented in V2 util
                syncStatus = "pending"
            )
            archiveDao.insertRecord(record)
            Log.d("ArchiveApp", "Archived notification from $sender via $app")
        }
    }
}
