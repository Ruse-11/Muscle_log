package com.musclelog.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.musclelog.app.data.local.entity.MuscleEntity;
import com.musclelog.app.data.local.relation.MuscleSessionTuple;
import com.musclelog.app.data.local.relation.NodeSubtreeStatsTuple;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class MuscleDao_Impl implements MuscleDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MuscleEntity> __insertionAdapterOfMuscleEntity;

  public MuscleDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMuscleEntity = new EntityInsertionAdapter<MuscleEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `muscle` (`id`,`code`,`name`,`parentId`,`sortOrder`,`depth`,`path`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MuscleEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCode());
        statement.bindString(3, entity.getName());
        if (entity.getParentId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getParentId());
        }
        statement.bindLong(5, entity.getSortOrder());
        statement.bindLong(6, entity.getDepth());
        statement.bindString(7, entity.getPath());
      }
    };
  }

  @Override
  public Object insertAll(final List<MuscleEntity> muscles,
      final Continuation<? super List<Long>> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<List<Long>>() {
      @Override
      @NonNull
      public List<Long> call() throws Exception {
        __db.beginTransaction();
        try {
          final List<Long> _result = __insertionAdapterOfMuscleEntity.insertAndReturnIdsList(muscles);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<MuscleEntity>> observeAllMuscles() {
    final String _sql = "SELECT * FROM muscle ORDER BY sortOrder ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"muscle"}, new Callable<List<MuscleEntity>>() {
      @Override
      @NonNull
      public List<MuscleEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentId");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfDepth = CursorUtil.getColumnIndexOrThrow(_cursor, "depth");
          final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
          final List<MuscleEntity> _result = new ArrayList<MuscleEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MuscleEntity _item;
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
            _item = new MuscleEntity(_tmpId,_tmpCode,_tmpName,_tmpParentId,_tmpSortOrder,_tmpDepth,_tmpPath);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllMuscles(final Continuation<? super List<MuscleEntity>> $completion) {
    final String _sql = "SELECT * FROM muscle ORDER BY sortOrder ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<MuscleEntity>>() {
      @Override
      @NonNull
      public List<MuscleEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentId");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfDepth = CursorUtil.getColumnIndexOrThrow(_cursor, "depth");
          final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
          final List<MuscleEntity> _result = new ArrayList<MuscleEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MuscleEntity _item;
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
            _item = new MuscleEntity(_tmpId,_tmpCode,_tmpName,_tmpParentId,_tmpSortOrder,_tmpDepth,_tmpPath);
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
  public Flow<List<MuscleEntity>> observeGroups() {
    final String _sql = "SELECT * FROM muscle WHERE parentId IS NULL ORDER BY sortOrder ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"muscle"}, new Callable<List<MuscleEntity>>() {
      @Override
      @NonNull
      public List<MuscleEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentId");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfDepth = CursorUtil.getColumnIndexOrThrow(_cursor, "depth");
          final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
          final List<MuscleEntity> _result = new ArrayList<MuscleEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MuscleEntity _item;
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
            _item = new MuscleEntity(_tmpId,_tmpCode,_tmpName,_tmpParentId,_tmpSortOrder,_tmpDepth,_tmpPath);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<MuscleEntity>> observeChildMuscles(final long parentId) {
    final String _sql = "SELECT * FROM muscle WHERE parentId = ? ORDER BY sortOrder ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, parentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"muscle"}, new Callable<List<MuscleEntity>>() {
      @Override
      @NonNull
      public List<MuscleEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentId");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfDepth = CursorUtil.getColumnIndexOrThrow(_cursor, "depth");
          final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
          final List<MuscleEntity> _result = new ArrayList<MuscleEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MuscleEntity _item;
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
            _item = new MuscleEntity(_tmpId,_tmpCode,_tmpName,_tmpParentId,_tmpSortOrder,_tmpDepth,_tmpPath);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<MuscleEntity> observeMuscleById(final long id) {
    final String _sql = "SELECT * FROM muscle WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"muscle"}, new Callable<MuscleEntity>() {
      @Override
      @Nullable
      public MuscleEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentId");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfDepth = CursorUtil.getColumnIndexOrThrow(_cursor, "depth");
          final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
          final MuscleEntity _result;
          if (_cursor.moveToFirst()) {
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
            _result = new MuscleEntity(_tmpId,_tmpCode,_tmpName,_tmpParentId,_tmpSortOrder,_tmpDepth,_tmpPath);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getMuscleById(final long id, final Continuation<? super MuscleEntity> $completion) {
    final String _sql = "SELECT * FROM muscle WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<MuscleEntity>() {
      @Override
      @Nullable
      public MuscleEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentId");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfDepth = CursorUtil.getColumnIndexOrThrow(_cursor, "depth");
          final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
          final MuscleEntity _result;
          if (_cursor.moveToFirst()) {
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
            _result = new MuscleEntity(_tmpId,_tmpCode,_tmpName,_tmpParentId,_tmpSortOrder,_tmpDepth,_tmpPath);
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
  public Object getMuscleByCode(final String code,
      final Continuation<? super MuscleEntity> $completion) {
    final String _sql = "SELECT * FROM muscle WHERE code = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, code);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<MuscleEntity>() {
      @Override
      @Nullable
      public MuscleEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentId");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfDepth = CursorUtil.getColumnIndexOrThrow(_cursor, "depth");
          final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
          final MuscleEntity _result;
          if (_cursor.moveToFirst()) {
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
            _result = new MuscleEntity(_tmpId,_tmpCode,_tmpName,_tmpParentId,_tmpSortOrder,_tmpDepth,_tmpPath);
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
  public Flow<List<MuscleEntity>> observeLeafMuscles() {
    final String _sql = "\n"
            + "        SELECT * FROM muscle m\n"
            + "        WHERE NOT EXISTS (SELECT 1 FROM muscle c WHERE c.parentId = m.id)\n"
            + "        ORDER BY m.sortOrder ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"muscle"}, new Callable<List<MuscleEntity>>() {
      @Override
      @NonNull
      public List<MuscleEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfParentId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentId");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfDepth = CursorUtil.getColumnIndexOrThrow(_cursor, "depth");
          final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
          final List<MuscleEntity> _result = new ArrayList<MuscleEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MuscleEntity _item;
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
            _item = new MuscleEntity(_tmpId,_tmpCode,_tmpName,_tmpParentId,_tmpSortOrder,_tmpDepth,_tmpPath);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM muscle";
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

  @Override
  public Flow<List<NodeSubtreeStatsTuple>> observeAllNodeStats() {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            m.id AS muscleId,\n"
            + "            (SELECT COUNT(DISTINCT e.id)\n"
            + "             FROM exercise e\n"
            + "             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId\n"
            + "             LEFT JOIN exercise_secondary_muscle esm ON esm.exerciseId = e.id\n"
            + "             LEFT JOIN muscle sm ON sm.id = esm.muscleId\n"
            + "             WHERE e.isArchived = 0\n"
            + "               AND (pm.path LIKE m.path || '%' OR sm.path LIKE m.path || '%')) AS exerciseCount,\n"
            + "            (SELECT COUNT(DISTINCT ws.id)\n"
            + "             FROM session_exercise se\n"
            + "             INNER JOIN workout_session ws ON ws.id = se.sessionId\n"
            + "             INNER JOIN exercise e ON e.id = se.exerciseId\n"
            + "             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId\n"
            + "             WHERE pm.path LIKE m.path || '%') AS sessionCount,\n"
            + "            (SELECT MAX(ws.date)\n"
            + "             FROM session_exercise se\n"
            + "             INNER JOIN workout_session ws ON ws.id = se.sessionId\n"
            + "             INNER JOIN exercise e ON e.id = se.exerciseId\n"
            + "             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId\n"
            + "             WHERE pm.path LIKE m.path || '%') AS lastTrainedDate,\n"
            + "            (SELECT COALESCE(SUM(CASE WHEN st.isWarmup = 0 THEN 1 ELSE 0 END), 0)\n"
            + "             FROM set_entry st\n"
            + "             INNER JOIN session_exercise se ON se.id = st.sessionExerciseId\n"
            + "             INNER JOIN exercise e ON e.id = se.exerciseId\n"
            + "             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId\n"
            + "             WHERE pm.path LIKE m.path || '%') AS workingSetCount,\n"
            + "            (SELECT COALESCE(SUM(CASE WHEN st.isWarmup = 0 THEN st.reps ELSE 0 END), 0)\n"
            + "             FROM set_entry st\n"
            + "             INNER JOIN session_exercise se ON se.id = st.sessionExerciseId\n"
            + "             INNER JOIN exercise e ON e.id = se.exerciseId\n"
            + "             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId\n"
            + "             WHERE pm.path LIKE m.path || '%') AS totalReps,\n"
            + "            (SELECT COALESCE(SUM(CASE WHEN st.isWarmup = 0 THEN st.reps * st.weightKg ELSE 0.0 END), 0.0)\n"
            + "             FROM set_entry st\n"
            + "             INNER JOIN session_exercise se ON se.id = st.sessionExerciseId\n"
            + "             INNER JOIN exercise e ON e.id = se.exerciseId\n"
            + "             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId\n"
            + "             WHERE pm.path LIKE m.path || '%') AS totalVolumeKg\n"
            + "        FROM muscle m\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"exercise", "muscle",
        "exercise_secondary_muscle", "session_exercise", "workout_session",
        "set_entry"}, new Callable<List<NodeSubtreeStatsTuple>>() {
      @Override
      @NonNull
      public List<NodeSubtreeStatsTuple> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfMuscleId = 0;
          final int _cursorIndexOfExerciseCount = 1;
          final int _cursorIndexOfSessionCount = 2;
          final int _cursorIndexOfLastTrainedDate = 3;
          final int _cursorIndexOfWorkingSetCount = 4;
          final int _cursorIndexOfTotalReps = 5;
          final int _cursorIndexOfTotalVolumeKg = 6;
          final List<NodeSubtreeStatsTuple> _result = new ArrayList<NodeSubtreeStatsTuple>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final NodeSubtreeStatsTuple _item;
            final long _tmpMuscleId;
            _tmpMuscleId = _cursor.getLong(_cursorIndexOfMuscleId);
            final int _tmpExerciseCount;
            _tmpExerciseCount = _cursor.getInt(_cursorIndexOfExerciseCount);
            final int _tmpSessionCount;
            _tmpSessionCount = _cursor.getInt(_cursorIndexOfSessionCount);
            final String _tmpLastTrainedDate;
            if (_cursor.isNull(_cursorIndexOfLastTrainedDate)) {
              _tmpLastTrainedDate = null;
            } else {
              _tmpLastTrainedDate = _cursor.getString(_cursorIndexOfLastTrainedDate);
            }
            final int _tmpWorkingSetCount;
            _tmpWorkingSetCount = _cursor.getInt(_cursorIndexOfWorkingSetCount);
            final int _tmpTotalReps;
            _tmpTotalReps = _cursor.getInt(_cursorIndexOfTotalReps);
            final double _tmpTotalVolumeKg;
            _tmpTotalVolumeKg = _cursor.getDouble(_cursorIndexOfTotalVolumeKg);
            _item = new NodeSubtreeStatsTuple(_tmpMuscleId,_tmpExerciseCount,_tmpSessionCount,_tmpLastTrainedDate,_tmpWorkingSetCount,_tmpTotalReps,_tmpTotalVolumeKg);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<MuscleSessionTuple>> observeSessionsForSubtree(final String nodePath) {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            ws.id AS sessionId,\n"
            + "            ws.date AS date,\n"
            + "            ws.startedAt AS startedAt,\n"
            + "            ws.endedAt AS endedAt,\n"
            + "            MAX(CASE WHEN pm.path LIKE ? || '%' THEN 1 ELSE 0 END) AS isPrimary,\n"
            + "            GROUP_CONCAT(DISTINCT e.name) AS exerciseNames,\n"
            + "            COALESCE(SUM(CASE WHEN pm.path LIKE ? || '%' AND st.isWarmup = 0 THEN 1 ELSE 0 END), 0) AS workingSetCount,\n"
            + "            COALESCE(SUM(CASE WHEN pm.path LIKE ? || '%' AND st.isWarmup = 0 THEN st.reps * st.weightKg ELSE 0.0 END), 0.0) AS totalVolumeKg\n"
            + "        FROM workout_session ws\n"
            + "        INNER JOIN session_exercise se ON se.sessionId = ws.id\n"
            + "        INNER JOIN exercise e ON e.id = se.exerciseId\n"
            + "        INNER JOIN muscle pm ON pm.id = e.primaryMuscleId\n"
            + "        LEFT JOIN set_entry st ON st.sessionExerciseId = se.id\n"
            + "        WHERE pm.path LIKE ? || '%'\n"
            + "           OR EXISTS (\n"
            + "               SELECT 1 FROM exercise_secondary_muscle esm\n"
            + "               INNER JOIN muscle sm ON sm.id = esm.muscleId\n"
            + "               WHERE esm.exerciseId = e.id AND sm.path LIKE ? || '%'\n"
            + "           )\n"
            + "        GROUP BY ws.id\n"
            + "        ORDER BY ws.date DESC, ws.startedAt DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 5);
    int _argIndex = 1;
    _statement.bindString(_argIndex, nodePath);
    _argIndex = 2;
    _statement.bindString(_argIndex, nodePath);
    _argIndex = 3;
    _statement.bindString(_argIndex, nodePath);
    _argIndex = 4;
    _statement.bindString(_argIndex, nodePath);
    _argIndex = 5;
    _statement.bindString(_argIndex, nodePath);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"workout_session",
        "session_exercise", "exercise", "muscle", "set_entry",
        "exercise_secondary_muscle"}, new Callable<List<MuscleSessionTuple>>() {
      @Override
      @NonNull
      public List<MuscleSessionTuple> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSessionId = 0;
          final int _cursorIndexOfDate = 1;
          final int _cursorIndexOfStartedAt = 2;
          final int _cursorIndexOfEndedAt = 3;
          final int _cursorIndexOfIsPrimary = 4;
          final int _cursorIndexOfExerciseNames = 5;
          final int _cursorIndexOfWorkingSetCount = 6;
          final int _cursorIndexOfTotalVolumeKg = 7;
          final List<MuscleSessionTuple> _result = new ArrayList<MuscleSessionTuple>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MuscleSessionTuple _item;
            final long _tmpSessionId;
            _tmpSessionId = _cursor.getLong(_cursorIndexOfSessionId);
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
            final boolean _tmpIsPrimary;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPrimary);
            _tmpIsPrimary = _tmp != 0;
            final String _tmpExerciseNames;
            _tmpExerciseNames = _cursor.getString(_cursorIndexOfExerciseNames);
            final int _tmpWorkingSetCount;
            _tmpWorkingSetCount = _cursor.getInt(_cursorIndexOfWorkingSetCount);
            final double _tmpTotalVolumeKg;
            _tmpTotalVolumeKg = _cursor.getDouble(_cursorIndexOfTotalVolumeKg);
            _item = new MuscleSessionTuple(_tmpSessionId,_tmpDate,_tmpStartedAt,_tmpEndedAt,_tmpIsPrimary,_tmpExerciseNames,_tmpWorkingSetCount,_tmpTotalVolumeKg);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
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
}
