package com.musclelog.app.ui.exercise

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musclelog.app.data.local.entity.SetEntryEntity
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.data.repository.ExerciseRepository
import com.musclelog.app.data.repository.WorkoutRepository
import com.musclelog.app.domain.model.AppSettings
import com.musclelog.app.domain.model.Exercise
import com.musclelog.app.domain.model.ExercisePRs
import com.musclelog.app.domain.model.ExerciseProgressPoint
import com.musclelog.app.domain.model.ExerciseSessionHistoryItem
import com.musclelog.app.domain.model.ProgressRange
import com.musclelog.app.domain.model.SessionExercise
import com.musclelog.app.domain.model.SetEntry
import com.musclelog.app.domain.model.WeightUnit
import com.musclelog.app.domain.model.WorkoutSession
import com.musclelog.app.domain.util.WorkoutCalculations
import com.musclelog.app.timer.RestTimerController
import com.musclelog.app.timer.RestTimerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.roundToInt

enum class ProgressMetric(val label: String) {
    MAX_WEIGHT("Max Weight"),
    EST_1RM("Est. 1RM"),
    VOLUME("Total Volume")
}

data class ExerciseUiState(
    val exercise: Exercise? = null,
    val openSession: WorkoutSession? = null,
    val todaySessionExercise: SessionExercise? = null,
    val previousSessionExercise: SessionExercise? = null,
    val history: List<ExerciseSessionHistoryItem> = emptyList(),
    val progressPoints: List<ExerciseProgressPoint> = emptyList(),
    val progressRange: ProgressRange = ProgressRange.THREE_MONTHS,
    val progressMetric: ProgressMetric = ProgressMetric.MAX_WEIGHT,
    val prs: ExercisePRs = ExercisePRs(null, null, null, null, null),
    val repsInput: String = "10",
    val weightInput: String = "0",
    val isWarmupInput: Boolean = false,
    val notesInput: String = "",
    val editingSet: SetEntry? = null,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val defaultRestSeconds: Int = 90,
    val restTimer: RestTimerState = RestTimerState(),
    val errorMessage: String? = null,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ExerciseViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val exerciseRepository: ExerciseRepository,
    private val workoutRepository: WorkoutRepository,
    private val settingsRepository: SettingsRepository,
    private val restTimerController: RestTimerController
) : ViewModel() {

    val exerciseId: Long = savedStateHandle.get<Long>("exerciseId") ?: -1L
    val initialTab: Int = (savedStateHandle.get<Int>("tab") ?: 0).coerceIn(0, 2)

    private val repsInput = MutableStateFlow("10")
    private val weightInput = MutableStateFlow("0")
    private val isWarmupInput = MutableStateFlow(false)
    private val notesInput = MutableStateFlow("")
    private val editingSet = MutableStateFlow<SetEntry?>(null)
    private val progressRange = MutableStateFlow(ProgressRange.THREE_MONTHS)
    private val progressMetric = MutableStateFlow(ProgressMetric.MAX_WEIGHT)
    private val errorMessage = MutableStateFlow<String?>(null)

    private var hasInitializedInputs = false
    private var lastLoadedNotesForSeId: Long? = null
    private var lastDeletedSet: SetEntryEntity? = null
    private var lastUnit: WeightUnit? = null

    private val previousFlow = workoutRepository.observeOpenSession().flatMapLatest { open ->
        workoutRepository.observePreviousPerformance(
            exerciseId = exerciseId,
            currentSessionId = open?.id,
            currentSessionDate = open?.date,
            currentSessionStartedAt = open?.startedAt
        )
    }

    init {
        viewModelScope.launch {
            workoutRepository.autoCloseStaleOpenSessions()
        }
    }

    val uiState: StateFlow<ExerciseUiState> = combine(
        exerciseRepository.observeExerciseById(exerciseId),
        workoutRepository.observeOpenSession(),
        previousFlow,
        workoutRepository.observeExerciseHistory(exerciseId),
        settingsRepository.settings,
        restTimerController.state,
        repsInput,
        weightInput,
        isWarmupInput,
        notesInput,
        editingSet,
        progressRange,
        progressMetric,
        errorMessage
    ) { values ->
        val exercise = values[0] as Exercise?
        val openSession = values[1] as WorkoutSession?
        val previousSe = values[2] as SessionExercise?
        @Suppress("UNCHECKED_CAST")
        val history = values[3] as List<ExerciseSessionHistoryItem>
        val settings = values[4] as AppSettings
        val timer = values[5] as RestTimerState
        val repsStr = values[6] as String
        val weightStr = values[7] as String
        val isWarmup = values[8] as Boolean
        val notes = values[9] as String
        val editSet = values[10] as SetEntry?
        val range = values[11] as ProgressRange
        val metric = values[12] as ProgressMetric
        val err = values[13] as String?

        val todaySe = openSession?.exercises?.firstOrNull { it.exercise.id == exerciseId }

        if (todaySe != null && lastLoadedNotesForSeId != todaySe.id) {
            lastLoadedNotesForSeId = todaySe.id
            notesInput.value = todaySe.notes.orEmpty()
        }

        // Convert weight input if user switched units in Settings
        val previousUnit = lastUnit
        if (previousUnit != null && previousUnit != settings.weightUnit) {
            val currentDisplay = weightInput.value.toDoubleOrNull()
            if (currentDisplay != null) {
                val kg = previousUnit.toKg(currentDisplay)
                weightInput.value = settings.weightUnit.formatValue(kg)
            }
        }
        lastUnit = settings.weightUnit

        // Pre-fill once from today's last set or previous session's first/best set
        if (!hasInitializedInputs && exercise != null) {
            val seedSet = todaySe?.sets?.lastOrNull()
                ?: previousSe?.sets?.firstOrNull { !it.isWarmup }
                ?: previousSe?.sets?.firstOrNull()
            if (seedSet != null) {
                repsInput.value = seedSet.reps.toString()
                weightInput.value = settings.weightUnit.formatValue(seedSet.weightKg)
            } else {
                repsInput.value = "10"
                weightInput.value = "0"
            }
            hasInitializedInputs = true
        }

        val allPoints = workoutRepository.toProgressPoints(history)
        val filteredPoints = if (range.days == null) {
            allPoints
        } else {
            val cutoff = LocalDate.now().minusDays(range.days).toString()
            allPoints.filter { it.date >= cutoff }
        }

        ExerciseUiState(
            exercise = exercise,
            openSession = openSession,
            todaySessionExercise = todaySe,
            previousSessionExercise = previousSe,
            history = history,
            progressPoints = filteredPoints,
            progressRange = range,
            progressMetric = metric,
            prs = workoutRepository.computePRs(history),
            repsInput = repsStr,
            weightInput = weightStr,
            isWarmupInput = isWarmup,
            notesInput = notes,
            editingSet = editSet,
            weightUnit = settings.weightUnit,
            defaultRestSeconds = settings.restTimerSeconds,
            restTimer = timer,
            errorMessage = err,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExerciseUiState()
    )

    fun updateRepsInput(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() }) {
            repsInput.value = value.take(3)
            errorMessage.value = null
        }
    }

    fun stepReps(delta: Int) {
        val current = repsInput.value.toIntOrNull() ?: 0
        repsInput.value = (current + delta).coerceIn(0, WorkoutCalculations.MAX_REPS).toString()
        errorMessage.value = null
    }

    fun updateWeightInput(value: String) {
        if (value.isEmpty() || value.matches(Regex("^\\d{0,4}(\\.\\d{0,2})?$"))) {
            weightInput.value = value
            errorMessage.value = null
        }
    }

    fun stepWeight(deltaSteps: Int) {
        val unit = uiState.value.weightUnit
        val step = unit.stepDisplayValue()
        val current = weightInput.value.toDoubleOrNull() ?: 0.0
        val next = ((current + deltaSteps * step).coerceAtLeast(0.0) * 10.0).roundToInt() / 10.0
        val nextKg = unit.toKg(next)
        if (nextKg <= WorkoutCalculations.MAX_WEIGHT_KG) {
            weightInput.value = if (next % 1.0 == 0.0) next.toInt().toString() else next.toString()
            errorMessage.value = null
        }
    }

    fun toggleWarmup() {
        isWarmupInput.value = !isWarmupInput.value
    }

    fun updateNotes(notes: String) {
        notesInput.value = notes
        val seId = uiState.value.todaySessionExercise?.id ?: return
        viewModelScope.launch {
            workoutRepository.updateSessionExerciseNotes(seId, notes)
        }
    }

    fun addSet(onSuccess: () -> Unit = {}) {
        val state = uiState.value
        val reps = state.repsInput.toIntOrNull()
        val displayWeight = state.weightInput.toDoubleOrNull()
        if (reps == null || !WorkoutCalculations.isValidReps(reps)) {
            errorMessage.value = "Reps must be between 0 and 999"
            return
        }
        if (displayWeight == null || displayWeight < 0.0) {
            errorMessage.value = "Enter a valid weight"
            return
        }
        val weightKg = ((state.weightUnit.toKg(displayWeight)) * 100.0).roundToInt() / 100.0
        if (!WorkoutCalculations.isValidWeightKg(weightKg)) {
            errorMessage.value = "Weight must be between 0 and 1000 kg"
            return
        }

        viewModelScope.launch {
            val sessionExerciseId = workoutRepository.addExerciseToTodaySession(exerciseId)
            val result = workoutRepository.addSet(
                sessionExerciseId = sessionExerciseId,
                reps = reps,
                weightKg = weightKg,
                isWarmup = state.isWarmupInput
            )
            result.onSuccess {
                if (state.notesInput.isNotBlank()) {
                    workoutRepository.updateSessionExerciseNotes(sessionExerciseId, state.notesInput)
                }
                errorMessage.value = null
                onSuccess()
            }.onFailure { err ->
                errorMessage.value = err.message
            }
        }
    }

    fun openEditSet(set: SetEntry) {
        editingSet.value = set
    }

    fun dismissEditSet() {
        editingSet.value = null
    }

    fun saveEditedSet(reps: Int, displayWeight: Double, isWarmup: Boolean) {
        val target = editingSet.value ?: return
        val unit = uiState.value.weightUnit
        val weightKg = ((unit.toKg(displayWeight)) * 100.0).roundToInt() / 100.0
        viewModelScope.launch {
            val result = workoutRepository.updateSet(target, reps, weightKg, isWarmup)
            result.onSuccess {
                editingSet.value = null
                errorMessage.value = null
            }.onFailure { err ->
                errorMessage.value = err.message
            }
        }
    }

    fun deleteSet(setId: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            val deleted = workoutRepository.deleteSet(setId)
            if (deleted != null) {
                lastDeletedSet = deleted
                onDeleted()
            }
        }
    }

    fun undoDeleteSet() {
        val deleted = lastDeletedSet ?: return
        lastDeletedSet = null
        viewModelScope.launch {
            workoutRepository.restoreSet(deleted)
        }
    }

    fun startRestTimer() {
        restTimerController.start(uiState.value.defaultRestSeconds)
    }

    fun stopRestTimer() {
        restTimerController.stop()
    }

    fun addRestSeconds(delta: Int) {
        restTimerController.addSeconds(delta)
    }

    fun setProgressRange(range: ProgressRange) {
        progressRange.value = range
    }

    fun setProgressMetric(metric: ProgressMetric) {
        progressMetric.value = metric
    }
}
