package com.musclelog.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A workout split is a named plan made of days. Each day has a name, the muscle groups it targets,
 * and the exercises picked for it (ids of exercises from the library).
 */
@Serializable
data class SplitDay(
    val name: String,
    val muscleCodes: List<String> = emptyList(),
    val exerciseIds: List<Long> = emptyList()
)

@Serializable
data class Split(
    val id: String,
    val name: String,
    val isPreset: Boolean = false,
    val days: List<SplitDay> = emptyList()
)

@Serializable
data class SplitStore(val seeded: Boolean = false, val splits: List<Split> = emptyList())

/** The day the open workout was started from. */
@Serializable
data class ActiveDay(val splitId: String, val dayIndex: Int, val dayName: String)

object DefaultSplits {
    const val PPL_ID = "ppl"

    private val pushNames = listOf(
        "Barbell Bench Press", "Incline Dumbbell Press", "Cable Fly",
        "Overhead Press", "Lateral Raise",
        "Triceps Pushdown", "Skull Crusher"
    )
    private val pullNames = listOf(
        "Pull-up", "Barbell Row", "Lat Pulldown", "Seated Cable Row",
        "Barbell Curl", "Incline Dumbbell Curl", "Hammer Curl"
    )
    private val legNames = listOf(
        "Back Squat", "Leg Press", "Leg Extension",
        "Romanian Deadlift", "Leg Curl", "Hip Thrust", "Standing Calf Raise"
    )

    fun ppl(idOf: (String) -> Long?): Split = Split(
        id = PPL_ID,
        name = "Push / Pull / Legs",
        isPreset = true,
        days = listOf(
            SplitDay("Push", listOf("CHEST", "SHOULDERS", "TRICEPS"), pushNames.mapNotNull(idOf)),
            SplitDay("Pull", listOf("BACK", "BICEPS"), pullNames.mapNotNull(idOf)),
            SplitDay("Legs", listOf("LEGS"), legNames.mapNotNull(idOf))
        )
    )
}

private val Context.splitDataStore: DataStore<Preferences> by preferencesDataStore(name = "workout_splits")

@Singleton
class SplitRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val STORE = stringPreferencesKey("store")
        val ACTIVE = stringPreferencesKey("active_day")
        val LABELS = stringPreferencesKey("session_labels")
    }

    private fun Preferences.readStore(): SplitStore =
        this[Keys.STORE]?.let { runCatching { json.decodeFromString<SplitStore>(it) }.getOrNull() }
            ?: SplitStore()

    val splits: Flow<List<Split>> = context.splitDataStore.data.map { it.readStore().splits }

    val activeDay: Flow<ActiveDay?> = context.splitDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE]?.let { runCatching { json.decodeFromString<ActiveDay>(it) }.getOrNull() }
    }

    /** Day name each workout was started from (e.g. 7 -> "Push"), shown in History. */
    val sessionLabels: Flow<Map<Long, String>> = context.splitDataStore.data.map { prefs ->
        prefs[Keys.LABELS]?.let {
            runCatching { json.decodeFromString<Map<String, String>>(it) }.getOrNull()
        }?.mapKeys { it.key.toLongOrNull() ?: -1L }.orEmpty()
    }

    suspend fun setSessionLabel(sessionId: Long, label: String) {
        context.splitDataStore.edit { prefs ->
            val current = prefs[Keys.LABELS]?.let {
                runCatching { json.decodeFromString<Map<String, String>>(it) }.getOrNull()
            }.orEmpty()
            prefs[Keys.LABELS] = json.encodeToString(current + (sessionId.toString() to label))
        }
    }

    /** Creates the default Push / Pull / Legs split the first time. Safe to call repeatedly. */
    suspend fun ensureDefaults(idOf: (String) -> Long?) {
        context.splitDataStore.edit { prefs ->
            val store = prefs.readStore()
            if (!store.seeded) {
                prefs[Keys.STORE] = json.encodeToString(
                    SplitStore(seeded = true, splits = listOf(DefaultSplits.ppl(idOf)) + store.splits)
                )
            }
        }
    }

    /** Atomic read-modify-write of the whole list, so concurrent edits never overwrite each other. */
    suspend fun update(transform: (List<Split>) -> List<Split>) {
        context.splitDataStore.edit { prefs ->
            val store = prefs.readStore()
            prefs[Keys.STORE] = json.encodeToString(store.copy(seeded = true, splits = transform(store.splits)))
        }
    }

    suspend fun updateSplit(id: String, transform: (Split) -> Split) =
        update { list -> list.map { if (it.id == id) transform(it) else it } }

    suspend fun createSplit(name: String): String {
        val id = UUID.randomUUID().toString()
        update { it + Split(id = id, name = name, days = listOf(SplitDay("Day 1"))) }
        return id
    }

    suspend fun deleteSplit(id: String) = update { list -> list.filter { it.id != id || it.isPreset } }

    suspend fun setActiveDay(day: ActiveDay?) {
        context.splitDataStore.edit {
            if (day == null) it.remove(Keys.ACTIVE) else it[Keys.ACTIVE] = json.encodeToString(day)
        }
    }
}
