package com.musclelog.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musclelog.app.data.prefs.ActiveDay
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.data.prefs.Split
import com.musclelog.app.data.prefs.SplitRepository
import com.musclelog.app.data.repository.ExerciseRepository
import com.musclelog.app.data.repository.MuscleRepository
import com.musclelog.app.data.repository.WorkoutRepository
import com.musclelog.app.domain.model.AppSettings
import com.musclelog.app.domain.model.Exercise
import com.musclelog.app.domain.model.Muscle
import com.musclelog.app.domain.model.WeightUnit
import com.musclelog.app.domain.model.WorkoutFinishSummary
import com.musclelog.app.domain.model.WorkoutSession
import com.musclelog.app.timer.RestTimerController
import com.musclelog.app.timer.RestTimerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TodayUiState(
    val openSession: WorkoutSession? = null,
    val lastCompletedSession: WorkoutSession? = null,
    val splits: List<Split> = emptyList(),
    /** The split whose days are being shown (null = showing the list of splits). */
    val selectedSplit: Split? = null,
    val exercisesById: Map<Long, Exercise> = emptyMap(),
    val musclesByCode: Map<String, Muscle> = emptyMap(),
    val activeDay: ActiveDay? = null,
    val finishSummary: WorkoutFinishSummary? = null,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val restTimer: RestTimerState = RestTimerState(),
    val isLoading: Boolean = true
)

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    muscleRepository: MuscleRepository,
    settingsRepository: SettingsRepository,
    private val restTimerController: RestTimerController,
    private val splitRepository: SplitRepository
) : ViewModel() {

    private val selectedSplitId = MutableStateFlow<String?>(null)
    private val finishSummary = MutableStateFlow<WorkoutFinishSummary?>(null)

    init {
        viewModelScope.launch {
            workoutRepository.autoCloseStaleOpenSessions()
        }
        viewModelScope.launch {
            val byName = exerciseRepository.observeActiveExercises().first()
                .associate { it.name.lowercase() to it.id }
            splitRepository.ensureDefaults { name -> byName[name.lowercase()] }
        }
    }

    val uiState: StateFlow<TodayUiState> = combine(
        workoutRepository.observeOpenSession(),
        workoutRepository.observeAllSessions(),
        exerciseRepository.observeActiveExercises(),
        muscleRepository.observeAllMuscles(),
        settingsRepository.settings,
        restTimerController.state,
        splitRepository.splits,
        splitRepository.activeDay,
        selectedSplitId,
        finishSummary
    ) { values ->
        val openSession = values[0] as WorkoutSession?
        @Suppress("UNCHECKED_CAST")
        val allSessions = values[1] as List<WorkoutSession>
        @Suppress("UNCHECKED_CAST")
        val exercises = values[2] as List<Exercise>
        @Suppress("UNCHECKED_CAST")
        val muscles = values[3] as List<Muscle>
        val settings = values[4] as AppSettings
        val timer = values[5] as RestTimerState
        @Suppress("UNCHECKED_CAST")
        val splits = values[6] as List<Split>
        val activeDay = values[7] as ActiveDay?
        val splitId = values[8] as String?
        val summary = values[9] as WorkoutFinishSummary?

        TodayUiState(
            openSession = openSession,
            lastCompletedSession = allSessions.firstOrNull { !it.isOpen && it.exercises.any { ex -> ex.sets.isNotEmpty() } },
            splits = splits,
            selectedSplit = splits.firstOrNull { it.id == splitId },
            exercisesById = exercises.associateBy { it.id },
            musclesByCode = muscles.associateBy { it.code },
            activeDay = activeDay,
            finishSummary = summary,
            weightUnit = settings.weightUnit,
            restTimer = timer,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodayUiState()
    )

    fun selectSplit(id: String?) {
        selectedSplitId.value = id
    }

    fun createSplit(name: String, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val id = splitRepository.createSplit(name.trim().ifEmpty { "My split" })
            onCreated(id)
        }
    }

    /** Starts today's workout from a split day: the day's exercises are added to the session. */
    fun startDay(split: Split, dayIndex: Int) {
        val day = split.days.getOrNull(dayIndex) ?: return
        viewModelScope.launch {
            val sessionId = workoutRepository.startOrGetTodaySession()
            splitRepository.setSessionLabel(sessionId, day.name)
            val known = uiState.value.exercisesById
            day.exerciseIds.filter { it in known }.forEach { workoutRepository.addExerciseToTodaySession(it) }
            splitRepository.setActiveDay(ActiveDay(split.id, dayIndex, day.name))
        }
    }

    fun repeatLastWorkout() {
        val lastId = uiState.value.lastCompletedSession?.id ?: return
        viewModelScope.launch {
            workoutRepository.copySessionToToday(lastId)
        }
    }

    fun removeExerciseFromSession(sessionExerciseId: Long) {
        viewModelScope.launch {
            workoutRepository.removeSessionExercise(sessionExerciseId)
        }
    }

    fun finishWorkout() {
        val sessionId = uiState.value.openSession?.id ?: return
        viewModelScope.launch {
            restTimerController.stop()
            val summary = workoutRepository.finishSession(sessionId)
            finishSummary.value = summary
            splitRepository.setActiveDay(null)
        }
    }

    fun dismissFinishSummary() {
        finishSummary.value = null
    }
}
