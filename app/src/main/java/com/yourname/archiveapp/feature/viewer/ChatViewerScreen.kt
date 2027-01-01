package com.yourname.archiveapp.feature.viewer

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourname.archiveapp.core.model.ArchiveRecord
import com.yourname.archiveapp.feature.capture.NotificationArchiverService

private val ARCHIVE_CATEGORIES = listOf(
    "all" to "All",
    "text" to "Chat Apps",
    "whatsapp" to "WhatsApp",
    "telegram" to "Telegram",
    "messenger" to "Messenger",
    "instagram" to "Instagram",
    "imo" to "imo",
    "sms" to "SMS",
    "call" to "Calls",
    "app_usage" to "App Usage",
    "clipboard_copy" to "Clipboard",
    "download_detected" to "Downloads",
    "account_audit" to "Accounts"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatViewerScreen(
    records: List<ArchiveRecord>,
    onBack: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }

    val filtered = remember(records, searchQuery, selectedFilter) {
        val q = searchQuery.trim().lowercase()
        records.filter { r ->
            val pkg = r.app.lowercase()
            val friendly = NotificationArchiverService.friendlyAppName(r.app).lowercase()
            val matchesCategory = when (selectedFilter) {
                "all" -> true
                "whatsapp" -> pkg.startsWith("com.whatsapp")
                "telegram" -> pkg.contains("telegram") || pkg == "org.thunderdog.challegram" || pkg == "nekox.messenger"
                "messenger" -> pkg == "com.facebook.orca" || pkg == "com.facebook.mlite"
                "instagram" -> pkg.startsWith("com.instagram")
                "imo" -> pkg.startsWith("com.imo.android")
                else -> r.type == selectedFilter
            }
            val matchesQuery = q.isEmpty() ||
                pkg.contains(q) ||
                friendly.contains(q) ||
                r.sender.lowercase().contains(q) ||
                (r.body?.lowercase()?.contains(q) == true) ||
                r.type.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Offline Archive Vault", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${filtered.size} of ${records.size} saved records",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← Back", color = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search sender, app, or message") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ARCHIVE_CATEGORIES.forEach { (filterKey, label) ->
                    FilterChip(
                        selected = selectedFilter == filterKey,
                        onClick = { selectedFilter = filterKey },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (records.isEmpty()) {
                            "No offline records captured yet."
                        } else if (selectedFilter in listOf("text", "whatsapp", "telegram", "messenger", "instagram", "imo")) {
                            "No ${ARCHIVE_CATEGORIES.firstOrNull { it.first == selectedFilter }?.second ?: "chat"} notifications captured yet.\nMake sure Notification Access is ON — new & active notifications will be saved automatically."
                        } else {
                            "No records match your filter."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { record ->
                        ChatBubble(record = record)
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(record: ArchiveRecord) {
    val isIncoming = record.direction == "incoming"
    val backgroundColor = if (isIncoming) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val textColor = if (isIncoming) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    val alignment = if (isIncoming) Alignment.Start else Alignment.End
    val appLabel = NotificationArchiverService.friendlyAppName(record.app)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = backgroundColor,
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "$appLabel • ${record.sender} (${record.direction} · ${record.type})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = record.body ?: "[No Content]",
                    fontSize = 14.sp,
                    color = textColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${record.timestamp.take(19).replace("T", " ")} • ${if (record.syncStatus == "synced") "☁ Synced" else "💾 Local"}",
                    fontSize = 10.sp,
                    color = textColor.copy(alpha = 0.65f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
