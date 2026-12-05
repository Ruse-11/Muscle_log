package com.musclelog.app.timer;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class RestTimerController_Factory implements Factory<RestTimerController> {
  private final Provider<Context> contextProvider;

  public RestTimerController_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public RestTimerController get() {
    return newInstance(contextProvider.get());
  }

  public static RestTimerController_Factory create(javax.inject.Provider<Context> contextProvider) {
    return new RestTimerController_Factory(Providers.asDaggerProvider(contextProvider));
  }

  public static RestTimerController_Factory create(Provider<Context> contextProvider) {
    return new RestTimerController_Factory(contextProvider);
  }

  public static RestTimerController newInstance(Context context) {
    return new RestTimerController(context);
  }
}
