package com.musclelog.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.data.prefs.SplitRepository
import com.musclelog.app.data.repository.ExerciseRepository
import com.musclelog.app.data.repository.MuscleRepository
import com.musclelog.app.data.repository.WorkoutRepository
import com.musclelog.app.domain.model.AppSettings
import com.musclelog.app.domain.model.Exercise
import com.musclelog.app.domain.model.ExerciseListItem
import com.musclelog.app.domain.model.Muscle
import com.musclelog.app.domain.model.MuscleStatus
import com.musclelog.app.domain.model.WeightUnit
import com.musclelog.app.domain.model.WorkoutSession
import com.musclelog.app.domain.util.WorkoutCalculations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class HistorySegment(val label: String) {
    BY_DATE("By date"),
    BY_MUSCLE("By muscle"),
    BY_EXERCISE("By exercise")
}

data class HistoryUiState(
    val selectedSegment: HistorySegment = HistorySegment.BY_DATE,
    /** Only workouts where at least one set was logged. */
    val sessions: List<WorkoutSession> = emptyList(),
    val labels: Map<Long, String> = emptyMap(),
    val muscleStatuses: List<MuscleStatus> = emptyList(),
    val exercises: List<ExerciseListItem> = emptyList(),
    val exerciseSearch: String = "",
    val weightUnit: WeightUnit = WeightUnit.KG,
    val isLoading: Boolean = true
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    workoutRepository: WorkoutRepository,
    muscleRepository: MuscleRepository,
    exerciseRepository: ExerciseRepository,
    settingsRepository: SettingsRepository,
    splitRepository: SplitRepository
) : ViewModel() {

    private val selectedSegment = MutableStateFlow(HistorySegment.BY_DATE)
    private val exerciseSearch = MutableStateFlow("")

    val uiState: StateFlow<HistoryUiState> = combine(
        selectedSegment,
        workoutRepository.observeAllSessions(),
        muscleRepository.observeAllMuscles(),
        muscleRepository.observeMuscleStatuses(),
        exerciseRepository.observeActiveExercises(),
        exerciseSearch,
        settingsRepository.settings,
        splitRepository.sessionLabels
    ) { values ->
        val segment = values[0] as HistorySegment
        @Suppress("UNCHECKED_CAST")
        val allSessions = values[1] as List<WorkoutSession>
        @Suppress("UNCHECKED_CAST")
        val muscles = values[2] as List<Muscle>
        @Suppress("UNCHECKED_CAST")
        val statusMap = values[3] as Map<Long, MuscleStatus>
        @Suppress("UNCHECKED_CAST")
        val exercises = values[4] as List<Exercise>
        val search = values[5] as String
        val settings = values[6] as AppSettings
        @Suppress("UNCHECKED_CAST")
        val labels = values[7] as Map<Long, String>
        // Only exercises with logged sets count as "done"; a workout with none is not history.
        val sessions = allSessions
            .map { s -> s.copy(exercises = s.exercises.filter { it.sets.isNotEmpty() }) }
            .filter { it.exercises.isNotEmpty() }

        val byParent = muscles.groupBy { it.parentId }
        val orderedStatuses = mutableListOf<MuscleStatus>()
        fun appendSubtree(parentId: Long?) {
            byParent[parentId].orEmpty().sortedBy { it.sortOrder }.forEach { m ->
                statusMap[m.id]?.let { orderedStatuses.add(it) }
                appendSubtree(m.id)
            }
        }
        appendSubtree(null)
        val nodeStatuses = orderedStatuses

        val latestByExercise = mutableMapOf<Long, Pair<String, com.musclelog.app.domain.model.SetEntry?>>()
        for (session in sessions) {
            for (se in session.exercises) {
                if (!latestByExercise.containsKey(se.exercise.id)) {
                    latestByExercise[se.exercise.id] = session.date to WorkoutCalculations.bestWorkingSet(se.sets)
                }
            }
        }

        val exerciseItems = exercises
            .filter { ex ->
                val q = search.trim()
                q.isEmpty() || ex.name.contains(q, ignoreCase = true) ||
                    ex.primaryMuscle.name.contains(q, ignoreCase = true)
            }
            .map { ex ->
                val stats = latestByExercise[ex.id]
                ExerciseListItem(
                    exercise = ex,
                    lastPerformedDate = stats?.first,
                    lastBestSet = stats?.second
                )
            }

        HistoryUiState(
            selectedSegment = segment,
            sessions = sessions,
            labels = labels,
            muscleStatuses = nodeStatuses,
            exercises = exerciseItems,
            exerciseSearch = search,
            weightUnit = settings.weightUnit,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState()
    )

    fun selectSegment(segment: HistorySegment) {
        selectedSegment.value = segment
    }

    fun updateExerciseSearch(query: String) {
        exerciseSearch.value = query
    }
}
