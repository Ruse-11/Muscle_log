package com.musclelog.app.ui.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.data.prefs.SplitRepository
import com.musclelog.app.data.repository.WorkoutRepository
import com.musclelog.app.domain.model.WeightUnit
import com.musclelog.app.domain.model.WorkoutSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SessionDetailUiState(
    val session: WorkoutSession? = null,
    val label: String? = null,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val isLoading: Boolean = true
)

@HiltViewModel
class SessionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val workoutRepository: WorkoutRepository,
    settingsRepository: SettingsRepository,
    splitRepository: SplitRepository
) : ViewModel() {

    private val sessionId: Long = savedStateHandle.get<Long>("sessionId") ?: -1L

    val uiState: StateFlow<SessionDetailUiState> = combine(
        workoutRepository.observeSessionById(sessionId),
        settingsRepository.settings,
        splitRepository.sessionLabels
    ) { session, settings, labels ->
        SessionDetailUiState(
            session = session?.let { s -> s.copy(exercises = s.exercises.filter { it.sets.isNotEmpty() }) },
            label = labels[sessionId],
            weightUnit = settings.weightUnit,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SessionDetailUiState()
    )

    fun copyToToday(onCopied: () -> Unit) {
        viewModelScope.launch {
            workoutRepository.copySessionToToday(sessionId)
            onCopied()
        }
    }

    fun deleteSession(onDeleted: () -> Unit) {
        viewModelScope.launch {
            workoutRepository.deleteSession(sessionId)
            onDeleted()
        }
    }
}
