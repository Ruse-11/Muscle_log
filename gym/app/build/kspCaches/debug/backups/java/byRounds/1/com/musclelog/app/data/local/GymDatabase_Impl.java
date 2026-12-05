package com.musclelog.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.musclelog.app.data.local.dao.ExerciseDao;
import com.musclelog.app.data.local.dao.ExerciseDao_Impl;
import com.musclelog.app.data.local.dao.MuscleDao;
import com.musclelog.app.data.local.dao.MuscleDao_Impl;
import com.musclelog.app.data.local.dao.WorkoutDao;
import com.musclelog.app.data.local.dao.WorkoutDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class GymDatabase_Impl extends GymDatabase {
  private volatile MuscleDao _muscleDao;

  private volatile ExerciseDao _exerciseDao;

  private volatile WorkoutDao _workoutDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(2) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `muscle` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `code` TEXT NOT NULL, `name` TEXT NOT NULL, `parentId` INTEGER, `sortOrder` INTEGER NOT NULL, `depth` INTEGER NOT NULL, `path` TEXT NOT NULL, FOREIGN KEY(`parentId`) REFERENCES `muscle`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_muscle_code` ON `muscle` (`code`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_muscle_parentId` ON `muscle` (`parentId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_muscle_path` ON `muscle` (`path`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `exercise` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `primaryMuscleId` INTEGER NOT NULL, `equipment` TEXT, `notes` TEXT, `isArchived` INTEGER NOT NULL, `isSeeded` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`primaryMuscleId`) REFERENCES `muscle`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_primaryMuscleId` ON `exercise` (`primaryMuscleId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_name` ON `exercise` (`name`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `exercise_secondary_muscle` (`exerciseId` INTEGER NOT NULL, `muscleId` INTEGER NOT NULL, PRIMARY KEY(`exerciseId`, `muscleId`), FOREIGN KEY(`exerciseId`) REFERENCES `exercise`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`muscleId`) REFERENCES `muscle`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_secondary_muscle_muscleId` ON `exercise_secondary_muscle` (`muscleId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `workout_session` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `startedAt` INTEGER NOT NULL, `endedAt` INTEGER, `notes` TEXT)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_session_date` ON `workout_session` (`date`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `session_exercise` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `exerciseId` INTEGER NOT NULL, `orderIndex` INTEGER NOT NULL, `notes` TEXT, FOREIGN KEY(`sessionId`) REFERENCES `workout_session`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`exerciseId`) REFERENCES `exercise`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_session_exercise_sessionId` ON `session_exercise` (`sessionId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_session_exercise_exerciseId` ON `session_exercise` (`exerciseId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `set_entry` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionExerciseId` INTEGER NOT NULL, `setNumber` INTEGER NOT NULL, `reps` INTEGER NOT NULL, `weightKg` REAL NOT NULL, `isWarmup` INTEGER NOT NULL, `completedAt` INTEGER NOT NULL, FOREIGN KEY(`sessionExerciseId`) REFERENCES `session_exercise`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_set_entry_sessionExerciseId` ON `set_entry` (`sessionExerciseId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '8c9941ab3c6e9bd8d8632347b1354f27')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `muscle`");
        db.execSQL("DROP TABLE IF EXISTS `exercise`");
        db.execSQL("DROP TABLE IF EXISTS `exercise_secondary_muscle`");
        db.execSQL("DROP TABLE IF EXISTS `workout_session`");
        db.execSQL("DROP TABLE IF EXISTS `session_exercise`");
        db.execSQL("DROP TABLE IF EXISTS `set_entry`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsMuscle = new HashMap<String, TableInfo.Column>(7);
        _columnsMuscle.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMuscle.put("code", new TableInfo.Column("code", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMuscle.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMuscle.put("parentId", new TableInfo.Column("parentId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMuscle.put("sortOrder", new TableInfo.Column("sortOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMuscle.put("depth", new TableInfo.Column("depth", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMuscle.put("path", new TableInfo.Column("path", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMuscle = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysMuscle.add(new TableInfo.ForeignKey("muscle", "RESTRICT", "NO ACTION", Arrays.asList("parentId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesMuscle = new HashSet<TableInfo.Index>(3);
        _indicesMuscle.add(new TableInfo.Index("index_muscle_code", true, Arrays.asList("code"), Arrays.asList("ASC")));
        _indicesMuscle.add(new TableInfo.Index("index_muscle_parentId", false, Arrays.asList("parentId"), Arrays.asList("ASC")));
        _indicesMuscle.add(new TableInfo.Index("index_muscle_path", false, Arrays.asList("path"), Arrays.asList("ASC")));
        final TableInfo _infoMuscle = new TableInfo("muscle", _columnsMuscle, _foreignKeysMuscle, _indicesMuscle);
        final TableInfo _existingMuscle = TableInfo.read(db, "muscle");
        if (!_infoMuscle.equals(_existingMuscle)) {
          return new RoomOpenHelper.ValidationResult(false, "muscle(com.musclelog.app.data.local.entity.MuscleEntity).\n"
                  + " Expected:\n" + _infoMuscle + "\n"
                  + " Found:\n" + _existingMuscle);
        }
        final HashMap<String, TableInfo.Column> _columnsExercise = new HashMap<String, TableInfo.Column>(8);
        _columnsExercise.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExercise.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExercise.put("primaryMuscleId", new TableInfo.Column("primaryMuscleId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExercise.put("equipment", new TableInfo.Column("equipment", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExercise.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExercise.put("isArchived", new TableInfo.Column("isArchived", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExercise.put("isSeeded", new TableInfo.Column("isSeeded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExercise.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysExercise = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysExercise.add(new TableInfo.ForeignKey("muscle", "RESTRICT", "NO ACTION", Arrays.asList("primaryMuscleId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesExercise = new HashSet<TableInfo.Index>(2);
        _indicesExercise.add(new TableInfo.Index("index_exercise_primaryMuscleId", false, Arrays.asList("primaryMuscleId"), Arrays.asList("ASC")));
        _indicesExercise.add(new TableInfo.Index("index_exercise_name", false, Arrays.asList("name"), Arrays.asList("ASC")));
        final TableInfo _infoExercise = new TableInfo("exercise", _columnsExercise, _foreignKeysExercise, _indicesExercise);
        final TableInfo _existingExercise = TableInfo.read(db, "exercise");
        if (!_infoExercise.equals(_existingExercise)) {
          return new RoomOpenHelper.ValidationResult(false, "exercise(com.musclelog.app.data.local.entity.ExerciseEntity).\n"
                  + " Expected:\n" + _infoExercise + "\n"
                  + " Found:\n" + _existingExercise);
        }
        final HashMap<String, TableInfo.Column> _columnsExerciseSecondaryMuscle = new HashMap<String, TableInfo.Column>(2);
        _columnsExerciseSecondaryMuscle.put("exerciseId", new TableInfo.Column("exerciseId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExerciseSecondaryMuscle.put("muscleId", new TableInfo.Column("muscleId", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysExerciseSecondaryMuscle = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysExerciseSecondaryMuscle.add(new TableInfo.ForeignKey("exercise", "CASCADE", "NO ACTION", Arrays.asList("exerciseId"), Arrays.asList("id")));
        _foreignKeysExerciseSecondaryMuscle.add(new TableInfo.ForeignKey("muscle", "RESTRICT", "NO ACTION", Arrays.asList("muscleId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesExerciseSecondaryMuscle = new HashSet<TableInfo.Index>(1);
        _indicesExerciseSecondaryMuscle.add(new TableInfo.Index("index_exercise_secondary_muscle_muscleId", false, Arrays.asList("muscleId"), Arrays.asList("ASC")));
        final TableInfo _infoExerciseSecondaryMuscle = new TableInfo("exercise_secondary_muscle", _columnsExerciseSecondaryMuscle, _foreignKeysExerciseSecondaryMuscle, _indicesExerciseSecondaryMuscle);
        final TableInfo _existingExerciseSecondaryMuscle = TableInfo.read(db, "exercise_secondary_muscle");
        if (!_infoExerciseSecondaryMuscle.equals(_existingExerciseSecondaryMuscle)) {
          return new RoomOpenHelper.ValidationResult(false, "exercise_secondary_muscle(com.musclelog.app.data.local.entity.ExerciseSecondaryMuscleEntity).\n"
                  + " Expected:\n" + _infoExerciseSecondaryMuscle + "\n"
                  + " Found:\n" + _existingExerciseSecondaryMuscle);
        }
        final HashMap<String, TableInfo.Column> _columnsWorkoutSession = new HashMap<String, TableInfo.Column>(5);
        _columnsWorkoutSession.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWorkoutSession.put("date", new TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWorkoutSession.put("startedAt", new TableInfo.Column("startedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWorkoutSession.put("endedAt", new TableInfo.Column("endedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWorkoutSession.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysWorkoutSession = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesWorkoutSession = new HashSet<TableInfo.Index>(1);
        _indicesWorkoutSession.add(new TableInfo.Index("index_workout_session_date", false, Arrays.asList("date"), Arrays.asList("ASC")));
        final TableInfo _infoWorkoutSession = new TableInfo("workout_session", _columnsWorkoutSession, _foreignKeysWorkoutSession, _indicesWorkoutSession);
        final TableInfo _existingWorkoutSession = TableInfo.read(db, "workout_session");
        if (!_infoWorkoutSession.equals(_existingWorkoutSession)) {
          return new RoomOpenHelper.ValidationResult(false, "workout_session(com.musclelog.app.data.local.entity.WorkoutSessionEntity).\n"
                  + " Expected:\n" + _infoWorkoutSession + "\n"
                  + " Found:\n" + _existingWorkoutSession);
        }
        final HashMap<String, TableInfo.Column> _columnsSessionExercise = new HashMap<String, TableInfo.Column>(5);
        _columnsSessionExercise.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSessionExercise.put("sessionId", new TableInfo.Column("sessionId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSessionExercise.put("exerciseId", new TableInfo.Column("exerciseId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSessionExercise.put("orderIndex", new TableInfo.Column("orderIndex", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSessionExercise.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSessionExercise = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysSessionExercise.add(new TableInfo.ForeignKey("workout_session", "CASCADE", "NO ACTION", Arrays.asList("sessionId"), Arrays.asList("id")));
        _foreignKeysSessionExercise.add(new TableInfo.ForeignKey("exercise", "CASCADE", "NO ACTION", Arrays.asList("exerciseId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesSessionExercise = new HashSet<TableInfo.Index>(2);
        _indicesSessionExercise.add(new TableInfo.Index("index_session_exercise_sessionId", false, Arrays.asList("sessionId"), Arrays.asList("ASC")));
        _indicesSessionExercise.add(new TableInfo.Index("index_session_exercise_exerciseId", false, Arrays.asList("exerciseId"), Arrays.asList("ASC")));
        final TableInfo _infoSessionExercise = new TableInfo("session_exercise", _columnsSessionExercise, _foreignKeysSessionExercise, _indicesSessionExercise);
        final TableInfo _existingSessionExercise = TableInfo.read(db, "session_exercise");
        if (!_infoSessionExercise.equals(_existingSessionExercise)) {
          return new RoomOpenHelper.ValidationResult(false, "session_exercise(com.musclelog.app.data.local.entity.SessionExerciseEntity).\n"
                  + " Expected:\n" + _infoSessionExercise + "\n"
                  + " Found:\n" + _existingSessionExercise);
        }
        final HashMap<String, TableInfo.Column> _columnsSetEntry = new HashMap<String, TableInfo.Column>(7);
        _columnsSetEntry.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSetEntry.put("sessionExerciseId", new TableInfo.Column("sessionExerciseId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSetEntry.put("setNumber", new TableInfo.Column("setNumber", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSetEntry.put("reps", new TableInfo.Column("reps", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSetEntry.put("weightKg", new TableInfo.Column("weightKg", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSetEntry.put("isWarmup", new TableInfo.Column("isWarmup", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSetEntry.put("completedAt", new TableInfo.Column("completedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSetEntry = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysSetEntry.add(new TableInfo.ForeignKey("session_exercise", "CASCADE", "NO ACTION", Arrays.asList("sessionExerciseId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesSetEntry = new HashSet<TableInfo.Index>(1);
        _indicesSetEntry.add(new TableInfo.Index("index_set_entry_sessionExerciseId", false, Arrays.asList("sessionExerciseId"), Arrays.asList("ASC")));
        final TableInfo _infoSetEntry = new TableInfo("set_entry", _columnsSetEntry, _foreignKeysSetEntry, _indicesSetEntry);
        final TableInfo _existingSetEntry = TableInfo.read(db, "set_entry");
        if (!_infoSetEntry.equals(_existingSetEntry)) {
          return new RoomOpenHelper.ValidationResult(false, "set_entry(com.musclelog.app.data.local.entity.SetEntryEntity).\n"
                  + " Expected:\n" + _infoSetEntry + "\n"
                  + " Found:\n" + _existingSetEntry);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "8c9941ab3c6e9bd8d8632347b1354f27", "0530fc945559fe5ca7fb71cecc512bf2");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "muscle","exercise","exercise_secondary_muscle","workout_session","session_exercise","set_entry");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `exercise`");
      _db.execSQL("DELETE FROM `exercise_secondary_muscle`");
      _db.execSQL("DELETE FROM `muscle`");
      _db.execSQL("DELETE FROM `workout_session`");
      _db.execSQL("DELETE FROM `session_exercise`");
      _db.execSQL("DELETE FROM `set_entry`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(MuscleDao.class, MuscleDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ExerciseDao.class, ExerciseDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(WorkoutDao.class, WorkoutDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public MuscleDao muscleDao() {
    if (_muscleDao != null) {
      return _muscleDao;
    } else {
      synchronized(this) {
        if(_muscleDao == null) {
          _muscleDao = new MuscleDao_Impl(this);
        }
        return _muscleDao;
      }
    }
  }

  @Override
  public ExerciseDao exerciseDao() {
    if (_exerciseDao != null) {
      return _exerciseDao;
    } else {
      synchronized(this) {
        if(_exerciseDao == null) {
          _exerciseDao = new ExerciseDao_Impl(this);
        }
        return _exerciseDao;
      }
    }
  }

  @Override
  public WorkoutDao workoutDao() {
    if (_workoutDao != null) {
      return _workoutDao;
    } else {
      synchronized(this) {
        if(_workoutDao == null) {
          _workoutDao = new WorkoutDao_Impl(this);
        }
        return _workoutDao;
      }
    }
  }
}
