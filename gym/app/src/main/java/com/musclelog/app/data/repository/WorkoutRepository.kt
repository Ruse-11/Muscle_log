package com.musclelog.app.data.repository

import com.musclelog.app.data.local.dao.WorkoutDao
import com.musclelog.app.data.local.entity.SetEntryEntity
import com.musclelog.app.domain.model.ExercisePRs
import com.musclelog.app.domain.model.ExerciseProgressPoint
import com.musclelog.app.domain.model.ExerciseSessionHistoryItem
import com.musclelog.app.domain.model.SessionExercise
import com.musclelog.app.domain.model.SetEntry
import com.musclelog.app.domain.model.WorkoutFinishSummary
import com.musclelog.app.domain.model.WorkoutSession
import com.musclelog.app.domain.util.WorkoutCalculations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutRepository @Inject constructor(
    private val workoutDao: WorkoutDao
) {
    fun observeOpenSession(): Flow<WorkoutSession?> =
        workoutDao.observeOpenSession().map { it?.toDomain() }

    fun observeSessionById(sessionId: Long): Flow<WorkoutSession?> =
        workoutDao.observeSessionById(sessionId).map { it?.toDomain() }

    fun observeAllSessions(): Flow<List<WorkoutSession>> =
        workoutDao.observeAllSessions().map { list -> list.map { it.toDomain() } }

    suspend fun autoCloseStaleOpenSessions(today: LocalDate = LocalDate.now()) {
        workoutDao.autoCloseStaleOpenSessions(today.toString())
    }

    suspend fun startOrGetTodaySession(
        today: LocalDate = LocalDate.now(),
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        return workoutDao.getOrCreateOpenSession(today.toString(), nowMillis)
    }

    suspend fun addExerciseToTodaySession(
        exerciseId: Long,
        today: LocalDate = LocalDate.now(),
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val sessionId = workoutDao.getOrCreateOpenSession(today.toString(), nowMillis)
        return workoutDao.getOrAddSessionExercise(sessionId, exerciseId)
    }

    suspend fun addSet(
        sessionExerciseId: Long,
        reps: Int,
        weightKg: Double,
        isWarmup: Boolean = false,
        nowMillis: Long = System.currentTimeMillis()
    ): Result<Long> {
        if (!WorkoutCalculations.isValidReps(reps)) {
            return Result.failure(IllegalArgumentException("Reps must be between 0 and 999"))
        }
        if (!WorkoutCalculations.isValidWeightKg(weightKg)) {
            return Result.failure(IllegalArgumentException("Weight must be between 0 and 1000 kg"))
        }
        val id = workoutDao.addSet(sessionExerciseId, reps, weightKg, isWarmup, nowMillis)
        return Result.success(id)
    }

    suspend fun updateSet(
        set: SetEntry,
        reps: Int,
        weightKg: Double,
        isWarmup: Boolean
    ): Result<Unit> {
        if (!WorkoutCalculations.isValidReps(reps)) {
            return Result.failure(IllegalArgumentException("Reps must be between 0 and 999"))
        }
        if (!WorkoutCalculations.isValidWeightKg(weightKg)) {
            return Result.failure(IllegalArgumentException("Weight must be between 0 and 1000 kg"))
        }
        workoutDao.updateSet(
            SetEntryEntity(
                id = set.id,
                sessionExerciseId = set.sessionExerciseId,
                setNumber = set.setNumber,
                reps = reps,
                weightKg = weightKg,
                isWarmup = isWarmup,
                completedAt = set.completedAt
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteSet(setId: Long): SetEntryEntity? =
        workoutDao.deleteSetAndRenumber(setId)

    suspend fun restoreSet(deleted: SetEntryEntity): Long =
        workoutDao.restoreSet(deleted)

    suspend fun removeSessionExercise(sessionExerciseId: Long) {
        workoutDao.deleteSessionExercise(sessionExerciseId)
    }

    suspend fun updateSessionExerciseNotes(sessionExerciseId: Long, notes: String?) {
        workoutDao.updateSessionExerciseNotes(
            sessionExerciseId,
            notes?.trim()?.takeIf { it.isNotEmpty() }
        )
    }

    suspend fun finishSession(
        sessionId: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): WorkoutFinishSummary? {
        val current = workoutDao.getSessionById(sessionId)?.toDomain() ?: return null
        val closedAt = maxOf(nowMillis, current.startedAt)
        workoutDao.closeSession(sessionId, closedAt)

        // Compare session performance against all earlier sessions for PR badges
        val allSessions = workoutDao.getAllSessionsAscending().map { it.toDomain() }
        val earlierSessions = allSessions.filter {
            it.id != sessionId && (it.date < current.date || (it.date == current.date && it.startedAt < current.startedAt))
        }

        val prsAchieved = mutableListOf<String>()
        for (se in current.exercises) {
            val working = se.sets.filter { !it.isWarmup && it.reps >= 1 }
            if (working.isEmpty()) continue
            val currentMaxWeight = working.maxOfOrNull { it.weightKg } ?: 0.0
            val currentVolume = WorkoutCalculations.calculateVolumeKg(se.sets)

            val priorExercises = earlierSessions.flatMap { it.exercises }
                .filter { it.exercise.id == se.exercise.id }

            val priorMaxWeight = priorExercises.flatMap { it.sets }
                .filter { !it.isWarmup && it.reps >= 1 }
                .maxOfOrNull { it.weightKg } ?: 0.0
            val priorMaxVolume = priorExercises.maxOfOrNull {
                WorkoutCalculations.calculateVolumeKg(it.sets)
            } ?: 0.0

            if (currentMaxWeight > 0.0 && currentMaxWeight > priorMaxWeight) {
                prsAchieved += "${se.exercise.name}: New weight PR"
            } else if (currentVolume > 0.0 && currentVolume > priorMaxVolume && priorExercises.isNotEmpty()) {
                prsAchieved += "${se.exercise.name}: New volume PR"
            }
        }

        val totalWorkingSets = current.exercises.sumOf { ex -> ex.sets.count { !it.isWarmup } }
        val totalVolume = current.exercises.sumOf { ex -> WorkoutCalculations.calculateVolumeKg(ex.sets) }

        return WorkoutFinishSummary(
            sessionId = current.id,
            date = current.date,
            durationMillis = closedAt - current.startedAt,
            exerciseCount = current.exercises.size,
            workingSetCount = totalWorkingSets,
            totalVolumeKg = totalVolume,
            prsAchieved = prsAchieved
        )
    }

    suspend fun copySessionToToday(
        sourceSessionId: Long,
        today: LocalDate = LocalDate.now(),
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        return workoutDao.copySessionToToday(sourceSessionId, today.toString(), nowMillis)
    }

    suspend fun deleteSession(sessionId: Long) {
        workoutDao.deleteSession(sessionId)
    }

    fun observeExerciseHistory(exerciseId: Long): Flow<List<ExerciseSessionHistoryItem>> {
        return workoutDao.observeSessionsForExercise(exerciseId).map { sessions ->
            val items = sessions.mapNotNull { sessionDetails ->
                val domainSession = sessionDetails.toDomain()
                val matchingSe = domainSession.exercises.firstOrNull { it.exercise.id == exerciseId }
                    ?: return@mapNotNull null
                val working = matchingSe.sets.filter { !it.isWarmup && it.reps >= 1 }
                val maxWeight = working.maxOfOrNull { it.weightKg } ?: 0.0
                val max1Rm = working.maxOfOrNull {
                    WorkoutCalculations.calculateEstimated1RmKg(it.weightKg, it.reps)
                } ?: 0.0
                val volume = WorkoutCalculations.calculateVolumeKg(matchingSe.sets)
                ExerciseSessionHistoryItem(
                    sessionId = domainSession.id,
                    date = domainSession.date,
                    startedAt = domainSession.startedAt,
                    notes = matchingSe.notes,
                    sets = matchingSe.sets,
                    totalVolumeKg = volume,
                    maxWeightKg = maxWeight,
                    estimated1RmKg = max1Rm
                )
            }
            val prs = WorkoutCalculations.computePRs(items)
            items.map { item ->
                item.copy(
                    hasWeightPr = prs.heaviestWeightDate == item.date &&
                        prs.heaviestWeightKg != null &&
                        item.maxWeightKg == prs.heaviestWeightKg,
                    hasVolumePr = prs.bestSessionVolumeDate == item.date &&
                        prs.bestSessionVolumeKg != null &&
                        item.totalVolumeKg == prs.bestSessionVolumeKg
                )
            }
        }
    }

    fun observePreviousPerformance(
        exerciseId: Long,
        currentSessionId: Long?,
        currentSessionDate: String?,
        currentSessionStartedAt: Long?
    ): Flow<SessionExercise?> {
        val flow = if (currentSessionId != null && currentSessionDate != null && currentSessionStartedAt != null) {
            workoutDao.observePreviousSessionExercise(
                exerciseId = exerciseId,
                excludeSessionId = currentSessionId,
                beforeDate = currentSessionDate,
                beforeStartedAt = currentSessionStartedAt
            )
        } else {
            workoutDao.observeLatestSessionExercise(exerciseId)
        }
        return flow.map { it?.toDomain() }
    }

    fun computePRs(history: List<ExerciseSessionHistoryItem>): ExercisePRs =
        WorkoutCalculations.computePRs(history)

    fun toProgressPoints(history: List<ExerciseSessionHistoryItem>): List<ExerciseProgressPoint> =
        WorkoutCalculations.toProgressPoints(history)
}
