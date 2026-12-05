package com.musclelog.app.di;

import android.content.Context;
import com.musclelog.app.data.local.GymDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class DatabaseModule_ProvideGymDatabaseFactory implements Factory<GymDatabase> {
  private final Provider<Context> contextProvider;

  public DatabaseModule_ProvideGymDatabaseFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public GymDatabase get() {
    return provideGymDatabase(contextProvider.get());
  }

  public static DatabaseModule_ProvideGymDatabaseFactory create(
      javax.inject.Provider<Context> contextProvider) {
    return new DatabaseModule_ProvideGymDatabaseFactory(Providers.asDaggerProvider(contextProvider));
  }

  public static DatabaseModule_ProvideGymDatabaseFactory create(Provider<Context> contextProvider) {
    return new DatabaseModule_ProvideGymDatabaseFactory(contextProvider);
  }

  public static GymDatabase provideGymDatabase(Context context) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideGymDatabase(context));
  }
}
