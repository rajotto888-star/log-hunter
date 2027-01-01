package com.yourname.archiveapp

import android.content.Context
import androidx.room.Room
import com.google.common.truth.Truth.assertThat
import com.yourname.archiveapp.core.data.ArchiveRepository
import com.yourname.archiveapp.core.data.local.AppDatabase
import com.yourname.archiveapp.core.data.local.StorageManager
import com.yourname.archiveapp.core.model.ArchiveRecord
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class OfflineStorageTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var storageManager: StorageManager
    private lateinit var repository: ArchiveRepository

    @Before
    fun setup() {
        context = RuntimeEnvironment.getApplication()
        File(context.filesDir, "vault").deleteRecursively()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        storageManager = StorageManager(context)
        repository = ArchiveRepository(db.archiveDao(), storageManager)
    }

    @After
    fun teardown() {
        db.close()
        File(context.filesDir, "vault").deleteRecursively()
    }

    @Test
    fun saveRecord_persistsToRoomAndJsonl_andDeduplicatesById(): Unit = runBlocking {
        val record = ArchiveRecord(
            id = "sms_101_1700000000000",
            timestamp = "2026-12-31T10:15:30+06:00",
            app = "TelephonySms",
            sender = "+8801700000000",
            direction = "incoming",
            type = "sms",
            body = "Test offline message",
            mediaPath = null,
            simSlot = null,
            durationSec = null,
            urgent = false,
            sha256 = "",
            syncStatus = "pending"
        )

        val firstInsert = repository.saveRecord(record)
        val duplicateInsert = repository.saveRecord(record)

        assertThat(firstInsert).isTrue()
        assertThat(duplicateInsert).isFalse()

        val saved = repository.getAllRecordsSnapshot()
        assertThat(saved).hasSize(1)
        assertThat(saved[0].sha256).isNotEmpty()
        assertThat(saved[0].body).isEqualTo("Test offline message")
        assertThat(saved[0].syncStatus).isEqualTo("pending")

        assertThat(storageManager.jsonlFileCount()).isEqualTo(1)
        val jsonlFile = File(storageManager.jsonlDir, "archive_2026-12-31.jsonl")
        assertThat(jsonlFile.exists()).isTrue()
        val lines = jsonlFile.readLines().filter { it.isNotBlank() }
        assertThat(lines).hasSize(1)

        val parsed = JSONObject(lines[0])
        assertThat(parsed.getString("id")).isEqualTo("sms_101_1700000000000")
        assertThat(parsed.getString("body")).isEqualTo("Test offline message")
        assertThat(parsed.getString("sha256")).isEqualTo(saved[0].sha256)
        assertThat(storageManager.vaultFilesBytes()).isGreaterThan(0L)
    }

    @Test
    fun saveRecord_preservesIncomingAndOutgoingDirections(): Unit = runBlocking {
        val incoming = ArchiveRecord(
            id = "evt_in_1",
            timestamp = "2026-12-31T11:00:00+06:00",
            app = "com.whatsapp",
            sender = "Friend",
            direction = "incoming",
            type = "text",
            body = "Hi!",
            mediaPath = null,
            simSlot = null,
            durationSec = null,
            urgent = false,
            sha256 = "",
            syncStatus = "pending"
        )
        val outgoing = ArchiveRecord(
            id = "out_2",
            timestamp = "2026-12-31T11:01:00+06:00",
            app = "com.whatsapp",
            sender = "Friend",
            direction = "outgoing",
            type = "text",
            body = "Hello back!",
            mediaPath = null,
            simSlot = null,
            durationSec = null,
            urgent = false,
            sha256 = "",
            syncStatus = "pending"
        )

        assertThat(repository.saveRecord(incoming)).isTrue()
        assertThat(repository.saveRecord(outgoing)).isTrue()

        val all = repository.getAllRecordsSnapshot()
        assertThat(all).hasSize(2)
        assertThat(all.map { it.direction }).containsExactly("outgoing", "incoming")
    }
}
