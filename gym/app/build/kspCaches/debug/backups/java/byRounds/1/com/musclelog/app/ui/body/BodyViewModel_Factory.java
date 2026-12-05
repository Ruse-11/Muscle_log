package com.musclelog.app.ui.body;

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
public final class BodyViewModel_Factory implements Factory<BodyViewModel> {
  private final Provider<MuscleRepository> muscleRepositoryProvider;

  private final Provider<WorkoutRepository> workoutRepositoryProvider;

  private final Provider<MeshMapLoader> meshMapLoaderProvider;

  public BodyViewModel_Factory(Provider<MuscleRepository> muscleRepositoryProvider,
      Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<MeshMapLoader> meshMapLoaderProvider) {
    this.muscleRepositoryProvider = muscleRepositoryProvider;
    this.workoutRepositoryProvider = workoutRepositoryProvider;
    this.meshMapLoaderProvider = meshMapLoaderProvider;
  }

  @Override
  public BodyViewModel get() {
    return newInstance(muscleRepositoryProvider.get(), workoutRepositoryProvider.get(), meshMapLoaderProvider.get());
  }

  public static BodyViewModel_Factory create(
      javax.inject.Provider<MuscleRepository> muscleRepositoryProvider,
      javax.inject.Provider<WorkoutRepository> workoutRepositoryProvider,
      javax.inject.Provider<MeshMapLoader> meshMapLoaderProvider) {
    return new BodyViewModel_Factory(Providers.asDaggerProvider(muscleRepositoryProvider), Providers.asDaggerProvider(workoutRepositoryProvider), Providers.asDaggerProvider(meshMapLoaderProvider));
  }

  public static BodyViewModel_Factory create(Provider<MuscleRepository> muscleRepositoryProvider,
      Provider<WorkoutRepository> workoutRepositoryProvider,
      Provider<MeshMapLoader> meshMapLoaderProvider) {
    return new BodyViewModel_Factory(muscleRepositoryProvider, workoutRepositoryProvider, meshMapLoaderProvider);
  }

  public static BodyViewModel newInstance(MuscleRepository muscleRepository,
      WorkoutRepository workoutRepository, MeshMapLoader meshMapLoader) {
    return new BodyViewModel(muscleRepository, workoutRepository, meshMapLoader);
  }
}
