package com.musclelog.app.ui.muscle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musclelog.app.data.repository.MuscleRepository
import com.musclelog.app.domain.model.Muscle
import com.musclelog.app.domain.model.MuscleStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MuscleTreeNodeItem(
    val muscle: Muscle,
    val status: MuscleStatus?,
    val children: List<MuscleTreeNodeItem>
)

data class MuscleListUiState(
    val roots: List<MuscleTreeNodeItem> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class MuscleListViewModel @Inject constructor(
    muscleRepository: MuscleRepository
) : ViewModel() {

    val uiState: StateFlow<MuscleListUiState> = combine(
        muscleRepository.observeAllMuscles(),
        muscleRepository.observeMuscleStatuses()
    ) { muscles, statuses ->
        val byParent = muscles.groupBy { it.parentId }

        fun buildNodes(parentId: Long?): List<MuscleTreeNodeItem> {
            return byParent[parentId]
                .orEmpty()
                .sortedBy { it.sortOrder }
                .map { m ->
                    MuscleTreeNodeItem(
                        muscle = m,
                        status = statuses[m.id],
                        children = buildNodes(m.id)
                    )
                }
        }

        MuscleListUiState(roots = buildNodes(null), isLoading = false)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MuscleListUiState()
    )
}
