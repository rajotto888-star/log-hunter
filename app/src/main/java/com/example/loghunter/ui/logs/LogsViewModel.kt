package com.loghunter.ui.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.loghunter.data.local.FileLogRepository
import com.loghunter.domain.model.LogEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LogsViewModel : ViewModel() {

    private val repository = FileLogRepository()

    private val _uiState = MutableStateFlow(LogsUiState())
    val uiState: StateFlow<LogsUiState> = _uiState

    init {
        loadEntries()
    }

    fun loadEntries() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val entries = repository.load()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    entries = entries
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Unknown error"
                )
            }
        }
    }

    fun appendEntry(entry: LogEntry) {
        viewModelScope.launch {
            try {
                repository.append(entry)
                loadEntries()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.localizedMessage ?: "Failed to append"
                )
            }
        }
    }

    fun clearEntries() {
        viewModelScope.launch {
            try {
                repository.clear()
                loadEntries()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.localizedMessage ?: "Failed to clear"
                )
            }
        }
    }
}