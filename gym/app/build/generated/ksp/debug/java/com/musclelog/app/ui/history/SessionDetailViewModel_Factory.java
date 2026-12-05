package com.musclelog.app.ui.history;

import androidx.lifecycle.SavedStateHandle;
import com.musclelog.app.data.prefs.SettingsRepository;
import com.musclelog.app.data.repository.WorkoutRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class SessionDetailViewModel_Factory implements Factory<SessionDetailViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<WorkoutRepository> workoutRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  public SessionDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.workoutRepositoryProvider = workoutRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public SessionDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), workoutRepositoryProvider.get(), settingsRepositoryProvider.get());
  }

  public static SessionDetailViewModel_Factory create(
      javax.inject.Provider<SavedStateHandle> savedStateHandleProvider,
      javax.inject.Provider<WorkoutRepository> workoutRepositoryProvider,
      javax.inject.Provider<SettingsRepository> settingsRepositoryProvider) {
    return new SessionDetailViewModel_Factory(Providers.asDaggerProvider(savedStateHandleProvider), Providers.asDaggerProvider(workoutRepositoryProvider), Providers.asDaggerProvider(settingsRepositoryProvider));
  }

  public static SessionDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new SessionDetailViewModel_Factory(savedStateHandleProvider, workoutRepositoryProvider, settingsRepositoryProvider);
  }

  public static SessionDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      WorkoutRepository workoutRepository, SettingsRepository settingsRepository) {
    return new SessionDetailViewModel(savedStateHandle, workoutRepository, settingsRepository);
  }
}
