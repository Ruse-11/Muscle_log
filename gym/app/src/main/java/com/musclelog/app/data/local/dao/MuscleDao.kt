package com.musclelog.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.musclelog.app.data.local.entity.MuscleEntity
import com.musclelog.app.data.local.relation.MuscleSessionTuple
import com.musclelog.app.data.local.relation.NodeSubtreeStatsTuple
import kotlinx.coroutines.flow.Flow

@Dao
interface MuscleDao {

    @Query("SELECT * FROM muscle ORDER BY sortOrder ASC, id ASC")
    fun observeAllMuscles(): Flow<List<MuscleEntity>>

    @Query("SELECT * FROM muscle ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllMuscles(): List<MuscleEntity>

    @Query("SELECT * FROM muscle WHERE parentId IS NULL ORDER BY sortOrder ASC")
    fun observeGroups(): Flow<List<MuscleEntity>>

    @Query("SELECT * FROM muscle WHERE parentId = :parentId ORDER BY sortOrder ASC")
    fun observeChildMuscles(parentId: Long): Flow<List<MuscleEntity>>

    @Query("SELECT * FROM muscle WHERE id = :id")
    fun observeMuscleById(id: Long): Flow<MuscleEntity?>

    @Query("SELECT * FROM muscle WHERE id = :id")
    suspend fun getMuscleById(id: Long): MuscleEntity?

    @Query("SELECT * FROM muscle WHERE code = :code LIMIT 1")
    suspend fun getMuscleByCode(code: String): MuscleEntity?

    @Query(
        """
        SELECT * FROM muscle m
        WHERE NOT EXISTS (SELECT 1 FROM muscle c WHERE c.parentId = m.id)
        ORDER BY m.sortOrder ASC
        """
    )
    fun observeLeafMuscles(): Flow<List<MuscleEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(muscles: List<MuscleEntity>): List<Long>

    @Query("SELECT COUNT(*) FROM muscle")
    suspend fun count(): Int

    /**
     * Generic subtree roll-up stats for every muscle node at any tree depth.
     * - exerciseCount counts distinct non-archived exercises whose primary or secondary muscle is in the subtree.
     * - sessionCount, lastTrainedDate, workingSetCount, totalReps, and totalVolumeKg count primary-subtree exercises only,
     *   ensuring each set and session is counted at most once and warm-up sets are excluded from volume/sets/reps.
     */
    @Query(
        """
        SELECT
            m.id AS muscleId,
            (SELECT COUNT(DISTINCT e.id)
             FROM exercise e
             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId
             LEFT JOIN exercise_secondary_muscle esm ON esm.exerciseId = e.id
             LEFT JOIN muscle sm ON sm.id = esm.muscleId
             WHERE e.isArchived = 0
               AND (pm.path LIKE m.path || '%' OR sm.path LIKE m.path || '%')) AS exerciseCount,
            (SELECT COUNT(DISTINCT ws.id)
             FROM session_exercise se
             INNER JOIN workout_session ws ON ws.id = se.sessionId
             INNER JOIN exercise e ON e.id = se.exerciseId
             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId
             WHERE pm.path LIKE m.path || '%' AND EXISTS (SELECT 1 FROM set_entry s2 WHERE s2.sessionExerciseId = se.id)) AS sessionCount,
            (SELECT MAX(ws.date)
             FROM session_exercise se
             INNER JOIN workout_session ws ON ws.id = se.sessionId
             INNER JOIN exercise e ON e.id = se.exerciseId
             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId
             WHERE pm.path LIKE m.path || '%' AND EXISTS (SELECT 1 FROM set_entry s2 WHERE s2.sessionExerciseId = se.id)) AS lastTrainedDate,
            (SELECT COALESCE(SUM(CASE WHEN st.isWarmup = 0 THEN 1 ELSE 0 END), 0)
             FROM set_entry st
             INNER JOIN session_exercise se ON se.id = st.sessionExerciseId
             INNER JOIN exercise e ON e.id = se.exerciseId
             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId
             WHERE pm.path LIKE m.path || '%') AS workingSetCount,
            (SELECT COALESCE(SUM(CASE WHEN st.isWarmup = 0 THEN st.reps ELSE 0 END), 0)
             FROM set_entry st
             INNER JOIN session_exercise se ON se.id = st.sessionExerciseId
             INNER JOIN exercise e ON e.id = se.exerciseId
             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId
             WHERE pm.path LIKE m.path || '%') AS totalReps,
            (SELECT COALESCE(SUM(CASE WHEN st.isWarmup = 0 THEN st.reps * st.weightKg ELSE 0.0 END), 0.0)
             FROM set_entry st
             INNER JOIN session_exercise se ON se.id = st.sessionExerciseId
             INNER JOIN exercise e ON e.id = se.exerciseId
             INNER JOIN muscle pm ON pm.id = e.primaryMuscleId
             WHERE pm.path LIKE m.path || '%') AS totalVolumeKg
        FROM muscle m
        """
    )
    fun observeAllNodeStats(): Flow<List<NodeSubtreeStatsTuple>>

    @Query(
        """
        SELECT
            ws.id AS sessionId,
            ws.date AS date,
            ws.startedAt AS startedAt,
            ws.endedAt AS endedAt,
            MAX(CASE WHEN pm.path LIKE :nodePath || '%' THEN 1 ELSE 0 END) AS isPrimary,
            GROUP_CONCAT(DISTINCT e.name) AS exerciseNames,
            COALESCE(SUM(CASE WHEN pm.path LIKE :nodePath || '%' AND st.isWarmup = 0 THEN 1 ELSE 0 END), 0) AS workingSetCount,
            COALESCE(SUM(CASE WHEN pm.path LIKE :nodePath || '%' AND st.isWarmup = 0 THEN st.reps * st.weightKg ELSE 0.0 END), 0.0) AS totalVolumeKg
        FROM workout_session ws
        INNER JOIN session_exercise se ON se.sessionId = ws.id
        INNER JOIN exercise e ON e.id = se.exerciseId
        INNER JOIN muscle pm ON pm.id = e.primaryMuscleId
        LEFT JOIN set_entry st ON st.sessionExerciseId = se.id
        WHERE st.id IS NOT NULL
          AND (pm.path LIKE :nodePath || '%'
           OR EXISTS (
               SELECT 1 FROM exercise_secondary_muscle esm
               INNER JOIN muscle sm ON sm.id = esm.muscleId
               WHERE esm.exerciseId = e.id AND sm.path LIKE :nodePath || '%'
           ))
        GROUP BY ws.id
        ORDER BY ws.date DESC, ws.startedAt DESC
        """
    )
    fun observeSessionsForSubtree(nodePath: String): Flow<List<MuscleSessionTuple>>
}
