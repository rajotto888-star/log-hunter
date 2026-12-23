package com.yourname.archiveapp;

import com.yourname.archiveapp.core.data.local.ArchiveDao;
import com.yourname.archiveapp.feature.security.VaultController;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<ArchiveDao> archiveDaoProvider;

  private final Provider<VaultController> vaultControllerProvider;

  public MainActivity_MembersInjector(Provider<ArchiveDao> archiveDaoProvider,
      Provider<VaultController> vaultControllerProvider) {
    this.archiveDaoProvider = archiveDaoProvider;
    this.vaultControllerProvider = vaultControllerProvider;
  }

  public static MembersInjector<MainActivity> create(Provider<ArchiveDao> archiveDaoProvider,
      Provider<VaultController> vaultControllerProvider) {
    return new MainActivity_MembersInjector(archiveDaoProvider, vaultControllerProvider);
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectArchiveDao(instance, archiveDaoProvider.get());
    injectVaultController(instance, vaultControllerProvider.get());
  }

  @InjectedFieldSignature("com.yourname.archiveapp.MainActivity.archiveDao")
  public static void injectArchiveDao(MainActivity instance, ArchiveDao archiveDao) {
    instance.archiveDao = archiveDao;
  }

  @InjectedFieldSignature("com.yourname.archiveapp.MainActivity.vaultController")
  public static void injectVaultController(MainActivity instance, VaultController vaultController) {
    instance.vaultController = vaultController;
  }
}
