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
public final class ClipboardTracker_Factory implements Factory<ClipboardTracker> {
  private final Provider<Context> contextProvider;

  private final Provider<ArchiveDao> archiveDaoProvider;

  public ClipboardTracker_Factory(Provider<Context> contextProvider,
      Provider<ArchiveDao> archiveDaoProvider) {
    this.contextProvider = contextProvider;
    this.archiveDaoProvider = archiveDaoProvider;
  }

  @Override
  public ClipboardTracker get() {
    return newInstance(contextProvider.get(), archiveDaoProvider.get());
  }

  public static ClipboardTracker_Factory create(Provider<Context> contextProvider,
      Provider<ArchiveDao> archiveDaoProvider) {
    return new ClipboardTracker_Factory(contextProvider, archiveDaoProvider);
  }

  public static ClipboardTracker newInstance(Context context, ArchiveDao archiveDao) {
    return new ClipboardTracker(context, archiveDao);
  }
}
