package com.musclelog.app.ui.exercise;

import androidx.lifecycle.SavedStateHandle;
import com.musclelog.app.data.repository.ExerciseRepository;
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
public final class ExerciseEditorViewModel_Factory implements Factory<ExerciseEditorViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<ExerciseRepository> exerciseRepositoryProvider;

  private final Provider<MuscleRepository> muscleRepositoryProvider;

  public ExerciseEditorViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<ExerciseRepository> exerciseRepositoryProvider,
      Provider<MuscleRepository> muscleRepositoryProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.exerciseRepositoryProvider = exerciseRepositoryProvider;
    this.muscleRepositoryProvider = muscleRepositoryProvider;
  }

  @Override
  public ExerciseEditorViewModel get() {
    return newInstance(savedStateHandleProvider.get(), exerciseRepositoryProvider.get(), muscleRepositoryProvider.get());
  }

  public static ExerciseEditorViewModel_Factory create(
      javax.inject.Provider<SavedStateHandle> savedStateHandleProvider,
      javax.inject.Provider<ExerciseRepository> exerciseRepositoryProvider,
      javax.inject.Provider<MuscleRepository> muscleRepositoryProvider) {
    return new ExerciseEditorViewModel_Factory(Providers.asDaggerProvider(savedStateHandleProvider), Providers.asDaggerProvider(exerciseRepositoryProvider), Providers.asDaggerProvider(muscleRepositoryProvider));
  }

  public static ExerciseEditorViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<ExerciseRepository> exerciseRepositoryProvider,
      Provider<MuscleRepository> muscleRepositoryProvider) {
    return new ExerciseEditorViewModel_Factory(savedStateHandleProvider, exerciseRepositoryProvider, muscleRepositoryProvider);
  }

  public static ExerciseEditorViewModel newInstance(SavedStateHandle savedStateHandle,
      ExerciseRepository exerciseRepository, MuscleRepository muscleRepository) {
    return new ExerciseEditorViewModel(savedStateHandle, exerciseRepository, muscleRepository);
  }
}
