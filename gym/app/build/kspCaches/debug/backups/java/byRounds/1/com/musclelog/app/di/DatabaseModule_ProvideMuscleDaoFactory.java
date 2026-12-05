package com.musclelog.app.di;

import com.musclelog.app.data.local.GymDatabase;
import com.musclelog.app.data.local.dao.MuscleDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideMuscleDaoFactory implements Factory<MuscleDao> {
  private final Provider<GymDatabase> databaseProvider;

  public DatabaseModule_ProvideMuscleDaoFactory(Provider<GymDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public MuscleDao get() {
    return provideMuscleDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideMuscleDaoFactory create(
      javax.inject.Provider<GymDatabase> databaseProvider) {
    return new DatabaseModule_ProvideMuscleDaoFactory(Providers.asDaggerProvider(databaseProvider));
  }

  public static DatabaseModule_ProvideMuscleDaoFactory create(
      Provider<GymDatabase> databaseProvider) {
    return new DatabaseModule_ProvideMuscleDaoFactory(databaseProvider);
  }

  public static MuscleDao provideMuscleDao(GymDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideMuscleDao(database));
  }
}
