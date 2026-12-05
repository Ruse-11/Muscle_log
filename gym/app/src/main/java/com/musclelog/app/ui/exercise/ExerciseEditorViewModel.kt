package com.musclelog.app.ui.exercise

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musclelog.app.data.repository.ExerciseRepository
import com.musclelog.app.data.repository.MuscleRepository
import com.musclelog.app.domain.model.Muscle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PickerMuscleNode(
    val muscle: Muscle,
    val children: List<PickerMuscleNode>
)

data class ExerciseEditorUiState(
    val isEditing: Boolean = false,
    val exerciseId: Long = 0L,
    val name: String = "",
    val primaryMuscleId: Long? = null,
    val primaryBreadcrumb: List<Muscle> = emptyList(),
    val secondaryMuscleIds: Set<Long> = emptySet(),
    val equipment: String = "",
    val notes: String = "",
    val muscleTree: List<PickerMuscleNode> = emptyList(),
    val allMuscles: List<Muscle> = emptyList(),
    val expandedPrimaryIds: Set<Long> = emptySet(),
    val expandedSecondaryIds: Set<Long> = emptySet(),
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val historyCount: Int = 0,
    val showDeleteDialog: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class ExerciseEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val exerciseRepository: ExerciseRepository,
    private val muscleRepository: MuscleRepository
) : ViewModel() {

    private val rawExerciseId: Long = savedStateHandle.get<Long>("exerciseId") ?: -1L
    private val rawPrimaryMuscleId: Long = savedStateHandle.get<Long>("primaryMuscleId") ?: -1L

    private val _uiState = MutableStateFlow(ExerciseEditorUiState())
    val uiState: StateFlow<ExerciseEditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val allMuscles = muscleRepository.observeAllMuscles().first()
            val byParent = allMuscles.groupBy { it.parentId }

            fun buildTree(parentId: Long?): List<PickerMuscleNode> {
                return byParent[parentId]
                    .orEmpty()
                    .sortedBy { it.sortOrder }
                    .map { m -> PickerMuscleNode(muscle = m, children = buildTree(m.id)) }
            }

            val tree = buildTree(null)

            if (rawExerciseId > 0L) {
                val existing = exerciseRepository.getExerciseById(rawExerciseId)
                val historyCount = exerciseRepository.getHistoryCount(rawExerciseId)
                if (existing != null) {
                    val primaryId = existing.primaryMuscle.id
                    val breadcrumb = muscleRepository.buildBreadcrumb(primaryId, allMuscles)
                    val expandedPrimary = breadcrumb.dropLast(1).map { it.id }.toSet()
                    val expandedSecondary = existing.secondaryMuscles
                        .flatMap { muscleRepository.buildBreadcrumb(it.id, allMuscles).dropLast(1) }
                        .map { it.id }
                        .toSet()

                    _uiState.value = ExerciseEditorUiState(
                        isEditing = true,
                        exerciseId = existing.id,
                        name = existing.name,
                        primaryMuscleId = primaryId,
                        primaryBreadcrumb = breadcrumb,
                        secondaryMuscleIds = existing.secondaryMuscles.map { it.id }.toSet(),
                        equipment = existing.equipment.orEmpty(),
                        notes = existing.notes.orEmpty(),
                        muscleTree = tree,
                        allMuscles = allMuscles,
                        expandedPrimaryIds = expandedPrimary,
                        expandedSecondaryIds = expandedSecondary,
                        historyCount = historyCount,
                        isLoading = false
                    )
                    return@launch
                }
            }

            val defaultPrimary = allMuscles.firstOrNull { it.id == rawPrimaryMuscleId }?.id
                ?: allMuscles.firstOrNull()?.id
            val breadcrumb = defaultPrimary?.let { muscleRepository.buildBreadcrumb(it, allMuscles) }.orEmpty()
            val expandedPrimary = breadcrumb.dropLast(1).map { it.id }.toSet()

            _uiState.value = ExerciseEditorUiState(
                isEditing = false,
                primaryMuscleId = defaultPrimary,
                primaryBreadcrumb = breadcrumb,
                muscleTree = tree,
                allMuscles = allMuscles,
                expandedPrimaryIds = expandedPrimary,
                isLoading = false
            )
        }
    }

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name, errorMessage = null)
    }

    fun selectPrimaryMuscle(muscleId: Long) {
        val current = _uiState.value
        val breadcrumb = muscleRepository.buildBreadcrumb(muscleId, current.allMuscles)
        val updatedSecondary = current.secondaryMuscleIds - muscleId
        _uiState.value = current.copy(
            primaryMuscleId = muscleId,
            primaryBreadcrumb = breadcrumb,
            secondaryMuscleIds = updatedSecondary,
            errorMessage = null
        )
    }

    fun togglePrimaryExpand(muscleId: Long) {
        val current = _uiState.value
        val updated = if (muscleId in current.expandedPrimaryIds) {
            current.expandedPrimaryIds - muscleId
        } else {
            current.expandedPrimaryIds + muscleId
        }
        _uiState.value = current.copy(expandedPrimaryIds = updated)
    }

    fun toggleSecondaryMuscle(muscleId: Long) {
        val current = _uiState.value
        if (muscleId == current.primaryMuscleId) return
        val updated = if (muscleId in current.secondaryMuscleIds) {
            current.secondaryMuscleIds - muscleId
        } else {
            current.secondaryMuscleIds + muscleId
        }
        _uiState.value = current.copy(secondaryMuscleIds = updated)
    }

    fun toggleSecondaryExpand(muscleId: Long) {
        val current = _uiState.value
        val updated = if (muscleId in current.expandedSecondaryIds) {
            current.expandedSecondaryIds - muscleId
        } else {
            current.expandedSecondaryIds + muscleId
        }
        _uiState.value = current.copy(expandedSecondaryIds = updated)
    }

    fun updateEquipment(equipment: String) {
        _uiState.value = _uiState.value.copy(equipment = equipment)
    }

    fun updateNotes(notes: String) {
        _uiState.value = _uiState.value.copy(notes = notes)
    }

    fun save(onSaved: (Long) -> Unit) {
        val current = _uiState.value
        val primaryId = current.primaryMuscleId
        if (primaryId == null) {
            _uiState.value = current.copy(errorMessage = "Please select a primary muscle")
            return
        }
        viewModelScope.launch {
            _uiState.value = current.copy(isSaving = true, errorMessage = null)
            val result = exerciseRepository.saveExercise(
                id = current.exerciseId,
                name = current.name,
                primaryMuscleId = primaryId,
                secondaryMuscleIds = current.secondaryMuscleIds.toList(),
                equipment = current.equipment,
                notes = current.notes
            )
            result.onSuccess { id ->
                _uiState.value = _uiState.value.copy(isSaving = false)
                onSaved(id)
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = err.message ?: "Unable to save exercise"
                )
            }
        }
    }

    fun openDeleteDialog() {
        _uiState.value = _uiState.value.copy(showDeleteDialog = true)
    }

    fun dismissDeleteDialog() {
        _uiState.value = _uiState.value.copy(showDeleteDialog = false)
    }

    fun archiveExercise(onDone: () -> Unit) {
        val id = _uiState.value.exerciseId
        if (id <= 0L) return
        viewModelScope.launch {
            exerciseRepository.archiveExercise(id)
            _uiState.value = _uiState.value.copy(showDeleteDialog = false)
            onDone()
        }
    }

    fun deleteExerciseWithHistory(onDone: () -> Unit) {
        val id = _uiState.value.exerciseId
        if (id <= 0L) return
        viewModelScope.launch {
            exerciseRepository.deleteExerciseWithHistory(id)
            _uiState.value = _uiState.value.copy(showDeleteDialog = false)
            onDone()
        }
    }
}
