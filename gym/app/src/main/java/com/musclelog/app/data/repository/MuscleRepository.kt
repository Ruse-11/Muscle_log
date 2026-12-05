package com.musclelog.app.data.repository

import com.musclelog.app.data.local.dao.MuscleDao
import com.musclelog.app.domain.model.Muscle
import com.musclelog.app.domain.model.MuscleSessionHistoryItem
import com.musclelog.app.domain.model.MuscleStatus
import com.musclelog.app.domain.util.WorkoutCalculations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MuscleRepository @Inject constructor(
    private val muscleDao: MuscleDao
) {
    fun observeAllMuscles(): Flow<List<Muscle>> =
        muscleDao.observeAllMuscles().map { list -> list.map { it.toDomain() } }

    fun observeGroups(): Flow<List<Muscle>> =
        muscleDao.observeGroups().map { list -> list.map { it.toDomain() } }

    fun observeChildMuscles(parentId: Long): Flow<List<Muscle>> =
        muscleDao.observeChildMuscles(parentId).map { list -> list.map { it.toDomain() } }

    fun observeLeafMuscles(): Flow<List<Muscle>> =
        muscleDao.observeLeafMuscles().map { list -> list.map { it.toDomain() } }

    fun observeMuscleById(muscleId: Long): Flow<Muscle?> =
        muscleDao.observeMuscleById(muscleId).map { it?.toDomain() }

    suspend fun getMuscleById(muscleId: Long): Muscle? =
        muscleDao.getMuscleById(muscleId)?.toDomain()

    suspend fun getMuscleByCode(code: String): Muscle? =
        muscleDao.getMuscleByCode(code)?.toDomain()

    fun observeMuscleStatuses(todayProvider: () -> LocalDate = { LocalDate.now() }): Flow<Map<Long, MuscleStatus>> {
        return combine(
            muscleDao.observeAllMuscles(),
            muscleDao.observeAllNodeStats()
        ) { muscles, statsRows ->
            val todayIso = todayProvider().toString()
            val statsById = statsRows.associateBy { it.muscleId }

            muscles.map { it.toDomain() }.associate { muscle ->
                val stats = statsById[muscle.id]
                val lastDate = stats?.lastTrainedDate
                val daysAgo = lastDate?.let { WorkoutCalculations.daysBetween(it, todayIso) }
                muscle.id to MuscleStatus(
                    muscle = muscle,
                    lastTrainedDate = lastDate,
                    daysSinceLastTrained = daysAgo,
                    trainedWithin48h = daysAgo != null && daysAgo <= 2,
                    exerciseCount = stats?.exerciseCount ?: 0,
                    sessionCount = stats?.sessionCount ?: 0,
                    workingSetCount = stats?.workingSetCount ?: 0,
                    totalReps = stats?.totalReps ?: 0,
                    totalVolumeKg = stats?.totalVolumeKg ?: 0.0
                )
            }
        }
    }

    fun observeSessionsForSubtree(nodePath: String): Flow<List<MuscleSessionHistoryItem>> =
        muscleDao.observeSessionsForSubtree(nodePath).map { rows -> rows.map { it.toDomain() } }

    /**
     * Resolves a breadcrumb chain from root group down to [muscleId] generically.
     */
    fun buildBreadcrumb(muscleId: Long, allMuscles: List<Muscle>): List<Muscle> {
        val byId = allMuscles.associateBy { it.id }
        val chain = mutableListOf<Muscle>()
        var cursor: Muscle? = byId[muscleId]
        val visited = HashSet<Long>()
        while (cursor != null && visited.add(cursor.id)) {
            chain.add(cursor)
            cursor = cursor.parentId?.let { byId[it] }
        }
        return chain.reversed()
    }
}
