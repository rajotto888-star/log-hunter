package com.yourname.archiveapp.core.crypto;

import android.content.Context;
import com.yourname.archiveapp.core.data.local.ArchiveDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class EncryptionManager_Factory implements Factory<EncryptionManager> {
  private final Provider<Context> contextProvider;

  private final Provider<ArchiveDao> archiveDaoProvider;

  public EncryptionManager_Factory(Provider<Context> contextProvider,
      Provider<ArchiveDao> archiveDaoProvider) {
    this.contextProvider = contextProvider;
    this.archiveDaoProvider = archiveDaoProvider;
  }

  @Override
  public EncryptionManager get() {
    return newInstance(contextProvider.get(), archiveDaoProvider.get());
  }

  public static EncryptionManager_Factory create(Provider<Context> contextProvider,
      Provider<ArchiveDao> archiveDaoProvider) {
    return new EncryptionManager_Factory(contextProvider, archiveDaoProvider);
  }

  public static EncryptionManager newInstance(Context context, ArchiveDao archiveDao) {
    return new EncryptionManager(context, archiveDao);
  }
}
