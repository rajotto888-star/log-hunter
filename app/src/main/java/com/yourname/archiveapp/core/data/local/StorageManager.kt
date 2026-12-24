package com.yourname.archiveapp.core.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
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

    fun totalSizeBytes(): Long {
        return baseDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    @Synchronized
    fun appendJsonl(fileName: String, line: String) {
        File(jsonlDir, fileName).appendText(line + "\n")
    }
}
