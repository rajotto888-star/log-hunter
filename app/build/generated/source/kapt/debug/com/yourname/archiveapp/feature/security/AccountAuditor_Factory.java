package com.yourname.archiveapp.feature.security;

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
public final class AccountAuditor_Factory implements Factory<AccountAuditor> {
  private final Provider<Context> contextProvider;

  private final Provider<ArchiveDao> archiveDaoProvider;

  public AccountAuditor_Factory(Provider<Context> contextProvider,
      Provider<ArchiveDao> archiveDaoProvider) {
    this.contextProvider = contextProvider;
    this.archiveDaoProvider = archiveDaoProvider;
  }

  @Override
  public AccountAuditor get() {
    return newInstance(contextProvider.get(), archiveDaoProvider.get());
  }

  public static AccountAuditor_Factory create(Provider<Context> contextProvider,
      Provider<ArchiveDao> archiveDaoProvider) {
    return new AccountAuditor_Factory(contextProvider, archiveDaoProvider);
  }

  public static AccountAuditor newInstance(Context context, ArchiveDao archiveDao) {
    return new AccountAuditor(context, archiveDao);
  }
}
