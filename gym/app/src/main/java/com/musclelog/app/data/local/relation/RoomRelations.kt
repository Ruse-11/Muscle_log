package com.musclelog.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.musclelog.app.data.local.entity.ExerciseEntity
import com.musclelog.app.data.local.entity.ExerciseSecondaryMuscleEntity
import com.musclelog.app.data.local.entity.MuscleEntity
import com.musclelog.app.data.local.entity.SessionExerciseEntity
import com.musclelog.app.data.local.entity.SetEntryEntity
import com.musclelog.app.data.local.entity.WorkoutSessionEntity

data class ExerciseWithMuscles(
    @Embedded val exercise: ExerciseEntity,
    @Relation(
        parentColumn = "primaryMuscleId",
        entityColumn = "id"
    )
    val primaryMuscle: MuscleEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = ExerciseSecondaryMuscleEntity::class,
            parentColumn = "exerciseId",
            entityColumn = "muscleId"
        )
    )
    val secondaryMuscles: List<MuscleEntity>
)

data class SessionExerciseWithDetails(
    @Embedded val sessionExercise: SessionExerciseEntity,
    @Relation(
        entity = ExerciseEntity::class,
        parentColumn = "exerciseId",
        entityColumn = "id"
    )
    val exercise: ExerciseWithMuscles,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionExerciseId"
    )
    val sets: List<SetEntryEntity>
)

data class WorkoutSessionWithDetails(
    @Embedded val session: WorkoutSessionEntity,
    @Relation(
        entity = SessionExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val exercises: List<SessionExerciseWithDetails>
)

data class NodeSubtreeStatsTuple(
    val muscleId: Long,
    val exerciseCount: Int,
    val sessionCount: Int,
    val lastTrainedDate: String?,
    val workingSetCount: Int,
    val totalReps: Int,
    val totalVolumeKg: Double
)

data class MuscleSessionTuple(
    val sessionId: Long,
    val date: String,
    val startedAt: Long,
    val endedAt: Long?,
    val isPrimary: Boolean,
    val exerciseNames: String,
    val workingSetCount: Int,
    val totalVolumeKg: Double
)
