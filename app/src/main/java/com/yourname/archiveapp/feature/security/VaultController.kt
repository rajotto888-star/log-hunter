package com.yourname.archiveapp.feature.security

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yourname.archiveapp.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private val Context.vaultSettings by preferencesDataStore(name = "vault_settings")

@Singleton
class VaultController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val dataStore get() = context.vaultSettings

    private val KEY_CLOUD_BACKUP = booleanPreferencesKey("cloud_backup_enabled")
    private val KEY_APP_HIDDEN = booleanPreferencesKey("app_icon_hidden")
    private val KEY_NOTIFICATION_LISTENER = booleanPreferencesKey("notification_listener_enabled")
    private val KEY_BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
    private val KEY_PANIC_MODE = booleanPreferencesKey("panic_mode_enabled")
    private val KEY_ACCOUNT_AUDITOR = booleanPreferencesKey("account_auditor_enabled")
    private val KEY_CLIPBOARD_MONITOR = booleanPreferencesKey("clipboard_monitor_enabled")
    private val KEY_APP_USAGE_TRACKER = booleanPreferencesKey("app_usage_tracker_enabled")
    private val KEY_DOWNLOAD_TRACKER = booleanPreferencesKey("download_tracker_enabled")
    private val KEY_CALL_SMS_TRACKER = booleanPreferencesKey("call_sms_tracker_enabled")
    private val KEY_CAPTURE_ALL_NOTIFS = booleanPreferencesKey("capture_all_notifications")
    private val KEY_AUTO_SYNC = booleanPreferencesKey("auto_sync_enabled")
    private val KEY_SYNC_INTERVAL_MIN = intPreferencesKey("sync_interval_minutes")
    private val KEY_STOLEN_MODE = booleanPreferencesKey("stolen_mode_enabled")

    val allSettings: Flow<Map<String, Any>> = dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            mapOf(
                "cloud_backup" to (prefs[KEY_CLOUD_BACKUP] ?: false),
                "app_hidden" to (prefs[KEY_APP_HIDDEN] ?: false),
                "notification_listener" to (prefs[KEY_NOTIFICATION_LISTENER] ?: false),
                "biometric" to (prefs[KEY_BIOMETRIC_ENABLED] ?: true),
                "panic_mode" to (prefs[KEY_PANIC_MODE] ?: true),
                "account_auditor" to (prefs[KEY_ACCOUNT_AUDITOR] ?: true),
                "clipboard_monitor" to (prefs[KEY_CLIPBOARD_MONITOR] ?: false),
                "app_usage_tracker" to (prefs[KEY_APP_USAGE_TRACKER] ?: false),
                "download_tracker" to (prefs[KEY_DOWNLOAD_TRACKER] ?: false),
                "call_sms_tracker" to (prefs[KEY_CALL_SMS_TRACKER] ?: true),
                "capture_all_notifications" to (prefs[KEY_CAPTURE_ALL_NOTIFS] ?: false),
                "auto_sync" to (prefs[KEY_AUTO_SYNC] ?: true),
                "stolen_mode" to (prefs[KEY_STOLEN_MODE] ?: false),
                "device_admin_active" to isDeviceAdminActive()
            )
        }

    private val deviceAdminComponent = ComponentName(context, DeviceAdminReceiver::class.java)
    private val devicePolicyManager: DevicePolicyManager by lazy {
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    }

    fun isDeviceAdminActive(): Boolean = devicePolicyManager.isAdminActive(deviceAdminComponent)

    fun setCloudBackupEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[KEY_CLOUD_BACKUP] = enabled } }
    }

    fun setAppIconHidden(hidden: Boolean) {
        scope.launch { dataStore.edit { it[KEY_APP_HIDDEN] = hidden } }
        if (isDeviceAdminActive()) {
            val packageManager = context.packageManager
            val componentName = ComponentName(context, MainActivity::class.java)
            val newState = if (hidden) PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            else PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            packageManager.setComponentEnabledSetting(componentName, newState, PackageManager.DONT_KILL_APP)
            Log.i("VaultController", "App Icon ${if (hidden) "Hidden" else "Visible"}")
        }
    }

    fun setNotificationListenerEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[KEY_NOTIFICATION_LISTENER] = enabled } }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[KEY_BIOMETRIC_ENABLED] = enabled } }
    }

    fun setPanicModeEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[KEY_PANIC_MODE] = enabled } }
    }

    fun setAccountAuditorEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[KEY_ACCOUNT_AUDITOR] = enabled } }
        if (enabled) AccountAuditor.startMonitoring(context) else AccountAuditor.stopMonitoring(context)
    }

    fun setClipboardMonitorEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[KEY_CLIPBOARD_MONITOR] = enabled } }
    }

    fun setAppUsageTrackerEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[KEY_APP_USAGE_TRACKER] = enabled } }
    }

    fun setDownloadTrackerEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[KEY_DOWNLOAD_TRACKER] = enabled } }
    }

    fun setCallSmsTrackerEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[KEY_CALL_SMS_TRACKER] = enabled } }
    }

    fun setCaptureAllNotifications(enabled: Boolean) {
        scope.launch { dataStore.edit { it[KEY_CAPTURE_ALL_NOTIFS] = enabled } }
        context.getSharedPreferences("security_prefs", Context.MODE_PRIVATE)
            .edit().putBoolean("capture_all_notifications", enabled).apply()
    }

    fun setAutoSyncEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[KEY_AUTO_SYNC] = enabled } }
    }

    fun setStolenMode(enabled: Boolean) {
        scope.launch {
            dataStore.edit { it[KEY_STOLEN_MODE] = enabled }
        }
        // Persist to security_prefs so the static receiver-side gate can read it.
        context.getSharedPreferences("security_prefs", Context.MODE_PRIVATE)
            .edit().putBoolean("stolen_mode", enabled).apply()
        if (enabled && !isDeviceAdminActive()) {
            Log.i(TAG, "Stolen mode enabled but device admin not active")
        }
    }

    fun setSyncIntervalMinutes(minutes: Int) {
        scope.launch { dataStore.edit { it[KEY_SYNC_INTERVAL_MIN] = minutes } }
    }

    suspend fun getSyncIntervalMinutes(): Int =
        dataStore.data.catch { emit(emptyPreferences()) }.first()[KEY_SYNC_INTERVAL_MIN] ?: 15

    fun requestDeviceAdminPermission(activity: android.app.Activity) {
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, deviceAdminComponent)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Required for app hiding, remote wipe, and security policies"
            )
        }
        activity.startActivity(intent)
    }

    fun disableDeviceAdmin() {
        devicePolicyManager.removeActiveAdmin(deviceAdminComponent)
    }

    fun lockDevice() {
        if (isDeviceAdminActive()) devicePolicyManager.lockNow()
    }

    fun wipeDevice() {
        if (isDeviceAdminActive()) devicePolicyManager.wipeData(0)
    }

    fun onDeviceAdminGranted() = onDeviceAdminEnabled(context)

    suspend fun getAllSettings(): Map<String, Any> = allSettings.first()

    companion object {
        private const val TAG = "VaultController"

        /** Theft lock: true when the owner has marked the device as stolen. */
        @JvmStatic
        fun isStolenModeEnabled(context: Context): Boolean =
            context.getSharedPreferences("security_prefs", Context.MODE_PRIVATE)
                .getBoolean("stolen_mode", false)

        /**
         * Theft lock: called from DeviceAdminReceiver.onDisabled when admin is
         * removed while in stolen mode. Re-hides the launcher and re-locks the
         * device so a thief cannot strip the admin and then uninstall/decode.
         */
        @JvmStatic
        fun onDeviceAdminDisabledInStolenMode(context: Context) {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            // Re-lock immediately so the device is not left in a usable state.
            runCatching { dpm.lockNow() }
            // Hide the app icon via package manager so it cannot be found easily.
            val pm = context.packageManager
            val main = ComponentName(context, MainActivity::class.java)
            runCatching {
                pm.setComponentEnabledSetting(
                    main,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
            Log.w(TAG, "Stolen mode: admin removed -> re-locked & app icon hidden")
        }

        @JvmStatic
        fun onDeviceAdminEnabled(context: Context) {
            context.getSharedPreferences("vault_preferences", Context.MODE_PRIVATE)
                .edit().putBoolean("device_admin_active", true).apply()
            Log.i("VaultController", "Device Admin Enabled")
        }

        @JvmStatic
        fun onDeviceAdminDisabled(context: Context) {
            context.getSharedPreferences("vault_preferences", Context.MODE_PRIVATE)
                .edit().putBoolean("device_admin_active", false).apply()
            Log.i("VaultController", "Device Admin Disabled")
        }
    }
}
