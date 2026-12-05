package com.musclelog.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.musclelog.app.data.local.entity.SessionExerciseEntity
import com.musclelog.app.data.local.entity.SetEntryEntity
import com.musclelog.app.data.local.entity.WorkoutSessionEntity
import com.musclelog.app.data.local.relation.SessionExerciseWithDetails
import com.musclelog.app.data.local.relation.WorkoutSessionWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Transaction
    @Query("SELECT * FROM workout_session WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    fun observeOpenSession(): Flow<WorkoutSessionWithDetails?>

    @Transaction
    @Query("SELECT * FROM workout_session WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    suspend fun getOpenSession(): WorkoutSessionWithDetails?

    @Transaction
    @Query("SELECT * FROM workout_session WHERE id = :sessionId")
    fun observeSessionById(sessionId: Long): Flow<WorkoutSessionWithDetails?>

    @Transaction
    @Query("SELECT * FROM workout_session WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): WorkoutSessionWithDetails?

    @Transaction
    @Query("SELECT * FROM workout_session ORDER BY date DESC, startedAt DESC")
    fun observeAllSessions(): Flow<List<WorkoutSessionWithDetails>>

    @Transaction
    @Query("SELECT * FROM workout_session ORDER BY date ASC, startedAt ASC")
    suspend fun getAllSessionsAscending(): List<WorkoutSessionWithDetails>

    @Query("SELECT * FROM workout_session WHERE endedAt IS NULL AND date < :todayIso")
    suspend fun getStaleOpenSessions(todayIso: String): List<WorkoutSessionEntity>

    @Query("SELECT MAX(completedAt) FROM set_entry st INNER JOIN session_exercise se ON st.sessionExerciseId = se.id WHERE se.sessionId = :sessionId")
    suspend fun getLastSetTimestampForSession(sessionId: Long): Long?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("UPDATE workout_session SET endedAt = :endedAt WHERE id = :sessionId")
    suspend fun closeSession(sessionId: Long, endedAt: Long)

    @Query("DELETE FROM workout_session WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("SELECT COALESCE(MAX(orderIndex), -1) FROM session_exercise WHERE sessionId = :sessionId")
    suspend fun getMaxOrderIndex(sessionId: Long): Int

    @Query("SELECT * FROM session_exercise WHERE sessionId = :sessionId AND exerciseId = :exerciseId LIMIT 1")
    suspend fun getSessionExercise(sessionId: Long, exerciseId: Long): SessionExerciseEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSessionExercise(entity: SessionExerciseEntity): Long

    @Update
    suspend fun updateSessionExercise(entity: SessionExerciseEntity)

    @Query("UPDATE session_exercise SET notes = :notes WHERE id = :sessionExerciseId")
    suspend fun updateSessionExerciseNotes(sessionExerciseId: Long, notes: String?)

    @Query("DELETE FROM session_exercise WHERE id = :sessionExerciseId")
    suspend fun deleteSessionExercise(sessionExerciseId: Long)

    @Query("SELECT * FROM set_entry WHERE sessionExerciseId = :sessionExerciseId ORDER BY setNumber ASC, id ASC")
    suspend fun getSetsForSessionExercise(sessionExerciseId: Long): List<SetEntryEntity>

    @Query("SELECT * FROM set_entry WHERE id = :setId")
    suspend fun getSetById(setId: Long): SetEntryEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSet(set: SetEntryEntity): Long

    @Update
    suspend fun updateSet(set: SetEntryEntity)

    @Query("DELETE FROM set_entry WHERE id = :setId")
    suspend fun deleteSetById(setId: Long)

    @Query("UPDATE set_entry SET setNumber = :setNumber WHERE id = :setId")
    suspend fun updateSetNumber(setId: Long, setNumber: Int)

    @Transaction
    suspend fun addSet(
        sessionExerciseId: Long,
        reps: Int,
        weightKg: Double,
        isWarmup: Boolean,
        completedAt: Long
    ): Long {
        val existing = getSetsForSessionExercise(sessionExerciseId)
        val nextNumber = (existing.maxOfOrNull { it.setNumber } ?: 0) + 1
        return insertSet(
            SetEntryEntity(
                sessionExerciseId = sessionExerciseId,
                setNumber = nextNumber,
                reps = reps,
                weightKg = weightKg,
                isWarmup = isWarmup,
                completedAt = completedAt
            )
        )
    }

    @Transaction
    suspend fun deleteSetAndRenumber(setId: Long): SetEntryEntity? {
        val target = getSetById(setId) ?: return null
        deleteSetById(setId)
        val remaining = getSetsForSessionExercise(target.sessionExerciseId)
        remaining.forEachIndexed { idx, set ->
            val expected = idx + 1
            if (set.setNumber != expected) {
                updateSetNumber(set.id, expected)
            }
        }
        return target
    }

    @Transaction
    suspend fun restoreSet(set: SetEntryEntity): Long {
        val id = insertSet(set.copy(id = 0L))
        val allSets = getSetsForSessionExercise(set.sessionExerciseId)
            .sortedWith(compareBy<SetEntryEntity> { it.setNumber }.thenBy { it.completedAt })
        allSets.forEachIndexed { idx, item ->
            val expected = idx + 1
            if (item.setNumber != expected) {
                updateSetNumber(item.id, expected)
            }
        }
        return id
    }

    /**
     * All session entries for a given exercise across history, ordered most recent first.
     */
    @Transaction
    @Query(
        """
        SELECT ws.* FROM workout_session ws
        INNER JOIN session_exercise se ON se.sessionId = ws.id
        WHERE se.exerciseId = :exerciseId
        ORDER BY ws.date DESC, ws.startedAt DESC
        """
    )
    fun observeSessionsForExercise(exerciseId: Long): Flow<List<WorkoutSessionWithDetails>>

    @Transaction
    @Query(
        """
        SELECT se.* FROM session_exercise se
        INNER JOIN workout_session ws ON ws.id = se.sessionId
        WHERE se.exerciseId = :exerciseId
          AND ws.id != :excludeSessionId
          AND (ws.date < :beforeDate OR (ws.date = :beforeDate AND ws.startedAt < :beforeStartedAt))
        ORDER BY ws.date DESC, ws.startedAt DESC
        LIMIT 1
        """
    )
    fun observePreviousSessionExercise(
        exerciseId: Long,
        excludeSessionId: Long,
        beforeDate: String,
        beforeStartedAt: Long
    ): Flow<SessionExerciseWithDetails?>

    @Transaction
    @Query(
        """
        SELECT se.* FROM session_exercise se
        INNER JOIN workout_session ws ON ws.id = se.sessionId
        WHERE se.exerciseId = :exerciseId
        ORDER BY ws.date DESC, ws.startedAt DESC
        LIMIT 1
        """
    )
    fun observeLatestSessionExercise(exerciseId: Long): Flow<SessionExerciseWithDetails?>

    @Transaction
    suspend fun autoCloseStaleOpenSessions(todayIso: String) {
        val stale = getStaleOpenSessions(todayIso)
        for (session in stale) {
            val lastSetTime = getLastSetTimestampForSession(session.id) ?: session.startedAt
            closeSession(session.id, lastSetTime)
        }
    }

    @Transaction
    suspend fun getOrCreateOpenSession(todayIso: String, nowMillis: Long): Long {
        autoCloseStaleOpenSessions(todayIso)
        val open = getOpenSession()
        if (open != null) return open.session.id
        return insertSession(
            WorkoutSessionEntity(
                date = todayIso,
                startedAt = nowMillis,
                endedAt = null
            )
        )
    }

    @Transaction
    suspend fun getOrAddSessionExercise(sessionId: Long, exerciseId: Long): Long {
        val existing = getSessionExercise(sessionId, exerciseId)
        if (existing != null) return existing.id
        val nextOrder = getMaxOrderIndex(sessionId) + 1
        return insertSessionExercise(
            SessionExerciseEntity(
                sessionId = sessionId,
                exerciseId = exerciseId,
                orderIndex = nextOrder
            )
        )
    }

    @Transaction
    suspend fun copySessionToToday(
        sourceSessionId: Long,
        todayIso: String,
        nowMillis: Long
    ): Long {
        val targetSessionId = getOrCreateOpenSession(todayIso, nowMillis)
        val source = getSessionById(sourceSessionId) ?: return targetSessionId
        for (srcExercise in source.exercises.sortedBy { it.sessionExercise.orderIndex }) {
            if (srcExercise.exercise.exercise.isArchived) continue
            val existingSe = getSessionExercise(targetSessionId, srcExercise.exercise.exercise.id)
            val targetSeId = existingSe?.id ?: getOrAddSessionExercise(
                targetSessionId,
                srcExercise.exercise.exercise.id
            )
            // Only copy sets if target exercise doesn't already have sets logged in today's session
            if (getSetsForSessionExercise(targetSeId).isEmpty()) {
                srcExercise.sets
                    .sortedBy { it.setNumber }
                    .forEachIndexed { idx, set ->
                        insertSet(
                            SetEntryEntity(
                                sessionExerciseId = targetSeId,
                                setNumber = idx + 1,
                                reps = set.reps,
                                weightKg = set.weightKg,
                                isWarmup = set.isWarmup,
                                completedAt = nowMillis
                            )
                        )
                    }
            }
        }
        return targetSessionId
    }

    @Transaction
    suspend fun clearAllWorkoutData() {
        val sessions = getAllSessionsAscending()
        sessions.forEach { deleteSession(it.session.id) }
    }
}
