package com.yourname.archiveapp.core.util

import android.Manifest
import android.app.AppOpsManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.yourname.archiveapp.feature.security.DeviceAdminReceiver

data class PermissionItem(
    val key: String,
    val label: String,
    val detail: String,
    val granted: Boolean,
    val required: Boolean
)

class PermissionChecker(private val context: Context) {

    fun checkAll(): List<PermissionItem> {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val pkg = context.packageName

        fun opMode(op: String): Boolean {
            val mode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(op, android.os.Process.myUid(), pkg)
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(op, android.os.Process.myUid(), pkg)
            }
            return mode == AppOpsManager.MODE_ALLOWED
        }

        fun permGranted(perm: String): Boolean =
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED

        return listOf(
            PermissionItem(
                "usage_stats", "Usage Access", "Track app open/close",
                opMode(AppOpsManager.OPSTR_GET_USAGE_STATS), required = true
            ),
            PermissionItem(
                "notification", "Notification Access", "Capture messages from apps",
                opMode("android:get_usage_stats"), required = true // approximate for listener
            ),
            PermissionItem(
                "sms", "SMS Access", "Archive SMS",
                permGranted(Manifest.permission.RECEIVE_SMS), required = true
            ),
            PermissionItem(
                "call_log", "Call History", "Archive call log",
                permGranted(Manifest.permission.READ_CALL_LOG), required = true
            ),
            PermissionItem(
                "location", "Location", "Panic mode GPS beacon",
                permGranted(Manifest.permission.ACCESS_FINE_LOCATION), required = true
            ),
            PermissionItem(
                "device_admin", "Device Admin", "App hiding / remote wipe",
                dpm.isAdminActive(ComponentName(context, DeviceAdminReceiver::class.java)),
                required = false
            ),
            PermissionItem(
                "post_notifications", "Alerts", "Show Log Hunter notifications",
                android.os.Build.VERSION.SDK_INT < 33 || permGranted(Manifest.permission.POST_NOTIFICATIONS),
                required = false
            )
        )
    }

    fun intentFor(key: String): Pair<String, String?> = when (key) {
        "usage_stats" -> Settings.ACTION_USAGE_ACCESS_SETTINGS to null
        "notification" -> Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS to null
        "device_admin" -> DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN to null
        else -> Settings.ACTION_APPLICATION_DETAILS_SETTINGS to "package:${context.packageName}"
    }
}
