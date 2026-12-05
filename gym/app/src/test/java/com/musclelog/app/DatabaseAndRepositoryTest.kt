package com.musclelog.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.musclelog.app.data.local.DatabaseSeeder
import com.musclelog.app.data.local.GymDatabase
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.data.repository.BackupRepository
import com.musclelog.app.data.repository.ExerciseRepository
import com.musclelog.app.data.repository.MuscleRepository
import com.musclelog.app.data.repository.WorkoutRepository
import com.musclelog.app.domain.model.WeightUnit
import com.musclelog.app.ui.body.BodyViewModel
import com.musclelog.app.ui.body.MeshMapLoader
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DatabaseAndRepositoryTest {

    private lateinit var context: Context
    private lateinit var db: GymDatabase
    private lateinit var muscleRepo: MuscleRepository
    private lateinit var exerciseRepo: ExerciseRepository
    private lateinit var workoutRepo: WorkoutRepository
    private lateinit var settingsRepo: SettingsRepository
    private lateinit var backupRepo: BackupRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, GymDatabase::class.java)
            .addCallback(GymDatabase.createCallback())
            .allowMainThreadQueries()
            .build()

        muscleRepo = MuscleRepository(db.muscleDao())
        exerciseRepo = ExerciseRepository(db.exerciseDao(), db.muscleDao())
        workoutRepo = WorkoutRepository(db.workoutDao())
        settingsRepo = SettingsRepository(context)
        backupRepo = BackupRepository(db, db.muscleDao(), db.exerciseDao(), db.workoutDao(), settingsRepo)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `database seeds 8 groups full 3-level tree and starter exercises idempotently`() = runTest {
        val muscles = muscleRepo.observeAllMuscles().first()
        val groups = muscles.filter { it.isGroup }

        assertEquals(8, groups.size)
        assertEquals(
            listOf("CHEST", "SHOULDERS", "BICEPS", "TRICEPS", "LEGS", "BACK", "CORE", "FOREARMS"),
            groups.map { it.code }
        )

        val quadsParts = muscles.filter { it.code.startsWith("QUADS_") }
        assertEquals(4, quadsParts.size)
        assertTrue(quadsParts.all { it.depth == 2 })

        val exercises = exerciseRepo.observeActiveExercises().first()
        assertEquals(DatabaseSeeder.starterExercises.size, exercises.size)

        // Idempotent re-seed check
        DatabaseSeeder.seedIfEmpty(db.openHelper.writableDatabase)
        assertEquals(muscles.size, muscleRepo.observeAllMuscles().first().size)
        assertEquals(DatabaseSeeder.starterExercises.size, exerciseRepo.observeActiveExercises().first().size)
    }

    @Test
    fun `mesh map codes all exist in seeded muscle table and all leaf muscles are reachable`() = runTest {
        val meshLoader = MeshMapLoader(context)
        assertEquals("z-anatomy-muscles.glb", meshLoader.getModelAssetName())
        assertTrue(meshLoader.hasGlbAsset())
        assertFalse(context.assets.list("")?.contains("body_muscles.glb") == true)

        // Verify GLB header has no unsupported required extensions (decompressed & dequantized for Filament)
        val glbHeaderText = context.assets.open("z-anatomy-muscles.glb").use { stream ->
            val header = ByteArray(12)
            stream.read(header)
            val jsonLen = ((header[11].toInt() and 0xFF) shl 24) // read chunk header below
            val chunkHeader = ByteArray(8)
            stream.read(chunkHeader)
            val len = (chunkHeader[0].toInt() and 0xFF) or
                ((chunkHeader[1].toInt() and 0xFF) shl 8) or
                ((chunkHeader[2].toInt() and 0xFF) shl 16) or
                ((chunkHeader[3].toInt() and 0xFF) shl 24)
            val jsonBytes = ByteArray(len)
            var offset = 0
            while (offset < len) {
                val r = stream.read(jsonBytes, offset, len - offset)
                if (r <= 0) break
                offset += r
            }
            String(jsonBytes, Charsets.UTF_8)
        }
        assertFalse(glbHeaderText.contains("EXT_meshopt_compression"))
        assertFalse(glbHeaderText.contains("KHR_mesh_quantization"))

        val rawMap = meshLoader.loadRawMeshMap()
        val tappableMap = meshLoader.loadMeshMap()

        assertEquals(462, rawMap.size)
        assertTrue(rawMap.values.any { it == null })
        assertTrue(tappableMap.isNotEmpty())
        assertFalse(tappableMap.containsKey("STR-MUS-0005")) // decorative null ignored

        val allMuscles = muscleRepo.observeAllMuscles().first()
        val musclesByCode = allMuscles.associateBy { it.code }
        val leafMuscles = muscleRepo.observeLeafMuscles().first()

        // Every non-null code in mesh_map.json exists in the seeded muscle table
        tappableMap.forEach { (meshName, code) ->
            assertNotNull("Mesh $meshName references unknown muscle code $code", musclesByCode[code])
            assertNotNull(
                "Mesh $meshName ($code) should resolve",
                BodyViewModel.resolveCodeWithFallback(code, musclesByCode)
            )
        }

        // Every seeded leaf muscle is reachable from mesh_map.json
        val mappedCodes = tappableMap.values.toSet()
        leafMuscles.forEach { leaf ->
            assertTrue(
                "Seeded leaf muscle ${leaf.code} (${leaf.name}) should be reachable from mesh_map.json",
                leaf.code in mappedCodes
            )
        }

        // Unknown deeper sub-code falls back to nearest known parent without crashing
        val bicepsLongId = muscleRepo.getMuscleByCode("BICEPS_LONG")!!.id
        val bicepsId = muscleRepo.getMuscleByCode("BICEPS")!!.id
        assertEquals(bicepsLongId, BodyViewModel.resolveCodeWithFallback("BICEPS_LONG_INNER", musclesByCode)?.id)
        assertEquals(bicepsId, BodyViewModel.resolveCodeWithFallback("ARMS", musclesByCode)?.id)
        assertNull(BodyViewModel.resolveCodeWithFallback("COMPLETELY_UNKNOWN_CODE", musclesByCode))
    }

    @Test
    fun `tapping quad vs legs filters subtree exercises accurately`() = runTest {
        val quads = muscleRepo.getMuscleByCode("QUADS")!!
        val legs = muscleRepo.getMuscleByCode("LEGS")!!

        val quadExercises = exerciseRepo.observeActiveBySubtree(quads.path).first()
        val legExercises = exerciseRepo.observeActiveBySubtree(legs.path).first()

        assertTrue(quadExercises.any { it.name == "Back Squat" })
        assertFalse(quadExercises.any { it.name == "Standing Calf Raise" })
        assertTrue(legExercises.any { it.name == "Back Squat" })
        assertTrue(legExercises.any { it.name == "Standing Calf Raise" })
        assertTrue(legExercises.size > quadExercises.size)
    }

    @Test
    fun `exercise validation allows group-level primary muscle and rejects duplicates`() = runTest {
        val biceps = muscleRepo.getMuscleByCode("BICEPS")!!
        val bicepsLong = muscleRepo.getMuscleByCode("BICEPS_LONG")!!

        val dupResult = exerciseRepo.saveExercise(
            name = "  barbell curl ",
            primaryMuscleId = biceps.id,
            secondaryMuscleIds = emptyList(),
            equipment = "Barbell",
            notes = null
        )
        assertTrue(dupResult.isFailure)

        // Group-level primary muscle is valid
        val groupResult = exerciseRepo.saveExercise(
            name = "EZ Bar Spider Curl",
            primaryMuscleId = biceps.id,
            secondaryMuscleIds = emptyList(),
            equipment = "EZ Bar",
            notes = null
        )
        assertTrue(groupResult.isSuccess)

        // Part-level primary muscle is valid
        val partResult = exerciseRepo.saveExercise(
            name = "Bayesian Cable Curl",
            primaryMuscleId = bicepsLong.id,
            secondaryMuscleIds = emptyList(),
            equipment = "Cable",
            notes = "Behind torso"
        )
        assertTrue(partResult.isSuccess)
    }

    @Test
    fun `workout logging previous performance stale session close and json restore`() = runTest {
        val bench = exerciseRepo.observeActiveExercises().first().first { it.name == "Barbell Bench Press" }

        val day1 = LocalDate.of(2026, 11, 1)
        val day2 = LocalDate.of(2026, 11, 4)

        val s1Id = workoutRepo.startOrGetTodaySession(today = day1, nowMillis = 1_000_000L)
        val se1Id = workoutRepo.addExerciseToTodaySession(bench.id, today = day1, nowMillis = 1_000_000L)
        workoutRepo.addSet(se1Id, reps = 10, weightKg = 60.0, isWarmup = false, nowMillis = 1_010_000L)
        workoutRepo.addSet(se1Id, reps = 8, weightKg = 65.0, isWarmup = false, nowMillis = 1_020_000L)

        val s2Id = workoutRepo.startOrGetTodaySession(today = day2, nowMillis = 2_000_000L)
        assertTrue(s2Id != s1Id)
        val closedS1 = workoutRepo.observeSessionById(s1Id).first()!!
        assertEquals(1_020_000L, closedS1.endedAt)

        val s2 = workoutRepo.observeSessionById(s2Id).first()!!
        val prev = workoutRepo.observePreviousPerformance(
            exerciseId = bench.id,
            currentSessionId = s2.id,
            currentSessionDate = s2.date,
            currentSessionStartedAt = s2.startedAt
        ).first()
        assertNotNull(prev)
        assertEquals(2, prev!!.sets.size)
        assertEquals(65.0, prev.sets[1].weightKg, 0.001)

        val se2Id = workoutRepo.addExerciseToTodaySession(bench.id, today = day2, nowMillis = 2_000_000L)
        val setId = workoutRepo.addSet(se2Id, reps = 6, weightKg = 70.0, isWarmup = false, nowMillis = 2_010_000L).getOrThrow()
        val deleted = workoutRepo.deleteSet(setId)!!
        assertEquals(0, workoutRepo.observeSessionById(s2Id).first()!!.exercises.first().sets.size)
        workoutRepo.restoreSet(deleted)
        assertEquals(1, workoutRepo.observeSessionById(s2Id).first()!!.exercises.first().sets.size)

        settingsRepo.setWeightUnit(WeightUnit.LB)
        val exportedJson = backupRepo.exportToJson()
        val exportedCsv = backupRepo.exportToCsv()
        assertTrue(exportedCsv.contains("Barbell Bench Press"))

        db.workoutDao().clearAllWorkoutData()
        assertEquals(0, workoutRepo.observeAllSessions().first().size)
        assertNull(workoutRepo.observeOpenSession().first())

        settingsRepo.setWeightUnit(WeightUnit.KG)
        val importRes = backupRepo.importFromJson(exportedJson)
        assertTrue(importRes.isSuccess)
        val summary = importRes.getOrThrow()
        assertEquals(2, summary.sessionCount)
        assertEquals(3, summary.setCount)
        assertEquals(WeightUnit.LB, settingsRepo.settings.first().weightUnit)
        assertEquals(2, workoutRepo.observeAllSessions().first().size)
    }
}
