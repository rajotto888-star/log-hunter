package com.yourname.archiveapp;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import androidx.activity.ComponentActivity;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.runtime.Composable;
import androidx.compose.ui.Modifier;
import com.yourname.archiveapp.core.data.local.ArchiveDao;
import com.yourname.archiveapp.feature.security.VaultController;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;

@dagger.hilt.android.AndroidEntryPoint()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0007\u0018\u0000 \u001e2\u00020\u0001:\u0001\u001eB\u0005\u00a2\u0006\u0002\u0010\u0002J\"\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00122\b\u0010\u0014\u001a\u0004\u0018\u00010\u0015H\u0014J\u0012\u0010\u0016\u001a\u00020\u00102\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0014J\u0006\u0010\u0019\u001a\u00020\u0010J\u001a\u0010\u001a\u001a\u00020\u00102\u0006\u0010\u001b\u001a\u00020\u001c2\n\b\u0002\u0010\u001d\u001a\u0004\u0018\u00010\u001cR\u001e\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\bR\u001e\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000e\u00a8\u0006\u001f"}, d2 = {"Lcom/yourname/archiveapp/MainActivity;", "Landroidx/activity/ComponentActivity;", "()V", "archiveDao", "Lcom/yourname/archiveapp/core/data/local/ArchiveDao;", "getArchiveDao", "()Lcom/yourname/archiveapp/core/data/local/ArchiveDao;", "setArchiveDao", "(Lcom/yourname/archiveapp/core/data/local/ArchiveDao;)V", "vaultController", "Lcom/yourname/archiveapp/feature/security/VaultController;", "getVaultController", "()Lcom/yourname/archiveapp/feature/security/VaultController;", "setVaultController", "(Lcom/yourname/archiveapp/feature/security/VaultController;)V", "onActivityResult", "", "requestCode", "", "resultCode", "resultData", "Landroid/content/Intent;", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "requestDeviceAdmin", "requestPermissionScreen", "action", "", "data", "Companion", "app_debug"})
public final class MainActivity extends androidx.activity.ComponentActivity {
    @javax.inject.Inject()
    public com.yourname.archiveapp.core.data.local.ArchiveDao archiveDao;
    @javax.inject.Inject()
    public com.yourname.archiveapp.feature.security.VaultController vaultController;
    @java.lang.Deprecated()
    public static final int REQ_DEVICE_ADMIN = 103;
    @org.jetbrains.annotations.NotNull()
    private static final com.yourname.archiveapp.MainActivity.Companion Companion = null;
    
    public MainActivity() {
        super(0);
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.yourname.archiveapp.core.data.local.ArchiveDao getArchiveDao() {
        return null;
    }
    
    public final void setArchiveDao(@org.jetbrains.annotations.NotNull()
    com.yourname.archiveapp.core.data.local.ArchiveDao p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.yourname.archiveapp.feature.security.VaultController getVaultController() {
        return null;
    }
    
    public final void setVaultController(@org.jetbrains.annotations.NotNull()
    com.yourname.archiveapp.feature.security.VaultController p0) {
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    @java.lang.Override()
    protected void onActivityResult(int requestCode, int resultCode, @org.jetbrains.annotations.Nullable()
    android.content.Intent resultData) {
    }
    
    public final void requestDeviceAdmin() {
    }
    
    public final void requestPermissionScreen(@org.jetbrains.annotations.NotNull()
    java.lang.String action, @org.jetbrains.annotations.Nullable()
    java.lang.String data) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0082\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0005"}, d2 = {"Lcom/yourname/archiveapp/MainActivity$Companion;", "", "()V", "REQ_DEVICE_ADMIN", "", "app_debug"})
    static final class Companion {
        
        private Companion() {
            super();
        }
    }
}