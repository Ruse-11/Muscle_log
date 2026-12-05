package com.musclelog.app.ui.muscle;

import com.musclelog.app.data.repository.MuscleRepository;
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
public final class MuscleListViewModel_Factory implements Factory<MuscleListViewModel> {
  private final Provider<MuscleRepository> muscleRepositoryProvider;

  public MuscleListViewModel_Factory(Provider<MuscleRepository> muscleRepositoryProvider) {
    this.muscleRepositoryProvider = muscleRepositoryProvider;
  }

  @Override
  public MuscleListViewModel get() {
    return newInstance(muscleRepositoryProvider.get());
  }

  public static MuscleListViewModel_Factory create(
      javax.inject.Provider<MuscleRepository> muscleRepositoryProvider) {
    return new MuscleListViewModel_Factory(Providers.asDaggerProvider(muscleRepositoryProvider));
  }

  public static MuscleListViewModel_Factory create(
      Provider<MuscleRepository> muscleRepositoryProvider) {
    return new MuscleListViewModel_Factory(muscleRepositoryProvider);
  }

  public static MuscleListViewModel newInstance(MuscleRepository muscleRepository) {
    return new MuscleListViewModel(muscleRepository);
  }
}
