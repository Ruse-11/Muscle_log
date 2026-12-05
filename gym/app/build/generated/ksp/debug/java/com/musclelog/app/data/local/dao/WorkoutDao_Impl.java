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
import com.musclelog.app.data.local.entity.MuscleEntity;
import com.musclelog.app.data.local.entity.SessionExerciseEntity;
import com.musclelog.app.data.local.entity.SetEntryEntity;
import com.musclelog.app.data.local.entity.WorkoutSessionEntity;
import com.musclelog.app.data.local.relation.ExerciseWithMuscles;
import com.musclelog.app.data.local.relation.SessionExerciseWithDetails;
import com.musclelog.app.data.local.relation.WorkoutSessionWithDetails;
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
public final class WorkoutDao_Impl implements WorkoutDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<WorkoutSessionEntity> __insertionAdapterOfWorkoutSessionEntity;

  private final EntityInsertionAdapter<SessionExerciseEntity> __insertionAdapterOfSessionExerciseEntity;

  private final EntityInsertionAdapter<SetEntryEntity> __insertionAdapterOfSetEntryEntity;

  private final EntityDeletionOrUpdateAdapter<WorkoutSessionEntity> __updateAdapterOfWorkoutSessionEntity;

  private final EntityDeletionOrUpdateAdapter<SessionExerciseEntity> __updateAdapterOfSessionExerciseEntity;

  private final EntityDeletionOrUpdateAdapter<SetEntryEntity> __updateAdapterOfSetEntryEntity;

  private final SharedSQLiteStatement __preparedStmtOfCloseSession;

  private final SharedSQLiteStatement __preparedStmtOfDeleteSession;

  private final SharedSQLiteStatement __preparedStmtOfUpdateSessionExerciseNotes;

  private final SharedSQLiteStatement __preparedStmtOfDeleteSessionExercise;

  private final SharedSQLiteStatement __preparedStmtOfDeleteSetById;

  private final SharedSQLiteStatement __preparedStmtOfUpdateSetNumber;

  public WorkoutDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfWorkoutSessionEntity = new EntityInsertionAdapter<WorkoutSessionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `workout_session` (`id`,`date`,`startedAt`,`endedAt`,`notes`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WorkoutSessionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getDate());
        statement.bindLong(3, entity.getStartedAt());
        if (entity.getEndedAt() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getEndedAt());
        }
        if (entity.getNotes() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getNotes());
        }
      }
    };
    this.__insertionAdapterOfSessionExerciseEntity = new EntityInsertionAdapter<SessionExerciseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `session_exercise` (`id`,`sessionId`,`exerciseId`,`orderIndex`,`notes`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SessionExerciseEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSessionId());
        statement.bindLong(3, entity.getExerciseId());
        statement.bindLong(4, entity.getOrderIndex());
        if (entity.getNotes() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getNotes());
        }
      }
    };
    this.__insertionAdapterOfSetEntryEntity = new EntityInsertionAdapter<SetEntryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `set_entry` (`id`,`sessionExerciseId`,`setNumber`,`reps`,`weightKg`,`isWarmup`,`completedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SetEntryEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSessionExerciseId());
        statement.bindLong(3, entity.getSetNumber());
        statement.bindLong(4, entity.getReps());
        statement.bindDouble(5, entity.getWeightKg());
        final int _tmp = entity.isWarmup() ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.getCompletedAt());
      }
    };
    this.__updateAdapterOfWorkoutSessionEntity = new EntityDeletionOrUpdateAdapter<WorkoutSessionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `workout_session` SET `id` = ?,`date` = ?,`startedAt` = ?,`endedAt` = ?,`notes` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WorkoutSessionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getDate());
        statement.bindLong(3, entity.getStartedAt());
        if (entity.getEndedAt() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getEndedAt());
        }
        if (entity.getNotes() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getNotes());
        }
        statement.bindLong(6, entity.getId());
      }
    };
    this.__updateAdapterOfSessionExerciseEntity = new EntityDeletionOrUpdateAdapter<SessionExerciseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `session_exercise` SET `id` = ?,`sessionId` = ?,`exerciseId` = ?,`orderIndex` = ?,`notes` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SessionExerciseEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSessionId());
        statement.bindLong(3, entity.getExerciseId());
        statement.bindLong(4, entity.getOrderIndex());
        if (entity.getNotes() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getNotes());
        }
        statement.bindLong(6, entity.getId());
      }
    };
    this.__updateAdapterOfSetEntryEntity = new EntityDeletionOrUpdateAdapter<SetEntryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `set_entry` SET `id` = ?,`sessionExerciseId` = ?,`setNumber` = ?,`reps` = ?,`weightKg` = ?,`isWarmup` = ?,`completedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SetEntryEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSessionExerciseId());
        statement.bindLong(3, entity.getSetNumber());
        statement.bindLong(4, entity.getReps());
        statement.bindDouble(5, entity.getWeightKg());
        final int _tmp = entity.isWarmup() ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.getCompletedAt());
        statement.bindLong(8, entity.getId());
      }
    };
    this.__preparedStmtOfCloseSession = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE workout_session SET endedAt = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteSession = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM workout_session WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateSessionExerciseNotes = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE session_exercise SET notes = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteSessionExercise = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM session_exercise WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteSetById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM set_entry WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateSetNumber = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE set_entry SET setNumber = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertSession(final WorkoutSessionEntity session,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfWorkoutSessionEntity.insertAndReturnId(session);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertSessionExercise(final SessionExerciseEntity entity,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSessionExerciseEntity.insertAndReturnId(entity);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertSet(final SetEntryEntity set, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSetEntryEntity.insertAndReturnId(set);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSession(final WorkoutSessionEntity session,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfWorkoutSessionEntity.handle(session);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSessionExercise(final SessionExerciseEntity entity,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSessionExerciseEntity.handle(entity);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSet(final SetEntryEntity set, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSetEntryEntity.handle(set);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object addSet(final long sessionExerciseId, final int reps, final double weightKg,
      final boolean isWarmup, final long completedAt,
      final Continuation<? super Long> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> WorkoutDao.DefaultImpls.addSet(WorkoutDao_Impl.this, sessionExerciseId, reps, weightKg, isWarmup, completedAt, __cont), $completion);
  }

  @Override
  public Object deleteSetAndRenumber(final long setId,
      final Continuation<? super SetEntryEntity> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> WorkoutDao.DefaultImpls.deleteSetAndRenumber(WorkoutDao_Impl.this, setId, __cont), $completion);
  }

  @Override
  public Object restoreSet(final SetEntryEntity set, final Continuation<? super Long> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> WorkoutDao.DefaultImpls.restoreSet(WorkoutDao_Impl.this, set, __cont), $completion);
  }

  @Override
  public Object autoCloseStaleOpenSessions(final String todayIso,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> WorkoutDao.DefaultImpls.autoCloseStaleOpenSessions(WorkoutDao_Impl.this, todayIso, __cont), $completion);
  }

  @Override
  public Object getOrCreateOpenSession(final String todayIso, final long nowMillis,
      final Continuation<? super Long> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> WorkoutDao.DefaultImpls.getOrCreateOpenSession(WorkoutDao_Impl.this, todayIso, nowMillis, __cont), $completion);
  }

  @Override
  public Object getOrAddSessionExercise(final long sessionId, final long exerciseId,
      final Continuation<? super Long> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> WorkoutDao.DefaultImpls.getOrAddSessionExercise(WorkoutDao_Impl.this, sessionId, exerciseId, __cont), $completion);
  }

  @Override
  public Object copySessionToToday(final long sourceSessionId, final String todayIso,
      final long nowMillis, final Continuation<? super Long> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> WorkoutDao.DefaultImpls.copySessionToToday(WorkoutDao_Impl.this, sourceSessionId, todayIso, nowMillis, __cont), $completion);
  }

  @Override
  public Object clearAllWorkoutData(final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> WorkoutDao.DefaultImpls.clearAllWorkoutData(WorkoutDao_Impl.this, __cont), $completion);
  }

  @Override
  public Object closeSession(final long sessionId, final long endedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfCloseSession.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, endedAt);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, sessionId);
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
          __preparedStmtOfCloseSession.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSession(final long sessionId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteSession.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, sessionId);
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
          __preparedStmtOfDeleteSession.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSessionExerciseNotes(final long sessionExerciseId, final String notes,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateSessionExerciseNotes.acquire();
        int _argIndex = 1;
        if (notes == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, notes);
        }
        _argIndex = 2;
        _stmt.bindLong(_argIndex, sessionExerciseId);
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
          __preparedStmtOfUpdateSessionExerciseNotes.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSessionExercise(final long sessionExerciseId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteSessionExercise.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, sessionExerciseId);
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
          __preparedStmtOfDeleteSessionExercise.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSetById(final long setId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteSetById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, setId);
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
          __preparedStmtOfDeleteSetById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSetNumber(final long setId, final int setNumber,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateSetNumber.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, setNumber);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, setId);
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
          __preparedStmtOfUpdateSetNumber.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<WorkoutSessionWithDetails> observeOpenSession() {
    final String _sql = "SELECT * FROM workout_session WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"muscle",
        "exercise_secondary_muscle", "exercise", "set_entry", "session_exercise",
        "workout_session"}, new Callable<WorkoutSessionWithDetails>() {
      @Override
      @Nullable
      public WorkoutSessionWithDetails call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
            final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final LongSparseArray<ArrayList<SessionExerciseWithDetails>> _collectionExercises = new LongSparseArray<ArrayList<SessionExerciseWithDetails>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionExercises.containsKey(_tmpKey)) {
                _collectionExercises.put(_tmpKey, new ArrayList<SessionExerciseWithDetails>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsessionExerciseAscomMusclelogAppDataLocalRelationSessionExerciseWithDetails(_collectionExercises);
            final WorkoutSessionWithDetails _result;
            if (_cursor.moveToFirst()) {
              final WorkoutSessionEntity _tmpSession;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpDate;
              _tmpDate = _cursor.getString(_cursorIndexOfDate);
              final long _tmpStartedAt;
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
              final Long _tmpEndedAt;
              if (_cursor.isNull(_cursorIndexOfEndedAt)) {
                _tmpEndedAt = null;
              } else {
                _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              _tmpSession = new WorkoutSessionEntity(_tmpId,_tmpDate,_tmpStartedAt,_tmpEndedAt,_tmpNotes);
              final ArrayList<SessionExerciseWithDetails> _tmpExercisesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpExercisesCollection = _collectionExercises.get(_tmpKey_1);
              _result = new WorkoutSessionWithDetails(_tmpSession,_tmpExercisesCollection);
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
  public Object getOpenSession(final Continuation<? super WorkoutSessionWithDetails> $completion) {
    final String _sql = "SELECT * FROM workout_session WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<WorkoutSessionWithDetails>() {
      @Override
      @Nullable
      public WorkoutSessionWithDetails call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
            final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final LongSparseArray<ArrayList<SessionExerciseWithDetails>> _collectionExercises = new LongSparseArray<ArrayList<SessionExerciseWithDetails>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionExercises.containsKey(_tmpKey)) {
                _collectionExercises.put(_tmpKey, new ArrayList<SessionExerciseWithDetails>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsessionExerciseAscomMusclelogAppDataLocalRelationSessionExerciseWithDetails(_collectionExercises);
            final WorkoutSessionWithDetails _result;
            if (_cursor.moveToFirst()) {
              final WorkoutSessionEntity _tmpSession;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpDate;
              _tmpDate = _cursor.getString(_cursorIndexOfDate);
              final long _tmpStartedAt;
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
              final Long _tmpEndedAt;
              if (_cursor.isNull(_cursorIndexOfEndedAt)) {
                _tmpEndedAt = null;
              } else {
                _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              _tmpSession = new WorkoutSessionEntity(_tmpId,_tmpDate,_tmpStartedAt,_tmpEndedAt,_tmpNotes);
              final ArrayList<SessionExerciseWithDetails> _tmpExercisesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpExercisesCollection = _collectionExercises.get(_tmpKey_1);
              _result = new WorkoutSessionWithDetails(_tmpSession,_tmpExercisesCollection);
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
  public Flow<WorkoutSessionWithDetails> observeSessionById(final long sessionId) {
    final String _sql = "SELECT * FROM workout_session WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"muscle",
        "exercise_secondary_muscle", "exercise", "set_entry", "session_exercise",
        "workout_session"}, new Callable<WorkoutSessionWithDetails>() {
      @Override
      @Nullable
      public WorkoutSessionWithDetails call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
            final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final LongSparseArray<ArrayList<SessionExerciseWithDetails>> _collectionExercises = new LongSparseArray<ArrayList<SessionExerciseWithDetails>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionExercises.containsKey(_tmpKey)) {
                _collectionExercises.put(_tmpKey, new ArrayList<SessionExerciseWithDetails>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsessionExerciseAscomMusclelogAppDataLocalRelationSessionExerciseWithDetails(_collectionExercises);
            final WorkoutSessionWithDetails _result;
            if (_cursor.moveToFirst()) {
              final WorkoutSessionEntity _tmpSession;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpDate;
              _tmpDate = _cursor.getString(_cursorIndexOfDate);
              final long _tmpStartedAt;
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
              final Long _tmpEndedAt;
              if (_cursor.isNull(_cursorIndexOfEndedAt)) {
                _tmpEndedAt = null;
              } else {
                _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              _tmpSession = new WorkoutSessionEntity(_tmpId,_tmpDate,_tmpStartedAt,_tmpEndedAt,_tmpNotes);
              final ArrayList<SessionExerciseWithDetails> _tmpExercisesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpExercisesCollection = _collectionExercises.get(_tmpKey_1);
              _result = new WorkoutSessionWithDetails(_tmpSession,_tmpExercisesCollection);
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
  public Object getSessionById(final long sessionId,
      final Continuation<? super WorkoutSessionWithDetails> $completion) {
    final String _sql = "SELECT * FROM workout_session WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<WorkoutSessionWithDetails>() {
      @Override
      @Nullable
      public WorkoutSessionWithDetails call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
            final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final LongSparseArray<ArrayList<SessionExerciseWithDetails>> _collectionExercises = new LongSparseArray<ArrayList<SessionExerciseWithDetails>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionExercises.containsKey(_tmpKey)) {
                _collectionExercises.put(_tmpKey, new ArrayList<SessionExerciseWithDetails>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsessionExerciseAscomMusclelogAppDataLocalRelationSessionExerciseWithDetails(_collectionExercises);
            final WorkoutSessionWithDetails _result;
            if (_cursor.moveToFirst()) {
              final WorkoutSessionEntity _tmpSession;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpDate;
              _tmpDate = _cursor.getString(_cursorIndexOfDate);
              final long _tmpStartedAt;
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
              final Long _tmpEndedAt;
              if (_cursor.isNull(_cursorIndexOfEndedAt)) {
                _tmpEndedAt = null;
              } else {
                _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              _tmpSession = new WorkoutSessionEntity(_tmpId,_tmpDate,_tmpStartedAt,_tmpEndedAt,_tmpNotes);
              final ArrayList<SessionExerciseWithDetails> _tmpExercisesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpExercisesCollection = _collectionExercises.get(_tmpKey_1);
              _result = new WorkoutSessionWithDetails(_tmpSession,_tmpExercisesCollection);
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
  public Flow<List<WorkoutSessionWithDetails>> observeAllSessions() {
    final String _sql = "SELECT * FROM workout_session ORDER BY date DESC, startedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"muscle",
        "exercise_secondary_muscle", "exercise", "set_entry", "session_exercise",
        "workout_session"}, new Callable<List<WorkoutSessionWithDetails>>() {
      @Override
      @NonNull
      public List<WorkoutSessionWithDetails> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
            final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final LongSparseArray<ArrayList<SessionExerciseWithDetails>> _collectionExercises = new LongSparseArray<ArrayList<SessionExerciseWithDetails>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionExercises.containsKey(_tmpKey)) {
                _collectionExercises.put(_tmpKey, new ArrayList<SessionExerciseWithDetails>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsessionExerciseAscomMusclelogAppDataLocalRelationSessionExerciseWithDetails(_collectionExercises);
            final List<WorkoutSessionWithDetails> _result = new ArrayList<WorkoutSessionWithDetails>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final WorkoutSessionWithDetails _item;
              final WorkoutSessionEntity _tmpSession;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpDate;
              _tmpDate = _cursor.getString(_cursorIndexOfDate);
              final long _tmpStartedAt;
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
              final Long _tmpEndedAt;
              if (_cursor.isNull(_cursorIndexOfEndedAt)) {
                _tmpEndedAt = null;
              } else {
                _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              _tmpSession = new WorkoutSessionEntity(_tmpId,_tmpDate,_tmpStartedAt,_tmpEndedAt,_tmpNotes);
              final ArrayList<SessionExerciseWithDetails> _tmpExercisesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpExercisesCollection = _collectionExercises.get(_tmpKey_1);
              _item = new WorkoutSessionWithDetails(_tmpSession,_tmpExercisesCollection);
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
  public Object getAllSessionsAscending(
      final Continuation<? super List<WorkoutSessionWithDetails>> $completion) {
    final String _sql = "SELECT * FROM workout_session ORDER BY date ASC, startedAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<WorkoutSessionWithDetails>>() {
      @Override
      @NonNull
      public List<WorkoutSessionWithDetails> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
            final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final LongSparseArray<ArrayList<SessionExerciseWithDetails>> _collectionExercises = new LongSparseArray<ArrayList<SessionExerciseWithDetails>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionExercises.containsKey(_tmpKey)) {
                _collectionExercises.put(_tmpKey, new ArrayList<SessionExerciseWithDetails>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsessionExerciseAscomMusclelogAppDataLocalRelationSessionExerciseWithDetails(_collectionExercises);
            final List<WorkoutSessionWithDetails> _result = new ArrayList<WorkoutSessionWithDetails>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final WorkoutSessionWithDetails _item;
              final WorkoutSessionEntity _tmpSession;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpDate;
              _tmpDate = _cursor.getString(_cursorIndexOfDate);
              final long _tmpStartedAt;
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
              final Long _tmpEndedAt;
              if (_cursor.isNull(_cursorIndexOfEndedAt)) {
                _tmpEndedAt = null;
              } else {
                _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              _tmpSession = new WorkoutSessionEntity(_tmpId,_tmpDate,_tmpStartedAt,_tmpEndedAt,_tmpNotes);
              final ArrayList<SessionExerciseWithDetails> _tmpExercisesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpExercisesCollection = _collectionExercises.get(_tmpKey_1);
              _item = new WorkoutSessionWithDetails(_tmpSession,_tmpExercisesCollection);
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
  public Object getStaleOpenSessions(final String todayIso,
      final Continuation<? super List<WorkoutSessionEntity>> $completion) {
    final String _sql = "SELECT * FROM workout_session WHERE endedAt IS NULL AND date < ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, todayIso);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WorkoutSessionEntity>>() {
      @Override
      @NonNull
      public List<WorkoutSessionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<WorkoutSessionEntity> _result = new ArrayList<WorkoutSessionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WorkoutSessionEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpStartedAt;
            _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            final Long _tmpEndedAt;
            if (_cursor.isNull(_cursorIndexOfEndedAt)) {
              _tmpEndedAt = null;
            } else {
              _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            _item = new WorkoutSessionEntity(_tmpId,_tmpDate,_tmpStartedAt,_tmpEndedAt,_tmpNotes);
            _result.add(_item);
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
  public Object getLastSetTimestampForSession(final long sessionId,
      final Continuation<? super Long> $completion) {
    final String _sql = "SELECT MAX(completedAt) FROM set_entry st INNER JOIN session_exercise se ON st.sessionExerciseId = se.id WHERE se.sessionId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Long>() {
      @Override
      @Nullable
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            final Long _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getLong(0);
            }
            _result = _tmp;
          } else {
            _result = null;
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
  public Object getMaxOrderIndex(final long sessionId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COALESCE(MAX(orderIndex), -1) FROM session_exercise WHERE sessionId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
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
  public Object getSessionExercise(final long sessionId, final long exerciseId,
      final Continuation<? super SessionExerciseEntity> $completion) {
    final String _sql = "SELECT * FROM session_exercise WHERE sessionId = ? AND exerciseId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, exerciseId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SessionExerciseEntity>() {
      @Override
      @Nullable
      public SessionExerciseEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "exerciseId");
          final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final SessionExerciseEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSessionId;
            _tmpSessionId = _cursor.getLong(_cursorIndexOfSessionId);
            final long _tmpExerciseId;
            _tmpExerciseId = _cursor.getLong(_cursorIndexOfExerciseId);
            final int _tmpOrderIndex;
            _tmpOrderIndex = _cursor.getInt(_cursorIndexOfOrderIndex);
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            _result = new SessionExerciseEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpOrderIndex,_tmpNotes);
          } else {
            _result = null;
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
  public Object getSetsForSessionExercise(final long sessionExerciseId,
      final Continuation<? super List<SetEntryEntity>> $completion) {
    final String _sql = "SELECT * FROM set_entry WHERE sessionExerciseId = ? ORDER BY setNumber ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionExerciseId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SetEntryEntity>>() {
      @Override
      @NonNull
      public List<SetEntryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSessionExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionExerciseId");
          final int _cursorIndexOfSetNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "setNumber");
          final int _cursorIndexOfReps = CursorUtil.getColumnIndexOrThrow(_cursor, "reps");
          final int _cursorIndexOfWeightKg = CursorUtil.getColumnIndexOrThrow(_cursor, "weightKg");
          final int _cursorIndexOfIsWarmup = CursorUtil.getColumnIndexOrThrow(_cursor, "isWarmup");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<SetEntryEntity> _result = new ArrayList<SetEntryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SetEntryEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSessionExerciseId;
            _tmpSessionExerciseId = _cursor.getLong(_cursorIndexOfSessionExerciseId);
            final int _tmpSetNumber;
            _tmpSetNumber = _cursor.getInt(_cursorIndexOfSetNumber);
            final int _tmpReps;
            _tmpReps = _cursor.getInt(_cursorIndexOfReps);
            final double _tmpWeightKg;
            _tmpWeightKg = _cursor.getDouble(_cursorIndexOfWeightKg);
            final boolean _tmpIsWarmup;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsWarmup);
            _tmpIsWarmup = _tmp != 0;
            final long _tmpCompletedAt;
            _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            _item = new SetEntryEntity(_tmpId,_tmpSessionExerciseId,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpIsWarmup,_tmpCompletedAt);
            _result.add(_item);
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
  public Object getSetById(final long setId,
      final Continuation<? super SetEntryEntity> $completion) {
    final String _sql = "SELECT * FROM set_entry WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, setId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SetEntryEntity>() {
      @Override
      @Nullable
      public SetEntryEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSessionExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionExerciseId");
          final int _cursorIndexOfSetNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "setNumber");
          final int _cursorIndexOfReps = CursorUtil.getColumnIndexOrThrow(_cursor, "reps");
          final int _cursorIndexOfWeightKg = CursorUtil.getColumnIndexOrThrow(_cursor, "weightKg");
          final int _cursorIndexOfIsWarmup = CursorUtil.getColumnIndexOrThrow(_cursor, "isWarmup");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final SetEntryEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSessionExerciseId;
            _tmpSessionExerciseId = _cursor.getLong(_cursorIndexOfSessionExerciseId);
            final int _tmpSetNumber;
            _tmpSetNumber = _cursor.getInt(_cursorIndexOfSetNumber);
            final int _tmpReps;
            _tmpReps = _cursor.getInt(_cursorIndexOfReps);
            final double _tmpWeightKg;
            _tmpWeightKg = _cursor.getDouble(_cursorIndexOfWeightKg);
            final boolean _tmpIsWarmup;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsWarmup);
            _tmpIsWarmup = _tmp != 0;
            final long _tmpCompletedAt;
            _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            _result = new SetEntryEntity(_tmpId,_tmpSessionExerciseId,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpIsWarmup,_tmpCompletedAt);
          } else {
            _result = null;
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
  public Flow<List<WorkoutSessionWithDetails>> observeSessionsForExercise(final long exerciseId) {
    final String _sql = "\n"
            + "        SELECT ws.* FROM workout_session ws\n"
            + "        INNER JOIN session_exercise se ON se.sessionId = ws.id\n"
            + "        WHERE se.exerciseId = ?\n"
            + "        ORDER BY ws.date DESC, ws.startedAt DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, exerciseId);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"muscle",
        "exercise_secondary_muscle", "exercise", "set_entry", "session_exercise",
        "workout_session"}, new Callable<List<WorkoutSessionWithDetails>>() {
      @Override
      @NonNull
      public List<WorkoutSessionWithDetails> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
            final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final LongSparseArray<ArrayList<SessionExerciseWithDetails>> _collectionExercises = new LongSparseArray<ArrayList<SessionExerciseWithDetails>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionExercises.containsKey(_tmpKey)) {
                _collectionExercises.put(_tmpKey, new ArrayList<SessionExerciseWithDetails>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipsessionExerciseAscomMusclelogAppDataLocalRelationSessionExerciseWithDetails(_collectionExercises);
            final List<WorkoutSessionWithDetails> _result = new ArrayList<WorkoutSessionWithDetails>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final WorkoutSessionWithDetails _item;
              final WorkoutSessionEntity _tmpSession;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpDate;
              _tmpDate = _cursor.getString(_cursorIndexOfDate);
              final long _tmpStartedAt;
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
              final Long _tmpEndedAt;
              if (_cursor.isNull(_cursorIndexOfEndedAt)) {
                _tmpEndedAt = null;
              } else {
                _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
              }
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              _tmpSession = new WorkoutSessionEntity(_tmpId,_tmpDate,_tmpStartedAt,_tmpEndedAt,_tmpNotes);
              final ArrayList<SessionExerciseWithDetails> _tmpExercisesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpExercisesCollection = _collectionExercises.get(_tmpKey_1);
              _item = new WorkoutSessionWithDetails(_tmpSession,_tmpExercisesCollection);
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
  public Flow<SessionExerciseWithDetails> observePreviousSessionExercise(final long exerciseId,
      final long excludeSessionId, final String beforeDate, final long beforeStartedAt) {
    final String _sql = "\n"
            + "        SELECT se.* FROM session_exercise se\n"
            + "        INNER JOIN workout_session ws ON ws.id = se.sessionId\n"
            + "        WHERE se.exerciseId = ?\n"
            + "          AND ws.id != ?\n"
            + "          AND (ws.date < ? OR (ws.date = ? AND ws.startedAt < ?))\n"
            + "        ORDER BY ws.date DESC, ws.startedAt DESC\n"
            + "        LIMIT 1\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 5);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, exerciseId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, excludeSessionId);
    _argIndex = 3;
    _statement.bindString(_argIndex, beforeDate);
    _argIndex = 4;
    _statement.bindString(_argIndex, beforeDate);
    _argIndex = 5;
    _statement.bindLong(_argIndex, beforeStartedAt);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"muscle",
        "exercise_secondary_muscle", "exercise", "set_entry", "session_exercise",
        "workout_session"}, new Callable<SessionExerciseWithDetails>() {
      @Override
      @Nullable
      public SessionExerciseWithDetails call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
            final int _cursorIndexOfExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "exerciseId");
            final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final LongSparseArray<ExerciseWithMuscles> _collectionExercise = new LongSparseArray<ExerciseWithMuscles>();
            final LongSparseArray<ArrayList<SetEntryEntity>> _collectionSets = new LongSparseArray<ArrayList<SetEntryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfExerciseId);
              _collectionExercise.put(_tmpKey, null);
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionSets.containsKey(_tmpKey_1)) {
                _collectionSets.put(_tmpKey_1, new ArrayList<SetEntryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipexerciseAscomMusclelogAppDataLocalRelationExerciseWithMuscles(_collectionExercise);
            __fetchRelationshipsetEntryAscomMusclelogAppDataLocalEntitySetEntryEntity(_collectionSets);
            final SessionExerciseWithDetails _result;
            if (_cursor.moveToFirst()) {
              final SessionExerciseEntity _tmpSessionExercise;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpSessionId;
              _tmpSessionId = _cursor.getLong(_cursorIndexOfSessionId);
              final long _tmpExerciseId;
              _tmpExerciseId = _cursor.getLong(_cursorIndexOfExerciseId);
              final int _tmpOrderIndex;
              _tmpOrderIndex = _cursor.getInt(_cursorIndexOfOrderIndex);
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              _tmpSessionExercise = new SessionExerciseEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpOrderIndex,_tmpNotes);
              final ExerciseWithMuscles _tmpExercise;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfExerciseId);
              _tmpExercise = _collectionExercise.get(_tmpKey_2);
              final ArrayList<SetEntryEntity> _tmpSetsCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpSetsCollection = _collectionSets.get(_tmpKey_3);
              _result = new SessionExerciseWithDetails(_tmpSessionExercise,_tmpExercise,_tmpSetsCollection);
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
  public Flow<SessionExerciseWithDetails> observeLatestSessionExercise(final long exerciseId) {
    final String _sql = "\n"
            + "        SELECT se.* FROM session_exercise se\n"
            + "        INNER JOIN workout_session ws ON ws.id = se.sessionId\n"
            + "        WHERE se.exerciseId = ?\n"
            + "        ORDER BY ws.date DESC, ws.startedAt DESC\n"
            + "        LIMIT 1\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, exerciseId);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"muscle",
        "exercise_secondary_muscle", "exercise", "set_entry", "session_exercise",
        "workout_session"}, new Callable<SessionExerciseWithDetails>() {
      @Override
      @Nullable
      public SessionExerciseWithDetails call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
            final int _cursorIndexOfExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "exerciseId");
            final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
            final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
            final LongSparseArray<ExerciseWithMuscles> _collectionExercise = new LongSparseArray<ExerciseWithMuscles>();
            final LongSparseArray<ArrayList<SetEntryEntity>> _collectionSets = new LongSparseArray<ArrayList<SetEntryEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfExerciseId);
              _collectionExercise.put(_tmpKey, null);
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionSets.containsKey(_tmpKey_1)) {
                _collectionSets.put(_tmpKey_1, new ArrayList<SetEntryEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipexerciseAscomMusclelogAppDataLocalRelationExerciseWithMuscles(_collectionExercise);
            __fetchRelationshipsetEntryAscomMusclelogAppDataLocalEntitySetEntryEntity(_collectionSets);
            final SessionExerciseWithDetails _result;
            if (_cursor.moveToFirst()) {
              final SessionExerciseEntity _tmpSessionExercise;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpSessionId;
              _tmpSessionId = _cursor.getLong(_cursorIndexOfSessionId);
              final long _tmpExerciseId;
              _tmpExerciseId = _cursor.getLong(_cursorIndexOfExerciseId);
              final int _tmpOrderIndex;
              _tmpOrderIndex = _cursor.getInt(_cursorIndexOfOrderIndex);
              final String _tmpNotes;
              if (_cursor.isNull(_cursorIndexOfNotes)) {
                _tmpNotes = null;
              } else {
                _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
              }
              _tmpSessionExercise = new SessionExerciseEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpOrderIndex,_tmpNotes);
              final ExerciseWithMuscles _tmpExercise;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfExerciseId);
              _tmpExercise = _collectionExercise.get(_tmpKey_2);
              final ArrayList<SetEntryEntity> _tmpSetsCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpSetsCollection = _collectionSets.get(_tmpKey_3);
              _result = new SessionExerciseWithDetails(_tmpSessionExercise,_tmpExercise,_tmpSetsCollection);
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

  private void __fetchRelationshipexerciseAscomMusclelogAppDataLocalRelationExerciseWithMuscles(
      @NonNull final LongSparseArray<ExerciseWithMuscles> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, false, (map) -> {
        __fetchRelationshipexerciseAscomMusclelogAppDataLocalRelationExerciseWithMuscles(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`name`,`primaryMuscleId`,`equipment`,`notes`,`isArchived`,`isSeeded`,`createdAt` FROM `exercise` WHERE `id` IN (");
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
    final Cursor _cursor = DBUtil.query(__db, _stmt, true, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "id");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfName = 1;
      final int _cursorIndexOfPrimaryMuscleId = 2;
      final int _cursorIndexOfEquipment = 3;
      final int _cursorIndexOfNotes = 4;
      final int _cursorIndexOfIsArchived = 5;
      final int _cursorIndexOfIsSeeded = 6;
      final int _cursorIndexOfCreatedAt = 7;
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
      while (_cursor.moveToNext()) {
        final long _tmpKey_2;
        _tmpKey_2 = _cursor.getLong(_itemKeyIndex);
        if (_map.containsKey(_tmpKey_2)) {
          final ExerciseWithMuscles _item_1;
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
          final long _tmpKey_3;
          _tmpKey_3 = _cursor.getLong(_cursorIndexOfPrimaryMuscleId);
          _tmpPrimaryMuscle = _collectionPrimaryMuscle.get(_tmpKey_3);
          final ArrayList<MuscleEntity> _tmpSecondaryMusclesCollection;
          final long _tmpKey_4;
          _tmpKey_4 = _cursor.getLong(_cursorIndexOfId);
          _tmpSecondaryMusclesCollection = _collectionSecondaryMuscles.get(_tmpKey_4);
          _item_1 = new ExerciseWithMuscles(_tmpExercise,_tmpPrimaryMuscle,_tmpSecondaryMusclesCollection);
          _map.put(_tmpKey_2, _item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }

  private void __fetchRelationshipsetEntryAscomMusclelogAppDataLocalEntitySetEntryEntity(
      @NonNull final LongSparseArray<ArrayList<SetEntryEntity>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipsetEntryAscomMusclelogAppDataLocalEntitySetEntryEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`sessionExerciseId`,`setNumber`,`reps`,`weightKg`,`isWarmup`,`completedAt` FROM `set_entry` WHERE `sessionExerciseId` IN (");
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
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "sessionExerciseId");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfSessionExerciseId = 1;
      final int _cursorIndexOfSetNumber = 2;
      final int _cursorIndexOfReps = 3;
      final int _cursorIndexOfWeightKg = 4;
      final int _cursorIndexOfIsWarmup = 5;
      final int _cursorIndexOfCompletedAt = 6;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<SetEntryEntity> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final SetEntryEntity _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final long _tmpSessionExerciseId;
          _tmpSessionExerciseId = _cursor.getLong(_cursorIndexOfSessionExerciseId);
          final int _tmpSetNumber;
          _tmpSetNumber = _cursor.getInt(_cursorIndexOfSetNumber);
          final int _tmpReps;
          _tmpReps = _cursor.getInt(_cursorIndexOfReps);
          final double _tmpWeightKg;
          _tmpWeightKg = _cursor.getDouble(_cursorIndexOfWeightKg);
          final boolean _tmpIsWarmup;
          final int _tmp;
          _tmp = _cursor.getInt(_cursorIndexOfIsWarmup);
          _tmpIsWarmup = _tmp != 0;
          final long _tmpCompletedAt;
          _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
          _item_1 = new SetEntryEntity(_tmpId,_tmpSessionExerciseId,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpIsWarmup,_tmpCompletedAt);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }

  private void __fetchRelationshipsessionExerciseAscomMusclelogAppDataLocalRelationSessionExerciseWithDetails(
      @NonNull final LongSparseArray<ArrayList<SessionExerciseWithDetails>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipsessionExerciseAscomMusclelogAppDataLocalRelationSessionExerciseWithDetails(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`sessionId`,`exerciseId`,`orderIndex`,`notes` FROM `session_exercise` WHERE `sessionId` IN (");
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
    final Cursor _cursor = DBUtil.query(__db, _stmt, true, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "sessionId");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfSessionId = 1;
      final int _cursorIndexOfExerciseId = 2;
      final int _cursorIndexOfOrderIndex = 3;
      final int _cursorIndexOfNotes = 4;
      final LongSparseArray<ExerciseWithMuscles> _collectionExercise = new LongSparseArray<ExerciseWithMuscles>();
      final LongSparseArray<ArrayList<SetEntryEntity>> _collectionSets = new LongSparseArray<ArrayList<SetEntryEntity>>();
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_cursorIndexOfExerciseId);
        _collectionExercise.put(_tmpKey, null);
        final long _tmpKey_1;
        _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
        if (!_collectionSets.containsKey(_tmpKey_1)) {
          _collectionSets.put(_tmpKey_1, new ArrayList<SetEntryEntity>());
        }
      }
      _cursor.moveToPosition(-1);
      __fetchRelationshipexerciseAscomMusclelogAppDataLocalRelationExerciseWithMuscles(_collectionExercise);
      __fetchRelationshipsetEntryAscomMusclelogAppDataLocalEntitySetEntryEntity(_collectionSets);
      while (_cursor.moveToNext()) {
        final long _tmpKey_2;
        _tmpKey_2 = _cursor.getLong(_itemKeyIndex);
        final ArrayList<SessionExerciseWithDetails> _tmpRelation = _map.get(_tmpKey_2);
        if (_tmpRelation != null) {
          final SessionExerciseWithDetails _item_1;
          final SessionExerciseEntity _tmpSessionExercise;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final long _tmpSessionId;
          _tmpSessionId = _cursor.getLong(_cursorIndexOfSessionId);
          final long _tmpExerciseId;
          _tmpExerciseId = _cursor.getLong(_cursorIndexOfExerciseId);
          final int _tmpOrderIndex;
          _tmpOrderIndex = _cursor.getInt(_cursorIndexOfOrderIndex);
          final String _tmpNotes;
          if (_cursor.isNull(_cursorIndexOfNotes)) {
            _tmpNotes = null;
          } else {
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
          }
          _tmpSessionExercise = new SessionExerciseEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpOrderIndex,_tmpNotes);
          final ExerciseWithMuscles _tmpExercise;
          final long _tmpKey_3;
          _tmpKey_3 = _cursor.getLong(_cursorIndexOfExerciseId);
          _tmpExercise = _collectionExercise.get(_tmpKey_3);
          final ArrayList<SetEntryEntity> _tmpSetsCollection;
          final long _tmpKey_4;
          _tmpKey_4 = _cursor.getLong(_cursorIndexOfId);
          _tmpSetsCollection = _collectionSets.get(_tmpKey_4);
          _item_1 = new SessionExerciseWithDetails(_tmpSessionExercise,_tmpExercise,_tmpSetsCollection);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
