package com.yourname.archiveapp.feature.capture;

import android.content.Context;
import com.yourname.archiveapp.core.data.local.ArchiveDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class UsageStatsTracker_Factory implements Factory<UsageStatsTracker> {
  private final Provider<Context> contextProvider;

  private final Provider<ArchiveDao> archiveDaoProvider;

  public UsageStatsTracker_Factory(Provider<Context> contextProvider,
      Provider<ArchiveDao> archiveDaoProvider) {
    this.contextProvider = contextProvider;
    this.archiveDaoProvider = archiveDaoProvider;
  }

  @Override
  public UsageStatsTracker get() {
    return newInstance(contextProvider.get(), archiveDaoProvider.get());
  }

  public static UsageStatsTracker_Factory create(Provider<Context> contextProvider,
      Provider<ArchiveDao> archiveDaoProvider) {
    return new UsageStatsTracker_Factory(contextProvider, archiveDaoProvider);
  }

  public static UsageStatsTracker newInstance(Context context, ArchiveDao archiveDao) {
    return new UsageStatsTracker(context, archiveDao);
  }
}
