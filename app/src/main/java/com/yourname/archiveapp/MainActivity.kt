package com.yourname.archiveapp

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.yourname.archiveapp.core.data.local.ArchiveDao
import com.yourname.archiveapp.core.data.local.StorageManager
import com.yourname.archiveapp.core.service.KeepAliveService
import com.yourname.archiveapp.core.util.PermissionChecker
import com.yourname.archiveapp.core.util.SystemGuard
import com.yourname.archiveapp.feature.capture.CallSmsObserver
import com.yourname.archiveapp.feature.capture.ClipboardTracker
import com.yourname.archiveapp.feature.capture.DownloadTracker
import com.yourname.archiveapp.feature.capture.NotificationArchiverService
import com.yourname.archiveapp.feature.capture.UsageStatsTracker
import com.yourname.archiveapp.feature.capture.UsageStatsWorker
import com.yourname.archiveapp.feature.security.AccountAuditor
import com.yourname.archiveapp.feature.security.VaultController
import com.yourname.archiveapp.feature.sync.CloudSyncService
import com.yourname.archiveapp.feature.sync.SyncWorker
import com.yourname.archiveapp.feature.viewer.ChatViewerScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var archiveDao: ArchiveDao
    @Inject lateinit var vaultController: VaultController
    @Inject lateinit var storageManager: StorageManager
    @Inject lateinit var callSmsObserver: CallSmsObserver
    @Inject lateinit var clipboardTracker: ClipboardTracker
    @Inject lateinit var usageStatsTracker: UsageStatsTracker
    @Inject lateinit var downloadTracker: DownloadTracker
    @Inject lateinit var accountAuditor: AccountAuditor
    @Inject lateinit var cloudSyncService: CloudSyncService

    /**
     * "Sync now": queue the periodic work (so the 15-min heartbeat cadence exists) AND
     * run a one-shot push immediately so the dashboard refresh right after shows fresh data.
     */
    fun syncNow() {
        try {
            val wm = androidx.work.WorkManager.getInstance(this)
            wm.enqueueUniquePeriodicWork(
                SyncWorker.PERIODIC_WORK_NAME,
                androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                SyncWorker.createPeriodicWorkRequest()
            )
            wm.enqueue(androidx.work.OneTimeWorkRequestBuilder<SyncWorker>().build())
        } catch (_: Exception) { }
    }

    private val permissionChecker by lazy { PermissionChecker(this) }

    /** One in-app runtime dialog per batch — replaces Settings navigation for normal/dangerous perms. */
    private val runtimePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { _ ->
            refreshTick++
            SystemGuard.ensureKeepAlive(this)
            startTrackersAccordingToSettings()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SystemGuard.createKeepAliveChannel(this)
        SystemGuard.ensureKeepAlive(this)
        startTrackersAccordingToSettings()
        setContent {
            val darkScheme = darkColorScheme(
                primary = M3Primary,
                background = M3Surface,
                surface = M3SurfaceVariant,
                onBackground = M3OnSurface,
                onSurface = M3OnSurface
            )
            val allRecords by archiveDao.getAllRecords().collectAsState(initial = emptyList())
            var showFullArchive by remember { mutableStateOf(false) }

            MaterialTheme(colorScheme = darkScheme) {
                if (showFullArchive) {
                    BackHandler { showFullArchive = false }
                    ChatViewerScreen(
                        records = allRecords,
                        onBack = { showFullArchive = false }
                    )
                } else {
                    LogHunterDashboard(
                        vaultController = vaultController,
                        recentRecords = allRecords,
                        storageManager = storageManager,
                        cloudSyncService = cloudSyncService,
                        permissionChecker = permissionChecker,
                        onOpenFullArchive = { showFullArchive = true },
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
                        },
                        grantInApp = { perms ->
                            if (perms.isNotEmpty()) runtimePermissionLauncher.launch(perms.toTypedArray())
                        },
                        grantAll = {
                            val pending = permissionChecker.pendingRequestablePermissions()
                            if (pending.isNotEmpty()) runtimePermissionLauncher.launch(pending.toTypedArray())
                            SystemGuard.createKeepAliveChannel(this)
                            SystemGuard.ensureKeepAlive(this)
                        },
                        checkBatteryExempt = { SystemGuard.isBatteryExempt(this) }
                    )
                }
            }
        }
    }

    /** Resume trackers per saved settings; safe to call repeatedly on permission grant or resume. */
    private fun startTrackersAccordingToSettings() {
        lifecycleScope.launch {
            try {
                val s = vaultController.getAllSettings()
                if (s["call_sms_tracker"] != false) callSmsObserver.startMonitoring()
                if (s["clipboard_monitor"] == true) clipboardTracker.startMonitoring()
                if (s["download_tracker"] == true) downloadTracker.startMonitoring()
                if (s["app_usage_tracker"] == true) scheduleUsageStatsWorker()
                if (s["account_auditor"] == true) accountAuditor.startAccountAudit()
            } catch (_: Exception) {
                // never let startup fail the UI
            }
        }
    }

    /**
     * Rolling usage-stats archive (WorkManager, 15-min period) + immediate one-shot scan
     * so "App open/close" capture works even when the app closes.
     */
    fun scheduleUsageStatsWorkerForUi() {
        scheduleUsageStatsWorker(runImmediate = true)
    }

    private fun scheduleUsageStatsWorker(runImmediate: Boolean = false) {
        try {
            val wm = androidx.work.WorkManager.getInstance(this)
            wm.enqueueUniquePeriodicWork(
                UsageStatsWorker.USAGE_WORK_NAME,
                androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                UsageStatsWorker.createPeriodicWorkRequest()
            )
            if (runImmediate) {
                wm.enqueue(androidx.work.OneTimeWorkRequestBuilder<UsageStatsWorker>().build())
            }
        } catch (_: Exception) { }
    }

    companion object {
        @Volatile var refreshTick = 0
    }

    override fun onResume() {
        super.onResume()
        refreshTick++
        startTrackersAccordingToSettings()
        NotificationArchiverService.requestRebindIfEnabled(this)
        try {
            KeepAliveService.ensureStarted(this)
        } catch (_: Exception) { }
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
    recentRecords: List<com.yourname.archiveapp.core.model.ArchiveRecord>,
    storageManager: StorageManager,
    cloudSyncService: CloudSyncService,
    permissionChecker: PermissionChecker,
    onOpenFullArchive: () -> Unit,
    openSettings: (String, String?) -> Unit,
    grantInApp: (List<String>) -> Unit,
    grantAll: () -> Unit,
    checkBatteryExempt: () -> Boolean
) {
    val context = LocalContext.current as MainActivity
    val settings by vaultController.allSettings.collectAsState(initial = emptyMap())

    var permTick by remember { mutableStateOf(0) }
    LaunchedEffect(MainActivity.refreshTick) {
        permTick = MainActivity.refreshTick
    }
    val permissions = remember(permTick) { permissionChecker.checkAll() }
    val grantedCount = permissions.count { it.granted }
    val batteryOk = remember(permTick) { checkBatteryExempt() }
    val keepAliveOk = remember(permTick) { KeepAliveService.isServiceRunning }
    val notifPermGranted = permissions.firstOrNull { it.key == "notification" }?.granted == true
    val a11yGranted = permissions.firstOrNull { it.key == "accessibility" }?.granted == true
    val notifConnected = remember(permTick) { NotificationArchiverService.isConnected }
    val totalStorageBytes = remember(recentRecords.size, permTick) { storageManager.totalSizeBytes() }
    val jsonlFiles = remember(recentRecords.size, permTick) { storageManager.jsonlFileCount() }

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
                    Text("Offline-first personal vault", color = M3OnSurfaceVariant, fontSize = 12.sp)
                }
                Text("$grantedCount/${permissions.size}", color = M3Accent, style = MaterialTheme.typography.titleLarge)
            }
        }

        item {
            SectionCard("Permissions — toggle the switch, one tap grants it in-app") {
                Button(
                    onClick = { grantAll() },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = M3Accent, contentColor = M3Surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("⚡ Grant ALL permissions (1 click)", color = M3Surface, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                permissions.forEach { item ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(item.label, color = M3OnSurface, style = MaterialTheme.typography.bodyLarge)
                            Text(item.detail, color = M3OnSurfaceVariant, fontSize = 11.sp)
                        }
                        if (item.granted) {
                            Text("✅", fontSize = 18.sp)
                        } else {
                            Switch(
                                checked = false,
                                onCheckedChange = { on ->
                                    if (!on) return@Switch
                                    if (item.inApp) {
                                        grantInApp(permissionChecker.requestableFor(item.key))
                                    } else {
                                        val (action, data) = permissionChecker.intentFor(item.key)
                                        openSettings(action, data)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = M3Accent,
                                    checkedThumbColor = M3Surface
                                )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (!notifPermGranted || !a11yGranted) {
                    Text(
                        "Android 13+ tip: if Notification Access or Outgoing Chat Access says 'Restricted setting', open App Info → ⋮ (top right) → Allow restricted settings.",
                        color = M3Warning,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { SystemGuard.openAppDetailsSettings(context) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = M3Surface, contentColor = M3Primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open App Info (Allow Restricted Settings)", fontSize = 12.sp)
                    }
                }
                if (notifPermGranted) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = buildString {
                            append(
                                if (notifConnected) "Incoming chat listener active"
                                else "Notification Access enabled — rebinding listener..."
                            )
                            append(
                                if (a11yGranted) " • Outgoing chat capture active"
                                else " • Enable Outgoing Chat Access above for sent messages"
                            )
                        },
                        color = if (notifConnected && a11yGranted) M3Success else M3Accent,
                        fontSize = 11.sp
                    )
                }
            }
        }

        item {
            SectionCard("Battery & background — run like a system app, low charge drain") {
                PermissionSwitchRow(
                    label = "Never kill in background (battery exemption)",
                    detail = if (batteryOk) "Unrestricted — background capture protected" else "Tap to allow unrestricted battery usage",
                    enabled = batteryOk,
                    allowRetap = true
                ) {
                    SystemGuard.requestBatteryExemption(context)
                }
                PermissionSwitchRow(
                    label = "OEM auto-start whitelist (Xiaomi/Huawei/OPPO/vivo/Samsung)",
                    detail = "Tap to open manufacturer background/auto-start settings",
                    enabled = false,
                    allowRetap = true
                ) {
                    SystemGuard.requestOemBackgroundWhitelist(context)
                }
                PermissionSwitchRow(
                    label = "Keep-alive service (silent, minimal)",
                    detail = if (keepAliveOk) "Running in background" else "Tap to start background keep-alive",
                    enabled = keepAliveOk,
                    allowRetap = true
                ) {
                    SystemGuard.createKeepAliveChannel(context)
                    KeepAliveService.ensureStarted(context)
                    MainActivity.refreshTick++
                }
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = { SystemGuard.openAppDetailsSettings(context) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = M3Surface, contentColor = M3Accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open App Battery & Background Settings", fontSize = 12.sp)
                }
            }
        }

        item {
            SectionCard("What is being collected offline — toggle directly") {
                val toggles: List<Triple<String, String, (Boolean) -> Unit>> = listOf(
                    Triple("call_sms_tracker", "Calls & SMS logs") { on ->
                        vaultController.setCallSmsTrackerEnabled(on)
                        if (on) context.callSmsObserver.startMonitoring()
                        else context.callSmsObserver.stopMonitoring()
                    },
                    Triple("capture_all_notifications", "All app notifications (not just chat apps)") { on ->
                        vaultController.setCaptureAllNotifications(on)
                    },
                    Triple("clipboard_monitor", "Clipboard copies") { on ->
                        vaultController.setClipboardMonitorEnabled(on)
                        if (on) context.clipboardTracker.startMonitoring()
                        else context.clipboardTracker.stopMonitoring()
                    },
                    Triple("download_tracker", "File downloads") { on ->
                        vaultController.setDownloadTrackerEnabled(on)
                        if (on) context.downloadTracker.startMonitoring()
                        else context.downloadTracker.stopMonitoring()
                    },
                    Triple("app_usage_tracker", "App open/close") { on ->
                        vaultController.setAppUsageTrackerEnabled(on)
                        if (on) context.scheduleUsageStatsWorkerForUi()
                    },
                    Triple("account_auditor", "Account changes") { on ->
                        vaultController.setAccountAuditorEnabled(on)
                        if (on) context.accountAuditor.startAccountAudit()
                        else context.accountAuditor.stopAccountAudit()
                    }
                )
                toggles.forEach { (key, label, onToggle) ->
                    val defaultVal = key == "call_sms_tracker" || key == "account_auditor"
                    val checked = (settings[key] as? Boolean) ?: defaultVal
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = M3OnSurface, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = checked,
                            onCheckedChange = onToggle,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = M3Accent,
                                checkedThumbColor = M3Surface
                            )
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Notifications + SMS + calls: auto-saved to local Room DB + JSONL files once permissions are granted.",
                    color = M3OnSurfaceVariant, fontSize = 11.sp
                )
            }
        }

        item {
            SectionCard("Theft lock — keep the app alive even if the device is stolen") {
                val adminActive = settings["device_admin_active"] == true
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("Stolen mode", color = M3OnSurface, fontSize = 14.sp)
                        Text(
                            "PIN-gates admin removal, re-locks & re-hides the app if admin is stripped",
                            color = M3OnSurfaceVariant, fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = settings["stolen_mode"] == true,
                        onCheckedChange = { vaultController.setStolenMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = M3Warning,
                            checkedThumbColor = M3Surface
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (adminActive) vaultController.lockDevice()
                            else context.vaultController.requestDeviceAdminPermission(context)
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = M3Accent,
                            contentColor = M3Surface
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (adminActive) "🔒 Lock now" else "Enable device admin")
                    }
                    Button(
                        onClick = {
                            val hidden = settings["app_hidden"] == true
                            vaultController.setAppIconHidden(!hidden)
                        },
                        shape = RoundedCornerShape(10.dp),
                        enabled = adminActive,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = M3Warning,
                            contentColor = M3Surface
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (settings["app_hidden"] == true) "Show icon" else "Hide icon")
                    }
                }
                if (!adminActive) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Honest limit: a normal app can't survive a factory reset. Enable device admin + keep cloud sync ON so a wipe still leaves your archive in the cloud; remote SMS wipe is the last-resort lever.",
                        color = M3Warning, fontSize = 10.sp
                    )
                }
            }
        }

        item {
            SectionCard("Where your data is stored (offline)") {
                Text("Private vault folder (JSONL logs):", color = M3OnSurfaceVariant, fontSize = 11.sp)
                Text(storageManager.userVisiblePath(), color = M3OnSurface, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text("Local SQLite database:", color = M3OnSurfaceVariant, fontSize = 11.sp)
                Text(storageManager.dbPath(), color = M3OnSurface, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Daily JSONL files", color = M3OnSurfaceVariant, fontSize = 13.sp)
                    Text("$jsonlFiles files", color = M3OnSurface, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total size on device", color = M3OnSurfaceVariant, fontSize = 13.sp)
                    Text(formatBytes(totalStorageBytes), color = M3Accent, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            CloudSyncCard(cloudSyncService, { context.syncNow() })
        }

        item {
            SectionCard("Recent offline archive — ${recentRecords.size} records") {
                Button(
                    onClick = onOpenFullArchive,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = M3Primary, contentColor = M3Surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📂 Open Full Archive (${recentRecords.size})", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                if (recentRecords.isEmpty()) {
                    Text("No records yet. Grant permissions above to start capturing.", color = M3OnSurfaceVariant, fontSize = 13.sp)
                } else {
                    recentRecords.take(15).forEach { r ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Column(Modifier.weight(1f)) {
                                val appLabel = NotificationArchiverService.friendlyAppName(r.app)
                                Text("$appLabel · ${r.sender} (${r.direction} · ${r.type})", color = M3OnSurface, fontSize = 12.sp)
                                Text((r.body ?: "").take(60), color = M3OnSurfaceVariant, fontSize = 10.sp)
                            }
                            Text(
                                if (r.syncStatus == "synced") "☁" else "💾",
                                color = if (r.syncStatus == "synced") M3Success else M3Accent
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Multi-device cloud tracker: owner's self-hosted endpoint + tokens, a "Sync now" push
 * (records + a heartbeat so the owner can tell whether this device was used), and the
 * registered-device list with last-seen / last-active. Nothing is hardcoded — when no
 * endpoint is configured the whole card is an honest no-op and records stay local.
 */
@Composable
fun CloudSyncCard(cloudSync: CloudSyncService, onSyncNow: () -> Unit) {
    val scope = rememberCoroutineScope()
    var baseUrlText by remember { mutableStateOf(cloudSync.baseUrl()) }
    var writeTokenText by remember { mutableStateOf("") }
    var readTokenText by remember { mutableStateOf("") }
    var saveMsg by remember { mutableStateOf("") }
    var devices by remember { mutableStateOf<List<CloudSyncService.DeviceStatus>>(emptyList()) }
    var lastRefresh by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val configured = cloudSync.isConfigured()

    SectionCard(if (configured) "Cloud sync & devices — configured" else "Cloud sync (optional — offline mode active)") {
        if (configured) {
            Text("Endpoint: ${cloudSync.baseUrl()}", color = M3Accent, fontSize = 12.sp)
        } else {
            Text(
                "No backend configured — records stay safely saved on this device. You can add your server later.",
                color = M3OnSurfaceVariant, fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = baseUrlText,
            onValueChange = { baseUrlText = it },
            label = { Text("Base URL, e.g. https://sync.example.com") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = writeTokenText,
            onValueChange = { writeTokenText = it },
            label = { Text("Write token (X-Write-Token)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = readTokenText,
            onValueChange = { readTokenText = it },
            label = { Text("Read token (X-Read-Token)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (saveMsg.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(saveMsg, color = M3Success, fontSize = 11.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val cleaned = cloudSync.saveCloudConfig(baseUrlText, writeTokenText, readTokenText)
                    saveMsg = "Saved — syncing to $cleaned"
                },
                enabled = baseUrlText.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = M3Accent, contentColor = M3Surface),
                modifier = Modifier.weight(1f)
            ) {
                Text("Save config")
            }
            Button(
                onClick = {
                    onSyncNow()
                    saveMsg = "Sync queued — heartbeat will upload shortly"
                },
                enabled = configured,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = M3Primary, contentColor = M3Surface),
                modifier = Modifier.weight(1f)
            ) {
                Text("⚡ Sync now")
            }
            Button(
                onClick = {
                    scope.launch {
                        busy = true
                        devices = withContext(Dispatchers.IO) { cloudSync.fetchDevices() }
                        lastRefresh = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                            .format(java.util.Date())
                        busy = false
                    }
                },
                enabled = configured && !busy,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = M3SurfaceVariant, contentColor = M3OnSurface),
                modifier = Modifier.weight(1f)
            ) {
                Text(if (busy) "…" else "⟳ Devices")
            }
        }

        Spacer(Modifier.height(10.dp))
        if (configured && lastRefresh != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Devices (last check $lastRefresh)", color = M3OnSurfaceVariant, fontSize = 11.sp)
            }
            devices.forEach { d ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("${d.name} · ${d.model}", color = M3OnSurface, fontSize = 13.sp)
                        Text(
                            "seen ${relativeTime(d.lastSeenMs)} · active ${relativeTime(d.lastActiveMs)} · " +
                                "${d.pendingCount} pending · battery ${if (d.battery >= 0) "${d.battery}%" else "?"}",
                            color = M3OnSurfaceVariant, fontSize = 11.sp
                        )
                    }
                    Text(if (d.lastActiveMs > System.currentTimeMillis() - 15 * 60_000) "🟢" else "⚪", fontSize = 14.sp)
                }
            }
            if (devices.isEmpty()) {
                Text("No devices reported yet (or the read endpoint failed).", color = M3Warning, fontSize = 11.sp)
            }
        }
    }
}

private fun relativeTime(ms: Long): String {
    if (ms <= 0) return "never"
    val diff = System.currentTimeMillis() - ms
    return when {
        diff < 60_000 -> "just now"
        diff < 3_600_000 -> "${diff / 60_000} min ago"
        diff < 86_400_000 -> "${diff / 3_600_000} h ago"
        else -> "${diff / 86_400_000} d ago"
    }
}

@Composable
fun PermissionSwitchRow(
    label: String,
    detail: String,
    enabled: Boolean,
    allowRetap: Boolean = false,
    onEnable: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, color = M3OnSurface, fontSize = 14.sp)
            Text(detail, color = M3OnSurfaceVariant, fontSize = 11.sp)
        }
        Switch(
            checked = enabled,
            onCheckedChange = { on -> if (on || allowRetap) onEnable() },
            colors = SwitchDefaults.colors(checkedTrackColor = M3Accent, checkedThumbColor = M3Surface)
        )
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
