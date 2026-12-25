package com.loghunter.data.local

import com.loghunter.domain.LogRepository
import com.loghunter.domain.model.LogEntry
import com.loghunter.domain.model.LogLevel
import java.io.File
import java.io.FileWriter
import java.io.IOException

/**
 * Simple offline-first file-backed repository.
 * One LogEntry per line, fields separated by '|'.
 * Thread-safe with a ReentrantReadWriteLock.
 */
class FileLogRepository(
    private val file: File = File("/data/data/com.example.loghunter/files/logs.txt")
) : LogRepository {

    private val lock = java.util.concurrent.locks.ReentrantReadWriteLock()

    override suspend fun load(): List<LogEntry> {
        lock.readLock().lock()
        return try {
            if (!file.exists()) return emptyList()
            val lines = file.readLines()
            lines.map { line ->
                val parts = line.split("|", limit = 7)
                if (parts.size != 7) {
                    LogEntry(
                        id = "invalid",
                        timestampMillis = 0L,
                        level = LogLevel.INFO,
                        tag = "",
                        message = "",
                        source = null,
                        attributes = emptyMap()
                    )
                } else {
                    val id = parts[0]
                    val timestamp = parts[1].toLongOrNull() ?: 0L
                    val level = LogLevel.fromOrDefault(parts[2])
                    val tag = parts[3]
                    val message = parts[4]
                    val source = parts[5]
                    val attrs = parts[6]
                    val attrMap = if (attrs.isEmpty()) emptyMap() else attrs.split("|").associate { kv ->
                        val (k, v) = kv.split("=", limit = 2)
                        k to v
                    }
                    LogEntry(
                        id = id,
                        timestampMillis = timestamp,
                        level = level,
                        tag = tag,
                        message = message,
                        source = source,
                        attributes = attrMap
                    )
                }
            }
        } finally {
            lock.readLock().unlock()
        }
    }

    override suspend fun append(entry: LogEntry) {
        lock.writeLock().lock()
        return try {
            val line = "${entry.id}|${entry.timestampMillis}|${entry.level.name}|${entry.tag}|${entry.message}|${entry.source}|${entry.attributes.entries.joinToString("|") { "${it.key}=${it.value}" }}"
            val writer = FileWriter(file, true)
            writer.write(line)
            writer.write("\n")
            writer.close()
        } catch (e: IOException) {
            // In a real app, consider retry or fallback
        } finally {
            lock.writeLock().unlock()
        }
    }

    override suspend fun clear() {
        lock.writeLock().lock()
        try {
            file.delete()
            file.parentFile?.createNewFile()
        } finally {
            lock.writeLock().unlock()
        }
    }
}
