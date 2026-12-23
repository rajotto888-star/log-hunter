package com.yourname.archiveapp.feature.capture;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import androidx.room.Room;
import com.yourname.archiveapp.core.data.local.AppDatabase;
import com.yourname.archiveapp.core.data.local.ArchiveDao;
import com.yourname.archiveapp.core.model.ArchiveRecord;
import kotlinx.coroutines.Dispatchers;
import java.util.*;

/**
 * NotificationListenerService is bound by system_server. It must NOT rely on
 * the app-process Hilt singleton (Room DB), otherwise cross-process singleton
 * access throws IllegalStateException. So we open our own Room instance here.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J \u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\n2\u0006\u0010\f\u001a\u00020\nH\u0002J\b\u0010\r\u001a\u00020\bH\u0016J\u0010\u0010\u000e\u001a\u00020\b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0011"}, d2 = {"Lcom/yourname/archiveapp/feature/capture/NotificationArchiverService;", "Landroid/service/notification/NotificationListenerService;", "()V", "archiveDao", "Lcom/yourname/archiveapp/core/data/local/ArchiveDao;", "serviceScope", "Lkotlinx/coroutines/CoroutineScope;", "archiveNotification", "", "app", "", "sender", "body", "onCreate", "onNotificationPosted", "sbn", "Landroid/service/notification/StatusBarNotification;", "app_debug"})
public final class NotificationArchiverService extends android.service.notification.NotificationListenerService {
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineScope serviceScope = null;
    @org.jetbrains.annotations.Nullable()
    private com.yourname.archiveapp.core.data.local.ArchiveDao archiveDao;
    
    public NotificationArchiverService() {
        super();
    }
    
    @java.lang.Override()
    public void onCreate() {
    }
    
    @java.lang.Override()
    public void onNotificationPosted(@org.jetbrains.annotations.NotNull()
    android.service.notification.StatusBarNotification sbn) {
    }
    
    private final void archiveNotification(java.lang.String app, java.lang.String sender, java.lang.String body) {
    }
}