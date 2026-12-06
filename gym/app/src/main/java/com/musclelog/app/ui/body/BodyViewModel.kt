package com.musclelog.app.ui.body

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.data.repository.MuscleRepository
import com.musclelog.app.data.repository.WorkoutRepository
import com.musclelog.app.domain.model.Muscle
import com.musclelog.app.domain.model.MuscleStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class BodySide { FRONT, BACK }

data class BodyUiState(
    val groups: List<Muscle> = emptyList(),
    val musclesByCode: Map<String, Muscle> = emptyMap(),
    val statusByCode: Map<String, MuscleStatus> = emptyMap(),
    val modelAssetName: String = "z-anatomy-muscles.glb",
    val meshToMuscleCode: Map<String, String> = emptyMap(),
    val recentlyTrainedCodes: Set<String> = emptySet(),
    val highlightedMuscleCode: String? = null,
    val selectedSide: BodySide = BodySide.FRONT,
    val force2DFallback: Boolean = false,
    val modelLoadError: String? = null,
    val hasOpenSession: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class BodyViewModel @Inject constructor(
    muscleRepository: MuscleRepository,
    workoutRepository: WorkoutRepository,
    settingsRepository: SettingsRepository,
    private val meshMapLoader: MeshMapLoader
) : ViewModel() {

    private val selectedSide = MutableStateFlow(BodySide.FRONT)
    private val highlightedMuscleCode = MutableStateFlow<String?>(null)
    private val force2DFallback = MutableStateFlow(!meshMapLoader.hasGlbAsset())
    private val modelLoadError = MutableStateFlow<String?>(
        if (!meshMapLoader.hasGlbAsset()) "3D asset ${meshMapLoader.getModelAssetName()} not found in assets" else null
    )

    private val meshMap: Map<String, String> = meshMapLoader.loadMeshMap()
    private val modelAssetName: String = meshMapLoader.getModelAssetName()

    val uiState: StateFlow<BodyUiState> = combine(
        muscleRepository.observeAllMuscles(),
        muscleRepository.observeMuscleStatuses(),
        workoutRepository.observeOpenSession(),
        selectedSide,
        highlightedMuscleCode,
        force2DFallback,
        modelLoadError,
        settingsRepository.settings
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val muscles = values[0] as List<Muscle>
        @Suppress("UNCHECKED_CAST")
        val statuses = values[1] as Map<Long, MuscleStatus>
        val openSession = values[2] as com.musclelog.app.domain.model.WorkoutSession?
        val side = values[3] as BodySide
        val highlighted = values[4] as String?
        val fallback2D = values[5] as Boolean
        val loadErr = values[6] as String?
        val showRecent = (values[7] as com.musclelog.app.domain.model.AppSettings).showRecentlyTrained

        val byCode = muscles.associateBy { it.code }
        val statusByCode = muscles.mapNotNull { m ->
            statuses[m.id]?.let { m.code to it }
        }.toMap()
        val recentCodes = if (!showRecent) emptySet() else statusByCode.values
            .filter { it.trainedWithin48h }
            .map { it.muscle.code }
            .toSet()

        BodyUiState(
            groups = muscles.filter { it.isGroup }.sortedBy { it.sortOrder },
            musclesByCode = byCode,
            statusByCode = statusByCode,
            modelAssetName = modelAssetName,
            meshToMuscleCode = meshMap,
            recentlyTrainedCodes = recentCodes,
            highlightedMuscleCode = highlighted,
            selectedSide = side,
            force2DFallback = fallback2D,
            modelLoadError = loadErr,
            hasOpenSession = openSession != null,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BodyUiState()
    )

    fun toggleSide() {
        selectedSide.value = if (selectedSide.value == BodySide.FRONT) BodySide.BACK else BodySide.FRONT
    }

    fun setSide(side: BodySide) {
        selectedSide.value = side
    }

    fun setHighlightedMuscleCode(code: String?) {
        highlightedMuscleCode.value = code
    }

    fun enable2DFallback(reason: String? = null) {
        if (reason != null) {
            modelLoadError.value = reason
        }
        force2DFallback.value = true
    }

    fun toggle2DFallback() {
        if (meshMapLoader.hasGlbAsset()) {
            val next2D = !force2DFallback.value
            if (!next2D) {
                modelLoadError.value = null
            }
            force2DFallback.value = next2D
        }
    }

    fun resolveMuscleIdForMesh(meshName: String): Long? {
        val code = meshMap[meshName] ?: return null
        return resolveMuscleIdForCode(code)
    }

    /**
     * Looks up [code] in the database; if unknown, falls back to its nearest known parent
     * (by trimming _SEGMENT suffixes or mapping legacy codes like ARMS -> BICEPS).
     * Never crashes on an unknown code.
     */
    fun resolveMuscleIdForCode(code: String): Long? =
        resolveCodeWithFallback(code, uiState.value.musclesByCode)?.id

    companion object {
        fun resolveCodeWithFallback(code: String, map: Map<String, Muscle>): Muscle? {
            val normalized = if (code == "ARMS") "BICEPS" else code
            map[normalized]?.let { return it }

            var candidate = normalized
            while (candidate.contains('_')) {
                candidate = candidate.substringBeforeLast('_')
                map[candidate]?.let { return it }
            }
            return null
        }
    }
}
