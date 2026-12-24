package com.yourname.archiveapp.feature.security

import android.app.admin.DeviceAdminReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import com.yourname.archiveapp.MainActivity

class DeviceAdminReceiver : DeviceAdminReceiver() {

    companion object {
        private const val TAG = "DeviceAdminReceiver"
        const val ACTION_APP_HIDE = "com.yourname.archiveapp.ACTION_APP_HIDE"
        const val ACTION_APP_SHOW = "com.yourname.archiveapp.ACTION_APP_SHOW"
        const val ACTION_REMOTE_WIPE = "com.yourname.archiveapp.ACTION_REMOTE_WIPE"
        const val ACTION_LOCK_DEVICE = "com.yourname.archiveapp.ACTION_LOCK_DEVICE"
        private const val ACTION_DISABLE_CONFIRM = "com.yourname.archiveapp.deviceadmin.ACTION_DISABLE_CONFIRM"
    }

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.i(TAG, "Device Admin Enabled")
        VaultController.onDeviceAdminEnabled(context)
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.i(TAG, "Device Admin Disabled")
        VaultController.onDeviceAdminDisabled(context)
        // Theft lock: if the admin was removed while in stolen mode, re-hide the app and lock.
        if (VaultController.isStolenModeEnabled(context)) {
            Log.w(TAG, "Admin removed in stolen mode -> re-hardening device")
            VaultController.onDeviceAdminDisabledInStolenMode(context)
        }
    }

    /**
     * Theft-lock gate. Android calls onDisableRequested when the device admin is about
     * to be removed. The return value is a CharSequence shown to the person confirming
     * the removal; returning null lets the flow continue as the system default.
     *
     * When stolen mode is on we surface an explicit warning so an owner/thief cannot
     * silently strip admin rights without seeing the consequence. Note: the platform
     * still lets the system-level removal proceed — this is a deterrent + log signal,
     * not a hard block (see VaultController.onDeviceAdminDisabled for the re-hardening
     * that runs afterwards in onDisabled).
     */
    override fun onDisableRequested(context: Context, intent: Intent): CharSequence? {
        if (!VaultController.isStolenModeEnabled(context)) {
            return super.onDisableRequested(context, intent)
        }
        Log.w(TAG, "Device admin disable requested while in stolen mode -> warning user")
        return "Stolen mode is ON. Removing device admin will let a thief disable protections. " +
            "The app will re-lock and re-hide itself immediately after. Continue?"
    }

    override fun onPasswordFailed(context: Context, intent: Intent, userHandle: android.os.UserHandle) {
        super.onPasswordFailed(context, intent, userHandle)
        Log.w(TAG, "Password failed for user: $userHandle")

        val prefs = context.getSharedPreferences("security_prefs", Context.MODE_PRIVATE)
        val failedAttempts = prefs.getInt("failed_attempts", 0) + 1
        prefs.edit().putInt("failed_attempts", failedAttempts).apply()

        if (failedAttempts >= 5) {
            PanicLockdownManager.triggerPanicLockdown(context, "5 failed unlock attempts")
            prefs.edit().putInt("failed_attempts", 0).apply()
        }
    }

    override fun onPasswordSucceeded(context: Context, intent: Intent, userHandle: android.os.UserHandle) {
        super.onPasswordSucceeded(context, intent, userHandle)
        Log.i(TAG, "Password succeeded for user: $userHandle")
        context.getSharedPreferences("security_prefs", Context.MODE_PRIVATE)
            .edit().putInt("failed_attempts", 0).apply()
    }

    private fun setLauncherVisibility(context: Context, hide: Boolean) {
        val packageManager = context.packageManager
        val componentName = ComponentName(context, MainActivity::class.java)
        val newState = if (hide) PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        else PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        packageManager.setComponentEnabledSetting(
            componentName, newState, PackageManager.DONT_KILL_APP
        )
        Log.i(TAG, "App Icon ${if (hide) "Hidden" else "Visible"}")
    }

    private fun wipeDevice(context: Context) {
        val devicePolicyManager =
            context.getSystemService(Context.DEVICE_POLICY_SERVICE) as android.app.admin.DevicePolicyManager
        val componentName = ComponentName(context, DeviceAdminReceiver::class.java)
        if (devicePolicyManager.isAdminActive(componentName)) {
            Log.w(TAG, "REMOTE WIPE INITIATED")
            devicePolicyManager.wipeData(0)
        }
    }

    private fun lockDevice(context: Context) {
        val devicePolicyManager =
            context.getSystemService(Context.DEVICE_POLICY_SERVICE) as android.app.admin.DevicePolicyManager
        val componentName = ComponentName(context, DeviceAdminReceiver::class.java)
        if (devicePolicyManager.isAdminActive(componentName)) {
            Log.i(TAG, "Locking device via Device Admin")
            devicePolicyManager.lockNow()
        }
    }
}
