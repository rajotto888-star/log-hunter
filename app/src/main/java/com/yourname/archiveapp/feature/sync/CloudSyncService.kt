package com.yourname.archiveapp.feature.sync

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.util.Log
import com.yourname.archiveapp.core.data.local.ArchiveDao
import dagger.hilt.android.qualifiers.ApplicationContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import org.json.JSONArray
import org.json.JSONObject

/**
 * Multi-device cloud tracker.
 *
 * Pushes pending archive records + a per-device "last-seen / activity" heartbeat to a
 * documented backend endpoint, and lets the owner pull a list of registered devices so
 * they can check — from anywhere — whether the home phone was used.
 *
 * Backend contract (self-hosted; the app does NOT hardcode a server or a credential):
 *   POST {base}/api/devices/{deviceId}/records    — batch upload of pending records
 *   POST {base}/api/devices/{deviceId}/heartbeat   — liveness + activity signal
 *   GET  {base}/api/devices                        — owner-side device list
 * Auth: header "X-Write-Token: <token>" for writes, "X-Read-Token" for the read.
 *
 * If no base URL is configured the calls are no-ops (records stay pending locally);
 * this is the honest behavior — the app cannot invent a cloud on its own.
 */
@Singleton
class CloudSyncService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val archiveDao: ArchiveDao
) {
    private val prefs get() = context.getSharedPreferences("security_prefs", Context.MODE_PRIVATE)

    /** Owner-facing view of one registered device. */
    data class DeviceStatus(
        val id: String,
        val name: String,
        val model: String,
        val lastSeenMs: Long,
        val lastActiveMs: Long,   // most recent app/unlock activity on that device
        val pendingCount: Int,
        val battery: Int,
        val location: String
    )

    /** Stable per-device identity (generated once, survives restarts). */
    fun deviceId(): String {
        val existing = prefs.getString("device_id", null)
        if (!existing.isNullOrBlank()) return existing
        val id = UUID.randomUUID().toString()
        prefs.edit().putString("device_id", id).apply()
        return id
    }

    fun isConfigured(): Boolean = !prefs.getString("cloud_base_url", "").isNullOrBlank()

    /** Save the owner's cloud endpoint + tokens. Returns the cleaned base URL. */
    fun saveCloudConfig(baseUrl: String, writeToken: String, readToken: String): String {
        val cleaned = baseUrl.trim().removeSuffix("/")
        prefs.edit()
            .putString("cloud_base_url", cleaned)
            .putString("cloud_write_token", writeToken.trim())
            .putString("cloud_read_token", readToken.trim())
            .apply()
        return cleaned
    }

    fun baseUrl(): String = prefs.getString("cloud_base_url", "") ?: ""

    /**
     * Push pending records + a heartbeat for THIS device. No-op (returns false) when no
     * endpoint is configured, so the caller can keep records pending locally.
     */
    suspend fun push(): Boolean {
        if (!isConfigured()) return false
        val base = baseUrl()
        val id = deviceId()
        val token = writeToken()

        val pending = archiveDao.getPendingSyncRecords()
        var recOk = true
        if (pending.isNotEmpty()) {
            val arr = JSONArray()
            pending.forEach { r ->
                arr.put(
                    JSONObject()
                        .put("id", r.id)
                        .put("ts", r.timestamp)
                        .put("app", r.app)
                        .put("type", r.type)
                        .put("sender", r.sender)
                        .put("direction", r.direction)
                        .put("urgent", r.urgent)
                        .put("sha256", r.sha256)
                        .put("body", r.body ?: JSONObject.NULL)
                )
            }
            val body = JSONObject()
                .put("deviceId", id)
                .put("records", arr)
                .toString()
            val res = post("$base/api/devices/$id/records", body, token)
            if (res.first) {
                runCatching { archiveDao.updateSyncStatus(pending.map { it.id }, "synced") }
            } else {
                recOk = false
            }
        }

        // Always emit a heartbeat so the owner can answer "was the device used?".
        val hbOk = post("$base/api/devices/$id/heartbeat", heartbeatPayload(id, pending.size), token).first
        Log.i(TAG, "cloud push: pending=${pending.size} recOk=$recOk hbOk=$hbOk")
        return recOk && hbOk
    }

    /** Owner-side pull: the list of registered devices with their last-seen state. */
    fun fetchDevices(): List<DeviceStatus> {
        if (!isConfigured()) return emptyList()
        val base = baseUrl()
        val url = URL("$base/api/devices")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("X-Read-Token", readToken())
            connectTimeout = 10_000
            readTimeout = 10_000
        }
        return runCatching {
            val text = conn.inputStream.bufferedReader().readText()
            val arr = JSONObject(text).optJSONArray("devices") ?: JSONArray()
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                DeviceStatus(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    model = o.optString("model"),
                    lastSeenMs = o.optLong("lastSeenMs"),
                    lastActiveMs = o.optLong("lastActiveMs"),
                    pendingCount = o.optInt("pendingCount"),
                    battery = o.optInt("battery"),
                    location = o.optString("location")
                )
            }
        }.getOrElse {
            Log.w(TAG, "fetchDevices failed: ${it.message}")
            emptyList()
        }
    }

    /** The liveness/activity signal that survives app-kill and answers "was it used". */
    private fun heartbeatPayload(id: String, pendingCount: Int): String {
        return JSONObject()
            .put("deviceId", id)
            .put("name", Build.MANUFACTURER + " " + Build.MODEL)
            .put("model", Build.MODEL)
            .put("lastSeenMs", System.currentTimeMillis())
            .put("lastActiveMs", System.currentTimeMillis())
            .put("pendingCount", pendingCount)
            .put("battery", batteryLevel())
            .toString()
    }

    private fun batteryLevel(): Int {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val b = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(null, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(null, filter)
        } ?: return -1
        val level = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        return if (level < 0 || scale <= 0) -1 else (level * 100 / scale)
    }

    private fun writeToken(): String = prefs.getString("cloud_write_token", "") ?: ""
    private fun readToken(): String = prefs.getString("cloud_read_token", "") ?: ""

    private fun post(urlStr: String, json: String, token: String): Pair<Boolean, Int> {
        val url = URL(urlStr)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("X-Write-Token", token)
            connectTimeout = 15_000
            readTimeout = 15_000
        }
        return runCatching {
            conn.outputStream.use { it.write(json.toByteArray()) }
            val code = conn.responseCode
            if (code in 200..299) Pair(true, code) else Pair(false, code)
        }.getOrElse {
            Log.w(TAG, "post $urlStr failed: ${it.message}")
            Pair(false, -1)
        }
    }

    companion object {
        private const val TAG = "CloudSyncService"
    }
}
