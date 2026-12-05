package com.musclelog.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musclelog.app.data.prefs.SettingsRepository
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TodayUiState(
    val openSession: WorkoutSession? = null,
    val lastCompletedSession: WorkoutSession? = null,
    val allExercises: List<Exercise> = emptyList(),
    val muscleGroups: List<Muscle> = emptyList(),
    val pickerSearch: String = "",
    val pickerGroupId: Long? = null,
    val showExercisePicker: Boolean = false,
    val finishSummary: WorkoutFinishSummary? = null,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val restTimer: RestTimerState = RestTimerState(),
    val isLoading: Boolean = true
)

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    exerciseRepository: ExerciseRepository,
    muscleRepository: MuscleRepository,
    settingsRepository: SettingsRepository,
    private val restTimerController: RestTimerController
) : ViewModel() {

    private val showExercisePicker = MutableStateFlow(false)
    private val pickerSearch = MutableStateFlow("")
    private val pickerGroupId = MutableStateFlow<Long?>(null)
    private val finishSummary = MutableStateFlow<WorkoutFinishSummary?>(null)

    init {
        viewModelScope.launch {
            workoutRepository.autoCloseStaleOpenSessions()
        }
    }

    val uiState: StateFlow<TodayUiState> = combine(
        workoutRepository.observeOpenSession(),
        workoutRepository.observeAllSessions(),
        exerciseRepository.observeActiveExercises(),
        muscleRepository.observeGroups(),
        settingsRepository.settings,
        restTimerController.state,
        showExercisePicker,
        pickerSearch,
        pickerGroupId,
        finishSummary
    ) { values ->
        val openSession = values[0] as WorkoutSession?
        @Suppress("UNCHECKED_CAST")
        val allSessions = values[1] as List<WorkoutSession>
        @Suppress("UNCHECKED_CAST")
        val exercises = values[2] as List<Exercise>
        @Suppress("UNCHECKED_CAST")
        val groups = values[3] as List<Muscle>
        val settings = values[4] as AppSettings
        val timer = values[5] as RestTimerState
        val pickerOpen = values[6] as Boolean
        val search = values[7] as String
        val groupId = values[8] as Long?
        val summary = values[9] as WorkoutFinishSummary?

        val selectedGroup = groupId?.let { gid -> groups.firstOrNull { it.id == gid } }
        val filteredExercises = exercises
            .filter { ex ->
                if (selectedGroup == null) true
                else ex.primaryMuscle.path.startsWith(selectedGroup.path) ||
                    ex.secondaryMuscles.any { it.path.startsWith(selectedGroup.path) }
            }
            .filter { ex ->
                val q = search.trim()
                if (q.isEmpty()) true
                else ex.name.contains(q, ignoreCase = true) ||
                    ex.primaryMuscle.name.contains(q, ignoreCase = true)
            }

        TodayUiState(
            openSession = openSession,
            lastCompletedSession = allSessions.firstOrNull { !it.isOpen && it.exercises.isNotEmpty() },
            allExercises = filteredExercises,
            muscleGroups = groups,
            pickerSearch = search,
            pickerGroupId = groupId,
            showExercisePicker = pickerOpen,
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

    fun startWorkout() {
        viewModelScope.launch {
            workoutRepository.startOrGetTodaySession()
        }
    }

    fun repeatLastWorkout() {
        val lastId = uiState.value.lastCompletedSession?.id ?: return
        viewModelScope.launch {
            workoutRepository.copySessionToToday(lastId)
        }
    }

    fun openExercisePicker() {
        pickerSearch.value = ""
        pickerGroupId.value = null
        showExercisePicker.value = true
    }

    fun closeExercisePicker() {
        showExercisePicker.value = false
    }

    fun updatePickerSearch(q: String) {
        pickerSearch.value = q
    }

    fun selectPickerGroup(groupId: Long?) {
        pickerGroupId.value = groupId
    }

    fun addExerciseAndOpen(exerciseId: Long, onOpenExercise: (Long, Long) -> Unit) {
        viewModelScope.launch {
            val sessionId = workoutRepository.startOrGetTodaySession()
            workoutRepository.addExerciseToTodaySession(exerciseId)
            showExercisePicker.value = false
            onOpenExercise(exerciseId, sessionId)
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
        }
    }

    fun dismissFinishSummary() {
        finishSummary.value = null
    }
}
