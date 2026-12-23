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
public final class VaultController_Factory implements Factory<VaultController> {
  private final Provider<Context> contextProvider;

  public VaultController_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public VaultController get() {
    return newInstance(contextProvider.get());
  }

  public static VaultController_Factory create(Provider<Context> contextProvider) {
    return new VaultController_Factory(contextProvider);
  }

  public static VaultController newInstance(Context context) {
    return new VaultController(context);
  }
}
