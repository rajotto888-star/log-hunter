package com.loghunter.ui.logs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LogsScreen(viewModel: LogsViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Top
    ) {
        if (uiState.isLoading) {
            Text("Loading logs…")
        } else if (uiState.errorMessage != null) {
            Text("Error: ${uiState.errorMessage}", color = MaterialTheme.colorScheme.error)
        } else {
            val entries = uiState.entries
            if (entries.isEmpty()) {
                Text("No logs yet", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
            } else {
                // Simple list of logs
                entries.forEach { entry ->
                    Text(
                        text = "@${entry.tag} [${entry.level}] ${entry.timestampMillis}: $entry.message",
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}