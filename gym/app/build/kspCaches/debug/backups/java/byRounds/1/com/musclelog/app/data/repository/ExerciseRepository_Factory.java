package com.musclelog.app.data.repository;

import com.musclelog.app.data.local.dao.ExerciseDao;
import com.musclelog.app.data.local.dao.MuscleDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class ExerciseRepository_Factory implements Factory<ExerciseRepository> {
  private final Provider<ExerciseDao> exerciseDaoProvider;

  private final Provider<MuscleDao> muscleDaoProvider;

  public ExerciseRepository_Factory(Provider<ExerciseDao> exerciseDaoProvider,
      Provider<MuscleDao> muscleDaoProvider) {
    this.exerciseDaoProvider = exerciseDaoProvider;
    this.muscleDaoProvider = muscleDaoProvider;
  }

  @Override
  public ExerciseRepository get() {
    return newInstance(exerciseDaoProvider.get(), muscleDaoProvider.get());
  }

  public static ExerciseRepository_Factory create(
      javax.inject.Provider<ExerciseDao> exerciseDaoProvider,
      javax.inject.Provider<MuscleDao> muscleDaoProvider) {
    return new ExerciseRepository_Factory(Providers.asDaggerProvider(exerciseDaoProvider), Providers.asDaggerProvider(muscleDaoProvider));
  }

  public static ExerciseRepository_Factory create(Provider<ExerciseDao> exerciseDaoProvider,
      Provider<MuscleDao> muscleDaoProvider) {
    return new ExerciseRepository_Factory(exerciseDaoProvider, muscleDaoProvider);
  }

  public static ExerciseRepository newInstance(ExerciseDao exerciseDao, MuscleDao muscleDao) {
    return new ExerciseRepository(exerciseDao, muscleDao);
  }
}
