package com.musclelog.app;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.musclelog.app.data.local.GymDatabase;
import com.musclelog.app.data.local.dao.ExerciseDao;
import com.musclelog.app.data.local.dao.MuscleDao;
import com.musclelog.app.data.local.dao.WorkoutDao;
import com.musclelog.app.data.prefs.SettingsRepository;
import com.musclelog.app.data.repository.BackupRepository;
import com.musclelog.app.data.repository.ExerciseRepository;
import com.musclelog.app.data.repository.MuscleRepository;
import com.musclelog.app.data.repository.WorkoutRepository;
import com.musclelog.app.di.DatabaseModule_ProvideExerciseDaoFactory;
import com.musclelog.app.di.DatabaseModule_ProvideGymDatabaseFactory;
import com.musclelog.app.di.DatabaseModule_ProvideMuscleDaoFactory;
import com.musclelog.app.di.DatabaseModule_ProvideWorkoutDaoFactory;
import com.musclelog.app.timer.RestTimerController;
import com.musclelog.app.ui.body.BodyViewModel;
import com.musclelog.app.ui.body.BodyViewModel_HiltModules;
import com.musclelog.app.ui.body.BodyViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.musclelog.app.ui.body.BodyViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.musclelog.app.ui.body.MeshMapLoader;
import com.musclelog.app.ui.exercise.ExerciseEditorViewModel;
import com.musclelog.app.ui.exercise.ExerciseEditorViewModel_HiltModules;
import com.musclelog.app.ui.exercise.ExerciseEditorViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.musclelog.app.ui.exercise.ExerciseEditorViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.musclelog.app.ui.exercise.ExerciseViewModel;
import com.musclelog.app.ui.exercise.ExerciseViewModel_HiltModules;
import com.musclelog.app.ui.exercise.ExerciseViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.musclelog.app.ui.exercise.ExerciseViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.musclelog.app.ui.history.HistoryViewModel;
import com.musclelog.app.ui.history.HistoryViewModel_HiltModules;
import com.musclelog.app.ui.history.HistoryViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.musclelog.app.ui.history.HistoryViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.musclelog.app.ui.history.SessionDetailViewModel;
import com.musclelog.app.ui.history.SessionDetailViewModel_HiltModules;
import com.musclelog.app.ui.history.SessionDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.musclelog.app.ui.history.SessionDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.musclelog.app.ui.muscle.MuscleDetailViewModel;
import com.musclelog.app.ui.muscle.MuscleDetailViewModel_HiltModules;
import com.musclelog.app.ui.muscle.MuscleDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.musclelog.app.ui.muscle.MuscleDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.musclelog.app.ui.muscle.MuscleListViewModel;
import com.musclelog.app.ui.muscle.MuscleListViewModel_HiltModules;
import com.musclelog.app.ui.muscle.MuscleListViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.musclelog.app.ui.muscle.MuscleListViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.musclelog.app.ui.settings.SettingsViewModel;
import com.musclelog.app.ui.settings.SettingsViewModel_HiltModules;
import com.musclelog.app.ui.settings.SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.musclelog.app.ui.settings.SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.musclelog.app.ui.today.TodayViewModel;
import com.musclelog.app.ui.today.TodayViewModel_HiltModules;
import com.musclelog.app.ui.today.TodayViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.musclelog.app.ui.today.TodayViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerMuscleLogApp_HiltComponents_SingletonC {
  private DaggerMuscleLogApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public MuscleLogApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements MuscleLogApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public MuscleLogApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements MuscleLogApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public MuscleLogApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements MuscleLogApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public MuscleLogApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements MuscleLogApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public MuscleLogApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements MuscleLogApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public MuscleLogApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements MuscleLogApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public MuscleLogApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements MuscleLogApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public MuscleLogApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends MuscleLogApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends MuscleLogApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends MuscleLogApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends MuscleLogApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
      injectMainActivity2(mainActivity);
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(MapBuilder.<String, Boolean>newMapBuilder(9).put(BodyViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, BodyViewModel_HiltModules.KeyModule.provide()).put(ExerciseEditorViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ExerciseEditorViewModel_HiltModules.KeyModule.provide()).put(ExerciseViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ExerciseViewModel_HiltModules.KeyModule.provide()).put(HistoryViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, HistoryViewModel_HiltModules.KeyModule.provide()).put(MuscleDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, MuscleDetailViewModel_HiltModules.KeyModule.provide()).put(MuscleListViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, MuscleListViewModel_HiltModules.KeyModule.provide()).put(SessionDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SessionDetailViewModel_HiltModules.KeyModule.provide()).put(SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SettingsViewModel_HiltModules.KeyModule.provide()).put(TodayViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, TodayViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    private MainActivity injectMainActivity2(MainActivity instance) {
      MainActivity_MembersInjector.injectSettingsRepository(instance, singletonCImpl.settingsRepositoryProvider.get());
      MainActivity_MembersInjector.injectWorkoutRepository(instance, singletonCImpl.workoutRepositoryProvider.get());
      return instance;
    }
  }

  private static final class ViewModelCImpl extends MuscleLogApp_HiltComponents.ViewModelC {
    private final SavedStateHandle savedStateHandle;

    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<BodyViewModel> bodyViewModelProvider;

    private Provider<ExerciseEditorViewModel> exerciseEditorViewModelProvider;

    private Provider<ExerciseViewModel> exerciseViewModelProvider;

    private Provider<HistoryViewModel> historyViewModelProvider;

    private Provider<MuscleDetailViewModel> muscleDetailViewModelProvider;

    private Provider<MuscleListViewModel> muscleListViewModelProvider;

    private Provider<SessionDetailViewModel> sessionDetailViewModelProvider;

    private Provider<SettingsViewModel> settingsViewModelProvider;

    private Provider<TodayViewModel> todayViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.savedStateHandle = savedStateHandleParam;
      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.bodyViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.exerciseEditorViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.exerciseViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.historyViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.muscleDetailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.muscleListViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.sessionDetailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
      this.todayViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 8);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(9).put(BodyViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) bodyViewModelProvider)).put(ExerciseEditorViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) exerciseEditorViewModelProvider)).put(ExerciseViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) exerciseViewModelProvider)).put(HistoryViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) historyViewModelProvider)).put(MuscleDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) muscleDetailViewModelProvider)).put(MuscleListViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) muscleListViewModelProvider)).put(SessionDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) sessionDetailViewModelProvider)).put(SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) settingsViewModelProvider)).put(TodayViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) todayViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.musclelog.app.ui.body.BodyViewModel 
          return (T) new BodyViewModel(singletonCImpl.muscleRepositoryProvider.get(), singletonCImpl.workoutRepositoryProvider.get(), singletonCImpl.meshMapLoaderProvider.get());

          case 1: // com.musclelog.app.ui.exercise.ExerciseEditorViewModel 
          return (T) new ExerciseEditorViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.exerciseRepositoryProvider.get(), singletonCImpl.muscleRepositoryProvider.get());

          case 2: // com.musclelog.app.ui.exercise.ExerciseViewModel 
          return (T) new ExerciseViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.exerciseRepositoryProvider.get(), singletonCImpl.workoutRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.restTimerControllerProvider.get());

          case 3: // com.musclelog.app.ui.history.HistoryViewModel 
          return (T) new HistoryViewModel(singletonCImpl.workoutRepositoryProvider.get(), singletonCImpl.muscleRepositoryProvider.get(), singletonCImpl.exerciseRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get());

          case 4: // com.musclelog.app.ui.muscle.MuscleDetailViewModel 
          return (T) new MuscleDetailViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.muscleRepositoryProvider.get(), singletonCImpl.exerciseRepositoryProvider.get(), singletonCImpl.workoutRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get());

          case 5: // com.musclelog.app.ui.muscle.MuscleListViewModel 
          return (T) new MuscleListViewModel(singletonCImpl.muscleRepositoryProvider.get());

          case 6: // com.musclelog.app.ui.history.SessionDetailViewModel 
          return (T) new SessionDetailViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.workoutRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get());

          case 7: // com.musclelog.app.ui.settings.SettingsViewModel 
          return (T) new SettingsViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.backupRepositoryProvider.get());

          case 8: // com.musclelog.app.ui.today.TodayViewModel 
          return (T) new TodayViewModel(singletonCImpl.workoutRepositoryProvider.get(), singletonCImpl.exerciseRepositoryProvider.get(), singletonCImpl.muscleRepositoryProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.restTimerControllerProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends MuscleLogApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends MuscleLogApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends MuscleLogApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<SettingsRepository> settingsRepositoryProvider;

    private Provider<GymDatabase> provideGymDatabaseProvider;

    private Provider<WorkoutRepository> workoutRepositoryProvider;

    private Provider<MuscleRepository> muscleRepositoryProvider;

    private Provider<MeshMapLoader> meshMapLoaderProvider;

    private Provider<ExerciseRepository> exerciseRepositoryProvider;

    private Provider<RestTimerController> restTimerControllerProvider;

    private Provider<BackupRepository> backupRepositoryProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private WorkoutDao workoutDao() {
      return DatabaseModule_ProvideWorkoutDaoFactory.provideWorkoutDao(provideGymDatabaseProvider.get());
    }

    private MuscleDao muscleDao() {
      return DatabaseModule_ProvideMuscleDaoFactory.provideMuscleDao(provideGymDatabaseProvider.get());
    }

    private ExerciseDao exerciseDao() {
      return DatabaseModule_ProvideExerciseDaoFactory.provideExerciseDao(provideGymDatabaseProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.settingsRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SettingsRepository>(singletonCImpl, 0));
      this.provideGymDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<GymDatabase>(singletonCImpl, 2));
      this.workoutRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<WorkoutRepository>(singletonCImpl, 1));
      this.muscleRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<MuscleRepository>(singletonCImpl, 3));
      this.meshMapLoaderProvider = DoubleCheck.provider(new SwitchingProvider<MeshMapLoader>(singletonCImpl, 4));
      this.exerciseRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ExerciseRepository>(singletonCImpl, 5));
      this.restTimerControllerProvider = DoubleCheck.provider(new SwitchingProvider<RestTimerController>(singletonCImpl, 6));
      this.backupRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<BackupRepository>(singletonCImpl, 7));
    }

    @Override
    public void injectMuscleLogApp(MuscleLogApp muscleLogApp) {
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.musclelog.app.data.prefs.SettingsRepository 
          return (T) new SettingsRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 1: // com.musclelog.app.data.repository.WorkoutRepository 
          return (T) new WorkoutRepository(singletonCImpl.workoutDao());

          case 2: // com.musclelog.app.data.local.GymDatabase 
          return (T) DatabaseModule_ProvideGymDatabaseFactory.provideGymDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 3: // com.musclelog.app.data.repository.MuscleRepository 
          return (T) new MuscleRepository(singletonCImpl.muscleDao());

          case 4: // com.musclelog.app.ui.body.MeshMapLoader 
          return (T) new MeshMapLoader(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 5: // com.musclelog.app.data.repository.ExerciseRepository 
          return (T) new ExerciseRepository(singletonCImpl.exerciseDao(), singletonCImpl.muscleDao());

          case 6: // com.musclelog.app.timer.RestTimerController 
          return (T) new RestTimerController(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 7: // com.musclelog.app.data.repository.BackupRepository 
          return (T) new BackupRepository(singletonCImpl.provideGymDatabaseProvider.get(), singletonCImpl.muscleDao(), singletonCImpl.exerciseDao(), singletonCImpl.workoutDao(), singletonCImpl.settingsRepositoryProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
