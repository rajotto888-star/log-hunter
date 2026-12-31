package com.yourname.archiveapp.feature.capture

import android.app.Notification
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.room.Room
import com.yourname.archiveapp.core.data.ArchiveRepository
import com.yourname.archiveapp.core.data.local.AppDatabase
import com.yourname.archiveapp.core.data.local.ArchiveDao
import com.yourname.archiveapp.core.data.local.StorageManager
import com.yourname.archiveapp.core.model.ArchiveRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * NotificationListenerService is bound by system_server. It opens its own Room
 * instance to avoid cross-process Hilt singleton issues and mirrors every saved
 * record into the local JSONL vault via StorageManager.
 */
class NotificationArchiverService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var db: AppDatabase? = null
    private var archiveDao: ArchiveDao? = null
    private var storageManager: StorageManager? = null
    private val recentFingerprints = ConcurrentHashMap<String, Long>()

    override fun onCreate() {
        super.onCreate()
        val database = Room.databaseBuilder(this, AppDatabase::class.java, "archive_vault.db").build()
        db = database
        archiveDao = database.archiveDao()
        storageManager = StorageManager(this)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        runCatching { db?.close() }
        db = null
        archiveDao = null
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        try {
            val packageName = sbn.packageName ?: return
            if (packageName == this.packageName || packageName == "android" || packageName == "com.android.systemui") {
                return
            }
            val notification = sbn.notification ?: return
            if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) {
                return
            }

            val extras = notification.extras ?: return
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                .ifEmpty { "Unknown" }
            val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
            val plainText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
            val text = bigText?.takeIf { it.isNotEmpty() } ?: plainText.orEmpty()
            if (text.isEmpty()) return

            val captureAll = getSharedPreferences("security_prefs", Context.MODE_PRIVATE)
                .getBoolean("capture_all_notifications", false)

            if (!captureAll && packageName !in DEFAULT_MONITORED_APPS) {
                return
            }

            val now = System.currentTimeMillis()
            val fingerprint = "$packageName|$title|$text"
            val prev = recentFingerprints[fingerprint]
            if (prev != null && now - prev < DEDUP_WINDOW_MS) {
                return
            }
            recentFingerprints[fingerprint] = now
            if (recentFingerprints.size > 200) {
                recentFingerprints.entries.removeIf { now - it.value > DEDUP_WINDOW_MS * 4 }
            }

            archiveNotification(packageName, title, text)
        } catch (e: Exception) {
            Log.e(TAG, "onNotificationPosted failed: ${e.message}")
        }
    }

    private fun archiveNotification(app: String, sender: String, body: String) {
        val dao = archiveDao ?: return
        serviceScope.launch {
            val baseRecord = ArchiveRecord(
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
            val record = baseRecord.copy(sha256 = ArchiveRepository.computeDigest(baseRecord))
            val inserted = dao.insertIfNew(record)
            if (inserted != -1L) {
                runCatching { storageManager?.appendRecordJsonl(record) }
                Log.d(TAG, "Archived notification from $sender via $app")
            }
        }
    }

    companion object {
        private const val TAG = "ArchiveApp"
        private const val DEDUP_WINDOW_MS = 5_000L

        private val DEFAULT_MONITORED_APPS = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "org.telegram.messenger",
            "org.thunderdog.challegram",
            "com.facebook.orca",
            "com.facebook.mlite",
            "org.thoughtcrime.securesms",
            "com.instagram.android",
            "com.viber.voip",
            "com.imo.android.imoim",
            "com.discord",
            "com.google.android.gm",
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging"
        )
    }
}
