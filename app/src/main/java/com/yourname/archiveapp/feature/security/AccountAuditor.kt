package com.yourname.archiveapp.feature.security

import android.accounts.AccountManager
import android.accounts.OnAccountsUpdateListener
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.yourname.archiveapp.core.data.ArchiveRepository
import com.yourname.archiveapp.core.model.ArchiveRecord
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountAuditor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val archiveRepository: ArchiveRepository
) {
    private val accountManager by lazy { AccountManager.get(context) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var listener: OnAccountsUpdateListener? = null

    @Synchronized
    fun startAccountAudit() {
        if (listener != null) return
        val newListener = OnAccountsUpdateListener { accounts ->
            scope.launch {
                val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                val enabled = prefs.getBoolean(KEY_ENABLED, true)
                if (!enabled) return@launch

                val accountDetails = accounts
                    ?.sortedBy { "${it.type}:${it.name}" }
                    ?.joinToString { "${it.type}:${it.name}" }
                    ?: "None"

                val lastSnapshot = prefs.getString(KEY_LAST_ACCOUNTS, null)
                if (lastSnapshot == accountDetails) return@launch
                prefs.edit().putString(KEY_LAST_ACCOUNTS, accountDetails).apply()

                Log.i("AccountAuditor", "Account change detected: $accountDetails")

                val record = ArchiveRecord(
                    id = "acc_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}",
                    timestamp = java.time.OffsetDateTime.now().toString(),
                    app = "AccountManager",
                    sender = "System",
                    direction = "system",
                    type = "account_audit",
                    body = "Current Accounts: $accountDetails",
                    mediaPath = null,
                    simSlot = null,
                    durationSec = null,
                    urgent = true,
                    sha256 = "",
                    syncStatus = "pending"
                )
                archiveRepository.saveRecord(record)
            }
        }
        try {
            accountManager.addOnAccountsUpdatedListener(
                newListener,
                Handler(Looper.getMainLooper()),
                true
            )
            listener = newListener
        } catch (e: SecurityException) {
            Log.w("AccountAuditor", "Account audit permission missing: ${e.message}")
        }
    }

    @Synchronized
    fun stopAccountAudit() {
        listener?.let { runCatching { accountManager.removeOnAccountsUpdatedListener(it) } }
        listener = null
    }

    companion object {
        private const val PREFS = "security_prefs"
        private const val KEY_ENABLED = "account_auditor_enabled"
        private const val KEY_LAST_ACCOUNTS = "last_account_snapshot"

        @JvmStatic
        fun startMonitoring(context: Context) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ENABLED, true).apply()
        }

        @JvmStatic
        fun stopMonitoring(context: Context) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ENABLED, false).apply()
        }
    }
}
