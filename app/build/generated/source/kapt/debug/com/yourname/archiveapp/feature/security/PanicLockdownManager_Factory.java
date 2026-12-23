package com.yourname.archiveapp.feature.security;

import android.content.Context;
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
public final class PanicLockdownManager_Factory implements Factory<PanicLockdownManager> {
  private final Provider<Context> contextProvider;

  public PanicLockdownManager_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public PanicLockdownManager get() {
    return newInstance(contextProvider.get());
  }

  public static PanicLockdownManager_Factory create(Provider<Context> contextProvider) {
    return new PanicLockdownManager_Factory(contextProvider);
  }

  public static PanicLockdownManager newInstance(Context context) {
    return new PanicLockdownManager(context);
  }
}
