package com.yourname.archiveapp.core.data.local

import android.content.Context
import com.yourname.archiveapp.core.model.ArchiveRecord
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONObject
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val baseDir: File by lazy {
        File(context.filesDir, "vault").apply { mkdirs() }
    }

    val jsonlDir: File = File(baseDir, "jsonl").apply { mkdirs() }
    val mediaDir: File = File(baseDir, "media").apply { mkdirs() }
    val keyDir: File = File(baseDir, "keys").apply { mkdirs() }

    fun userVisiblePath(): String = baseDir.absolutePath

    fun dbPath(): String =
        context.getDatabasePath("archive_vault.db").absolutePath

    fun vaultFilesBytes(): Long {
        return baseDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun dbBytes(): Long {
        val mainDb = context.getDatabasePath("archive_vault.db")
        val walDb = File(mainDb.absolutePath + "-wal")
        val shmDb = File(mainDb.absolutePath + "-shm")
        return listOf(mainDb, walDb, shmDb)
            .filter { it.exists() && it.isFile }
            .sumOf { it.length() }
    }

    fun totalSizeBytes(): Long = vaultFilesBytes() + dbBytes()

    fun jsonlFileCount(): Int =
        jsonlDir.listFiles { file -> file.isFile && file.name.endsWith(".jsonl") }?.size ?: 0

    @Synchronized
    fun appendJsonl(fileName: String, line: String) {
        jsonlDir.mkdirs()
        File(jsonlDir, fileName).appendText(line + "\n")
    }

    fun appendRecordJsonl(record: ArchiveRecord) {
        val datePrefix = record.timestamp.take(10).ifBlank { "unknown" }
            .replace(Regex("[^0-9\\-]"), "_")
        val json = JSONObject()
            .put("id", record.id)
            .put("timestamp", record.timestamp)
            .put("app", record.app)
            .put("sender", record.sender)
            .put("direction", record.direction)
            .put("type", record.type)
            .put("body", record.body ?: JSONObject.NULL)
            .put("mediaPath", record.mediaPath ?: JSONObject.NULL)
            .put("simSlot", record.simSlot ?: JSONObject.NULL)
            .put("durationSec", record.durationSec ?: JSONObject.NULL)
            .put("urgent", record.urgent)
            .put("sha256", record.sha256)
            .put("syncStatus", record.syncStatus)
            .toString()
        appendJsonl("archive_${datePrefix}.jsonl", json)
    }
}
