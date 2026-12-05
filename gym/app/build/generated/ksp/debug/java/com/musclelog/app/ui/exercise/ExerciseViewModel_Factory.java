package com.musclelog.app.ui.exercise;

import androidx.lifecycle.SavedStateHandle;
import com.musclelog.app.data.prefs.SettingsRepository;
import com.musclelog.app.data.repository.ExerciseRepository;
import com.musclelog.app.data.repository.WorkoutRepository;
import com.musclelog.app.timer.RestTimerController;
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
public final class ExerciseViewModel_Factory implements Factory<ExerciseViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<ExerciseRepository> exerciseRepositoryProvider;

  private final Provider<WorkoutRepository> workoutRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<RestTimerController> restTimerControllerProvider;

  public ExerciseViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<ExerciseRepository> exerciseRepositoryProvider,
      Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<RestTimerController> restTimerControllerProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.exerciseRepositoryProvider = exerciseRepositoryProvider;
    this.workoutRepositoryProvider = workoutRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.restTimerControllerProvider = restTimerControllerProvider;
  }

  @Override
  public ExerciseViewModel get() {
    return newInstance(savedStateHandleProvider.get(), exerciseRepositoryProvider.get(), workoutRepositoryProvider.get(), settingsRepositoryProvider.get(), restTimerControllerProvider.get());
  }

  public static ExerciseViewModel_Factory create(
      javax.inject.Provider<SavedStateHandle> savedStateHandleProvider,
      javax.inject.Provider<ExerciseRepository> exerciseRepositoryProvider,
      javax.inject.Provider<WorkoutRepository> workoutRepositoryProvider,
      javax.inject.Provider<SettingsRepository> settingsRepositoryProvider,
      javax.inject.Provider<RestTimerController> restTimerControllerProvider) {
    return new ExerciseViewModel_Factory(Providers.asDaggerProvider(savedStateHandleProvider), Providers.asDaggerProvider(exerciseRepositoryProvider), Providers.asDaggerProvider(workoutRepositoryProvider), Providers.asDaggerProvider(settingsRepositoryProvider), Providers.asDaggerProvider(restTimerControllerProvider));
  }

  public static ExerciseViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<ExerciseRepository> exerciseRepositoryProvider,
      Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<RestTimerController> restTimerControllerProvider) {
    return new ExerciseViewModel_Factory(savedStateHandleProvider, exerciseRepositoryProvider, workoutRepositoryProvider, settingsRepositoryProvider, restTimerControllerProvider);
  }

  public static ExerciseViewModel newInstance(SavedStateHandle savedStateHandle,
      ExerciseRepository exerciseRepository, WorkoutRepository workoutRepository,
      SettingsRepository settingsRepository, RestTimerController restTimerController) {
    return new ExerciseViewModel(savedStateHandle, exerciseRepository, workoutRepository, settingsRepository, restTimerController);
  }
}
