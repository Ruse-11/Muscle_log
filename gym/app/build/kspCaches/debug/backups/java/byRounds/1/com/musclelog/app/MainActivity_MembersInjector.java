package com.musclelog.app;

import com.musclelog.app.data.prefs.SettingsRepository;
import com.musclelog.app.data.repository.WorkoutRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<WorkoutRepository> workoutRepositoryProvider;

  public MainActivity_MembersInjector(Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<WorkoutRepository> workoutRepositoryProvider) {
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.workoutRepositoryProvider = workoutRepositoryProvider;
  }

  public static MembersInjector<MainActivity> create(
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<WorkoutRepository> workoutRepositoryProvider) {
    return new MainActivity_MembersInjector(settingsRepositoryProvider, workoutRepositoryProvider);
  }

  public static MembersInjector<MainActivity> create(
      javax.inject.Provider<SettingsRepository> settingsRepositoryProvider,
      javax.inject.Provider<WorkoutRepository> workoutRepositoryProvider) {
    return new MainActivity_MembersInjector(Providers.asDaggerProvider(settingsRepositoryProvider), Providers.asDaggerProvider(workoutRepositoryProvider));
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectSettingsRepository(instance, settingsRepositoryProvider.get());
    injectWorkoutRepository(instance, workoutRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.musclelog.app.MainActivity.settingsRepository")
  public static void injectSettingsRepository(MainActivity instance,
      SettingsRepository settingsRepository) {
    instance.settingsRepository = settingsRepository;
  }

  @InjectedFieldSignature("com.musclelog.app.MainActivity.workoutRepository")
  public static void injectWorkoutRepository(MainActivity instance,
      WorkoutRepository workoutRepository) {
    instance.workoutRepository = workoutRepository;
  }
}
