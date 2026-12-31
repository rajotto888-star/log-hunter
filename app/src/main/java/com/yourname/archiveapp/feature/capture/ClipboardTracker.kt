package com.yourname.archiveapp.feature.capture

import android.content.ClipboardManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.yourname.archiveapp.core.data.ArchiveRepository
import com.yourname.archiveapp.core.model.ArchiveRecord
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClipboardTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val archiveRepository: ArchiveRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val clipboardManager by lazy {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    }

    @Volatile
    private var listener: ClipboardManager.OnPrimaryClipChangedListener? = null
    @Volatile
    private var lastBody: String? = null
    @Volatile
    private var lastClipTimeMs: Long = 0L

    fun startMonitoring() {
        mainHandler.post {
            if (listener != null) return@post
            val onClipChanged = ClipboardManager.OnPrimaryClipChangedListener {
                scope.launch {
                    var itemCount = 0
                    var textLength = 0
                    var snippet = ""
                    try {
                        val clip = clipboardManager.primaryClip
                        itemCount = clip?.itemCount ?: 0
                        val raw = clip?.takeIf { itemCount > 0 }?.getItemAt(0)?.text?.toString()
                        if (!raw.isNullOrEmpty()) {
                            textLength = raw.length
                            snippet = raw.take(300)
                        }
                    } catch (_: SecurityException) {
                        // background read restricted on Android 10+ — metadata only
                    }

                    val body = if (snippet.isNotEmpty()) {
                        snippet
                    } else {
                        "Clipboard changed (items=$itemCount, textLength=$textLength)"
                    }

                    val now = System.currentTimeMillis()
                    if (body == lastBody && now - lastClipTimeMs < 2_000L) return@launch
                    lastBody = body
                    lastClipTimeMs = now

                    archiveRepository.saveRecord(
                        ArchiveRecord(
                            id = "clip_${now}_${UUID.randomUUID().toString().take(4)}",
                            timestamp = java.time.OffsetDateTime.now().toString(),
                            app = "Clipboard",
                            sender = "System",
                            direction = "system",
                            type = "clipboard_copy",
                            body = body,
                            mediaPath = null,
                            simSlot = null,
                            durationSec = null,
                            urgent = false,
                            sha256 = "",
                            syncStatus = "pending"
                        )
                    )
                }
            }
            listener = onClipChanged
            clipboardManager.addPrimaryClipChangedListener(onClipChanged)
        }
    }

    fun stopMonitoring() {
        mainHandler.post {
            listener?.let { clipboardManager.removePrimaryClipChangedListener(it) }
            listener = null
        }
    }
}
