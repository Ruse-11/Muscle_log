package com.musclelog.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.musclelog.app.data.local.entity.ExerciseEntity;
import com.musclelog.app.data.local.entity.ExerciseSecondaryMuscleEntity;
import com.musclelog.app.data.local.entity.MuscleEntity;
import com.musclelog.app.data.local.relation.ExerciseWithMuscles;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ExerciseDao_Impl implements ExerciseDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ExerciseEntity> __insertionAdapterOfExerciseEntity;

  private final EntityInsertionAdapter<ExerciseSecondaryMuscleEntity> __insertionAdapterOfExerciseSecondaryMuscleEntity;

  private final EntityDeletionOrUpdateAdapter<ExerciseEntity> __updateAdapterOfExerciseEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteSecondaryMusclesForExercise;

  private final SharedSQLiteStatement __preparedStmtOfArchiveExercise;

  private final SharedSQLiteStatement __preparedStmtOfDeleteExerciseById;

  public ExerciseDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfExerciseEntity = new EntityInsertionAdapter<ExerciseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `exercise` (`id`,`name`,`primaryMuscleId`,`equipment`,`notes`,`isArchived`,`isSeeded`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExerciseEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getPrimaryMuscleId());
        if (entity.getEquipment() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getEquipment());
        }
        if (entity.getNotes() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getNotes());
        }
        final int _tmp = entity.isArchived() ? 1 : 0;
        statement.bindLong(6, _tmp);
        final int _tmp_1 = entity.isSeeded() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindLong(8, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfExerciseSecondaryMuscleEntity = new EntityInsertionAdapter<ExerciseSecondaryMuscleEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `exercise_secondary_muscle` (`exerciseId`,`muscleId`) VALUES (?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExerciseSecondaryMuscleEntity entity) {
        statement.bindLong(1, entity.getExerciseId());
        statement.bindLong(2, entity.getMuscleId());
      }
    };
    this.__updateAdapterOfExerciseEntity = new EntityDeletionOrUpdateAdapter<ExerciseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `exercise` SET `id` = ?,`name` = ?,`primaryMuscleId` = ?,`equipment` = ?,`notes` = ?,`isArchived` = ?,`isSeeded` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExerciseEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getPrimaryMuscleId());
        if (entity.getEquipment() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getEquipment());
        }
        if (entity.getNotes() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getNotes());
        }
        final int _tmp = entity.isArchived() ? 1 : 0;
        statement.bindLong(6, _tmp);
        final int _tmp_1 = entity.isSeeded() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteSecondaryMusclesForExercise = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM exercise_secondary_muscle WHERE exerciseId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfArchiveExercise = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE exercise SET isArchived = 1 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteExerciseById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM exercise WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertExercise(final ExerciseEntity exercise,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfExerciseEntity.insertAndReturnId(exercise);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertSecondaryMuscles(final List<ExerciseSecondaryMuscleEntity> refs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfExerciseSecondaryMuscleEntity.insert(refs);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateExercise(final ExerciseEntity exercise,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfExerciseEntity.handle(exercise);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object saveExercise(final ExerciseEntity exercise, final List<Long> secondaryMuscleIds,
      final Continuation<? super Long> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> ExerciseDao.DefaultImpls.saveExercise(ExerciseDao_Impl.this, exercise, secondaryMuscleIds, __cont), $completion);
  }

  @Override
  public Object deleteSecondaryMusclesForExercise(final long exerciseId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteSecondaryMusclesForExercise.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, exerciseId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteSecondaryMusclesForExercise.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object archiveExercise(final long exerciseId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfArchiveExercise.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, exerciseId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfArchiveExercise.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteExerciseById(final long exerciseId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteExerciseById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, exerciseId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteExerciseById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ExerciseWithMuscles>> observeActiveExercises() {
    final String _sql = "SELECT * FROM exercise WHERE isArchived = 0 ORDER BY name COLLATE NOCASE ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"muscle",
        "exercise_secondary_muscle", "exercise"}, new Callable<List<ExerciseWithMuscles>>() {
      @Override
      @NonNull
      public List<ExerciseWithMuscles> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfPrimaryMuscleId = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryMuscleId");
            final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
            final int _cursorIndexOfIsSeeded = CursorUtil.getColumnIndexOrThrow(_cursor, "isSeeded");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<MuscleEntity> _collectionPrimaryMuscle = new LongSparseArray<MuscleEntity>();
            final LongSparseArray<ArrayList<MuscleEntity>> _collectionSecondaryMuscles = new LongSparseArray<ArrayList<MuscleEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _collectionPrimaryMuscle.put(_tmpKey, null);
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionSecondaryMuscles.containsKey(_tmpKey_1)) {
                _collectionSecondaryMuscles.put(_tmpKey_1, new ArrayList<MuscleEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity(_collectionPrimaryMuscle);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity_1(_collectionSecondaryMuscles);
            final List<ExerciseWithMuscles> _result = new ArrayList<ExerciseWithMuscles>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final ExerciseWithMuscles _item;
              final ExerciseEntity _tmpExercise;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final long _tmpPrimaryMuscleId;
              _tmpPrimaryMuscleId = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              final String _tmpEquipment;
              if (_cursor.isNull(_cursorIndexOfEquipment)) {
                _tmpEquipment = null;
              } else {
                _tmpEquipment = _cursor.getString(_cursorIndexOfEquipment);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              final boolean _tmpIsArchived;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
              _tmpIsArchived = _tmp != 0;
              final boolean _tmpIsSeeded;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsSeeded);
              _tmpIsSeeded = _tmp_1 != 0;
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpExercise = new ExerciseEntity(_tmpId,_tmpName,_tmpPrimaryMuscleId,_tmpEquipment,_tmpNotes,_tmpIsArchived,_tmpIsSeeded,_tmpCreatedAt);
              final MuscleEntity _tmpPrimaryMuscle;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _tmpPrimaryMuscle = _collectionPrimaryMuscle.get(_tmpKey_2);
              final ArrayList<MuscleEntity> _tmpSecondaryMusclesCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpSecondaryMusclesCollection = _collectionSecondaryMuscles.get(_tmpKey_3);
              _item = new ExerciseWithMuscles(_tmpExercise,_tmpPrimaryMuscle,_tmpSecondaryMusclesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllExercisesWithMuscles(
      final Continuation<? super List<ExerciseWithMuscles>> $completion) {
    final String _sql = "SELECT * FROM exercise ORDER BY id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<ExerciseWithMuscles>>() {
      @Override
      @NonNull
      public List<ExerciseWithMuscles> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfPrimaryMuscleId = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryMuscleId");
            final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
            final int _cursorIndexOfIsSeeded = CursorUtil.getColumnIndexOrThrow(_cursor, "isSeeded");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<MuscleEntity> _collectionPrimaryMuscle = new LongSparseArray<MuscleEntity>();
            final LongSparseArray<ArrayList<MuscleEntity>> _collectionSecondaryMuscles = new LongSparseArray<ArrayList<MuscleEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _collectionPrimaryMuscle.put(_tmpKey, null);
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionSecondaryMuscles.containsKey(_tmpKey_1)) {
                _collectionSecondaryMuscles.put(_tmpKey_1, new ArrayList<MuscleEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity(_collectionPrimaryMuscle);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity_1(_collectionSecondaryMuscles);
            final List<ExerciseWithMuscles> _result = new ArrayList<ExerciseWithMuscles>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final ExerciseWithMuscles _item;
              final ExerciseEntity _tmpExercise;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final long _tmpPrimaryMuscleId;
              _tmpPrimaryMuscleId = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              final String _tmpEquipment;
              if (_cursor.isNull(_cursorIndexOfEquipment)) {
                _tmpEquipment = null;
              } else {
                _tmpEquipment = _cursor.getString(_cursorIndexOfEquipment);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              final boolean _tmpIsArchived;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
              _tmpIsArchived = _tmp != 0;
              final boolean _tmpIsSeeded;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsSeeded);
              _tmpIsSeeded = _tmp_1 != 0;
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpExercise = new ExerciseEntity(_tmpId,_tmpName,_tmpPrimaryMuscleId,_tmpEquipment,_tmpNotes,_tmpIsArchived,_tmpIsSeeded,_tmpCreatedAt);
              final MuscleEntity _tmpPrimaryMuscle;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _tmpPrimaryMuscle = _collectionPrimaryMuscle.get(_tmpKey_2);
              final ArrayList<MuscleEntity> _tmpSecondaryMusclesCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpSecondaryMusclesCollection = _collectionSecondaryMuscles.get(_tmpKey_3);
              _item = new ExerciseWithMuscles(_tmpExercise,_tmpPrimaryMuscle,_tmpSecondaryMusclesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<ExerciseWithMuscles> observeExerciseById(final long id) {
    final String _sql = "SELECT * FROM exercise WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"muscle",
        "exercise_secondary_muscle", "exercise"}, new Callable<ExerciseWithMuscles>() {
      @Override
      @Nullable
      public ExerciseWithMuscles call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfPrimaryMuscleId = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryMuscleId");
            final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
            final int _cursorIndexOfIsSeeded = CursorUtil.getColumnIndexOrThrow(_cursor, "isSeeded");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<MuscleEntity> _collectionPrimaryMuscle = new LongSparseArray<MuscleEntity>();
            final LongSparseArray<ArrayList<MuscleEntity>> _collectionSecondaryMuscles = new LongSparseArray<ArrayList<MuscleEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _collectionPrimaryMuscle.put(_tmpKey, null);
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionSecondaryMuscles.containsKey(_tmpKey_1)) {
                _collectionSecondaryMuscles.put(_tmpKey_1, new ArrayList<MuscleEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity(_collectionPrimaryMuscle);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity_1(_collectionSecondaryMuscles);
            final ExerciseWithMuscles _result;
            if (_cursor.moveToFirst()) {
              final ExerciseEntity _tmpExercise;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final long _tmpPrimaryMuscleId;
              _tmpPrimaryMuscleId = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              final String _tmpEquipment;
              if (_cursor.isNull(_cursorIndexOfEquipment)) {
                _tmpEquipment = null;
              } else {
                _tmpEquipment = _cursor.getString(_cursorIndexOfEquipment);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              final boolean _tmpIsArchived;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
              _tmpIsArchived = _tmp != 0;
              final boolean _tmpIsSeeded;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsSeeded);
              _tmpIsSeeded = _tmp_1 != 0;
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpExercise = new ExerciseEntity(_tmpId,_tmpName,_tmpPrimaryMuscleId,_tmpEquipment,_tmpNotes,_tmpIsArchived,_tmpIsSeeded,_tmpCreatedAt);
              final MuscleEntity _tmpPrimaryMuscle;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _tmpPrimaryMuscle = _collectionPrimaryMuscle.get(_tmpKey_2);
              final ArrayList<MuscleEntity> _tmpSecondaryMusclesCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpSecondaryMusclesCollection = _collectionSecondaryMuscles.get(_tmpKey_3);
              _result = new ExerciseWithMuscles(_tmpExercise,_tmpPrimaryMuscle,_tmpSecondaryMusclesCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getExerciseById(final long id,
      final Continuation<? super ExerciseWithMuscles> $completion) {
    final String _sql = "SELECT * FROM exercise WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<ExerciseWithMuscles>() {
      @Override
      @Nullable
      public ExerciseWithMuscles call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfPrimaryMuscleId = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryMuscleId");
            final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
            final int _cursorIndexOfIsSeeded = CursorUtil.getColumnIndexOrThrow(_cursor, "isSeeded");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<MuscleEntity> _collectionPrimaryMuscle = new LongSparseArray<MuscleEntity>();
            final LongSparseArray<ArrayList<MuscleEntity>> _collectionSecondaryMuscles = new LongSparseArray<ArrayList<MuscleEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _collectionPrimaryMuscle.put(_tmpKey, null);
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionSecondaryMuscles.containsKey(_tmpKey_1)) {
                _collectionSecondaryMuscles.put(_tmpKey_1, new ArrayList<MuscleEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity(_collectionPrimaryMuscle);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity_1(_collectionSecondaryMuscles);
            final ExerciseWithMuscles _result;
            if (_cursor.moveToFirst()) {
              final ExerciseEntity _tmpExercise;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final long _tmpPrimaryMuscleId;
              _tmpPrimaryMuscleId = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              final String _tmpEquipment;
              if (_cursor.isNull(_cursorIndexOfEquipment)) {
                _tmpEquipment = null;
              } else {
                _tmpEquipment = _cursor.getString(_cursorIndexOfEquipment);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              final boolean _tmpIsArchived;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
              _tmpIsArchived = _tmp != 0;
              final boolean _tmpIsSeeded;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsSeeded);
              _tmpIsSeeded = _tmp_1 != 0;
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpExercise = new ExerciseEntity(_tmpId,_tmpName,_tmpPrimaryMuscleId,_tmpEquipment,_tmpNotes,_tmpIsArchived,_tmpIsSeeded,_tmpCreatedAt);
              final MuscleEntity _tmpPrimaryMuscle;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _tmpPrimaryMuscle = _collectionPrimaryMuscle.get(_tmpKey_2);
              final ArrayList<MuscleEntity> _tmpSecondaryMusclesCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpSecondaryMusclesCollection = _collectionSecondaryMuscles.get(_tmpKey_3);
              _result = new ExerciseWithMuscles(_tmpExercise,_tmpPrimaryMuscle,_tmpSecondaryMusclesCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ExerciseWithMuscles>> observeActiveBySubtree(final String nodePath) {
    final String _sql = "\n"
            + "        SELECT DISTINCT e.* FROM exercise e\n"
            + "        INNER JOIN muscle pm ON pm.id = e.primaryMuscleId\n"
            + "        LEFT JOIN exercise_secondary_muscle esm ON esm.exerciseId = e.id\n"
            + "        LEFT JOIN muscle sm ON sm.id = esm.muscleId\n"
            + "        WHERE e.isArchived = 0\n"
            + "          AND (pm.path LIKE ? || '%' OR sm.path LIKE ? || '%')\n"
            + "        ORDER BY CASE WHEN pm.path LIKE ? || '%' THEN 0 ELSE 1 END, e.name COLLATE NOCASE ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindString(_argIndex, nodePath);
    _argIndex = 2;
    _statement.bindString(_argIndex, nodePath);
    _argIndex = 3;
    _statement.bindString(_argIndex, nodePath);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"muscle",
        "exercise_secondary_muscle", "exercise"}, new Callable<List<ExerciseWithMuscles>>() {
      @Override
      @NonNull
      public List<ExerciseWithMuscles> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfPrimaryMuscleId = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryMuscleId");
            final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
            final int _cursorIndexOfIsSeeded = CursorUtil.getColumnIndexOrThrow(_cursor, "isSeeded");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<MuscleEntity> _collectionPrimaryMuscle = new LongSparseArray<MuscleEntity>();
            final LongSparseArray<ArrayList<MuscleEntity>> _collectionSecondaryMuscles = new LongSparseArray<ArrayList<MuscleEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _collectionPrimaryMuscle.put(_tmpKey, null);
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionSecondaryMuscles.containsKey(_tmpKey_1)) {
                _collectionSecondaryMuscles.put(_tmpKey_1, new ArrayList<MuscleEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity(_collectionPrimaryMuscle);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity_1(_collectionSecondaryMuscles);
            final List<ExerciseWithMuscles> _result = new ArrayList<ExerciseWithMuscles>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final ExerciseWithMuscles _item;
              final ExerciseEntity _tmpExercise;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final long _tmpPrimaryMuscleId;
              _tmpPrimaryMuscleId = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              final String _tmpEquipment;
              if (_cursor.isNull(_cursorIndexOfEquipment)) {
                _tmpEquipment = null;
              } else {
                _tmpEquipment = _cursor.getString(_cursorIndexOfEquipment);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              final boolean _tmpIsArchived;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
              _tmpIsArchived = _tmp != 0;
              final boolean _tmpIsSeeded;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsSeeded);
              _tmpIsSeeded = _tmp_1 != 0;
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpExercise = new ExerciseEntity(_tmpId,_tmpName,_tmpPrimaryMuscleId,_tmpEquipment,_tmpNotes,_tmpIsArchived,_tmpIsSeeded,_tmpCreatedAt);
              final MuscleEntity _tmpPrimaryMuscle;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _tmpPrimaryMuscle = _collectionPrimaryMuscle.get(_tmpKey_2);
              final ArrayList<MuscleEntity> _tmpSecondaryMusclesCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpSecondaryMusclesCollection = _collectionSecondaryMuscles.get(_tmpKey_3);
              _item = new ExerciseWithMuscles(_tmpExercise,_tmpPrimaryMuscle,_tmpSecondaryMusclesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ExerciseWithMuscles>> observeActivePrimaryBySubtree(final String nodePath) {
    final String _sql = "\n"
            + "        SELECT e.* FROM exercise e\n"
            + "        INNER JOIN muscle pm ON pm.id = e.primaryMuscleId\n"
            + "        WHERE e.isArchived = 0 AND pm.path LIKE ? || '%'\n"
            + "        ORDER BY e.name COLLATE NOCASE ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, nodePath);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"muscle",
        "exercise_secondary_muscle", "exercise"}, new Callable<List<ExerciseWithMuscles>>() {
      @Override
      @NonNull
      public List<ExerciseWithMuscles> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfPrimaryMuscleId = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryMuscleId");
            final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
            final int _cursorIndexOfIsSeeded = CursorUtil.getColumnIndexOrThrow(_cursor, "isSeeded");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<MuscleEntity> _collectionPrimaryMuscle = new LongSparseArray<MuscleEntity>();
            final LongSparseArray<ArrayList<MuscleEntity>> _collectionSecondaryMuscles = new LongSparseArray<ArrayList<MuscleEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _collectionPrimaryMuscle.put(_tmpKey, null);
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionSecondaryMuscles.containsKey(_tmpKey_1)) {
                _collectionSecondaryMuscles.put(_tmpKey_1, new ArrayList<MuscleEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity(_collectionPrimaryMuscle);
            __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity_1(_collectionSecondaryMuscles);
            final List<ExerciseWithMuscles> _result = new ArrayList<ExerciseWithMuscles>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final ExerciseWithMuscles _item;
              final ExerciseEntity _tmpExercise;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final long _tmpPrimaryMuscleId;
              _tmpPrimaryMuscleId = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              final String _tmpEquipment;
              if (_cursor.isNull(_cursorIndexOfEquipment)) {
                _tmpEquipment = null;
              } else {
                _tmpEquipment = _cursor.getString(_cursorIndexOfEquipment);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              final boolean _tmpIsArchived;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
              _tmpIsArchived = _tmp != 0;
              final boolean _tmpIsSeeded;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsSeeded);
              _tmpIsSeeded = _tmp_1 != 0;
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpExercise = new ExerciseEntity(_tmpId,_tmpName,_tmpPrimaryMuscleId,_tmpEquipment,_tmpNotes,_tmpIsArchived,_tmpIsSeeded,_tmpCreatedAt);
              final MuscleEntity _tmpPrimaryMuscle;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
              _tmpPrimaryMuscle = _collectionPrimaryMuscle.get(_tmpKey_2);
              final ArrayList<MuscleEntity> _tmpSecondaryMusclesCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpSecondaryMusclesCollection = _collectionSecondaryMuscles.get(_tmpKey_3);
              _item = new ExerciseWithMuscles(_tmpExercise,_tmpPrimaryMuscle,_tmpSecondaryMusclesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object countActiveByName(final String name, final long excludeId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "\n"
            + "        SELECT COUNT(*) FROM exercise\n"
            + "        WHERE isArchived = 0 AND LOWER(TRIM(name)) = LOWER(TRIM(?)) AND id != ?\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, name);
    _argIndex = 2;
    _statement.bindLong(_argIndex, excludeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object countHistoryEntries(final long exerciseId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM session_exercise WHERE exerciseId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, exerciseId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object countAll(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM exercise";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private void __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity(
      @NonNull final LongSparseArray<MuscleEntity> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, false, (map) -> {
        __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`code`,`name`,`parentId`,`sortOrder`,`depth`,`path` FROM `muscle` WHERE `id` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "id");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfCode = 1;
      final int _cursorIndexOfName = 2;
      final int _cursorIndexOfParentId = 3;
      final int _cursorIndexOfSortOrder = 4;
      final int _cursorIndexOfDepth = 5;
      final int _cursorIndexOfPath = 6;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        if (_map.containsKey(_tmpKey)) {
          final MuscleEntity _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final String _tmpCode;
          _tmpCode = _cursor.getString(_cursorIndexOfCode);
          final String _tmpName;
          _tmpName = _cursor.getString(_cursorIndexOfName);
          final Long _tmpParentId;
          if (_cursor.isNull(_cursorIndexOfParentId)) {
            _tmpParentId = null;
          } else {
            _tmpParentId = _cursor.getLong(_cursorIndexOfParentId);
          }
          final int _tmpSortOrder;
          _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
          final int _tmpDepth;
          _tmpDepth = _cursor.getInt(_cursorIndexOfDepth);
          final String _tmpPath;
          _tmpPath = _cursor.getString(_cursorIndexOfPath);
          _item_1 = new MuscleEntity(_tmpId,_tmpCode,_tmpName,_tmpParentId,_tmpSortOrder,_tmpDepth,_tmpPath);
          _map.put(_tmpKey, _item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }

  private void __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity_1(
      @NonNull final LongSparseArray<ArrayList<MuscleEntity>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipmuscleAscomMusclelogAppDataLocalEntityMuscleEntity_1(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `muscle`.`id` AS `id`,`muscle`.`code` AS `code`,`muscle`.`name` AS `name`,`muscle`.`parentId` AS `parentId`,`muscle`.`sortOrder` AS `sortOrder`,`muscle`.`depth` AS `depth`,`muscle`.`path` AS `path`,_junction.`exerciseId` FROM `exercise_secondary_muscle` AS _junction INNER JOIN `muscle` ON (_junction.`muscleId` = `muscle`.`id`) WHERE _junction.`exerciseId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      // _junction.exerciseId;
      final int _itemKeyIndex = 7;
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfCode = 1;
      final int _cursorIndexOfName = 2;
      final int _cursorIndexOfParentId = 3;
      final int _cursorIndexOfSortOrder = 4;
      final int _cursorIndexOfDepth = 5;
      final int _cursorIndexOfPath = 6;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<MuscleEntity> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final MuscleEntity _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final String _tmpCode;
          _tmpCode = _cursor.getString(_cursorIndexOfCode);
          final String _tmpName;
          _tmpName = _cursor.getString(_cursorIndexOfName);
          final Long _tmpParentId;
          if (_cursor.isNull(_cursorIndexOfParentId)) {
            _tmpParentId = null;
          } else {
            _tmpParentId = _cursor.getLong(_cursorIndexOfParentId);
          }
          final int _tmpSortOrder;
          _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
          final int _tmpDepth;
          _tmpDepth = _cursor.getInt(_cursorIndexOfDepth);
          final String _tmpPath;
          _tmpPath = _cursor.getString(_cursorIndexOfPath);
          _item_1 = new MuscleEntity(_tmpId,_tmpCode,_tmpName,_tmpParentId,_tmpSortOrder,_tmpDepth,_tmpPath);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
