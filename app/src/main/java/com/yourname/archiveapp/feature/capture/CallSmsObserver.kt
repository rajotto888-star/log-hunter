package com.yourname.archiveapp.feature.capture

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import android.provider.Telephony
import android.util.Log
import com.yourname.archiveapp.core.data.ArchiveRepository
import com.yourname.archiveapp.core.model.ArchiveRecord
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallSmsObserver @Inject constructor(
    @ApplicationContext private val context: Context,
    private val archiveRepository: ArchiveRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val prefs by lazy {
        context.getSharedPreferences("capture_state", Context.MODE_PRIVATE)
    }

    private var callObserver: ContentObserver? = null
    private var smsObserver: ContentObserver? = null

    @Synchronized
    fun startMonitoring() {
        val resolver = context.contentResolver
        if (callObserver == null) {
            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean, uri: Uri?) {
                    super.onChange(selfChange, uri)
                    fetchNewCalls()
                }
            }
            try {
                resolver.registerContentObserver(CallLog.Calls.CONTENT_URI, true, observer)
                callObserver = observer
            } catch (e: SecurityException) {
                Log.w(TAG, "CallLog observer registration skipped (permission missing)")
            }
        }

        if (smsObserver == null) {
            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean, uri: Uri?) {
                    super.onChange(selfChange, uri)
                    fetchNewSms()
                }
            }
            try {
                resolver.registerContentObserver(Telephony.Sms.CONTENT_URI, true, observer)
                smsObserver = observer
            } catch (e: SecurityException) {
                Log.w(TAG, "SMS observer registration skipped (permission missing)")
            }
        }

        // Backfill any recent missed entries since last watermark
        fetchNewCalls()
        fetchNewSms()
    }

    @Synchronized
    fun stopMonitoring() {
        val resolver = context.contentResolver
        callObserver?.let { runCatching { resolver.unregisterContentObserver(it) } }
        smsObserver?.let { runCatching { resolver.unregisterContentObserver(it) } }
        callObserver = null
        smsObserver = null
    }

    private fun fetchNewCalls() {
        scope.launch {
            try {
                val defaultWatermark = System.currentTimeMillis() - INITIAL_LOOKBACK_MS
                var lastDate = prefs.getLong(KEY_LAST_CALL_DATE, defaultWatermark)
                val cursor = context.contentResolver.query(
                    CallLog.Calls.CONTENT_URI,
                    arrayOf(
                        CallLog.Calls._ID,
                        CallLog.Calls.NUMBER,
                        CallLog.Calls.TYPE,
                        CallLog.Calls.DURATION,
                        CallLog.Calls.DATE
                    ),
                    "${CallLog.Calls.DATE} > ?",
                    arrayOf(lastDate.toString()),
                    "${CallLog.Calls.DATE} ASC"
                )
                cursor?.use {
                    val idIdx = it.getColumnIndex(CallLog.Calls._ID)
                    val numberIdx = it.getColumnIndex(CallLog.Calls.NUMBER)
                    val typeIdx = it.getColumnIndex(CallLog.Calls.TYPE)
                    val durationIdx = it.getColumnIndex(CallLog.Calls.DURATION)
                    val dateIdx = it.getColumnIndex(CallLog.Calls.DATE)

                    while (it.moveToNext()) {
                        val rowId = if (idIdx != -1) it.getLong(idIdx) else 0L
                        val number = if (numberIdx != -1) it.getString(numberIdx) ?: "Unknown" else "Unknown"
                        val duration = if (durationIdx != -1) it.getInt(durationIdx) else 0
                        val callType = if (typeIdx != -1) it.getInt(typeIdx) else 0
                        val dateMs = if (dateIdx != -1) it.getLong(dateIdx) else System.currentTimeMillis()

                        val direction = when (callType) {
                            CallLog.Calls.OUTGOING_TYPE -> "outgoing"
                            CallLog.Calls.MISSED_TYPE -> "missed"
                            CallLog.Calls.REJECTED_TYPE -> "rejected"
                            else -> "incoming"
                        }

                        val record = ArchiveRecord(
                            id = "call_${rowId}_$dateMs",
                            timestamp = formatTimestamp(dateMs),
                            app = "TelephonyCall",
                            sender = number,
                            direction = direction,
                            type = "call",
                            body = "${direction.replaceFirstChar { c -> c.uppercase() }} call · duration: ${duration}s",
                            mediaPath = null,
                            simSlot = null,
                            durationSec = duration,
                            urgent = false,
                            sha256 = "",
                            syncStatus = "pending"
                        )
                        archiveRepository.saveRecord(record)
                        if (dateMs > lastDate) lastDate = dateMs
                    }
                    prefs.edit().putLong(KEY_LAST_CALL_DATE, lastDate).apply()
                }
            } catch (e: SecurityException) {
                Log.d(TAG, "CallLog permission missing")
            } catch (e: Exception) {
                Log.e(TAG, "fetchNewCalls failed: ${e.message}", e)
            }
        }
    }

    private fun fetchNewSms() {
        scope.launch {
            try {
                val defaultWatermark = System.currentTimeMillis() - INITIAL_LOOKBACK_MS
                var lastDate = prefs.getLong(KEY_LAST_SMS_DATE, defaultWatermark)
                val cursor = context.contentResolver.query(
                    Telephony.Sms.CONTENT_URI,
                    arrayOf(
                        Telephony.Sms._ID,
                        Telephony.Sms.ADDRESS,
                        Telephony.Sms.BODY,
                        Telephony.Sms.TYPE,
                        Telephony.Sms.DATE
                    ),
                    "${Telephony.Sms.DATE} > ?",
                    arrayOf(lastDate.toString()),
                    "${Telephony.Sms.DATE} ASC"
                )
                cursor?.use {
                    val idIdx = it.getColumnIndex(Telephony.Sms._ID)
                    val addressIdx = it.getColumnIndex(Telephony.Sms.ADDRESS)
                    val bodyIdx = it.getColumnIndex(Telephony.Sms.BODY)
                    val typeIdx = it.getColumnIndex(Telephony.Sms.TYPE)
                    val dateIdx = it.getColumnIndex(Telephony.Sms.DATE)

                    while (it.moveToNext()) {
                        val rowId = if (idIdx != -1) it.getLong(idIdx) else 0L
                        val address = if (addressIdx != -1) it.getString(addressIdx) ?: "Unknown" else "Unknown"
                        val body = if (bodyIdx != -1) it.getString(bodyIdx) ?: "" else ""
                        val smsType = if (typeIdx != -1) it.getInt(typeIdx) else 0
                        val dateMs = if (dateIdx != -1) it.getLong(dateIdx) else System.currentTimeMillis()

                        if (smsType == Telephony.Sms.MESSAGE_TYPE_DRAFT) {
                            if (dateMs > lastDate) lastDate = dateMs
                            continue
                        }

                        val direction = when (smsType) {
                            Telephony.Sms.MESSAGE_TYPE_SENT,
                            Telephony.Sms.MESSAGE_TYPE_OUTBOX,
                            Telephony.Sms.MESSAGE_TYPE_QUEUED,
                            Telephony.Sms.MESSAGE_TYPE_FAILED -> "outgoing"
                            else -> "incoming"
                        }

                        val record = ArchiveRecord(
                            id = "sms_${rowId}_${direction}_$dateMs",
                            timestamp = formatTimestamp(dateMs),
                            app = "TelephonySms",
                            sender = address,
                            direction = direction,
                            type = "sms",
                            body = body,
                            mediaPath = null,
                            simSlot = null,
                            durationSec = null,
                            urgent = false,
                            sha256 = "",
                            syncStatus = "pending"
                        )
                        archiveRepository.saveRecord(record)
                        if (dateMs > lastDate) lastDate = dateMs
                    }
                    prefs.edit().putLong(KEY_LAST_SMS_DATE, lastDate).apply()
                }
            } catch (e: SecurityException) {
                Log.d(TAG, "SMS permission missing")
            } catch (e: Exception) {
                Log.e(TAG, "fetchNewSms failed: ${e.message}", e)
            }
        }
    }

    private fun formatTimestamp(ms: Long): String =
        OffsetDateTime.ofInstant(Instant.ofEpochMilli(ms), ZoneId.systemDefault()).toString()

    companion object {
        private const val TAG = "CallSmsObserver"
        private const val KEY_LAST_CALL_DATE = "last_call_date_ms"
        private const val KEY_LAST_SMS_DATE = "last_sms_date_ms"
        private const val INITIAL_LOOKBACK_MS = 24L * 60 * 60 * 1000L
    }
}
