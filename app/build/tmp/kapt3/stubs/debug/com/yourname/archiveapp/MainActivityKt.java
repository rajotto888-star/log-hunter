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

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u00006\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\u001a,\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00010\u0007H\u0007\u001a\u001e\u0010\t\u001a\u00020\u00012\u0006\u0010\n\u001a\u00020\u000b2\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00010\rH\u0007\u001a,\u0010\u000e\u001a\u00020\u00012\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u00102\u0012\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00010\u0007H\u0007\u00a8\u0006\u0012"}, d2 = {"LogHunterRoot", "", "vaultController", "Lcom/yourname/archiveapp/feature/security/VaultController;", "dao", "Lcom/yourname/archiveapp/core/data/local/ArchiveDao;", "launchSettings", "Lkotlin/Function1;", "Landroid/content/Intent;", "SettingsRow", "label", "", "onGrant", "Lkotlin/Function0;", "ToggleRow", "checked", "", "onChange", "app_debug"})
public final class MainActivityKt {
    
    @androidx.compose.runtime.Composable()
    public static final void LogHunterRoot(@org.jetbrains.annotations.NotNull()
    com.yourname.archiveapp.feature.security.VaultController vaultController, @org.jetbrains.annotations.NotNull()
    com.yourname.archiveapp.core.data.local.ArchiveDao dao, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super android.content.Intent, kotlin.Unit> launchSettings) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void SettingsRow(@org.jetbrains.annotations.NotNull()
    java.lang.String label, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onGrant) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void ToggleRow(@org.jetbrains.annotations.NotNull()
    java.lang.String label, boolean checked, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super java.lang.Boolean, kotlin.Unit> onChange) {
    }
}