package com.musclelog.app.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.data.repository.BackupRepository
import com.musclelog.app.domain.model.AppSettings
import com.musclelog.app.domain.model.AppThemeMode
import com.musclelog.app.domain.model.WeightUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val modelCredits: String = "",
    val statusMessage: String? = null,
    val isBusy: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val backupRepository: BackupRepository
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)
    private val isBusy = MutableStateFlow(false)
    private val creditsText: String = runCatching {
        context.assets.open("CREDITS.md").bufferedReader().use { it.readText() }
            .lines()
            .filterNot { it.trimStart().startsWith("#") }
            .joinToString("\n")
            .trim()
    }.getOrDefault(
        "Model: z-anatomy-muscles.glb (Z-Anatomy, CC BY-SA 4.0). Derived from BodyParts3D (DBCLS, CC BY 4.0)."
    )

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        statusMessage,
        isBusy
    ) { settings, msg, busy ->
        SettingsUiState(
            settings = settings,
            modelCredits = creditsText,
            statusMessage = msg,
            isBusy = busy
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun setWeightUnit(unit: WeightUnit) {
        viewModelScope.launch { settingsRepository.setWeightUnit(unit) }
    }

    fun setRestTimerSeconds(seconds: Int) {
        viewModelScope.launch { settingsRepository.setRestTimerSeconds(seconds) }
    }

    fun setTheme(theme: AppThemeMode) {
        viewModelScope.launch { settingsRepository.setTheme(theme) }
    }

    fun setShowRecentlyTrained(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowRecentlyTrained(enabled) }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setKeepScreenAwake(enabled) }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }

    fun exportJsonToUri(uri: Uri) {
        viewModelScope.launch {
            isBusy.value = true
            val result = runCatching {
                val jsonText = backupRepository.exportToJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                        writer.write(jsonText)
                    } ?: error("Could not open destination file")
                }
            }
            isBusy.value = false
            statusMessage.value = result.fold(
                onSuccess = { "JSON backup exported successfully" },
                onFailure = { "Export failed: ${it.message}" }
            )
        }
    }

    fun importJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            isBusy.value = true
            val raw = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                        reader.readText()
                    } ?: error("Could not read selected file")
                }
            }
            val result = raw.fold(
                onSuccess = { text -> backupRepository.importFromJson(text) },
                onFailure = { Result.failure(it) }
            )
            isBusy.value = false
            statusMessage.value = result.fold(
                onSuccess = { summary ->
                    "Restored ${summary.exercisesCountText()}: ${summary.sessionCount} sessions, ${summary.setCount} sets"
                },
                onFailure = { "Import failed: ${it.message}" }
            )
        }
    }

    fun exportCsvToUri(uri: Uri) {
        viewModelScope.launch {
            isBusy.value = true
            val result = runCatching {
                val csvText = backupRepository.exportToCsv()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                        writer.write(csvText)
                    } ?: error("Could not open destination file")
                }
            }
            isBusy.value = false
            statusMessage.value = result.fold(
                onSuccess = { "CSV history exported successfully" },
                onFailure = { "CSV export failed: ${it.message}" }
            )
        }
    }

    private fun com.musclelog.app.data.repository.BackupImportSummary.exercisesCountText(): String =
        "$exerciseCount exercises"
}
