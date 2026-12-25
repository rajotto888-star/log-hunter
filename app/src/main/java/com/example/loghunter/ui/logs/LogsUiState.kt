package com.loghunter.ui.logs

import com.loghunter.domain.model.LogEntry

/** Immutable UI state with explicit loading, error, and empty states. */
data class LogsUiState(
    val isLoading: Boolean = true,
    val entries: List<LogEntry> = emptyList(),
    val errorMessage: String? = null,
) {
    val isEmpty: Boolean
        get() = !isLoading && errorMessage == null && entries.isEmpty()
}
