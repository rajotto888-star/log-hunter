package com.yourname.archiveapp.feature.capture

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.yourname.archiveapp.core.data.ArchiveRepository
import com.yourname.archiveapp.core.model.ArchiveRecord
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Captures outgoing messages sent inside monitored chat apps (WhatsApp, Telegram,
 * Messenger, Instagram, imo, etc.) when the user grants Accessibility access.
 * Strictly scoped via accessibility_service_config.xml to chat packages and ignores
 * password inputs.
 */
@AndroidEntryPoint
class OutgoingChatAccessibilityService : AccessibilityService() {

    @Inject lateinit var archiveRepository: ArchiveRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lastDraftByPkg = ConcurrentHashMap<String, Pair<String, Long>>()
    private val activeChatByPkg = ConcurrentHashMap<String, String>()
    private val recentSent = ConcurrentHashMap<String, Long>()

    override fun onServiceConnected() {
        super.onServiceConnected()
        isConnected = true
        Log.i(TAG, "OutgoingChatAccessibilityService connected")
    }

    override fun onDestroy() {
        isConnected = false
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onInterrupt() {
        isConnected = false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == this.packageName) return

        try {
            when (event.eventType) {
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                    updateActiveChatTitle(pkg)
                }

                AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> {
                    val source = event.source
                    val isPwd = event.isPassword || (source?.isPassword == true)
                    if (isPwd) {
                        lastDraftByPkg.remove(pkg)
                        return
                    }
                    val isHint = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        source?.isShowingHintText == true
                    } else {
                        false
                    }
                    val newText = if (isHint) {
                        ""
                    } else {
                        event.text.joinToString("").trim()
                    }

                    val now = System.currentTimeMillis()
                    if (newText.isNotEmpty()) {
                        lastDraftByPkg[pkg] = newText to now
                    } else {
                        val prev = lastDraftByPkg[pkg]
                        val clearedInOneShot = prev != null &&
                            prev.first.length >= 2 &&
                            (now - prev.second) < 15_000L &&
                            event.removedCount > 1
                        if (clearedInOneShot && prev != null) {
                            lastDraftByPkg.remove(pkg)
                            saveOutgoingMessage(pkg, prev.first, now)
                        }
                    }
                }

                AccessibilityEvent.TYPE_VIEW_CLICKED -> {
                    val draft = lastDraftByPkg[pkg] ?: return
                    val now = System.currentTimeMillis()
                    if (now - draft.second > 60_000L) {
                        lastDraftByPkg.remove(pkg)
                        return
                    }
                    val source = event.source
                    if (looksLikeSendAction(event, source)) {
                        lastDraftByPkg.remove(pkg)
                        saveOutgoingMessage(pkg, draft.first, now)
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "onAccessibilityEvent error: ${e.message}")
        }
    }

    private fun looksLikeSendAction(event: AccessibilityEvent, source: AccessibilityNodeInfo?): Boolean {
        val viewId = source?.viewIdResourceName?.lowercase().orEmpty()
        val desc = (source?.contentDescription ?: event.contentDescription)?.toString()?.lowercase().orEmpty()
        val text = (source?.text?.toString() ?: event.text.joinToString("")).lowercase()

        val haystacks = listOf(viewId, desc, text)
        return haystacks.any { s ->
            s.contains("send") || s.contains("পাঠান") || s.contains("submit")
        }
    }

    private fun updateActiveChatTitle(pkg: String) {
        val root = rootInActiveWindow ?: return
        val candidate = findHeaderTitle(root, 0)
        if (!candidate.isNullOrBlank()) {
            activeChatByPkg[pkg] = candidate
        }
    }

    private fun findHeaderTitle(node: AccessibilityNodeInfo, depth: Int): String? {
        if (depth > 4) return null
        val id = node.viewIdResourceName?.lowercase().orEmpty()
        val text = node.text?.toString()?.trim()
        if (!text.isNullOrEmpty() && text.length in 2..50 &&
            (id.contains("title") || id.contains("name") || id.contains("header") || id.contains("contact"))
        ) {
            return text
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findHeaderTitle(child, depth + 1)
            if (found != null) return found
        }
        return null
    }

    private fun saveOutgoingMessage(pkg: String, body: String, timestampMs: Long) {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return

        val fingerprint = "$pkg|$trimmed"
        val prev = recentSent[fingerprint]
        if (prev != null && timestampMs - prev < 5_000L) return
        recentSent[fingerprint] = timestampMs
        if (recentSent.size > 200) {
            recentSent.entries.removeIf { timestampMs - it.value > 20_000L }
        }

        val recipient = activeChatByPkg[pkg] ?: "You"
        serviceScope.launch {
            val record = ArchiveRecord(
                id = "out_${timestampMs}_${UUID.randomUUID().toString().take(4)}",
                timestamp = java.time.OffsetDateTime.now().toString(),
                app = pkg,
                sender = recipient,
                direction = "outgoing",
                type = "text",
                body = trimmed,
                mediaPath = null,
                simSlot = null,
                durationSec = null,
                urgent = false,
                sha256 = "",
                syncStatus = "pending"
            )
            archiveRepository.saveRecord(record)
            Log.d(TAG, "Archived outgoing chat message via $pkg to $recipient")
        }
    }

    companion object {
        private const val TAG = "OutgoingChatA11y"

        @Volatile
        var isConnected = false
            private set
    }
}
