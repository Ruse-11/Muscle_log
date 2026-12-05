package com.musclelog.app.data.repository;

import com.musclelog.app.data.local.dao.WorkoutDao;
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
public final class WorkoutRepository_Factory implements Factory<WorkoutRepository> {
  private final Provider<WorkoutDao> workoutDaoProvider;

  public WorkoutRepository_Factory(Provider<WorkoutDao> workoutDaoProvider) {
    this.workoutDaoProvider = workoutDaoProvider;
  }

  @Override
  public WorkoutRepository get() {
    return newInstance(workoutDaoProvider.get());
  }

  public static WorkoutRepository_Factory create(
      javax.inject.Provider<WorkoutDao> workoutDaoProvider) {
    return new WorkoutRepository_Factory(Providers.asDaggerProvider(workoutDaoProvider));
  }

  public static WorkoutRepository_Factory create(Provider<WorkoutDao> workoutDaoProvider) {
    return new WorkoutRepository_Factory(workoutDaoProvider);
  }

  public static WorkoutRepository newInstance(WorkoutDao workoutDao) {
    return new WorkoutRepository(workoutDao);
  }
}
