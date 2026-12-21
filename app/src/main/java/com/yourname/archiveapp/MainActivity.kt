package com.yourname.archiveapp

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yourname.archiveapp.core.data.local.ArchiveDao
import com.yourname.archiveapp.feature.security.VaultController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var archiveDao: ArchiveDao
    @Inject lateinit var vaultController: VaultController

    private companion object {
        const val REQ_DEVICE_ADMIN = 103
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LogHunterRoot(
                    vaultController = vaultController,
                    dao = archiveDao,
                    launchSettings = { intent -> startActivityForResult(intent, 0) }
                )
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        super.onActivityResult(requestCode, resultCode, resultData)
        if (requestCode == REQ_DEVICE_ADMIN && resultCode == RESULT_OK) {
            vaultController.onDeviceAdminGranted()
        }
    }

    fun requestDeviceAdmin() {
        val component = android.content.ComponentName(this, com.yourname.archiveapp.feature.security.DeviceAdminReceiver::class.java)
        startActivity(
            Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                .putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN, component)
        )
    }

    fun requestPermissionScreen(action: String, data: String? = null) {
        val intent = if (data == null) Intent(action)
        else Intent(action, Uri.parse(data))
        try {
            startActivity(intent)
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }
    }
}

@Composable
fun LogHunterRoot(
    vaultController: VaultController,
    dao: ArchiveDao,
    launchSettings: (Intent) -> Unit
) {
    val settings by vaultController.allSettings.collectAsState(initial = emptyMap())
    val recentRecords by dao.getAllRecords().collectAsState(initial = emptyList())
    val host = androidx.compose.ui.platform.LocalContext.current as MainActivity

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Log Hunter", style = MaterialTheme.typography.headlineMedium) }

        item {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Setup Wizard — tap to grant", style = MaterialTheme.typography.titleMedium)
                    SettingsRow("Usage Stats") { host.requestPermissionScreen(Settings.ACTION_USAGE_ACCESS_SETTINGS) }
                    SettingsRow("Notification Access") { host.requestPermissionScreen(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS) }
                    SettingsRow("Device Admin") {
                        if (vaultController.isDeviceAdminActive()) host.requestDeviceAdmin()
                    }
                    SettingsRow("Display over Apps") { host.requestPermissionScreen(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${host.packageName}") }
                    SettingsRow("All Files Access") { host.requestPermissionScreen(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, "package:${host.packageName}") }
                }
            }
        }

        item {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Security Toggles", style = MaterialTheme.typography.titleMedium)
                    ToggleRow("Cloud Backup", settings["cloud_backup"] as? Boolean ?: false) { vaultController.setCloudBackupEnabled(it) }
                    ToggleRow("Biometric Lock", settings["biometric"] as? Boolean ?: true) { vaultController.setBiometricEnabled(it) }
                    ToggleRow("Panic Mode", settings["panic_mode"] as? Boolean ?: true) { vaultController.setPanicModeEnabled(it) }
                    ToggleRow("Account Auditor", settings["account_auditor"] as? Boolean ?: true) { vaultController.setAccountAuditorEnabled(it) }
                    ToggleRow("Auto Sync", settings["auto_sync"] as? Boolean ?: true) { vaultController.setAutoSyncEnabled(it) }
                    ToggleRow("Hide App Icon", settings["app_hidden"] as? Boolean ?: false) { vaultController.setAppIconHidden(it) }
                }
            }
        }

        item { Text("Recent Records", style = MaterialTheme.typography.titleLarge) }
        items(recentRecords.take(50)) { record ->
            Card {
                Column(Modifier.padding(12.dp)) {
                    Text("${record.app} — ${record.direction} (${record.type})", style = MaterialTheme.typography.titleSmall)
                    Text((record.body ?: "").take(200), style = MaterialTheme.typography.bodySmall)
                    Text("${record.timestamp} • ${record.syncStatus}", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun SettingsRow(label: String, onGrant: () -> Unit) {
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        TextButton(onClick = onGrant) { Text("Grant") }
    }
}

@Composable
fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
