package com.musclelog.app.ui.history;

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
public final class HistoryViewModel_Factory implements Factory<HistoryViewModel> {
  private final Provider<WorkoutRepository> workoutRepositoryProvider;

  private final Provider<MuscleRepository> muscleRepositoryProvider;

  private final Provider<ExerciseRepository> exerciseRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  public HistoryViewModel_Factory(Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<MuscleRepository> muscleRepositoryProvider,
      Provider<ExerciseRepository> exerciseRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.workoutRepositoryProvider = workoutRepositoryProvider;
    this.muscleRepositoryProvider = muscleRepositoryProvider;
    this.exerciseRepositoryProvider = exerciseRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public HistoryViewModel get() {
    return newInstance(workoutRepositoryProvider.get(), muscleRepositoryProvider.get(), exerciseRepositoryProvider.get(), settingsRepositoryProvider.get());
  }

  public static HistoryViewModel_Factory create(
      javax.inject.Provider<WorkoutRepository> workoutRepositoryProvider,
      javax.inject.Provider<MuscleRepository> muscleRepositoryProvider,
      javax.inject.Provider<ExerciseRepository> exerciseRepositoryProvider,
      javax.inject.Provider<SettingsRepository> settingsRepositoryProvider) {
    return new HistoryViewModel_Factory(Providers.asDaggerProvider(workoutRepositoryProvider), Providers.asDaggerProvider(muscleRepositoryProvider), Providers.asDaggerProvider(exerciseRepositoryProvider), Providers.asDaggerProvider(settingsRepositoryProvider));
  }

  public static HistoryViewModel_Factory create(
      Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<MuscleRepository> muscleRepositoryProvider,
      Provider<ExerciseRepository> exerciseRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new HistoryViewModel_Factory(workoutRepositoryProvider, muscleRepositoryProvider, exerciseRepositoryProvider, settingsRepositoryProvider);
  }

  public static HistoryViewModel newInstance(WorkoutRepository workoutRepository,
      MuscleRepository muscleRepository, ExerciseRepository exerciseRepository,
      SettingsRepository settingsRepository) {
    return new HistoryViewModel(workoutRepository, muscleRepository, exerciseRepository, settingsRepository);
  }
}
