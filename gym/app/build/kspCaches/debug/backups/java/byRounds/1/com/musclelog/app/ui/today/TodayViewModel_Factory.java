package com.musclelog.app.ui.today;

import com.musclelog.app.data.prefs.SettingsRepository;
import com.musclelog.app.data.repository.ExerciseRepository;
import com.musclelog.app.data.repository.MuscleRepository;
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
public final class TodayViewModel_Factory implements Factory<TodayViewModel> {
  private final Provider<WorkoutRepository> workoutRepositoryProvider;

  private final Provider<ExerciseRepository> exerciseRepositoryProvider;

  private final Provider<MuscleRepository> muscleRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<RestTimerController> restTimerControllerProvider;

  public TodayViewModel_Factory(Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<ExerciseRepository> exerciseRepositoryProvider,
      Provider<MuscleRepository> muscleRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<RestTimerController> restTimerControllerProvider) {
    this.workoutRepositoryProvider = workoutRepositoryProvider;
    this.exerciseRepositoryProvider = exerciseRepositoryProvider;
    this.muscleRepositoryProvider = muscleRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.restTimerControllerProvider = restTimerControllerProvider;
  }

  @Override
  public TodayViewModel get() {
    return newInstance(workoutRepositoryProvider.get(), exerciseRepositoryProvider.get(), muscleRepositoryProvider.get(), settingsRepositoryProvider.get(), restTimerControllerProvider.get());
  }

  public static TodayViewModel_Factory create(
      javax.inject.Provider<WorkoutRepository> workoutRepositoryProvider,
      javax.inject.Provider<ExerciseRepository> exerciseRepositoryProvider,
      javax.inject.Provider<MuscleRepository> muscleRepositoryProvider,
      javax.inject.Provider<SettingsRepository> settingsRepositoryProvider,
      javax.inject.Provider<RestTimerController> restTimerControllerProvider) {
    return new TodayViewModel_Factory(Providers.asDaggerProvider(workoutRepositoryProvider), Providers.asDaggerProvider(exerciseRepositoryProvider), Providers.asDaggerProvider(muscleRepositoryProvider), Providers.asDaggerProvider(settingsRepositoryProvider), Providers.asDaggerProvider(restTimerControllerProvider));
  }

  public static TodayViewModel_Factory create(Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<ExerciseRepository> exerciseRepositoryProvider,
      Provider<MuscleRepository> muscleRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<RestTimerController> restTimerControllerProvider) {
    return new TodayViewModel_Factory(workoutRepositoryProvider, exerciseRepositoryProvider, muscleRepositoryProvider, settingsRepositoryProvider, restTimerControllerProvider);
  }

  public static TodayViewModel newInstance(WorkoutRepository workoutRepository,
      ExerciseRepository exerciseRepository, MuscleRepository muscleRepository,
      SettingsRepository settingsRepository, RestTimerController restTimerController) {
    return new TodayViewModel(workoutRepository, exerciseRepository, muscleRepository, settingsRepository, restTimerController);
  }
}
