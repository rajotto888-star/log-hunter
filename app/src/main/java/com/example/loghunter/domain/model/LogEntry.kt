package com.loghunter.domain.model

enum class LogLevel(val priority: Int) {
    VERBOSE(0),
    DEBUG(1),
    INFO(2),
    WARN(3),
    ERROR(4),
    FATAL(5);

    companion object {
        fun fromOrDefault(name: String?): LogLevel =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: INFO
    }
}

/**
 * Immutable log record captured locally. [attributes] holds optional structured
 * metadata (thread name, pid, etc.) and is never null.
 */
data class LogEntry(
    val id: String,
    val timestampMillis: Long,
    val level: LogLevel,
    val tag: String,
    val message: String,
    val source: String? = null,
    val attributes: Map<String, String> = emptyMap(),
) {
    val searchableText: String
        get() = buildString {
            append(tag).append(' ').append(message)
            attributes.forEach { (k, v) -> append(' ').append(k).append('=').append(v) }
        }
}
