package com.musclelog.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.musclelog.app.domain.model.AppSettings
import com.musclelog.app.domain.model.AppThemeMode
import com.musclelog.app.domain.model.WeightUnit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val REST_TIMER_SECONDS = intPreferencesKey("rest_timer_seconds")
        val THEME = stringPreferencesKey("theme")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val SHOW_RECENTLY_TRAINED = booleanPreferencesKey("show_recently_trained")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val unit = prefs[Keys.WEIGHT_UNIT]?.let { raw ->
            runCatching { WeightUnit.valueOf(raw) }.getOrNull()
        } ?: WeightUnit.KG

        val theme = prefs[Keys.THEME]?.let { raw ->
            runCatching { AppThemeMode.valueOf(raw) }.getOrNull()
        } ?: AppThemeMode.DARK

        val restSeconds = (prefs[Keys.REST_TIMER_SECONDS] ?: 90).coerceIn(10, 600)
        val keepAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: true

        AppSettings(
            weightUnit = unit,
            restTimerSeconds = restSeconds,
            theme = theme,
            keepScreenAwake = keepAwake,
            showRecentlyTrained = prefs[Keys.SHOW_RECENTLY_TRAINED] ?: false
        )
    }

    suspend fun setWeightUnit(unit: WeightUnit) {
        context.settingsDataStore.edit { it[Keys.WEIGHT_UNIT] = unit.name }
    }

    suspend fun setRestTimerSeconds(seconds: Int) {
        context.settingsDataStore.edit { it[Keys.REST_TIMER_SECONDS] = seconds.coerceIn(10, 600) }
    }

    suspend fun setTheme(theme: AppThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setShowRecentlyTrained(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_RECENTLY_TRAINED] = enabled }
    }

    suspend fun setKeepScreenAwake(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.KEEP_SCREEN_AWAKE] = enabled }
    }
}
