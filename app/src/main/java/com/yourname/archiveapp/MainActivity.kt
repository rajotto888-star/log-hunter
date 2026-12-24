package com.yourname.archiveapp

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourname.archiveapp.core.data.local.ArchiveDao
import com.yourname.archiveapp.core.data.local.StorageManager
import com.yourname.archiveapp.core.util.PermissionChecker
import com.yourname.archiveapp.feature.capture.ClipboardTracker
import com.yourname.archiveapp.feature.capture.DownloadTracker
import com.yourname.archiveapp.feature.capture.UsageStatsTracker
import com.yourname.archiveapp.feature.security.AccountAuditor
import com.yourname.archiveapp.feature.security.VaultController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var archiveDao: ArchiveDao
    @Inject lateinit var vaultController: VaultController
    @Inject lateinit var storageManager: StorageManager
    @Inject lateinit var clipboardTracker: ClipboardTracker
    @Inject lateinit var usageStatsTracker: UsageStatsTracker
    @Inject lateinit var downloadTracker: DownloadTracker

    private val permissionChecker by lazy { PermissionChecker(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startTrackersAccordingToSettings()
        setContent {
            LogHunterDashboard(
                vaultController = vaultController,
                dao = archiveDao,
                storageManager = storageManager,
                permissionChecker = permissionChecker,
                openSettings = { action, data ->
                    val intent = if (data == null) {
                        if (action == DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN) {
                            Intent(action).putExtra(
                                DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                                ComponentName(this, com.yourname.archiveapp.feature.security.DeviceAdminReceiver::class.java)
                            )
                        } else Intent(action)
                    } else Intent(action, Uri.parse(data))
                    try {
                        startActivity(intent)
                    } catch (_: Exception) {
                        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
                    }
                }
            )
        }
    }

    /** Clipboard / Usage / Download trackers start in-app, no settings visit needed. */
    private fun startTrackersAccordingToSettings() {
        lifecycleScope.launch {
            val s = vaultController.getAllSettings()
            if (s["clipboard_monitor"] == true) clipboardTracker.startMonitoring()
            if (s["download_tracker"] == true) downloadTracker.startMonitoring()
            if (s["app_usage_tracker"] == true) {
                usageStatsTracker.trackAppUsage(System.currentTimeMillis() - 3_600_000L, System.currentTimeMillis())
            }
            if (s["account_auditor"] == true) AccountAuditor.startMonitoring(this@MainActivity)
        }
    }

    companion object {
        @Volatile var refreshTick = 0
    }

    override fun onResume() {
        super.onResume()
        refreshTick++
    }
}

val M3Surface = Color(0xFF1C1B1F)
val M3SurfaceVariant = Color(0xFF2B292D)
val M3OnSurface = Color(0xFFE6E0E9)
val M3OnSurfaceVariant = Color(0xFFCAC4D0)
val M3Primary = Color(0xFFD0BCFF)
val M3Accent = Color(0xFF00C5B4)
val M3Success = Color(0xFF7DD97D)
val M3Warning = Color(0xFFFFD79E)

@Composable
fun LogHunterDashboard(
    vaultController: VaultController,
    dao: ArchiveDao,
    storageManager: StorageManager,
    permissionChecker: PermissionChecker,
    openSettings: (String, String?) -> Unit
) {
    val context = LocalContext.current as MainActivity
    val settings by vaultController.allSettings.collectAsState(initial = emptyMap())
    val recentRecords by dao.getAllRecords().collectAsState(initial = emptyList())

    var permTick by remember { mutableStateOf(0) }
    LaunchedEffect(MainActivity.refreshTick) {
        permTick = MainActivity.refreshTick
    }
    val permissions = remember(permTick) { permissionChecker.checkAll() }
    val grantedCount = permissions.count { it.granted }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = M3Primary,
            background = M3Surface,
            surface = M3SurfaceVariant,
            onBackground = M3OnSurface,
            onSurface = M3OnSurface
        )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(M3Surface).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(
                            "Log Hunter",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = M3OnSurface
                        )
                        Text("Personal security vault", color = M3OnSurfaceVariant, fontSize = 12.sp)
                    }
                    Text("$grantedCount/${permissions.size}", color = M3Accent, style = MaterialTheme.typography.titleLarge)
                }
            }

            item {
                SectionCard("Permissions — tap GRANT, it opens the exact screen") {
                    permissions.forEach { item ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.label, color = M3OnSurface, style = MaterialTheme.typography.bodyLarge)
                                Text(item.detail, color = M3OnSurfaceVariant, fontSize = 11.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (item.granted) "✅" else "❌", fontSize = 18.sp)
                                if (!item.granted) {
                                    TextButton(onClick = {
                                        val (action, data) = permissionChecker.intentFor(item.key)
                                        openSettings(action, data)
                                    }) { Text("GRANT", color = M3Primary, fontSize = 12.sp) }
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionCard("What is being collected — toggle directly") {
                    data class ToggleEntry(val label: String, val action: (Boolean) -> Unit)
                    val toggles = mapOf(
                        "clipboard_monitor" to ToggleEntry("Clipboard copies") {
                            vaultController.setClipboardMonitorEnabled(it)
                            if (it) context.clipboardTracker.startMonitoring()
                            else context.clipboardTracker.stopMonitoring()
                        },
                        "download_tracker" to ToggleEntry("File downloads") {
                            vaultController.setDownloadTrackerEnabled(it)
                            if (it) context.downloadTracker.startMonitoring()
                            else context.downloadTracker.stopMonitoring()
                        },
                        "app_usage_tracker" to ToggleEntry("App open/close") {
                            vaultController.setAppUsageTrackerEnabled(it)
                        },
                        "account_auditor" to ToggleEntry("Account changes") {
                            vaultController.setAccountAuditorEnabled(it)
                        }
                    )
                    toggles.forEach { (key, entry) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(entry.label, color = M3OnSurface, fontSize = 14.sp)
                            Switch(
                                checked = settings[key] == true,
                                onCheckedChange = { entry.action(it) },
                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                    checkedTrackColor = M3Accent,
                                    checkedThumbColor = M3Surface
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Notifications + SMS + calls: auto-captured after granting permissions above",
                        color = M3OnSurfaceVariant, fontSize = 11.sp
                    )
                }
            }

            item {
                SectionCard("Where your data is stored") {
                    Text("Hidden app folder (not visible in file managers / gallery):", color = M3OnSurfaceVariant, fontSize = 11.sp)
                    Text(storageManager.userVisiblePath(), color = M3OnSurface, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Size on device", color = M3OnSurfaceVariant, fontSize = 13.sp)
                        Text(formatBytes(storageManager.totalSizeBytes()), color = M3Accent, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                SectionCard("Recent archive — ${recentRecords.size} records") {
                    if (recentRecords.isEmpty()) {
                        Text("No records yet. Grant permissions above to start capturing.", color = M3OnSurfaceVariant, fontSize = 13.sp)
                    } else {
                        recentRecords.take(15).forEach { r ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                Column(Modifier.weight(1f)) {
                                    Text("${r.app} · ${r.type}", color = M3OnSurface, fontSize = 12.sp)
                                    Text((r.body ?: "").take(60), color = M3OnSurfaceVariant, fontSize = 10.sp)
                                }
                                Text(
                                    if (r.syncStatus == "synced") "☁" else "🔒",
                                    color = if (r.syncStatus == "synced") M3Success else M3Warning
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = M3SurfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                color = M3Primary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
}
