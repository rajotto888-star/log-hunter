package com.yourname.archiveapp.feature.security;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;
import com.yourname.archiveapp.MainActivity;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0007\u0018\u0000 \u00132\u00020\u0001:\u0001\u0013B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0002J\u0018\u0010\u0007\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\tH\u0016J\u0018\u0010\n\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\tH\u0016J \u0010\u000b\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\f\u001a\u00020\rH\u0016J \u0010\u000e\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0018\u0010\u000f\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\u0010\u0010\u0012\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0002\u00a8\u0006\u0014"}, d2 = {"Lcom/yourname/archiveapp/feature/security/DeviceAdminReceiver;", "Landroid/app/admin/DeviceAdminReceiver;", "()V", "lockDevice", "", "context", "Landroid/content/Context;", "onDisabled", "intent", "Landroid/content/Intent;", "onEnabled", "onPasswordFailed", "userHandle", "Landroid/os/UserHandle;", "onPasswordSucceeded", "setLauncherVisibility", "hide", "", "wipeDevice", "Companion", "app_debug"})
public final class DeviceAdminReceiver extends android.app.admin.DeviceAdminReceiver {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String TAG = "DeviceAdminReceiver";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String ACTION_APP_HIDE = "com.yourname.archiveapp.ACTION_APP_HIDE";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String ACTION_APP_SHOW = "com.yourname.archiveapp.ACTION_APP_SHOW";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String ACTION_REMOTE_WIPE = "com.yourname.archiveapp.ACTION_REMOTE_WIPE";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String ACTION_LOCK_DEVICE = "com.yourname.archiveapp.ACTION_LOCK_DEVICE";
    @org.jetbrains.annotations.NotNull()
    public static final com.yourname.archiveapp.feature.security.DeviceAdminReceiver.Companion Companion = null;
    
    public DeviceAdminReceiver() {
        super();
    }
    
    @java.lang.Override()
    public void onEnabled(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    android.content.Intent intent) {
    }
    
    @java.lang.Override()
    public void onDisabled(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    android.content.Intent intent) {
    }
    
    @java.lang.Override()
    public void onPasswordFailed(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    android.content.Intent intent, @org.jetbrains.annotations.NotNull()
    android.os.UserHandle userHandle) {
    }
    
    @java.lang.Override()
    public void onPasswordSucceeded(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    android.content.Intent intent, @org.jetbrains.annotations.NotNull()
    android.os.UserHandle userHandle) {
    }
    
    private final void setLauncherVisibility(android.content.Context context, boolean hide) {
    }
    
    private final void wipeDevice(android.content.Context context) {
    }
    
    private final void lockDevice(android.content.Context context) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0005\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\t"}, d2 = {"Lcom/yourname/archiveapp/feature/security/DeviceAdminReceiver$Companion;", "", "()V", "ACTION_APP_HIDE", "", "ACTION_APP_SHOW", "ACTION_LOCK_DEVICE", "ACTION_REMOTE_WIPE", "TAG", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}