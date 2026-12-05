package com.musclelog.app.ui.muscle;

import androidx.lifecycle.SavedStateHandle;
import com.musclelog.app.data.prefs.SettingsRepository;
import com.musclelog.app.data.repository.ExerciseRepository;
import com.musclelog.app.data.repository.MuscleRepository;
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
public final class MuscleDetailViewModel_Factory implements Factory<MuscleDetailViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<MuscleRepository> muscleRepositoryProvider;

  private final Provider<ExerciseRepository> exerciseRepositoryProvider;

  private final Provider<WorkoutRepository> workoutRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  public MuscleDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<MuscleRepository> muscleRepositoryProvider,
      Provider<ExerciseRepository> exerciseRepositoryProvider,
      Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.muscleRepositoryProvider = muscleRepositoryProvider;
    this.exerciseRepositoryProvider = exerciseRepositoryProvider;
    this.workoutRepositoryProvider = workoutRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public MuscleDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), muscleRepositoryProvider.get(), exerciseRepositoryProvider.get(), workoutRepositoryProvider.get(), settingsRepositoryProvider.get());
  }

  public static MuscleDetailViewModel_Factory create(
      javax.inject.Provider<SavedStateHandle> savedStateHandleProvider,
      javax.inject.Provider<MuscleRepository> muscleRepositoryProvider,
      javax.inject.Provider<ExerciseRepository> exerciseRepositoryProvider,
      javax.inject.Provider<WorkoutRepository> workoutRepositoryProvider,
      javax.inject.Provider<SettingsRepository> settingsRepositoryProvider) {
    return new MuscleDetailViewModel_Factory(Providers.asDaggerProvider(savedStateHandleProvider), Providers.asDaggerProvider(muscleRepositoryProvider), Providers.asDaggerProvider(exerciseRepositoryProvider), Providers.asDaggerProvider(workoutRepositoryProvider), Providers.asDaggerProvider(settingsRepositoryProvider));
  }

  public static MuscleDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<MuscleRepository> muscleRepositoryProvider,
      Provider<ExerciseRepository> exerciseRepositoryProvider,
      Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new MuscleDetailViewModel_Factory(savedStateHandleProvider, muscleRepositoryProvider, exerciseRepositoryProvider, workoutRepositoryProvider, settingsRepositoryProvider);
  }

  public static MuscleDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      MuscleRepository muscleRepository, ExerciseRepository exerciseRepository,
      WorkoutRepository workoutRepository, SettingsRepository settingsRepository) {
    return new MuscleDetailViewModel(savedStateHandle, muscleRepository, exerciseRepository, workoutRepository, settingsRepository);
  }
}
