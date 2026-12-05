package com.musclelog.app.data.repository

import com.musclelog.app.data.local.dao.ExerciseDao
import com.musclelog.app.data.local.dao.MuscleDao
import com.musclelog.app.data.local.entity.ExerciseEntity
import com.musclelog.app.domain.model.Exercise
import com.musclelog.app.domain.util.WorkoutCalculations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExerciseRepository @Inject constructor(
    private val exerciseDao: ExerciseDao,
    private val muscleDao: MuscleDao
) {
    fun observeActiveExercises(): Flow<List<Exercise>> =
        exerciseDao.observeActiveExercises().map { list -> list.map { it.toDomain() } }

    fun observeActiveBySubtree(nodePath: String): Flow<List<Exercise>> =
        exerciseDao.observeActiveBySubtree(nodePath).map { list -> list.map { it.toDomain() } }

    fun observeActivePrimaryBySubtree(nodePath: String): Flow<List<Exercise>> =
        exerciseDao.observeActivePrimaryBySubtree(nodePath).map { list -> list.map { it.toDomain() } }

    fun observeExerciseById(exerciseId: Long): Flow<Exercise?> =
        exerciseDao.observeExerciseById(exerciseId).map { it?.toDomain() }

    suspend fun getExerciseById(exerciseId: Long): Exercise? =
        exerciseDao.getExerciseById(exerciseId)?.toDomain()

    suspend fun getHistoryCount(exerciseId: Long): Int =
        exerciseDao.countHistoryEntries(exerciseId)

    /**
     * Saves an exercise tagged to ANY muscle node (group, muscle, or sub-part).
     */
    suspend fun saveExercise(
        id: Long = 0L,
        name: String,
        primaryMuscleId: Long,
        secondaryMuscleIds: List<Long>,
        equipment: String?,
        notes: String?
    ): Result<Long> {
        val trimmedName = name.trim()
        val nameError = WorkoutCalculations.validateExerciseNameError(trimmedName)
        if (nameError != null) {
            return Result.failure(IllegalArgumentException(nameError))
        }

        val duplicateCount = exerciseDao.countActiveByName(trimmedName, excludeId = if (id == 0L) -1L else id)
        if (duplicateCount > 0) {
            return Result.failure(IllegalArgumentException("An exercise named \"$trimmedName\" already exists"))
        }

        muscleDao.getMuscleById(primaryMuscleId)
            ?: return Result.failure(IllegalArgumentException("Selected primary muscle not found"))

        val existing = if (id != 0L) exerciseDao.getExerciseById(id)?.exercise else null
        val entity = ExerciseEntity(
            id = id,
            name = trimmedName,
            primaryMuscleId = primaryMuscleId,
            equipment = equipment?.trim()?.takeIf { it.isNotEmpty() },
            notes = notes?.trim()?.takeIf { it.isNotEmpty() },
            isArchived = existing?.isArchived ?: false,
            isSeeded = existing?.isSeeded ?: false,
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )

        val validSecondaryIds = secondaryMuscleIds
            .distinct()
            .filter { it != primaryMuscleId }

        val savedId = exerciseDao.saveExercise(entity, validSecondaryIds)
        return Result.success(savedId)
    }

    suspend fun archiveExercise(exerciseId: Long) {
        exerciseDao.archiveExercise(exerciseId)
    }

    suspend fun deleteExerciseWithHistory(exerciseId: Long) {
        exerciseDao.deleteExerciseById(exerciseId)
    }
}
