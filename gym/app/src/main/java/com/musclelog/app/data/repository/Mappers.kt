package com.musclelog.app.data.repository

import com.musclelog.app.data.local.entity.MuscleEntity
import com.musclelog.app.data.local.entity.SetEntryEntity
import com.musclelog.app.data.local.relation.ExerciseWithMuscles
import com.musclelog.app.data.local.relation.MuscleSessionTuple
import com.musclelog.app.data.local.relation.SessionExerciseWithDetails
import com.musclelog.app.data.local.relation.WorkoutSessionWithDetails
import com.musclelog.app.domain.model.Exercise
import com.musclelog.app.domain.model.Muscle
import com.musclelog.app.domain.model.MuscleSessionHistoryItem
import com.musclelog.app.domain.model.SessionExercise
import com.musclelog.app.domain.model.SetEntry
import com.musclelog.app.domain.model.WorkoutSession

fun MuscleEntity.toDomain(): Muscle = Muscle(
    id = id,
    code = code,
    name = name,
    parentId = parentId,
    sortOrder = sortOrder,
    depth = depth,
    path = path
)

fun ExerciseWithMuscles.toDomain(): Exercise = Exercise(
    id = exercise.id,
    name = exercise.name,
    primaryMuscle = primaryMuscle.toDomain(),
    secondaryMuscles = secondaryMuscles.map { it.toDomain() }.sortedBy { it.sortOrder },
    equipment = exercise.equipment,
    notes = exercise.notes,
    isArchived = exercise.isArchived,
    isSeeded = exercise.isSeeded,
    createdAt = exercise.createdAt
)

fun SetEntryEntity.toDomain(): SetEntry = SetEntry(
    id = id,
    sessionExerciseId = sessionExerciseId,
    setNumber = setNumber,
    reps = reps,
    weightKg = weightKg,
    isWarmup = isWarmup,
    completedAt = completedAt
)

fun SessionExerciseWithDetails.toDomain(): SessionExercise = SessionExercise(
    id = sessionExercise.id,
    sessionId = sessionExercise.sessionId,
    exercise = exercise.toDomain(),
    orderIndex = sessionExercise.orderIndex,
    notes = sessionExercise.notes,
    sets = sets.sortedWith(compareBy<SetEntryEntity> { it.setNumber }.thenBy { it.id })
        .map { it.toDomain() }
)

fun WorkoutSessionWithDetails.toDomain(): WorkoutSession = WorkoutSession(
    id = session.id,
    date = session.date,
    startedAt = session.startedAt,
    endedAt = session.endedAt,
    notes = session.notes,
    exercises = exercises.sortedBy { it.sessionExercise.orderIndex }
        .map { it.toDomain() }
)

fun MuscleSessionTuple.toDomain(): MuscleSessionHistoryItem = MuscleSessionHistoryItem(
    sessionId = sessionId,
    date = date,
    startedAt = startedAt,
    endedAt = endedAt,
    isPrimary = isPrimary,
    exerciseNames = exerciseNames
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() },
    workingSetCount = workingSetCount,
    totalVolumeKg = totalVolumeKg
)
