package com.musclelog.app.domain.util

import com.musclelog.app.domain.model.ExercisePRs
import com.musclelog.app.domain.model.ExerciseProgressPoint
import com.musclelog.app.domain.model.ExerciseSessionHistoryItem
import com.musclelog.app.domain.model.SetEntry
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object WorkoutCalculations {

    const val MIN_REPS = 0
    const val MAX_REPS = 999
    const val MIN_WEIGHT_KG = 0.0
    const val MAX_WEIGHT_KG = 1000.0
    const val MAX_EXERCISE_NAME_LENGTH = 60

    fun calculateVolumeKg(sets: List<SetEntry>): Double =
        sets.filter { !it.isWarmup }
            .sumOf { it.reps * it.weightKg }

    fun calculateEstimated1RmKg(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        return weightKg * (1.0 + reps.toDouble() / 30.0)
    }

    fun bestWorkingSet(sets: List<SetEntry>): SetEntry? {
        val working = sets.filter { !it.isWarmup && it.reps > 0 }
        if (working.isEmpty()) return null
        return working.maxWithOrNull(
            compareBy<SetEntry> { it.weightKg }
                .thenBy { it.reps }
                .thenBy { it.reps * it.weightKg }
        )
    }

    fun computePRs(sessions: List<ExerciseSessionHistoryItem>): ExercisePRs {
        var heaviestWeight: Double? = null
        var heaviestReps: Int? = null
        var heaviestDate: String? = null
        var bestVolume: Double? = null
        var bestVolumeDate: String? = null

        // Process chronologically so ties keep earliest achieved date or latest cleanly
        for (session in sessions.sortedBy { it.date }) {
            val workingSets = session.sets.filter { !it.isWarmup && it.reps >= 1 }
            val sessionMaxSet = workingSets.maxWithOrNull(
                compareBy<SetEntry> { it.weightKg }.thenBy { it.reps }
            )
            if (sessionMaxSet != null && sessionMaxSet.weightKg > 0.0) {
                if (heaviestWeight == null || sessionMaxSet.weightKg > heaviestWeight) {
                    heaviestWeight = sessionMaxSet.weightKg
                    heaviestReps = sessionMaxSet.reps
                    heaviestDate = session.date
                }
            }

            val volume = calculateVolumeKg(session.sets)
            if (volume > 0.0 && (bestVolume == null || volume > bestVolume)) {
                bestVolume = volume
                bestVolumeDate = session.date
            }
        }

        return ExercisePRs(
            heaviestWeightKg = heaviestWeight,
            heaviestWeightReps = heaviestReps,
            heaviestWeightDate = heaviestDate,
            bestSessionVolumeKg = bestVolume,
            bestSessionVolumeDate = bestVolumeDate
        )
    }

    fun toProgressPoints(sessions: List<ExerciseSessionHistoryItem>): List<ExerciseProgressPoint> {
        return sessions
            .sortedWith(compareBy<ExerciseSessionHistoryItem> { it.date }.thenBy { it.startedAt })
            .groupBy { it.date }
            .map { (date, daySessions) ->
                val allSets = daySessions.flatMap { it.sets }
                val working = allSets.filter { !it.isWarmup && it.reps >= 1 }
                val maxWeight = working.maxOfOrNull { it.weightKg } ?: 0.0
                val max1Rm = working.maxOfOrNull { calculateEstimated1RmKg(it.weightKg, it.reps) } ?: 0.0
                val totalVol = calculateVolumeKg(allSets)
                ExerciseProgressPoint(
                    date = date,
                    maxWeightKg = maxWeight,
                    estimated1RmKg = max1Rm,
                    totalVolumeKg = totalVol
                )
            }
    }

    fun isValidReps(reps: Int): Boolean = reps in MIN_REPS..MAX_REPS

    fun isValidWeightKg(weightKg: Double): Boolean =
        !weightKg.isNaN() && !weightKg.isInfinite() && weightKg in MIN_WEIGHT_KG..MAX_WEIGHT_KG

    fun validateExerciseNameError(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Exercise name is required"
            trimmed.length > MAX_EXERCISE_NAME_LENGTH -> "Name must be $MAX_EXERCISE_NAME_LENGTH characters or less"
            else -> null
        }
    }

    fun daysBetween(fromIsoDate: String, toIsoDate: String): Int? = runCatching {
        val from = LocalDate.parse(fromIsoDate)
        val to = LocalDate.parse(toIsoDate)
        ChronoUnit.DAYS.between(from, to).toInt().coerceAtLeast(0)
    }.getOrNull()

    fun formatDuration(millis: Long): String {
        val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        return if (hours > 0) "${hours}h ${minutes}m" else "${minutes.coerceAtLeast(1)}m"
    }
}
