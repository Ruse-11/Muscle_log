package com.musclelog.app.ui.split

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musclelog.app.data.prefs.Split
import com.musclelog.app.data.prefs.SplitDay
import com.musclelog.app.data.prefs.SplitRepository
import com.musclelog.app.data.repository.ExerciseRepository
import com.musclelog.app.data.repository.MuscleRepository
import com.musclelog.app.domain.model.Exercise
import com.musclelog.app.domain.model.Muscle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SplitUiState(
    val loaded: Boolean = false,
    val split: Split? = null,
    val groups: List<Muscle> = emptyList(),
    val exercises: List<Exercise> = emptyList()
)

/** Backs both the split editor (days list) and the day editor; the route arguments say which. */
@HiltViewModel
class SplitViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: SplitRepository,
    exerciseRepository: ExerciseRepository,
    muscleRepository: MuscleRepository
) : ViewModel() {

    private val splitId: String = savedStateHandle["splitId"] ?: ""
    private val dayIndex: Int = savedStateHandle["dayIndex"] ?: -1
    val dayIndexValue: Int get() = dayIndex

    val uiState: StateFlow<SplitUiState> = combine(
        repo.splits,
        muscleRepository.observeAllMuscles(),
        exerciseRepository.observeActiveExercises()
    ) { splits, muscles, exercises ->
        SplitUiState(
            loaded = true,
            split = splits.firstOrNull { it.id == splitId },
            groups = muscles.filter { it.parentId == null }.sortedBy { it.sortOrder },
            exercises = exercises.sortedBy { it.name }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SplitUiState())

    private fun editSplit(transform: (Split) -> Split) {
        viewModelScope.launch { repo.updateSplit(splitId, transform) }
    }

    private fun editDay(index: Int, transform: (SplitDay) -> SplitDay) = editSplit { s ->
        s.copy(days = s.days.mapIndexed { i, d -> if (i == index) transform(d) else d })
    }

    fun renameSplit(name: String) = editSplit { it.copy(name = name.take(30)) }

    fun deleteSplit(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.deleteSplit(splitId)
            onDone()
        }
    }

    fun addDay() = editSplit { s -> s.copy(days = s.days + SplitDay("Day ${s.days.size + 1}")) }

    fun removeDay(index: Int) = editSplit { s -> s.copy(days = s.days.filterIndexed { i, _ -> i != index }) }

    fun renameDay(name: String) = editDay(dayIndex) { it.copy(name = name.take(24)) }

    /** Adds or removes a muscle group from this day. Removing one also drops that group's exercises. */
    fun toggleMuscle(group: Muscle) {
        val exercises = uiState.value.exercises
        editDay(dayIndex) { day ->
            if (group.code in day.muscleCodes) {
                val drop = exercises.filter { it.primaryMuscle.path.startsWith(group.path) }.map { it.id }.toSet()
                day.copy(
                    muscleCodes = day.muscleCodes - group.code,
                    exerciseIds = day.exerciseIds.filter { it !in drop }
                )
            } else {
                day.copy(muscleCodes = day.muscleCodes + group.code)
            }
        }
    }

    fun toggleExercise(exerciseId: Long) = editDay(dayIndex) { day ->
        day.copy(
            exerciseIds = if (exerciseId in day.exerciseIds) day.exerciseIds - exerciseId
            else day.exerciseIds + exerciseId
        )
    }
}
