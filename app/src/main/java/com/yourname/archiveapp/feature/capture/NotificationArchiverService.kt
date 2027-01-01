package com.yourname.archiveapp.feature.capture

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.yourname.archiveapp.core.data.ArchiveRepository
import com.yourname.archiveapp.core.model.ArchiveRecord
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Captures incoming notifications from messaging and social apps (WhatsApp,
 * Telegram, Messenger, Instagram, imo, etc.) and saves them via ArchiveRepository
 * so the Room Flow updates the UI live and mirrors every record to JSONL storage.
 */
@AndroidEntryPoint
class NotificationArchiverService : NotificationListenerService() {

    @Inject lateinit var archiveRepository: ArchiveRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val recentFingerprints = ConcurrentHashMap<String, Long>()

    override fun onListenerConnected() {
        super.onListenerConnected()
        isConnected = true
        Log.i(TAG, "NotificationArchiverService connected")
        runCatching {
            activeNotifications?.forEach { processStatusBarNotification(it) }
        }
    }

    override fun onListenerDisconnected() {
        isConnected = false
        Log.w(TAG, "NotificationArchiverService disconnected")
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        isConnected = false
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        processStatusBarNotification(sbn)
    }

    private fun processStatusBarNotification(sbn: StatusBarNotification) {
        try {
            val packageName = sbn.packageName ?: return
            if (packageName == this.packageName || packageName == "android" || packageName == "com.android.systemui") {
                return
            }
            val notification = sbn.notification ?: return
            val extras = notification.extras ?: return

            val captureAll = getSharedPreferences("security_prefs", Context.MODE_PRIVATE)
                .getBoolean("capture_all_notifications", false)

            val isMonitoredCategory = notification.category in MONITORED_CATEGORIES
            if (!captureAll && packageName !in DEFAULT_MONITORED_APPS && !isMonitoredCategory) {
                return
            }

            val isGroupSummary = (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0
            val extractedEntries = extractEntries(extras, isGroupSummary)
            if (extractedEntries.isEmpty()) return

            val now = System.currentTimeMillis()
            val postTime = if (sbn.postTime > 0L) sbn.postTime else now
            for ((sender, body, direction) in extractedEntries) {
                if (body.isBlank()) continue
                val fingerprint = "$packageName|$direction|$sender|$body"
                val prev = recentFingerprints[fingerprint]
                if (prev != null && now - prev < DEDUP_WINDOW_MS) {
                    continue
                }
                recentFingerprints[fingerprint] = now
                if (recentFingerprints.size > 300) {
                    recentFingerprints.entries.removeIf { now - it.value > DEDUP_WINDOW_MS * 4 }
                }
                archiveNotification(packageName, sender, body, direction, postTime)
            }
        } catch (e: Exception) {
            Log.e(TAG, "onNotificationPosted failed: ${e.message}")
        }
    }

    private data class ExtractedEntry(
        val sender: String,
        val body: String,
        val direction: String
    )

    private fun extractEntries(extras: Bundle, isGroupSummary: Boolean): List<ExtractedEntry> {
        val convTitle = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()?.trim()
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
        val selfName = extras.getCharSequence(Notification.EXTRA_SELF_DISPLAY_NAME)?.toString()?.trim()
        val senderFallback = convTitle?.takeIf { it.isNotEmpty() }
            ?: title?.takeIf { it.isNotEmpty() }
            ?: "Unknown"

        val results = mutableListOf<ExtractedEntry>()

        // 0. Inline reply history from notification shade (always outgoing!)
        val remoteInputHistory = extras.getCharSequenceArray(Notification.EXTRA_REMOTE_INPUT_HISTORY)
        if (!remoteInputHistory.isNullOrEmpty()) {
            remoteInputHistory.mapNotNull { it?.toString()?.trim()?.takeIf { s -> s.isNotEmpty() } }
                .forEach { replyText ->
                    results += ExtractedEntry(sender = senderFallback, body = replyText, direction = "outgoing")
                }
        }

        // 1. MessagingStyle messages (used by WhatsApp, Telegram, Messenger, Google Messages)
        @Suppress("DEPRECATION")
        val msgBundles = extras.getParcelableArray(Notification.EXTRA_MESSAGES)
        if (!msgBundles.isNullOrEmpty()) {
            val incomingLines = mutableListOf<String>()
            msgBundles.forEach { item ->
                val b = item as? Bundle ?: return@forEach
                val text = b.getCharSequence("text")?.toString()?.trim() ?: return@forEach
                if (text.isEmpty()) return@forEach
                val msgSender = b.getCharSequence("sender")?.toString()?.trim()
                val isSelf = (msgSender == null && b.containsKey("sender_person").not()) ||
                    (!selfName.isNullOrEmpty() && msgSender.equals(selfName, ignoreCase = true)) ||
                    msgSender.equals("You", ignoreCase = true)
                if (isSelf) {
                    results += ExtractedEntry(sender = senderFallback, body = text, direction = "outgoing")
                } else {
                    val line = if (!msgSender.isNullOrEmpty() && msgSender != senderFallback) "$msgSender: $text" else text
                    incomingLines += line
                }
            }
            if (incomingLines.isNotEmpty()) {
                results += ExtractedEntry(
                    sender = senderFallback,
                    body = incomingLines.joinToString("\n"),
                    direction = "incoming"
                )
            }
            if (results.isNotEmpty()) return results
        }

        // 2. InboxStyle lines (multi-message preview on imo, Instagram, WhatsApp, etc.)
        val textLines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.mapNotNull { it?.toString()?.trim()?.takeIf { line -> line.isNotEmpty() } }
            .orEmpty()
        if (textLines.isNotEmpty()) {
            results += ExtractedEntry(sender = senderFallback, body = textLines.joinToString("\n"), direction = "incoming")
            return results
        }

        if (isGroupSummary) return results

        // 3. BigText -> Text -> SubText
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
        val plainText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim()
        val body = bigText?.takeIf { it.isNotEmpty() }
            ?: plainText?.takeIf { it.isNotEmpty() }
            ?: subText?.takeIf { it.isNotEmpty() }
        if (!body.isNullOrEmpty()) {
            results += ExtractedEntry(sender = senderFallback, body = body, direction = "incoming")
        }
        return results
    }

    private fun archiveNotification(
        app: String,
        sender: String,
        body: String,
        direction: String,
        postTimeMs: Long
    ) {
        serviceScope.launch {
            val ts = OffsetDateTime.ofInstant(
                Instant.ofEpochMilli(postTimeMs),
                ZoneId.systemDefault()
            ).toString()
            val record = ArchiveRecord(
                id = "evt_${postTimeMs}_${UUID.randomUUID().toString().take(4)}",
                timestamp = ts,
                app = app,
                sender = sender,
                direction = direction,
                type = "text",
                body = body,
                mediaPath = null,
                simSlot = null,
                durationSec = null,
                urgent = false,
                sha256 = "",
                syncStatus = "pending"
            )
            archiveRepository.saveRecord(record)
            Log.d(TAG, "Archived $direction notification from $sender via $app")
        }
    }

    companion object {
        private const val TAG = "ArchiveApp"
        private const val DEDUP_WINDOW_MS = 5_000L

        @Volatile
        var isConnected = false
            private set

        fun requestRebindIfEnabled(context: Context) {
            try {
                val enabled = NotificationManagerCompat.getEnabledListenerPackages(context)
                    .contains(context.packageName)
                if (enabled && !isConnected && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    requestRebind(ComponentName(context, NotificationArchiverService::class.java))
                }
            } catch (e: Exception) {
                Log.w(TAG, "requestRebind failed: ${e.message}")
            }
        }

        fun friendlyAppName(pkg: String): String = when (pkg) {
            "com.whatsapp" -> "WhatsApp"
            "com.whatsapp.w4b" -> "WhatsApp Business"
            "org.telegram.messenger", "org.telegram.messenger.web", "org.telegram.plus" -> "Telegram"
            "org.thunderdog.challegram" -> "Telegram X"
            "com.facebook.orca", "com.facebook.mlite" -> "Messenger"
            "com.facebook.katana", "com.facebook.lite" -> "Facebook"
            "com.instagram.android", "com.instagram.lite" -> "Instagram"
            "com.imo.android.imoim", "com.imo.android.imoimlite",
            "com.imo.android.imoimbeta", "com.imo.android.imoimhd" -> "imo"
            "org.thoughtcrime.securesms" -> "Signal"
            "com.viber.voip" -> "Viber"
            "com.discord" -> "Discord"
            "com.snapchat.android" -> "Snapchat"
            "jp.naver.line.android" -> "LINE"
            "com.google.android.gm" -> "Gmail"
            "com.google.android.apps.messaging", "com.samsung.android.messaging" -> "Messages"
            else -> pkg
        }

        private val MONITORED_CATEGORIES = setOf(
            Notification.CATEGORY_MESSAGE,
            Notification.CATEGORY_SOCIAL,
            Notification.CATEGORY_EMAIL,
            Notification.CATEGORY_CALL
        )

        private val DEFAULT_MONITORED_APPS = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "org.telegram.messenger",
            "org.telegram.messenger.web",
            "org.thunderdog.challegram",
            "org.telegram.plus",
            "nekox.messenger",
            "com.facebook.orca",
            "com.facebook.mlite",
            "com.facebook.katana",
            "com.facebook.lite",
            "com.instagram.android",
            "com.instagram.lite",
            "com.imo.android.imoim",
            "com.imo.android.imoimlite",
            "com.imo.android.imoimbeta",
            "com.imo.android.imoimhd",
            "org.thoughtcrime.securesms",
            "com.viber.voip",
            "com.discord",
            "com.snapchat.android",
            "jp.naver.line.android",
            "com.google.android.gm",
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging"
        )
    }
}
