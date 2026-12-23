package com.yourname.archiveapp.feature.capture;

import android.app.usage.UsageStatsManager;
import android.content.Context;
import com.yourname.archiveapp.core.data.local.ArchiveDao;
import com.yourname.archiveapp.core.model.ArchiveRecord;
import kotlinx.coroutines.Dispatchers;
import java.util.UUID;
import javax.inject.Inject;
import javax.inject.Singleton;

@javax.inject.Singleton()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\u0017\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u0016\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000eR\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0010"}, d2 = {"Lcom/yourname/archiveapp/feature/capture/UsageStatsTracker;", "", "context", "Landroid/content/Context;", "archiveDao", "Lcom/yourname/archiveapp/core/data/local/ArchiveDao;", "(Landroid/content/Context;Lcom/yourname/archiveapp/core/data/local/ArchiveDao;)V", "scope", "Lkotlinx/coroutines/CoroutineScope;", "usageStatsManager", "Landroid/app/usage/UsageStatsManager;", "trackAppUsage", "", "windowStartMs", "", "windowEndMs", "app_debug"})
public final class UsageStatsTracker {
    @org.jetbrains.annotations.NotNull()
    private final com.yourname.archiveapp.core.data.local.ArchiveDao archiveDao = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineScope scope = null;
    @org.jetbrains.annotations.NotNull()
    private final android.app.usage.UsageStatsManager usageStatsManager = null;
    
    @javax.inject.Inject()
    public UsageStatsTracker(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    com.yourname.archiveapp.core.data.local.ArchiveDao archiveDao) {
        super();
    }
    
    public final void trackAppUsage(long windowStartMs, long windowEndMs) {
    }
}