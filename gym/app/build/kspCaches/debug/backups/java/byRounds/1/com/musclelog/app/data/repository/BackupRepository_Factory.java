package com.musclelog.app.data.repository;

import com.musclelog.app.data.local.GymDatabase;
import com.musclelog.app.data.local.dao.ExerciseDao;
import com.musclelog.app.data.local.dao.MuscleDao;
import com.musclelog.app.data.local.dao.WorkoutDao;
import com.musclelog.app.data.prefs.SettingsRepository;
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
public final class BackupRepository_Factory implements Factory<BackupRepository> {
  private final Provider<GymDatabase> databaseProvider;

  private final Provider<MuscleDao> muscleDaoProvider;

  private final Provider<ExerciseDao> exerciseDaoProvider;

  private final Provider<WorkoutDao> workoutDaoProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  public BackupRepository_Factory(Provider<GymDatabase> databaseProvider,
      Provider<MuscleDao> muscleDaoProvider, Provider<ExerciseDao> exerciseDaoProvider,
      Provider<WorkoutDao> workoutDaoProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.databaseProvider = databaseProvider;
    this.muscleDaoProvider = muscleDaoProvider;
    this.exerciseDaoProvider = exerciseDaoProvider;
    this.workoutDaoProvider = workoutDaoProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public BackupRepository get() {
    return newInstance(databaseProvider.get(), muscleDaoProvider.get(), exerciseDaoProvider.get(), workoutDaoProvider.get(), settingsRepositoryProvider.get());
  }

  public static BackupRepository_Factory create(javax.inject.Provider<GymDatabase> databaseProvider,
      javax.inject.Provider<MuscleDao> muscleDaoProvider,
      javax.inject.Provider<ExerciseDao> exerciseDaoProvider,
      javax.inject.Provider<WorkoutDao> workoutDaoProvider,
      javax.inject.Provider<SettingsRepository> settingsRepositoryProvider) {
    return new BackupRepository_Factory(Providers.asDaggerProvider(databaseProvider), Providers.asDaggerProvider(muscleDaoProvider), Providers.asDaggerProvider(exerciseDaoProvider), Providers.asDaggerProvider(workoutDaoProvider), Providers.asDaggerProvider(settingsRepositoryProvider));
  }

  public static BackupRepository_Factory create(Provider<GymDatabase> databaseProvider,
      Provider<MuscleDao> muscleDaoProvider, Provider<ExerciseDao> exerciseDaoProvider,
      Provider<WorkoutDao> workoutDaoProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new BackupRepository_Factory(databaseProvider, muscleDaoProvider, exerciseDaoProvider, workoutDaoProvider, settingsRepositoryProvider);
  }

  public static BackupRepository newInstance(GymDatabase database, MuscleDao muscleDao,
      ExerciseDao exerciseDao, WorkoutDao workoutDao, SettingsRepository settingsRepository) {
    return new BackupRepository(database, muscleDao, exerciseDao, workoutDao, settingsRepository);
  }
}
