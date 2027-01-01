package com.yourname.archiveapp

import android.content.Context
import androidx.room.Room
import com.google.common.truth.Truth.assertThat
import com.yourname.archiveapp.core.data.local.AppDatabase
import com.yourname.archiveapp.core.model.ArchiveRecord
import com.yourname.archiveapp.feature.sync.CloudSyncService
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class CloudSyncServiceTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var cloudSync: CloudSyncService

    @Before
    fun setup() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("security_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        cloudSync = CloudSyncService(context, db.archiveDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun offlineMode_unconfiguredPushKeepsRecordsPending() = runBlocking {
        db.archiveDao().insertRecord(
            ArchiveRecord(
                id = "rec_1",
                timestamp = "2026-12-31T10:00:00Z",
                app = "Clipboard",
                sender = "System",
                direction = "system",
                type = "clipboard_copy",
                body = "hello",
                mediaPath = null,
                simSlot = null,
                durationSec = null,
                urgent = false,
                sha256 = "abc",
                syncStatus = "pending"
            )
        )

        assertThat(cloudSync.isConfigured()).isFalse()
        val pushed = cloudSync.push()
        assertThat(pushed).isFalse()
        assertThat(db.archiveDao().getPendingSyncRecords()).hasSize(1)
    }

    @Test
    fun saveCloudConfig_trimsWhitespaceAndTrailingSlash() {
        val cleaned = cloudSync.saveCloudConfig("  https://vault.example.com/  ", " w ", " r ")
        assertThat(cleaned).isEqualTo("https://vault.example.com")
        assertThat(cloudSync.isConfigured()).isTrue()
        assertThat(cloudSync.baseUrl()).isEqualTo("https://vault.example.com")
    }
}
