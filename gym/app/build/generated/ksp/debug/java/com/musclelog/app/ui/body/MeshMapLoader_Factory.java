package com.musclelog.app.ui.body;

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
public final class MeshMapLoader_Factory implements Factory<MeshMapLoader> {
  private final Provider<Context> contextProvider;

  public MeshMapLoader_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public MeshMapLoader get() {
    return newInstance(contextProvider.get());
  }

  public static MeshMapLoader_Factory create(javax.inject.Provider<Context> contextProvider) {
    return new MeshMapLoader_Factory(Providers.asDaggerProvider(contextProvider));
  }

  public static MeshMapLoader_Factory create(Provider<Context> contextProvider) {
    return new MeshMapLoader_Factory(contextProvider);
  }

  public static MeshMapLoader newInstance(Context context) {
    return new MeshMapLoader(context);
  }
}
