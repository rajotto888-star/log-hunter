package com.yourname.archiveapp.feature.security

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsMessage
import android.util.Log

class PanicSmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (Telephony.Sms.Intents.SMS_RECEIVED_ACTION != action) return
        try {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (message in messages) {
                processMessage(context, message)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Panic SMS processing failed: ${e.message}", e)
        }
    }

    private fun processMessage(context: Context, message: SmsMessage) {
        val body = message.messageBody?.trim() ?: return
        val sender = message.originatingAddress ?: return

        if (!body.startsWith(PANIC_PREFIX, ignoreCase = true)) return

        if (!isSenderAllowed(context, sender)) {
            Log.w(TAG, "Panic SMS from non-allowed sender: $sender")
            return
        }

        val passphrase = body.substring(PANIC_PREFIX.length).trim()
        if (!isValidPassphrase(context, passphrase)) {
            Log.w(TAG, "Invalid panic passphrase from: $sender")
            return
        }

        Log.w(TAG, "VALID PANIC TRIGGER from $sender")
        triggerPanic(context, "Remote SMS from $sender")
        abortBroadcast()
    }

    private fun isSenderAllowed(context: Context, sender: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val allowedSenders = prefs.getString(KEY_ALLOWED_SENDERS, "")?.split(",") ?: emptyList()
        val normalized = normalizePhoneNumber(sender)
        return allowedSenders.any { normalizePhoneNumber(it.trim()) == normalized }
    }

    private fun isValidPassphrase(context: Context, passphrase: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stored = prefs.getString(KEY_PANIC_PASSPHRASE, null)
        return stored != null && stored == passphrase
    }

    private fun normalizePhoneNumber(number: String): String {
        val cleaned = number.replace(Regex("""[\s\-\+\(\)]"""), "")
        val withoutLeadingZero = if (cleaned.startsWith("0")) cleaned.substring(1) else cleaned
        return if (withoutLeadingZero.length > 10) withoutLeadingZero.substring(withoutLeadingZero.length - 10)
        else withoutLeadingZero
    }

    private fun triggerPanic(context: Context, reason: String) {
        val userManager = context.getSystemService(Context.USER_SERVICE) as android.os.UserManager
        val isUnlocked = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) userManager.isUserUnlocked() else true

        if (isUnlocked) {
            PanicLockdownManager.triggerPanicLockdown(context, reason)
        } else {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_PENDING_PANIC, true)
                .putString(KEY_PANIC_REASON, reason)
                .apply()
        }
    }

    companion object {
        private const val TAG = "PanicSmsReceiver"
        private const val PANIC_PREFIX = "PANIC:"
        private const val PREFS_NAME = "security_prefs"
        private const val KEY_PANIC_PASSPHRASE = "panic_passphrase"
        private const val KEY_ALLOWED_SENDERS = "allowed_senders"
        private const val KEY_PENDING_PANIC = "pending_panic_trigger"
        private const val KEY_PANIC_REASON = "panic_trigger_reason"

        fun setPanicPassphrase(context: Context, passphrase: String) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putString(KEY_PANIC_PASSPHRASE, passphrase).apply()
        }

        fun addAllowedSender(context: Context, phoneNumber: String) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val current = prefs.getString(KEY_ALLOWED_SENDERS, "") ?: ""
            val senders = if (current.isEmpty()) emptyList() else current.split(",")
            val normalized = normalizeStatic(phoneNumber)
            if (normalized !in senders) {
                prefs.edit().putString(KEY_ALLOWED_SENDERS, (senders + normalized).joinToString(",")).apply()
            }
        }

        fun removeAllowedSender(context: Context, phoneNumber: String) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val current = prefs.getString(KEY_ALLOWED_SENDERS, "") ?: ""
            val senders = if (current.isEmpty()) emptyList() else current.split(",")
            val normalized = normalizeStatic(phoneNumber)
            prefs.edit().putString(KEY_ALLOWED_SENDERS, senders.filter { it != normalized }.joinToString(",")).apply()
        }

        fun getAllowedSenders(context: Context): List<String> {
            val current = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_ALLOWED_SENDERS, "") ?: ""
            return if (current.isEmpty()) emptyList() else current.split(",")
        }

        private fun normalizeStatic(number: String): String {
            val cleaned = number.replace(Regex("""[\s\-\+\(\)]"""), "")
            val withoutLeadingZero = if (cleaned.startsWith("0")) cleaned.substring(1) else cleaned
            return if (withoutLeadingZero.length > 10) withoutLeadingZero.substring(withoutLeadingZero.length - 10)
            else withoutLeadingZero
        }
    }
}
