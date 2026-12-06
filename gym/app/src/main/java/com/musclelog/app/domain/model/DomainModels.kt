package com.musclelog.app.domain.model

import kotlin.math.roundToInt

enum class WeightUnit(val label: String) {
    KG("kg"),
    LB("lb");

    fun fromKg(kg: Double): Double = when (this) {
        KG -> kg
        LB -> kg * KG_TO_LB
    }

    fun toKg(displayValue: Double): Double = when (this) {
        KG -> displayValue
        LB -> displayValue / KG_TO_LB
    }

    fun stepDisplayValue(): Double = when (this) {
        KG -> 2.5
        LB -> 5.0
    }

    fun fineStepDisplayValue(): Double = when (this) {
        KG -> 0.5
        LB -> 1.0
    }

    fun formatValue(kg: Double): String {
        val converted = (fromKg(kg) * 10.0).roundToInt() / 10.0
        return if (converted % 1.0 == 0.0) {
            converted.toInt().toString()
        } else {
            converted.toString()
        }
    }

    fun formatWithUnit(kg: Double): String = "${formatValue(kg)} $label"

    companion object {
        const val KG_TO_LB = 2.20462262185
    }
}

enum class AppThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

data class AppSettings(
    val weightUnit: WeightUnit = WeightUnit.KG,
    val restTimerSeconds: Int = 90,
    val theme: AppThemeMode = AppThemeMode.DARK,
    val keepScreenAwake: Boolean = true,
    /** Tint muscles trained in the last 48h green on the Body screen. */
    val showRecentlyTrained: Boolean = false
)

data class Muscle(
    val id: Long,
    val code: String,
    val name: String,
    val parentId: Long?,
    val sortOrder: Int,
    val depth: Int = 0,
    val path: String = ""
) {
    val isGroup: Boolean get() = parentId == null
}

data class MuscleStatus(
    val muscle: Muscle,
    val lastTrainedDate: String?,
    val daysSinceLastTrained: Int?,
    val trainedWithin48h: Boolean,
    val exerciseCount: Int = 0,
    val sessionCount: Int = 0,
    val workingSetCount: Int = 0,
    val totalReps: Int = 0,
    val totalVolumeKg: Double = 0.0
)

data class Exercise(
    val id: Long,
    val name: String,
    val primaryMuscle: Muscle,
    val secondaryMuscles: List<Muscle>,
    val equipment: String?,
    val notes: String?,
    val isArchived: Boolean,
    val isSeeded: Boolean,
    val createdAt: Long
)

data class SetEntry(
    val id: Long,
    val sessionExerciseId: Long,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double,
    val isWarmup: Boolean,
    val completedAt: Long
)

data class SessionExercise(
    val id: Long,
    val sessionId: Long,
    val exercise: Exercise,
    val orderIndex: Int,
    val notes: String?,
    val sets: List<SetEntry>
)

data class WorkoutSession(
    val id: Long,
    val date: String,
    val startedAt: Long,
    val endedAt: Long?,
    val notes: String?,
    val exercises: List<SessionExercise>
) {
    val isOpen: Boolean get() = endedAt == null
}

data class ExerciseListItem(
    val exercise: Exercise,
    val lastPerformedDate: String?,
    val lastBestSet: SetEntry?
)

data class MuscleSessionHistoryItem(
    val sessionId: Long,
    val date: String,
    val startedAt: Long,
    val endedAt: Long?,
    val isPrimary: Boolean,
    val exerciseNames: List<String>,
    val workingSetCount: Int,
    val totalVolumeKg: Double
)

data class ExerciseSessionHistoryItem(
    val sessionId: Long,
    val date: String,
    val startedAt: Long,
    val notes: String?,
    val sets: List<SetEntry>,
    val totalVolumeKg: Double,
    val maxWeightKg: Double,
    val estimated1RmKg: Double,
    val hasWeightPr: Boolean = false,
    val hasVolumePr: Boolean = false
)

data class ExerciseProgressPoint(
    val date: String,
    val maxWeightKg: Double,
    val estimated1RmKg: Double,
    val totalVolumeKg: Double
)

data class ExercisePRs(
    val heaviestWeightKg: Double?,
    val heaviestWeightReps: Int?,
    val heaviestWeightDate: String?,
    val bestSessionVolumeKg: Double?,
    val bestSessionVolumeDate: String?
)

data class WorkoutFinishSummary(
    val sessionId: Long,
    val date: String,
    val durationMillis: Long,
    val exerciseCount: Int,
    val workingSetCount: Int,
    val totalVolumeKg: Double,
    val prsAchieved: List<String>
)

enum class ProgressRange(val label: String, val days: Long?) {
    ONE_MONTH("1M", 30),
    THREE_MONTHS("3M", 90),
    ONE_YEAR("1Y", 365),
    ALL("All", null)
}
