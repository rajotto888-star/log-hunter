package com.yourname.archiveapp.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yourname.archiveapp.core.model.ArchiveRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface ArchiveDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ArchiveRecord)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfNew(record: ArchiveRecord): Long

    @Query("SELECT * FROM archive_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<ArchiveRecord>>

    @Query("SELECT COUNT(*) FROM archive_records")
    fun getRecordCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM archive_records WHERE syncStatus = 'pending'")
    fun getPendingCount(): Flow<Int>

    @Query("SELECT * FROM archive_records ORDER BY timestamp DESC")
    suspend fun getAllRecordsOnce(): List<ArchiveRecord>

    @Query("SELECT * FROM archive_records WHERE syncStatus = 'pending'")
    suspend fun getPendingSyncRecords(): List<ArchiveRecord>

    @Query("UPDATE archive_records SET syncStatus = :status WHERE id IN (:ids)")
    suspend fun updateSyncStatus(ids: List<String>, status: String)
}
