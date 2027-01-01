package com.yourname.archiveapp.core.util

import android.accessibilityservice.AccessibilityServiceInfo
import android.Manifest
import android.app.AppOpsManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.yourname.archiveapp.feature.capture.OutgoingChatAccessibilityService
import com.yourname.archiveapp.feature.security.DeviceAdminReceiver

data class PermissionItem(
    val key: String,
    val label: String,
    val detail: String,
    val granted: Boolean,
    val required: Boolean,
    /** true = in-app runtime dialog works (requestPermissions). false = dedicated system screen needed. */
    val inApp: Boolean
)

class PermissionChecker(private val context: Context) {

    fun checkAll(): List<PermissionItem> {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val pkg = context.packageName

        fun opMode(op: String): Boolean {
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(op, android.os.Process.myUid(), pkg)
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(op, android.os.Process.myUid(), pkg)
            }
            return mode == AppOpsManager.MODE_ALLOWED
        }

        fun permGranted(perm: String): Boolean =
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED

        val listenerEnabled = NotificationManagerCompat.getEnabledListenerPackages(context).contains(pkg)
        val accessibilityEnabled = isAccessibilityServiceEnabled()

        return listOf(
            PermissionItem(
                "usage_stats", "Usage Access", "Track app open/close",
                opMode(AppOpsManager.OPSTR_GET_USAGE_STATS), required = true, inApp = false
            ),
            PermissionItem(
                "notification", "Notification Access", "Incoming messages & quick replies",
                listenerEnabled, required = true, inApp = false
            ),
            PermissionItem(
                "accessibility", "Outgoing Chat Access", "Outgoing sent messages in chat apps",
                accessibilityEnabled, required = false, inApp = false
            ),
            PermissionItem(
                "sms", "SMS Access", "Incoming & outgoing SMS",
                permGranted(Manifest.permission.RECEIVE_SMS) || permGranted(Manifest.permission.READ_SMS),
                required = true, inApp = true
            ),
            PermissionItem(
                "call_log", "Call History", "Incoming & outgoing calls",
                permGranted(Manifest.permission.READ_CALL_LOG), required = true, inApp = true
            ),
            PermissionItem(
                "location", "Location", "Panic mode GPS beacon",
                permGranted(Manifest.permission.ACCESS_FINE_LOCATION), required = true, inApp = true
            ),
            PermissionItem(
                "device_admin", "Device Admin", "App hiding / remote wipe",
                dpm.isAdminActive(ComponentName(context, DeviceAdminReceiver::class.java)),
                required = false, inApp = false
            ),
            PermissionItem(
                "post_notifications", "Alerts", "Show Log Hunter notifications",
                Build.VERSION.SDK_INT < 33 || permGranted(Manifest.permission.POST_NOTIFICATIONS),
                required = false, inApp = true
            )
        )
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        if (OutgoingChatAccessibilityService.isConnected) return true
        return try {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
            val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            val targetName = OutgoingChatAccessibilityService::class.java.name
            enabledServices.any {
                val svc = it.resolveInfo?.serviceInfo
                svc?.packageName == context.packageName && svc.name == targetName
            }
        } catch (_: Exception) {
            false
        }
    }

    /** Permissions for one item that can be requested in-app (runtime dialog). */
    fun requestableFor(key: String): List<String> = when (key) {
        "sms" -> listOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS)
        "call_log" -> listOf(Manifest.permission.READ_CALL_LOG)
        "location" -> listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        "post_notifications" ->
            if (Build.VERSION.SDK_INT >= 33) listOf(Manifest.permission.POST_NOTIFICATIONS) else emptyList()
        else -> emptyList()
    }

    /** All in-app requestable permissions that are still missing — for one-click GRANT ALL. */
    fun pendingRequestablePermissions(): List<String> {
        val pending = mutableListOf<String>()
        for (key in listOf("sms", "call_log", "location", "post_notifications")) {
            for (perm in requestableFor(key)) {
                if (ContextCompat.checkSelfPermission(context, perm) != PackageManager.PERMISSION_GRANTED) {
                    if (perm !in pending) pending.add(perm)
                }
            }
        }
        return pending
    }

    /** All in-app items not yet granted, so GRANT ALL can open their dialogs in sequence. */
    fun pendingInAppKeys(): List<String> = checkAll().filter { it.inApp && !it.granted }.map { it.key }

    fun intentFor(key: String): Pair<String, String?> = when (key) {
        "usage_stats" -> Settings.ACTION_USAGE_ACCESS_SETTINGS to null
        "notification" -> Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS to null
        "accessibility" -> Settings.ACTION_ACCESSIBILITY_SETTINGS to null
        "device_admin" -> DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN to null
        else -> Settings.ACTION_APPLICATION_DETAILS_SETTINGS to "package:${context.packageName}"
    }
}
