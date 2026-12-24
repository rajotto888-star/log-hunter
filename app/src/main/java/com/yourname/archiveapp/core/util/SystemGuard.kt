package com.yourname.archiveapp.core.util

import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import com.yourname.archiveapp.core.service.KeepAliveService

/**
 * Background resilience: keeps Log Hunter alive like a system app while staying battery-light.
 * All OEM hooks are best-effort — silently no-op on unsupported devices, never crash.
 */
object SystemGuard {

    private const val TAG = "SystemGuard"

    /** Native battery-optimization exemption dialog (one tap, not the settings screen). */
    fun requestBatteryExemption(activity: Activity) {
        try {
            if (Build.VERSION.SDK_INT < 26) return
            val pm = activity.getSystemService(Context.POWER_SERVICE) as PowerManager
            if (pm.isIgnoringBatteryOptimizations(activity.packageName)) return
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                .setData(Uri.parse("package:${activity.packageName}"))
            if (intent.resolveActivity(activity.packageManager) != null) {
                activity.startActivity(intent)
            } else {
                // Fallback: app battery-settings screen (rare)
                activity.startActivity(
                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Battery exemption request failed (device specific)", e)
        }
    }

    fun isBatteryExempt(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT < 26) true
            else (context.getSystemService(Context.POWER_SERVICE) as PowerManager)
                .isIgnoringBatteryOptimizations(context.packageName)
        } catch (e: Exception) {
            false
        }
    }

    /**
     * OEM auto-start / battery-whitelist intents. Each is resolved before launch so
     * unsupported devices skip it silently. This is what prevents MIUI/EMUI/ColorOS
     * background killers from treating the app as a normal app.
     */
    fun requestOemBackgroundWhitelist(context: Context) {
        val intents = buildOemIntents(context)
        for (intent in intents) {
            try {
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                    Log.i(TAG, "OEM whitelist intent launched: ${intent.component?.className}")
                    return // one screen per session
                }
            } catch (e: Exception) {
                Log.d(TAG, "OEM intent not available: ${intent.toString()}")
            }
        }
        // No OEM autostart screen found — pure AOSP: nothing to do.
    }

    private fun buildOemIntents(context: Context): List<Intent> {
        val pm = context.packageManager
        fun installed(pkg: String): Boolean = try {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(pkg, 0) != null
        } catch (e: Exception) {
            false
        }
        fun has(vararg candidates: String) = candidates.any { installed(it) }
        val intents = mutableListOf<Intent>()

        // Xiaomi / MIUI
        if (has("com.miui.securitycenter")) {
            intents += Intent().setComponent(
                ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")
            )
        }
        // Huawei / EMUI
        if (has("com.huawei.systemmanager")) {
            intents += Intent("com.huawei.systemmanager.intent.action.AUTOSTART_MANAGEMENT_ACTIVITY")
                .setComponent(
                    ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.startup.StartupView")
                )
        }
        // OPPO / ColorOS
        if (has("com.oppo.safe", "com.coloros.safe")) {
            val pkg = if (installed("com.coloros.safe")) "com.coloros.safe" else "com.oppo.safe"
            intents += Intent("$pkg.permission.AUTO_START").setPackage(pkg)
        }
        // vivo
        if (has("com.vivo.permissionmanager")) {
            intents += Intent().setComponent(
                ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")
            )
        }
        // Samsung
        if (has("com.samsung.android.smui", "com.samsung.android.sm_home")) {
            intents += Intent("com.samsung.android.smui.battery.BATTERY_CARE_ACTIVITY")
                .setPackage("com.samsung.android.smui")
        }
        return intents
    }

    /** Start the low-cost keep-alive foreground service (silent, minimal importance). */
    fun ensureKeepAlive(context: Context) {
        try {
            val intent = Intent(context, KeepAliveService::class.java)
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Keep-alive start failed", e)
        }
    }

    fun createKeepAliveChannel(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(
                    KeepAliveService.CHANNEL_ID,
                    "Log Hunter background",
                    NotificationManager.IMPORTANCE_MIN // silent, no badge noise, low cost
                ).apply {
                    setShowBadge(false)
                    description = "Keeps Log Hunter capture running in the background"
                }
            )
        } catch (e: Exception) {
            Log.w(TAG, "Channel creation failed", e)
        }
    }
}
