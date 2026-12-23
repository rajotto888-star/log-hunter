package com.yourname.archiveapp.feature.sync;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.yourname.archiveapp.core.data.local.ArchiveDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class SyncWorker_Factory {
  private final Provider<ArchiveDao> archiveDaoProvider;

  public SyncWorker_Factory(Provider<ArchiveDao> archiveDaoProvider) {
    this.archiveDaoProvider = archiveDaoProvider;
  }

  public SyncWorker get(Context context, WorkerParameters workerParams) {
    return newInstance(context, workerParams, archiveDaoProvider.get());
  }

  public static SyncWorker_Factory create(Provider<ArchiveDao> archiveDaoProvider) {
    return new SyncWorker_Factory(archiveDaoProvider);
  }

  public static SyncWorker newInstance(Context context, WorkerParameters workerParams,
      ArchiveDao archiveDao) {
    return new SyncWorker(context, workerParams, archiveDao);
  }
}
