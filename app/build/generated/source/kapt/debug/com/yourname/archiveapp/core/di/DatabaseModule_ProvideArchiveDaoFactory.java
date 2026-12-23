package com.yourname.archiveapp.core.di;

import com.yourname.archiveapp.core.data.local.AppDatabase;
import com.yourname.archiveapp.core.data.local.ArchiveDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideArchiveDaoFactory implements Factory<ArchiveDao> {
  private final Provider<AppDatabase> databaseProvider;

  public DatabaseModule_ProvideArchiveDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public ArchiveDao get() {
    return provideArchiveDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideArchiveDaoFactory create(
      Provider<AppDatabase> databaseProvider) {
    return new DatabaseModule_ProvideArchiveDaoFactory(databaseProvider);
  }

  public static ArchiveDao provideArchiveDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideArchiveDao(database));
  }
}
