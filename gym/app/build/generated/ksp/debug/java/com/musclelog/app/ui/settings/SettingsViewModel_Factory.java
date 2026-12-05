package com.musclelog.app.ui.settings;

import android.content.Context;
import com.musclelog.app.data.prefs.SettingsRepository;
import com.musclelog.app.data.repository.BackupRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<BackupRepository> backupRepositoryProvider;

  public SettingsViewModel_Factory(Provider<Context> contextProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BackupRepository> backupRepositoryProvider) {
    this.contextProvider = contextProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.backupRepositoryProvider = backupRepositoryProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(contextProvider.get(), settingsRepositoryProvider.get(), backupRepositoryProvider.get());
  }

  public static SettingsViewModel_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SettingsRepository> settingsRepositoryProvider,
      javax.inject.Provider<BackupRepository> backupRepositoryProvider) {
    return new SettingsViewModel_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(settingsRepositoryProvider), Providers.asDaggerProvider(backupRepositoryProvider));
  }

  public static SettingsViewModel_Factory create(Provider<Context> contextProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BackupRepository> backupRepositoryProvider) {
    return new SettingsViewModel_Factory(contextProvider, settingsRepositoryProvider, backupRepositoryProvider);
  }

  public static SettingsViewModel newInstance(Context context,
      SettingsRepository settingsRepository, BackupRepository backupRepository) {
    return new SettingsViewModel(context, settingsRepository, backupRepository);
  }
}
