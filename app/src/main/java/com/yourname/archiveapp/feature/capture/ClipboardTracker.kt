package com.yourname.archiveapp.feature.capture

import android.content.ClipboardManager
import android.content.Context
import com.yourname.archiveapp.core.data.local.ArchiveDao
import com.yourname.archiveapp.core.model.ArchiveRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClipboardTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val archiveDao: ArchiveDao
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val clipboardManager =
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    private var listener: ClipboardManager.OnPrimaryClipChangedListener? = null

    fun startMonitoring() {
        if (listener != null) return
        val onClipChanged = ClipboardManager.OnPrimaryClipChangedListener {
            scope.launch {
                val clip = clipboardManager.primaryClip
                var itemCount = 0
                var textLength = 0
                try {
                    itemCount = clip?.itemCount ?: 0
                    textLength = clip?.getItemAt(0)?.text?.length ?: 0
                } catch (e: SecurityException) {
                    // background read blocked on Android 10+ — count only
                }

                archiveDao.insertRecord(
                    ArchiveRecord(
                        id = "clip_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}",
                        timestamp = java.time.OffsetDateTime.now().toString(),
                        app = "Clipboard",
                        sender = "System",
                        direction = "system",
                        type = "clipboard_copy",
                        body = "Clipboard changed. items=$itemCount textLength=$textLength",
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

    fun stopMonitoring() {
        listener?.let { clipboardManager.removePrimaryClipChangedListener(it) }
        listener = null
    }
}
