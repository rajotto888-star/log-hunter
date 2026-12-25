package com.loghunter.domain

import com.loghunter.domain.model.LogEntry

/** Domain-facing contract for local log persistence. Implementations live in the data layer. */
interface LogRepository {
    suspend fun load(): List<LogEntry>

    suspend fun append(entry: LogEntry)

    suspend fun clear()
}
