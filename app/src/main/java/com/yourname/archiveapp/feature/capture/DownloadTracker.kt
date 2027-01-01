package com.yourname.archiveapp.feature.capture

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.yourname.archiveapp.core.data.ArchiveRepository
import com.yourname.archiveapp.core.model.ArchiveRecord
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Download tracking via MediaStore ContentObserver.
 * Logs file name/size/mime of new downloads into the offline vault.
 */
@Singleton
class DownloadTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val archiveRepository: ArchiveRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var observer: ContentObserver? = null

    @Synchronized
    fun startMonitoring() {
        if (observer != null) return
        val obs = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(self: Boolean, uri: Uri?) {
                uri?.let { onMediaStoreChanged(it) }
            }
        }
        try {
            context.contentResolver.registerContentObserver(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                true,
                obs
            )
            observer = obs
        } catch (_: SecurityException) {
            // storage permission not granted
        }
    }

    @Synchronized
    fun stopMonitoring() {
        observer?.let { runCatching { context.contentResolver.unregisterContentObserver(it) } }
        observer = null
    }

    private fun onMediaStoreChanged(uri: Uri) {
        scope.launch {
            try {
                context.contentResolver.query(
                    uri,
                    arrayOf(
                        MediaStore.Downloads._ID,
                        MediaStore.Downloads.DISPLAY_NAME,
                        MediaStore.Downloads.SIZE,
                        MediaStore.Downloads.MIME_TYPE,
                        MediaStore.Downloads.IS_PENDING
                    ),
                    null, null, null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idIdx = cursor.getColumnIndex(MediaStore.Downloads._ID)
                        val nameIdx = cursor.getColumnIndex(MediaStore.Downloads.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(MediaStore.Downloads.SIZE)
                        val mimeIdx = cursor.getColumnIndex(MediaStore.Downloads.MIME_TYPE)
                        val pendingIdx = cursor.getColumnIndex(MediaStore.Downloads.IS_PENDING)

                        val pending = if (pendingIdx != -1) cursor.getInt(pendingIdx) == 1 else false
                        if (pending) return@launch

                        val rowId = if (idIdx != -1) cursor.getLong(idIdx) else 0L
                        val name = if (nameIdx != -1) cursor.getString(nameIdx) ?: "unknown" else "unknown"
                        val size = if (sizeIdx != -1) cursor.getLong(sizeIdx) else 0L
                        val mime = if (mimeIdx != -1) cursor.getString(mimeIdx) ?: "application/octet-stream" else "application/octet-stream"

                        archiveRepository.saveRecord(
                            ArchiveRecord(
                                id = "dl_${rowId}_${name.hashCode()}_$size",
                                timestamp = java.time.OffsetDateTime.now().toString(),
                                app = "Downloads",
                                sender = "MediaStore",
                                direction = "system",
                                type = "download_detected",
                                body = "File: $name ($mime, $size bytes)",
                                mediaPath = name,
                                simSlot = null,
                                durationSec = null,
                                urgent = false,
                                sha256 = "",
                                syncStatus = "pending"
                            )
                        )
                    }
                }
            } catch (_: SecurityException) {
                // storage permission not granted
            } catch (_: Exception) {
                // ignore malformed URI queries
            }
        }
    }
}
