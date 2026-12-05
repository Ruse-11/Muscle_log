package com.musclelog.app.data.repository;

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
public final class MuscleRepository_Factory implements Factory<MuscleRepository> {
  private final Provider<MuscleDao> muscleDaoProvider;

  public MuscleRepository_Factory(Provider<MuscleDao> muscleDaoProvider) {
    this.muscleDaoProvider = muscleDaoProvider;
  }

  @Override
  public MuscleRepository get() {
    return newInstance(muscleDaoProvider.get());
  }

  public static MuscleRepository_Factory create(
      javax.inject.Provider<MuscleDao> muscleDaoProvider) {
    return new MuscleRepository_Factory(Providers.asDaggerProvider(muscleDaoProvider));
  }

  public static MuscleRepository_Factory create(Provider<MuscleDao> muscleDaoProvider) {
    return new MuscleRepository_Factory(muscleDaoProvider);
  }

  public static MuscleRepository newInstance(MuscleDao muscleDao) {
    return new MuscleRepository(muscleDao);
  }
}
