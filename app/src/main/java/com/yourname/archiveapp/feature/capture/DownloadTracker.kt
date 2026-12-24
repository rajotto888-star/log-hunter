package com.yourname.archiveapp.feature.capture

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.yourname.archiveapp.core.data.local.ArchiveDao
import com.yourname.archiveapp.core.model.ArchiveRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Download tracking via MediaStore ContentObserver + DownloadManager last-successful-download check.
 * Logs file name/size/mime of new downloads; does not read file contents (avoids storage permission escalation).
 */
@Singleton
class DownloadTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val archiveDao: ArchiveDao
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private var observer: ContentObserver? = null

    fun startMonitoring() {
        if (observer != null) return
        val obs = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(self: Boolean, uri: Uri?) {
                uri?.let { onMediaStoreChanged(it) }
            }
        }
        try {
            context.contentResolver.registerContentObserver(
                android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                true,
                obs
            )
        } catch (e: SecurityException) {
            return
        }
        observer = obs
    }

    fun stopMonitoring() {
        observer?.let { context.contentResolver.unregisterContentObserver(it) }
        observer = null
    }

    private fun onMediaStoreChanged(uri: Uri) {
        scope.launch {
            try {
                context.contentResolver.query(
                    uri,
                    arrayOf(
                        android.provider.MediaStore.Downloads.DISPLAY_NAME,
                        android.provider.MediaStore.Downloads.SIZE,
                        android.provider.MediaStore.Downloads.MIME_TYPE,
                        android.provider.MediaStore.Downloads.DATE_ADDED,
                        android.provider.MediaStore.Downloads.IS_PENDING
                    ),
                    null, null, null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val name = cursor.getString(0)
                        val size = cursor.getLong(1)
                        val mime = cursor.getString(2)
                        val pending = cursor.getInt(4) == 1
                        if (pending) return@launch

                        archiveDao.insertRecord(
                            ArchiveRecord(
                                id = "dl_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}",
                                timestamp = java.time.OffsetDateTime.now().toString(),
                                app = "Downloads",
                                sender = "MediaStore",
                                direction = "system",
                                type = "download_detected",
                                body = "File: $name (${mime}, ${size} bytes)",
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
            } catch (e: SecurityException) {
                // storage permission not granted
            }
        }
    }
}
