package com.yourname.archiveapp.feature.security

import android.accounts.AccountManager
import android.content.Context
import android.util.Log
import com.yourname.archiveapp.core.data.local.ArchiveDao
import com.yourname.archiveapp.core.model.ArchiveRecord
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountAuditor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val archiveDao: ArchiveDao
) {
    private val accountManager = AccountManager.get(context)
    private val scope = CoroutineScope(Dispatchers.IO)

    fun startAccountAudit() {
        accountManager.addOnAccountsUpdatedListener({ accounts ->
            scope.launch {
                val enabled = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getBoolean(KEY_ENABLED, false)
                if (!enabled) return@launch

                val accountDetails = accounts?.joinToString { "${it.type}:${it.name}" } ?: "None"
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
                archiveDao.insertRecord(record)
            }
        }, null, true)
    }

    companion object {
        private const val PREFS = "security_prefs"
        private const val KEY_ENABLED = "account_auditor_enabled"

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
