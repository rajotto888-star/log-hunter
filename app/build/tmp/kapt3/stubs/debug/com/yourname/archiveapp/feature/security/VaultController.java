package com.yourname.archiveapp.feature.security;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;
import com.yourname.archiveapp.MainActivity;
import dagger.hilt.android.qualifiers.ApplicationContext;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.flow.Flow;
import javax.inject.Inject;
import javax.inject.Singleton;

@javax.inject.Singleton()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000d\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0002\b\n\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0011\b\u0007\u0018\u0000 A2\u00020\u0001:\u0001AB\u0011\b\u0007\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010(\u001a\u00020)J\u001a\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00010\u0015H\u0086@\u00a2\u0006\u0002\u0010*J\u000e\u0010+\u001a\u00020\u0012H\u0086@\u00a2\u0006\u0002\u0010*J\u0006\u0010,\u001a\u00020\u0007J\u0006\u0010-\u001a\u00020)J\u0006\u0010.\u001a\u00020)J\u000e\u0010/\u001a\u00020)2\u0006\u00100\u001a\u000201J\u000e\u00102\u001a\u00020)2\u0006\u00103\u001a\u00020\u0007J\u000e\u00104\u001a\u00020)2\u0006\u00105\u001a\u00020\u0007J\u000e\u00106\u001a\u00020)2\u0006\u00103\u001a\u00020\u0007J\u000e\u00107\u001a\u00020)2\u0006\u00103\u001a\u00020\u0007J\u000e\u00108\u001a\u00020)2\u0006\u00103\u001a\u00020\u0007J\u000e\u00109\u001a\u00020)2\u0006\u00103\u001a\u00020\u0007J\u000e\u0010:\u001a\u00020)2\u0006\u00103\u001a\u00020\u0007J\u000e\u0010;\u001a\u00020)2\u0006\u00103\u001a\u00020\u0007J\u000e\u0010<\u001a\u00020)2\u0006\u00103\u001a\u00020\u0007J\u000e\u0010=\u001a\u00020)2\u0006\u00103\u001a\u00020\u0007J\u000e\u0010>\u001a\u00020)2\u0006\u0010?\u001a\u00020\u0012J\u0006\u0010@\u001a\u00020)R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00120\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R#\u0010\u0013\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00010\u00150\u0014\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u001b0\u001a8BX\u0082\u0004\u00a2\u0006\u0006\u001a\u0004\b\u001c\u0010\u001dR\u000e\u0010\u001e\u001a\u00020\u001fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001b\u0010 \u001a\u00020!8BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b$\u0010%\u001a\u0004\b\"\u0010#R\u000e\u0010&\u001a\u00020\'X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006B"}, d2 = {"Lcom/yourname/archiveapp/feature/security/VaultController;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "KEY_ACCOUNT_AUDITOR", "Landroidx/datastore/preferences/core/Preferences$Key;", "", "KEY_APP_HIDDEN", "KEY_APP_USAGE_TRACKER", "KEY_AUTO_SYNC", "KEY_BIOMETRIC_ENABLED", "KEY_CLIPBOARD_MONITOR", "KEY_CLOUD_BACKUP", "KEY_DOWNLOAD_TRACKER", "KEY_NOTIFICATION_LISTENER", "KEY_PANIC_MODE", "KEY_SYNC_INTERVAL_MIN", "", "allSettings", "Lkotlinx/coroutines/flow/Flow;", "", "", "getAllSettings", "()Lkotlinx/coroutines/flow/Flow;", "dataStore", "Landroidx/datastore/core/DataStore;", "Landroidx/datastore/preferences/core/Preferences;", "getDataStore", "()Landroidx/datastore/core/DataStore;", "deviceAdminComponent", "Landroid/content/ComponentName;", "devicePolicyManager", "Landroid/app/admin/DevicePolicyManager;", "getDevicePolicyManager", "()Landroid/app/admin/DevicePolicyManager;", "devicePolicyManager$delegate", "Lkotlin/Lazy;", "scope", "Lkotlinx/coroutines/CoroutineScope;", "disableDeviceAdmin", "", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getSyncIntervalMinutes", "isDeviceAdminActive", "lockDevice", "onDeviceAdminGranted", "requestDeviceAdminPermission", "activity", "Landroid/app/Activity;", "setAccountAuditorEnabled", "enabled", "setAppIconHidden", "hidden", "setAppUsageTrackerEnabled", "setAutoSyncEnabled", "setBiometricEnabled", "setClipboardMonitorEnabled", "setCloudBackupEnabled", "setDownloadTrackerEnabled", "setNotificationListenerEnabled", "setPanicModeEnabled", "setSyncIntervalMinutes", "minutes", "wipeDevice", "Companion", "app_debug"})
public final class VaultController {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineScope scope = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.datastore.preferences.core.Preferences.Key<java.lang.Boolean> KEY_CLOUD_BACKUP = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.datastore.preferences.core.Preferences.Key<java.lang.Boolean> KEY_APP_HIDDEN = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.datastore.preferences.core.Preferences.Key<java.lang.Boolean> KEY_NOTIFICATION_LISTENER = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.datastore.preferences.core.Preferences.Key<java.lang.Boolean> KEY_BIOMETRIC_ENABLED = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.datastore.preferences.core.Preferences.Key<java.lang.Boolean> KEY_PANIC_MODE = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.datastore.preferences.core.Preferences.Key<java.lang.Boolean> KEY_ACCOUNT_AUDITOR = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.datastore.preferences.core.Preferences.Key<java.lang.Boolean> KEY_CLIPBOARD_MONITOR = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.datastore.preferences.core.Preferences.Key<java.lang.Boolean> KEY_APP_USAGE_TRACKER = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.datastore.preferences.core.Preferences.Key<java.lang.Boolean> KEY_DOWNLOAD_TRACKER = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.datastore.preferences.core.Preferences.Key<java.lang.Boolean> KEY_AUTO_SYNC = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.datastore.preferences.core.Preferences.Key<java.lang.Integer> KEY_SYNC_INTERVAL_MIN = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.Flow<java.util.Map<java.lang.String, java.lang.Object>> allSettings = null;
    @org.jetbrains.annotations.NotNull()
    private final android.content.ComponentName deviceAdminComponent = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy devicePolicyManager$delegate = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.yourname.archiveapp.feature.security.VaultController.Companion Companion = null;
    
    @javax.inject.Inject()
    public VaultController(@dagger.hilt.android.qualifiers.ApplicationContext()
    @org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    private final androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences> getDataStore() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.util.Map<java.lang.String, java.lang.Object>> getAllSettings() {
        return null;
    }
    
    private final android.app.admin.DevicePolicyManager getDevicePolicyManager() {
        return null;
    }
    
    public final boolean isDeviceAdminActive() {
        return false;
    }
    
    public final void setCloudBackupEnabled(boolean enabled) {
    }
    
    public final void setAppIconHidden(boolean hidden) {
    }
    
    public final void setNotificationListenerEnabled(boolean enabled) {
    }
    
    public final void setBiometricEnabled(boolean enabled) {
    }
    
    public final void setPanicModeEnabled(boolean enabled) {
    }
    
    public final void setAccountAuditorEnabled(boolean enabled) {
    }
    
    public final void setClipboardMonitorEnabled(boolean enabled) {
    }
    
    public final void setAppUsageTrackerEnabled(boolean enabled) {
    }
    
    public final void setDownloadTrackerEnabled(boolean enabled) {
    }
    
    public final void setAutoSyncEnabled(boolean enabled) {
    }
    
    public final void setSyncIntervalMinutes(int minutes) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getSyncIntervalMinutes(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Integer> $completion) {
        return null;
    }
    
    public final void requestDeviceAdminPermission(@org.jetbrains.annotations.NotNull()
    android.app.Activity activity) {
    }
    
    public final void disableDeviceAdmin() {
    }
    
    public final void lockDevice() {
    }
    
    public final void wipeDevice() {
    }
    
    public final void onDeviceAdminGranted() {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getAllSettings(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.Map<java.lang.String, ? extends java.lang.Object>> $completion) {
        return null;
    }
    
    @kotlin.jvm.JvmStatic()
    public static final void onDeviceAdminEnabled(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    @kotlin.jvm.JvmStatic()
    public static final void onDeviceAdminDisabled(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007J\u0010\u0010\u0007\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007\u00a8\u0006\b"}, d2 = {"Lcom/yourname/archiveapp/feature/security/VaultController$Companion;", "", "()V", "onDeviceAdminDisabled", "", "context", "Landroid/content/Context;", "onDeviceAdminEnabled", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @kotlin.jvm.JvmStatic()
        public final void onDeviceAdminEnabled(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
        }
        
        @kotlin.jvm.JvmStatic()
        public final void onDeviceAdminDisabled(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
        }
    }
}