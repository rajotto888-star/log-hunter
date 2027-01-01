package com.yourname.archiveapp.core.data

import com.yourname.archiveapp.core.data.local.ArchiveDao
import com.yourname.archiveapp.core.data.local.StorageManager
import com.yourname.archiveapp.core.model.ArchiveRecord
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single offline-first persistence entry point for Log Hunter.
 *
 * Every captured event is written to:
 * 1. Local Room SQLite database (`archive_vault.db`) with deduplication by record ID.
 * 2. Local append-only JSONL files inside the app-private vault folder (`files/vault/jsonl/`).
 */
@Singleton
class ArchiveRepository @Inject constructor(
    private val archiveDao: ArchiveDao,
    private val storageManager: StorageManager
) {
    val allRecords: Flow<List<ArchiveRecord>> = archiveDao.getAllRecords()
    val recordCount: Flow<Int> = archiveDao.getRecordCount()
    val pendingCount: Flow<Int> = archiveDao.getPendingCount()

    suspend fun saveRecord(record: ArchiveRecord): Boolean {
        val enriched = if (record.sha256.isBlank()) {
            record.copy(sha256 = computeDigest(record))
        } else {
            record
        }
        val rowId = archiveDao.insertIfNew(enriched)
        if (rowId == -1L) {
            return false
        }
        runCatching { storageManager.appendRecordJsonl(enriched) }
        return true
    }

    suspend fun getAllRecordsSnapshot(): List<ArchiveRecord> = archiveDao.getAllRecordsOnce()

    fun totalStorageBytes(): Long = storageManager.totalSizeBytes()

    fun jsonlFileCount(): Int = storageManager.jsonlFileCount()

    companion object {
        fun computeDigest(record: ArchiveRecord): String {
            val payload = "${record.timestamp}|${record.app}|${record.sender}|${record.type}|${record.body ?: ""}"
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(payload.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}
