package com.yourname.archiveapp.feature.security;

import android.accounts.AccountManager;
import android.content.Context;
import android.util.Log;
import com.yourname.archiveapp.core.data.local.ArchiveDao;
import com.yourname.archiveapp.core.model.ArchiveRecord;
import dagger.hilt.android.qualifiers.ApplicationContext;
import kotlinx.coroutines.Dispatchers;
import java.util.*;
import javax.inject.Inject;
import javax.inject.Singleton;

@javax.inject.Singleton()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0007\u0018\u0000 \u000e2\u00020\u0001:\u0001\u000eB\u0019\b\u0007\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u0006\u0010\f\u001a\u00020\rR\u0016\u0010\u0007\u001a\n \t*\u0004\u0018\u00010\b0\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000f"}, d2 = {"Lcom/yourname/archiveapp/feature/security/AccountAuditor;", "", "context", "Landroid/content/Context;", "archiveDao", "Lcom/yourname/archiveapp/core/data/local/ArchiveDao;", "(Landroid/content/Context;Lcom/yourname/archiveapp/core/data/local/ArchiveDao;)V", "accountManager", "Landroid/accounts/AccountManager;", "kotlin.jvm.PlatformType", "scope", "Lkotlinx/coroutines/CoroutineScope;", "startAccountAudit", "", "Companion", "app_debug"})
public final class AccountAuditor {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.NotNull()
    private final com.yourname.archiveapp.core.data.local.ArchiveDao archiveDao = null;
    private final android.accounts.AccountManager accountManager = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineScope scope = null;
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS = "security_prefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_ENABLED = "account_auditor_enabled";
    @org.jetbrains.annotations.NotNull()
    public static final com.yourname.archiveapp.feature.security.AccountAuditor.Companion Companion = null;
    
    @javax.inject.Inject()
    public AccountAuditor(@dagger.hilt.android.qualifiers.ApplicationContext()
    @org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    com.yourname.archiveapp.core.data.local.ArchiveDao archiveDao) {
        super();
    }
    
    public final void startAccountAudit() {
    }
    
    @kotlin.jvm.JvmStatic()
    public static final void startMonitoring(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    @kotlin.jvm.JvmStatic()
    public static final void stopMonitoring(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0007J\u0010\u0010\n\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000b"}, d2 = {"Lcom/yourname/archiveapp/feature/security/AccountAuditor$Companion;", "", "()V", "KEY_ENABLED", "", "PREFS", "startMonitoring", "", "context", "Landroid/content/Context;", "stopMonitoring", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @kotlin.jvm.JvmStatic()
        public final void startMonitoring(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
        }
        
        @kotlin.jvm.JvmStatic()
        public final void stopMonitoring(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
        }
    }
}