package com.musclelog.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.musclelog.app.data.local.entity.ExerciseEntity
import com.musclelog.app.data.local.entity.ExerciseSecondaryMuscleEntity
import com.musclelog.app.data.local.relation.ExerciseWithMuscles
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Transaction
    @Query("SELECT * FROM exercise WHERE isArchived = 0 ORDER BY name COLLATE NOCASE ASC")
    fun observeActiveExercises(): Flow<List<ExerciseWithMuscles>>

    @Transaction
    @Query("SELECT * FROM exercise ORDER BY id ASC")
    suspend fun getAllExercisesWithMuscles(): List<ExerciseWithMuscles>

    @Transaction
    @Query("SELECT * FROM exercise WHERE id = :id")
    fun observeExerciseById(id: Long): Flow<ExerciseWithMuscles?>

    @Transaction
    @Query("SELECT * FROM exercise WHERE id = :id")
    suspend fun getExerciseById(id: Long): ExerciseWithMuscles?

    /**
     * All distinct active exercises whose primary OR secondary muscle lies within the subtree [nodePath].
     * Primary-subtree exercises are ordered ahead of secondary-only exercises.
     */
    @Transaction
    @Query(
        """
        SELECT DISTINCT e.* FROM exercise e
        INNER JOIN muscle pm ON pm.id = e.primaryMuscleId
        LEFT JOIN exercise_secondary_muscle esm ON esm.exerciseId = e.id
        LEFT JOIN muscle sm ON sm.id = esm.muscleId
        WHERE e.isArchived = 0
          AND (pm.path LIKE :nodePath || '%' OR sm.path LIKE :nodePath || '%')
        ORDER BY CASE WHEN pm.path LIKE :nodePath || '%' THEN 0 ELSE 1 END, e.name COLLATE NOCASE ASC
        """
    )
    fun observeActiveBySubtree(nodePath: String): Flow<List<ExerciseWithMuscles>>

    /**
     * All active exercises whose primary muscle lies within the subtree [nodePath].
     */
    @Transaction
    @Query(
        """
        SELECT e.* FROM exercise e
        INNER JOIN muscle pm ON pm.id = e.primaryMuscleId
        WHERE e.isArchived = 0 AND pm.path LIKE :nodePath || '%'
        ORDER BY e.name COLLATE NOCASE ASC
        """
    )
    fun observeActivePrimaryBySubtree(nodePath: String): Flow<List<ExerciseWithMuscles>>

    @Query(
        """
        SELECT COUNT(*) FROM exercise
        WHERE isArchived = 0 AND LOWER(TRIM(name)) = LOWER(TRIM(:name)) AND id != :excludeId
        """
    )
    suspend fun countActiveByName(name: String, excludeId: Long = -1L): Int

    @Query("SELECT COUNT(*) FROM session_exercise WHERE exerciseId = :exerciseId")
    suspend fun countHistoryEntries(exerciseId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSecondaryMuscles(refs: List<ExerciseSecondaryMuscleEntity>)

    @Query("DELETE FROM exercise_secondary_muscle WHERE exerciseId = :exerciseId")
    suspend fun deleteSecondaryMusclesForExercise(exerciseId: Long)

    @Query("UPDATE exercise SET isArchived = 1 WHERE id = :exerciseId")
    suspend fun archiveExercise(exerciseId: Long)

    @Query("DELETE FROM exercise WHERE id = :exerciseId")
    suspend fun deleteExerciseById(exerciseId: Long)

    @Query("SELECT COUNT(*) FROM exercise")
    suspend fun countAll(): Int

    @Transaction
    suspend fun saveExercise(
        exercise: ExerciseEntity,
        secondaryMuscleIds: List<Long>
    ): Long {
        val id = if (exercise.id == 0L) {
            insertExercise(exercise)
        } else {
            updateExercise(exercise)
            deleteSecondaryMusclesForExercise(exercise.id)
            exercise.id
        }
        val refs = secondaryMuscleIds
            .distinct()
            .filter { it != exercise.primaryMuscleId }
            .map { ExerciseSecondaryMuscleEntity(exerciseId = id, muscleId = it) }
        if (refs.isNotEmpty()) {
            insertSecondaryMuscles(refs)
        }
        return id
    }
}
