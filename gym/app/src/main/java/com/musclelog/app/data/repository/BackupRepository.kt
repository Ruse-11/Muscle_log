package com.musclelog.app.data.repository

import androidx.room.withTransaction
import com.musclelog.app.BuildConfig
import com.musclelog.app.data.local.GymDatabase
import com.musclelog.app.data.local.dao.ExerciseDao
import com.musclelog.app.data.local.dao.MuscleDao
import com.musclelog.app.data.local.dao.WorkoutDao
import com.musclelog.app.data.local.entity.ExerciseEntity
import com.musclelog.app.data.local.entity.SessionExerciseEntity
import com.musclelog.app.data.local.entity.SetEntryEntity
import com.musclelog.app.data.local.entity.WorkoutSessionEntity
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.domain.model.AppSettings
import com.musclelog.app.domain.model.AppThemeMode
import com.musclelog.app.domain.model.WeightUnit
import com.musclelog.app.domain.util.WorkoutCalculations
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAt: Long,
    val appVersion: String = BuildConfig.VERSION_NAME,
    val settings: BackupSettings,
    val exercises: List<BackupExercise>,
    val sessions: List<BackupSession>
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}

@Serializable
data class BackupSettings(
    val weightUnit: String,
    val restTimerSeconds: Int,
    val theme: String,
    val keepScreenAwake: Boolean = true
)

@Serializable
data class BackupExercise(
    val originalId: Long,
    val name: String,
    val primaryMuscleCode: String,
    val primaryMusclePath: String? = null,
    val primaryMuscleName: String? = null,
    val secondaryMuscleCodes: List<String> = emptyList(),
    val equipment: String? = null,
    val notes: String? = null,
    val isArchived: Boolean = false,
    val isSeeded: Boolean = false,
    val createdAt: Long
)

@Serializable
data class BackupSession(
    val date: String,
    val startedAt: Long,
    val endedAt: Long? = null,
    val notes: String? = null,
    val exercises: List<BackupSessionExercise> = emptyList()
)

@Serializable
data class BackupSessionExercise(
    val exerciseOriginalId: Long,
    val exerciseName: String,
    val orderIndex: Int,
    val notes: String? = null,
    val sets: List<BackupSet> = emptyList()
)

@Serializable
data class BackupSet(
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double,
    val isWarmup: Boolean = false,
    val completedAt: Long
)

data class BackupImportSummary(
    val exerciseCount: Int,
    val sessionCount: Int,
    val setCount: Int
)

@Singleton
class BackupRepository @Inject constructor(
    private val database: GymDatabase,
    private val muscleDao: MuscleDao,
    private val exerciseDao: ExerciseDao,
    private val workoutDao: WorkoutDao,
    private val settingsRepository: SettingsRepository
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportToJson(): String {
        val currentSettings: AppSettings = settingsRepository.settings.first()
        val exercises = exerciseDao.getAllExercisesWithMuscles()
        val sessions = workoutDao.getAllSessionsAscending()

        val payload = BackupPayload(
            schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION,
            exportedAt = System.currentTimeMillis(),
            appVersion = BuildConfig.VERSION_NAME,
            settings = BackupSettings(
                weightUnit = currentSettings.weightUnit.name,
                restTimerSeconds = currentSettings.restTimerSeconds,
                theme = currentSettings.theme.name,
                keepScreenAwake = currentSettings.keepScreenAwake
            ),
            exercises = exercises.map { ex ->
                BackupExercise(
                    originalId = ex.exercise.id,
                    name = ex.exercise.name,
                    primaryMuscleCode = ex.primaryMuscle.code,
                    primaryMusclePath = ex.primaryMuscle.path,
                    primaryMuscleName = ex.primaryMuscle.name,
                    secondaryMuscleCodes = ex.secondaryMuscles.map { it.code },
                    equipment = ex.exercise.equipment,
                    notes = ex.exercise.notes,
                    isArchived = ex.exercise.isArchived,
                    isSeeded = ex.exercise.isSeeded,
                    createdAt = ex.exercise.createdAt
                )
            },
            sessions = sessions.map { s ->
                BackupSession(
                    date = s.session.date,
                    startedAt = s.session.startedAt,
                    endedAt = s.session.endedAt,
                    notes = s.session.notes,
                    exercises = s.exercises
                        .sortedBy { it.sessionExercise.orderIndex }
                        .map { se ->
                            BackupSessionExercise(
                                exerciseOriginalId = se.exercise.exercise.id,
                                exerciseName = se.exercise.exercise.name,
                                orderIndex = se.sessionExercise.orderIndex,
                                notes = se.sessionExercise.notes,
                                sets = se.sets
                                    .sortedWith(compareBy<SetEntryEntity> { it.setNumber }.thenBy { it.id })
                                    .map { st ->
                                        BackupSet(
                                            setNumber = st.setNumber,
                                            reps = st.reps,
                                            weightKg = st.weightKg,
                                            isWarmup = st.isWarmup,
                                            completedAt = st.completedAt
                                        )
                                    }
                            )
                        }
                )
            }
        )
        return json.encodeToString(payload)
    }

    suspend fun importFromJson(rawJson: String): Result<BackupImportSummary> = runCatching {
        val payload = json.decodeFromString<BackupPayload>(rawJson)
        if (payload.schemaVersion > BackupPayload.CURRENT_SCHEMA_VERSION) {
            throw IllegalArgumentException(
                "Backup schema version ${payload.schemaVersion} is newer than this app supports."
            )
        }

        val musclesByCode = muscleDao.getAllMuscles().associateBy { it.code }
        if (musclesByCode.isEmpty()) {
            throw IllegalStateException("Muscle taxonomy is not initialized.")
        }

        var importedExercises = 0
        var importedSessions = 0
        var importedSets = 0

        database.withTransaction {
            // Clear sessions first (cascades to session_exercise and set_entry), then exercises
            workoutDao.clearAllWorkoutData()
            val existingExercises = exerciseDao.getAllExercisesWithMuscles()
            existingExercises.forEach { exerciseDao.deleteExerciseById(it.exercise.id) }

            val originalIdToNewId = mutableMapOf<Long, Long>()
            val nameToNewId = mutableMapOf<String, Long>()

            for (ex in payload.exercises) {
                val primaryMuscle = resolveMuscleWithFallback(ex.primaryMuscleCode, musclesByCode)
                    ?: throw IllegalArgumentException("Unknown muscle code: ${ex.primaryMuscleCode}")
                val secondaryIds = ex.secondaryMuscleCodes.mapNotNull { code ->
                    resolveMuscleWithFallback(code, musclesByCode)?.id
                }

                val newId = exerciseDao.saveExercise(
                    exercise = ExerciseEntity(
                        id = 0L,
                        name = ex.name,
                        primaryMuscleId = primaryMuscle.id,
                        equipment = ex.equipment,
                        notes = ex.notes,
                        isArchived = ex.isArchived,
                        isSeeded = ex.isSeeded,
                        createdAt = ex.createdAt
                    ),
                    secondaryMuscleIds = secondaryIds
                )
                originalIdToNewId[ex.originalId] = newId
                nameToNewId[ex.name.trim().lowercase()] = newId
                importedExercises++
            }

            for (s in payload.sessions) {
                val newSessionId = workoutDao.insertSession(
                    WorkoutSessionEntity(
                        date = s.date,
                        startedAt = s.startedAt,
                        endedAt = s.endedAt,
                        notes = s.notes
                    )
                )
                importedSessions++

                for (se in s.exercises.sortedBy { it.orderIndex }) {
                    val targetExerciseId = originalIdToNewId[se.exerciseOriginalId]
                        ?: nameToNewId[se.exerciseName.trim().lowercase()]
                        ?: continue

                    val newSeId = workoutDao.insertSessionExercise(
                        SessionExerciseEntity(
                            sessionId = newSessionId,
                            exerciseId = targetExerciseId,
                            orderIndex = se.orderIndex,
                            notes = se.notes
                        )
                    )
                    se.sets.sortedBy { it.setNumber }.forEachIndexed { index, st ->
                        workoutDao.insertSet(
                            SetEntryEntity(
                                sessionExerciseId = newSeId,
                                setNumber = index + 1,
                                reps = st.reps.coerceIn(WorkoutCalculations.MIN_REPS, WorkoutCalculations.MAX_REPS),
                                weightKg = st.weightKg.coerceIn(WorkoutCalculations.MIN_WEIGHT_KG, WorkoutCalculations.MAX_WEIGHT_KG),
                                isWarmup = st.isWarmup,
                                completedAt = st.completedAt
                            )
                        )
                        importedSets++
                    }
                }
            }
        }

        // Restore settings after DB transaction commits
        runCatching { WeightUnit.valueOf(payload.settings.weightUnit) }.getOrNull()?.let {
            settingsRepository.setWeightUnit(it)
        }
        settingsRepository.setRestTimerSeconds(payload.settings.restTimerSeconds)
        runCatching { AppThemeMode.valueOf(payload.settings.theme) }.getOrNull()?.let {
            settingsRepository.setTheme(it)
        }
        settingsRepository.setKeepScreenAwake(payload.settings.keepScreenAwake)

        BackupImportSummary(
            exerciseCount = importedExercises,
            sessionCount = importedSessions,
            setCount = importedSets
        )
    }

    suspend fun exportToCsv(): String {
        val unit = settingsRepository.settings.first().weightUnit
        val sessions = workoutDao.getAllSessionsAscending()
        val sb = StringBuilder()
        sb.appendLine("date,session_id,exercise,primary_muscle,equipment,set_number,reps,weight_kg,display_weight,unit,is_warmup,volume_kg,session_notes")
        for (s in sessions) {
            for (se in s.exercises.sortedBy { it.sessionExercise.orderIndex }) {
                for (st in se.sets.sortedWith(compareBy<SetEntryEntity> { it.setNumber }.thenBy { it.id })) {
                    val volume = if (st.isWarmup) 0.0 else st.reps * st.weightKg
                    val displayWeight = unit.formatValue(st.weightKg)
                    sb.append(csvCell(s.session.date)).append(',')
                        .append(s.session.id).append(',')
                        .append(csvCell(se.exercise.exercise.name)).append(',')
                        .append(csvCell(se.exercise.primaryMuscle.name)).append(',')
                        .append(csvCell(se.exercise.exercise.equipment.orEmpty())).append(',')
                        .append(st.setNumber).append(',')
                        .append(st.reps).append(',')
                        .append(st.weightKg).append(',')
                        .append(displayWeight).append(',')
                        .append(unit.label).append(',')
                        .append(st.isWarmup).append(',')
                        .append(volume).append(',')
                        .append(csvCell(s.session.notes.orEmpty()))
                        .appendLine()
                }
            }
        }
        return sb.toString()
    }

    private fun resolveMuscleWithFallback(
        code: String,
        musclesByCode: Map<String, com.musclelog.app.data.local.entity.MuscleEntity>
    ): com.musclelog.app.data.local.entity.MuscleEntity? {
        val normalized = if (code == "ARMS") "BICEPS" else code
        musclesByCode[normalized]?.let { return it }
        var candidate = normalized
        while (candidate.contains('_')) {
            candidate = candidate.substringBeforeLast('_')
            musclesByCode[candidate]?.let { return it }
        }
        return null
    }

    private fun csvCell(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return if (escaped.contains(',') || escaped.contains('"') || escaped.contains('\n')) {
            "\"$escaped\""
        } else {
            escaped
        }
    }
}
