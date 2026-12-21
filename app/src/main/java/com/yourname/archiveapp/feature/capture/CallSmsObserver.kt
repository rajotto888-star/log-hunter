package com.yourname.archiveapp.feature.capture

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import android.provider.Telephony
import android.util.Log
import com.yourname.archiveapp.core.data.local.ArchiveDao
import com.yourname.archiveapp.core.model.ArchiveRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

class CallSmsObserver(
    private val context: Context,
    private val archiveDao: ArchiveDao
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    fun registerObservers() {
        val resolver = context.contentResolver
        
        // Call Log Observer
        resolver.registerContentObserver(
            CallLog.Calls.CONTENT_URI,
            true,
            object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean, uri: Uri?) {
                    super.onChange(selfChange, uri)
                    fetchLatestCallLog()
                }
            }
        )

        // SMS Observer
        resolver.registerContentObserver(
            Telephony.Sms.CONTENT_URI,
            true,
            object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean, uri: Uri?) {
                    super.onChange(selfChange, uri)
                    fetchLatestSms()
                }
            }
        )
    }

    private fun fetchLatestCallLog() {
        scope.launch {
            try {
                val cursor = context.contentResolver.query(
                    CallLog.Calls.CONTENT_URI,
                    null, null, null,
                    "${CallLog.Calls.DATE} DESC"
                )
                cursor?.use {
                    if (it.moveToFirst()) {
                        val numberIndex = it.getColumnIndex(CallLog.Calls.NUMBER)
                        val typeIndex = it.getColumnIndex(CallLog.Calls.TYPE)
                        val durationIndex = it.getColumnIndex(CallLog.Calls.DURATION)
                        val dateIndex = it.getColumnIndex(CallLog.Calls.DATE)

                        val number = if (numberIndex != -1) it.getString(numberIndex) else "Unknown"
                        val duration = if (durationIndex != -1) it.getInt(durationIndex) else 0
                        val callType = if (typeIndex != -1) it.getInt(typeIndex) else 0

                        val record = ArchiveRecord(
                            id = "call_${System.currentTimeMillis()}",
                            timestamp = java.time.OffsetDateTime.now().toString(),
                            app = "TelephonyCall",
                            sender = number,
                            direction = if (callType == CallLog.Calls.OUTGOING_TYPE) "outgoing" else "incoming",
                            type = "call",
                            body = "Call duration: ${duration}s",
                            mediaPath = null,
                            simSlot = null,
                            durationSec = duration,
                            urgent = false,
                            sha256 = "",
                            syncStatus = "pending"
                        )
                        archiveDao.insertRecord(record)
                        Log.d("ArchiveApp", "Archived Call: $number ($duration s)")
                    }
                }
            } catch (e: SecurityException) {
                Log.e("ArchiveApp", "CallLog permission missing", e)
            }
        }
    }

    private fun fetchLatestSms() {
        scope.launch {
            try {
                val cursor = context.contentResolver.query(
                    Telephony.Sms.CONTENT_URI,
                    null, null, null,
                    "${Telephony.Sms.DATE} DESC"
                )
                cursor?.use {
                    if (it.moveToFirst()) {
                        val addressIndex = it.getColumnIndex(Telephony.Sms.ADDRESS)
                        val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
                        val typeIndex = it.getColumnIndex(Telephony.Sms.TYPE)

                        val address = if (addressIndex != -1) it.getString(addressIndex) else "Unknown"
                        val body = if (bodyIndex != -1) it.getString(bodyIndex) else ""
                        val smsType = if (typeIndex != -1) it.getInt(typeIndex) else 0

                        val record = ArchiveRecord(
                            id = "sms_${System.currentTimeMillis()}",
                            timestamp = java.time.OffsetDateTime.now().toString(),
                            app = "TelephonySms",
                            sender = address,
                            direction = if (smsType == Telephony.Sms.MESSAGE_TYPE_SENT) "outgoing" else "incoming",
                            type = "sms",
                            body = body,
                            mediaPath = null,
                            simSlot = null,
                            durationSec = null,
                            urgent = false,
                            sha256 = "",
                            syncStatus = "pending"
                        )
                        archiveDao.insertRecord(record)
                        Log.d("ArchiveApp", "Archived SMS from/to: $address")
                    }
                }
            } catch (e: SecurityException) {
                Log.e("ArchiveApp", "SMS permission missing", e)
            }
        }
    }
}
