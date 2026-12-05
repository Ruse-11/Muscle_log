package com.musclelog.app.ui.muscle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.data.repository.ExerciseRepository
import com.musclelog.app.data.repository.MuscleRepository
import com.musclelog.app.data.repository.WorkoutRepository
import com.musclelog.app.domain.model.AppSettings
import com.musclelog.app.domain.model.Exercise
import com.musclelog.app.domain.model.ExerciseListItem
import com.musclelog.app.domain.model.Muscle
import com.musclelog.app.domain.model.MuscleSessionHistoryItem
import com.musclelog.app.domain.model.MuscleStatus
import com.musclelog.app.domain.model.SetEntry
import com.musclelog.app.domain.model.WeightUnit
import com.musclelog.app.domain.model.WorkoutSession
import com.musclelog.app.domain.util.WorkoutCalculations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChildMuscleChip(
    val muscle: Muscle,
    val exerciseCount: Int,
    val hasChildren: Boolean
)

data class MuscleDetailUiState(
    val muscle: Muscle? = null,
    val breadcrumb: List<Muscle> = emptyList(),
    val childChips: List<ChildMuscleChip> = emptyList(),
    val selectedChildFilterId: Long? = null,
    val selectedChildHasChildren: Boolean = false,
    val activeFilterMuscle: Muscle? = null,
    val searchQuery: String = "",
    val lastTrainedDaysAgo: Int? = null,
    val exerciseCount: Int = 0,
    val totalVolumeKg: Double = 0.0,
    val totalPrimarySessions: Int = 0,
    val exercises: List<ExerciseListItem> = emptyList(),
    val sessions: List<MuscleSessionHistoryItem> = emptyList(),
    val weightUnit: WeightUnit = WeightUnit.KG,
    val deletePromptExercise: Exercise? = null,
    val deletePromptHistoryCount: Int = 0,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MuscleDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val muscleRepository: MuscleRepository,
    private val exerciseRepository: ExerciseRepository,
    private val workoutRepository: WorkoutRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val muscleId: Long = savedStateHandle.get<Long>("muscleId") ?: -1L
    private val selectedChildFilterId = MutableStateFlow<Long?>(null)
    private val searchQuery = MutableStateFlow("")
    private val deletePrompt = MutableStateFlow<Pair<Exercise, Int>?>(null)

    private val muscleFlow = muscleRepository.observeMuscleById(muscleId)
    private val selectedFilterMuscleFlow = combine(
        muscleFlow,
        selectedChildFilterId,
        muscleRepository.observeAllMuscles()
    ) { rootMuscle, childId, all ->
        if (childId != null) all.firstOrNull { it.id == childId } ?: rootMuscle
        else rootMuscle
    }

    private val exercisesFlow = selectedFilterMuscleFlow.flatMapLatest { target ->
        if (target == null || target.path.isEmpty()) flowOf(emptyList())
        else exerciseRepository.observeActiveBySubtree(target.path)
    }

    private val muscleSessionsFlow = selectedFilterMuscleFlow.flatMapLatest { target ->
        if (target == null || target.path.isEmpty()) flowOf(emptyList())
        else muscleRepository.observeSessionsForSubtree(target.path)
    }

    val uiState: StateFlow<MuscleDetailUiState> = combine(
        muscleFlow,
        muscleRepository.observeAllMuscles(),
        exercisesFlow,
        muscleSessionsFlow,
        workoutRepository.observeAllSessions(),
        muscleRepository.observeMuscleStatuses(),
        selectedChildFilterId,
        searchQuery,
        settingsRepository.settings,
        deletePrompt
    ) { values ->
        val muscle = values[0] as Muscle?
        @Suppress("UNCHECKED_CAST")
        val allMuscles = values[1] as List<Muscle>
        @Suppress("UNCHECKED_CAST")
        val exercises = values[2] as List<Exercise>
        @Suppress("UNCHECKED_CAST")
        val sessions = values[3] as List<MuscleSessionHistoryItem>
        @Suppress("UNCHECKED_CAST")
        val allWorkouts = values[4] as List<WorkoutSession>
        @Suppress("UNCHECKED_CAST")
        val statuses = values[5] as Map<Long, MuscleStatus>
        val childFilter = values[6] as Long?
        val query = values[7] as String
        val settings = values[8] as AppSettings
        @Suppress("UNCHECKED_CAST")
        val prompt = values[9] as Pair<Exercise, Int>?

        val breadcrumb = muscle?.let { muscleRepository.buildBreadcrumb(it.id, allMuscles) }.orEmpty()
        val directChildren = if (muscle != null) {
            allMuscles.filter { it.parentId == muscle.id }.sortedBy { it.sortOrder }
        } else {
            emptyList()
        }
        val childChips = directChildren.map { child ->
            val hasGrandChildren = allMuscles.any { it.parentId == child.id }
            ChildMuscleChip(
                muscle = child,
                exerciseCount = statuses[child.id]?.exerciseCount ?: 0,
                hasChildren = hasGrandChildren
            )
        }

        val activeFilterNode = childFilter?.let { cid -> allMuscles.firstOrNull { it.id == cid } } ?: muscle
        val activeStatus = activeFilterNode?.let { statuses[it.id] }
        val selectedChip = childFilter?.let { cid -> childChips.firstOrNull { it.muscle.id == cid } }

        val latestExerciseStats = mutableMapOf<Long, Pair<String, SetEntry?>>()
        for (session in allWorkouts) {
            for (se in session.exercises) {
                val exId = se.exercise.id
                if (!latestExerciseStats.containsKey(exId)) {
                    latestExerciseStats[exId] = session.date to WorkoutCalculations.bestWorkingSet(se.sets)
                }
            }
        }

        val filtered = exercises
            .filter { ex ->
                val q = query.trim()
                if (q.isEmpty()) true
                else ex.name.contains(q, ignoreCase = true) ||
                    ex.primaryMuscle.name.contains(q, ignoreCase = true) ||
                    (ex.equipment?.contains(q, ignoreCase = true) == true)
            }
            .map { ex ->
                val stats = latestExerciseStats[ex.id]
                ExerciseListItem(
                    exercise = ex,
                    lastPerformedDate = stats?.first,
                    lastBestSet = stats?.second
                )
            }

        MuscleDetailUiState(
            muscle = muscle,
            breadcrumb = breadcrumb,
            childChips = childChips,
            selectedChildFilterId = childFilter,
            selectedChildHasChildren = selectedChip?.hasChildren ?: false,
            activeFilterMuscle = activeFilterNode,
            searchQuery = query,
            lastTrainedDaysAgo = activeStatus?.daysSinceLastTrained,
            exerciseCount = activeStatus?.exerciseCount ?: filtered.size,
            totalVolumeKg = activeStatus?.totalVolumeKg ?: 0.0,
            totalPrimarySessions = activeStatus?.sessionCount ?: sessions.count { it.isPrimary },
            exercises = filtered,
            sessions = sessions,
            weightUnit = settings.weightUnit,
            deletePromptExercise = prompt?.first,
            deletePromptHistoryCount = prompt?.second ?: 0,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MuscleDetailUiState()
    )

    fun selectChildFilter(childId: Long?) {
        selectedChildFilterId.value = childId
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun requestDeleteExercise(exercise: Exercise) {
        viewModelScope.launch {
            val count = exerciseRepository.getHistoryCount(exercise.id)
            deletePrompt.value = exercise to count
        }
    }

    fun dismissDeletePrompt() {
        deletePrompt.value = null
    }

    fun archiveExercise(exerciseId: Long) {
        viewModelScope.launch {
            exerciseRepository.archiveExercise(exerciseId)
            deletePrompt.value = null
        }
    }

    fun deleteExerciseWithHistory(exerciseId: Long) {
        viewModelScope.launch {
            exerciseRepository.deleteExerciseWithHistory(exerciseId)
            deletePrompt.value = null
        }
    }
}
