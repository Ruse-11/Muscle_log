package com.musclelog.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.musclelog.app.data.local.DatabaseMigrations
import com.musclelog.app.data.local.GymDatabase
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.data.repository.BackupRepository
import com.musclelog.app.data.repository.ExerciseRepository
import com.musclelog.app.data.repository.MuscleRepository
import com.musclelog.app.data.repository.WorkoutRepository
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
import java.io.File
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SubtreeRollupAndMigrationTest {

    private lateinit var context: Context
    private lateinit var db: GymDatabase
    private lateinit var muscleRepo: MuscleRepository
    private lateinit var exerciseRepo: ExerciseRepository
    private lateinit var workoutRepo: WorkoutRepository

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
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `exercise in BICEPS_LONG rolls up to BICEPS and not BICEPS_SHORT`() = runTest {
        val bicepsLong = muscleRepo.getMuscleByCode("BICEPS_LONG")!!
        val bicepsShort = muscleRepo.getMuscleByCode("BICEPS_SHORT")!!
        val biceps = muscleRepo.getMuscleByCode("BICEPS")!!

        exerciseRepo.saveExercise(
            name = "Drag Curl Test",
            primaryMuscleId = bicepsLong.id,
            secondaryMuscleIds = emptyList(),
            equipment = "Barbell",
            notes = null
        ).getOrThrow()

        val longList = exerciseRepo.observeActiveBySubtree(bicepsLong.path).first().map { it.name }
        val bicepsList = exerciseRepo.observeActiveBySubtree(biceps.path).first().map { it.name }
        val shortList = exerciseRepo.observeActiveBySubtree(bicepsShort.path).first().map { it.name }

        assertTrue(longList.contains("Drag Curl Test"))
        assertTrue(bicepsList.contains("Drag Curl Test"))
        assertFalse(shortList.contains("Drag Curl Test"))
    }

    @Test
    fun `exercises in QUADS_VASTUS_LATERALIS and HAMSTRINGS both roll up to LEGS once`() = runTest {
        val vastusLat = muscleRepo.getMuscleByCode("QUADS_VASTUS_LATERALIS")!!
        val hamstrings = muscleRepo.getMuscleByCode("HAMSTRINGS")!!
        val quads = muscleRepo.getMuscleByCode("QUADS")!!
        val legs = muscleRepo.getMuscleByCode("LEGS")!!

        val initialLegsCount = muscleRepo.observeMuscleStatuses().first()[legs.id]!!.exerciseCount

        exerciseRepo.saveExercise(
            name = "Hack Squat Narrow",
            primaryMuscleId = vastusLat.id,
            secondaryMuscleIds = listOf(quads.id),
            equipment = "Machine",
            notes = null
        ).getOrThrow()

        exerciseRepo.saveExercise(
            name = "Nordic Curl",
            primaryMuscleId = hamstrings.id,
            secondaryMuscleIds = emptyList(),
            equipment = "Bodyweight",
            notes = null
        ).getOrThrow()

        val legsList = exerciseRepo.observeActiveBySubtree(legs.path).first().map { it.name }
        val quadsList = exerciseRepo.observeActiveBySubtree(quads.path).first().map { it.name }

        assertTrue(legsList.contains("Hack Squat Narrow"))
        assertTrue(legsList.contains("Nordic Curl"))
        assertEquals(1, legsList.count { it == "Hack Squat Narrow" })
        assertTrue(quadsList.contains("Hack Squat Narrow"))
        assertFalse(quadsList.contains("Nordic Curl"))

        val updatedLegsCount = muscleRepo.observeMuscleStatuses().first()[legs.id]!!.exerciseCount
        assertEquals(initialLegsCount + 2, updatedLegsCount)
    }

    @Test
    fun `group volume sums distinct subtree sets and excludes warmup sets`() = runTest {
        val vastusLat = muscleRepo.getMuscleByCode("QUADS_VASTUS_LATERALIS")!!
        val hamstrings = muscleRepo.getMuscleByCode("HAMSTRINGS")!!
        val legs = muscleRepo.getMuscleByCode("LEGS")!!

        val ex1Id = exerciseRepo.saveExercise(
            name = "Vastus Squat",
            primaryMuscleId = vastusLat.id,
            secondaryMuscleIds = emptyList(),
            equipment = "Barbell",
            notes = null
        ).getOrThrow()

        val ex2Id = exerciseRepo.saveExercise(
            name = "Hamstring Curl Test",
            primaryMuscleId = hamstrings.id,
            secondaryMuscleIds = emptyList(),
            equipment = "Machine",
            notes = null
        ).getOrThrow()

        val today = LocalDate.of(2026, 12, 1)
        val se1 = workoutRepo.addExerciseToTodaySession(ex1Id, today = today, nowMillis = 1000L)
        workoutRepo.addSet(se1, reps = 10, weightKg = 40.0, isWarmup = true, nowMillis = 1001L)  // excluded
        workoutRepo.addSet(se1, reps = 10, weightKg = 100.0, isWarmup = false, nowMillis = 1002L) // 1000 kg

        val se2 = workoutRepo.addExerciseToTodaySession(ex2Id, today = today, nowMillis = 1003L)
        workoutRepo.addSet(se2, reps = 12, weightKg = 50.0, isWarmup = false, nowMillis = 1004L)  // 600 kg

        val legsStatus = muscleRepo.observeMuscleStatuses { today }.first()[legs.id]!!
        assertEquals(1600.0, legsStatus.totalVolumeKg, 0.001)
        assertEquals(2, legsStatus.workingSetCount)
        assertEquals(22, legsStatus.totalReps)
        assertEquals(1, legsStatus.sessionCount)
        assertEquals(today.toString(), legsStatus.lastTrainedDate)
    }

    @Test
    fun `primary BICEPS_LONG and secondary BICEPS_SHORT counts once in BICEPS and excludes volume from Short Head`() = runTest {
        val bicepsLong = muscleRepo.getMuscleByCode("BICEPS_LONG")!!
        val bicepsShort = muscleRepo.getMuscleByCode("BICEPS_SHORT")!!
        val biceps = muscleRepo.getMuscleByCode("BICEPS")!!

        val exId = exerciseRepo.saveExercise(
            name = "Incline Supinated Curl",
            primaryMuscleId = bicepsLong.id,
            secondaryMuscleIds = listOf(bicepsShort.id),
            equipment = "Dumbbell",
            notes = null
        ).getOrThrow()

        val today = LocalDate.of(2026, 12, 2)
        val seId = workoutRepo.addExerciseToTodaySession(exId, today = today, nowMillis = 2000L)
        workoutRepo.addSet(seId, reps = 10, weightKg = 20.0, isWarmup = false, nowMillis = 2001L) // 200 kg

        val statuses = muscleRepo.observeMuscleStatuses { today }.first()
        val bicepsStatus = statuses[biceps.id]!!
        val longStatus = statuses[bicepsLong.id]!!
        val shortStatus = statuses[bicepsShort.id]!!

        // Primary exercise counted once in Biceps list
        val bicepsList = exerciseRepo.observeActiveBySubtree(biceps.path).first()
        assertEquals(1, bicepsList.count { it.id == exId })

        // Volume counted in Long Head and Biceps (once!), NOT in Short Head
        assertEquals(200.0, longStatus.totalVolumeKg, 0.001)
        assertEquals(200.0, bicepsStatus.totalVolumeKg, 0.001)
        assertEquals(0.0, shortStatus.totalVolumeKg, 0.001)
        assertEquals(0, shortStatus.workingSetCount)
    }

    @Test
    fun `group level exercise shows in group list and not in child chips`() = runTest {
        val biceps = muscleRepo.getMuscleByCode("BICEPS")!!
        val bicepsLong = muscleRepo.getMuscleByCode("BICEPS_LONG")!!
        val bicepsShort = muscleRepo.getMuscleByCode("BICEPS_SHORT")!!
        val bicepsBrach = muscleRepo.getMuscleByCode("BICEPS_BRACHIALIS")!!

        val bicepsList = exerciseRepo.observeActiveBySubtree(biceps.path).first().map { it.name }
        assertTrue(bicepsList.contains("Barbell Curl"))

        assertFalse(exerciseRepo.observeActiveBySubtree(bicepsLong.path).first().any { it.name == "Barbell Curl" })
        assertFalse(exerciseRepo.observeActiveBySubtree(bicepsShort.path).first().any { it.name == "Barbell Curl" })
        assertFalse(exerciseRepo.observeActiveBySubtree(bicepsBrach.path).first().any { it.name == "Barbell Curl" })
    }

    @Test
    fun `migration 1 to 2 preserves logged sets remaps ARMS to BICEPS and builds tree paths`() = runTest {
        val dbFile = File(context.cacheDir, "migration_test_v1_v2.db")
        if (dbFile.exists()) dbFile.delete()

        // Create authentic v1 SQLite database matching schema 1.json
        val v1Helper = object : SQLiteOpenHelper(context, dbFile.absolutePath, null, 1) {
            override fun onCreate(sDb: SQLiteDatabase) {
                sDb.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `muscle` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `code` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `parentId` INTEGER,
                        `sortOrder` INTEGER NOT NULL,
                        FOREIGN KEY(`parentId`) REFERENCES `muscle`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )
                sDb.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_muscle_code` ON `muscle` (`code`)")
                sDb.execSQL("CREATE INDEX IF NOT EXISTS `index_muscle_parentId` ON `muscle` (`parentId`)")

                sDb.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `exercise` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `primaryMuscleId` INTEGER NOT NULL,
                        `equipment` TEXT,
                        `notes` TEXT,
                        `isArchived` INTEGER NOT NULL,
                        `isSeeded` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`primaryMuscleId`) REFERENCES `muscle`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )
                sDb.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_primaryMuscleId` ON `exercise` (`primaryMuscleId`)")
                sDb.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_name` ON `exercise` (`name`)")

                sDb.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `exercise_secondary_muscle` (
                        `exerciseId` INTEGER NOT NULL,
                        `muscleId` INTEGER NOT NULL,
                        PRIMARY KEY(`exerciseId`, `muscleId`),
                        FOREIGN KEY(`exerciseId`) REFERENCES `exercise`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`muscleId`) REFERENCES `muscle`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )
                sDb.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_secondary_muscle_muscleId` ON `exercise_secondary_muscle` (`muscleId`)")

                sDb.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `workout_session` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `date` TEXT NOT NULL,
                        `startedAt` INTEGER NOT NULL,
                        `endedAt` INTEGER,
                        `notes` TEXT
                    )
                    """.trimIndent()
                )
                sDb.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_session_date` ON `workout_session` (`date`)")

                sDb.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `session_exercise` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sessionId` INTEGER NOT NULL,
                        `exerciseId` INTEGER NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `notes` TEXT,
                        FOREIGN KEY(`sessionId`) REFERENCES `workout_session`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`exerciseId`) REFERENCES `exercise`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                sDb.execSQL("CREATE INDEX IF NOT EXISTS `index_session_exercise_sessionId` ON `session_exercise` (`sessionId`)")
                sDb.execSQL("CREATE INDEX IF NOT EXISTS `index_session_exercise_exerciseId` ON `session_exercise` (`exerciseId`)")

                sDb.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `set_entry` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sessionExerciseId` INTEGER NOT NULL,
                        `setNumber` INTEGER NOT NULL,
                        `reps` INTEGER NOT NULL,
                        `weightKg` REAL NOT NULL,
                        `isWarmup` INTEGER NOT NULL,
                        `completedAt` INTEGER NOT NULL,
                        FOREIGN KEY(`sessionExerciseId`) REFERENCES `session_exercise`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                sDb.execSQL("CREATE INDEX IF NOT EXISTS `index_set_entry_sessionExerciseId` ON `set_entry` (`sessionExerciseId`)")

                // Seed v1 ARMS -> BICEPS/TRICEPS/FOREARMS and LEGS -> QUADS
                sDb.execSQL("INSERT INTO muscle (id, code, name, parentId, sortOrder) VALUES (1, 'ARMS', 'Arms', NULL, 4)")
                sDb.execSQL("INSERT INTO muscle (id, code, name, parentId, sortOrder) VALUES (2, 'BICEPS', 'Biceps', 1, 401)")
                sDb.execSQL("INSERT INTO muscle (id, code, name, parentId, sortOrder) VALUES (3, 'TRICEPS', 'Triceps', 1, 402)")
                sDb.execSQL("INSERT INTO muscle (id, code, name, parentId, sortOrder) VALUES (4, 'FOREARMS', 'Forearms', 1, 403)")
                sDb.execSQL("INSERT INTO muscle (id, code, name, parentId, sortOrder) VALUES (5, 'LEGS', 'Legs', NULL, 6)")
                sDb.execSQL("INSERT INTO muscle (id, code, name, parentId, sortOrder) VALUES (6, 'QUADS', 'Quads', 5, 601)")

                // Seeded exercise + user exercise on ARMS + user exercise on BICEPS + logged sets
                sDb.execSQL("INSERT INTO exercise (id, name, primaryMuscleId, equipment, notes, isArchived, isSeeded, createdAt) VALUES (10, 'Preacher Curl', 2, 'Barbell', NULL, 0, 1, 1000)")
                sDb.execSQL("INSERT INTO exercise (id, name, primaryMuscleId, equipment, notes, isArchived, isSeeded, createdAt) VALUES (11, 'Custom Arm Superset', 1, 'Dumbbell', NULL, 0, 0, 1001)")
                sDb.execSQL("INSERT INTO exercise (id, name, primaryMuscleId, equipment, notes, isArchived, isSeeded, createdAt) VALUES (12, 'User Concentration Curl', 2, 'Dumbbell', NULL, 0, 0, 1002)")
                sDb.execSQL("INSERT INTO exercise_secondary_muscle (exerciseId, muscleId) VALUES (12, 1)")

                sDb.execSQL("INSERT INTO workout_session (id, date, startedAt, endedAt, notes) VALUES (100, '2026-11-10', 5000, 6000, 'Arm day')")
                sDb.execSQL("INSERT INTO session_exercise (id, sessionId, exerciseId, orderIndex, notes) VALUES (200, 100, 12, 0, 'Felt great')")
                sDb.execSQL("INSERT INTO set_entry (id, sessionExerciseId, setNumber, reps, weightKg, isWarmup, completedAt) VALUES (300, 200, 1, 12, 15.0, 0, 5100)")
                sDb.execSQL("INSERT INTO set_entry (id, sessionExerciseId, setNumber, reps, weightKg, isWarmup, completedAt) VALUES (301, 200, 2, 10, 17.5, 0, 5200)")
            }

            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        v1Helper.writableDatabase.close()
        v1Helper.close()

        // Open with Room v2 + MIGRATION_1_2
        val migratedDb = Room.databaseBuilder(context, GymDatabase::class.java, dbFile.absolutePath)
            .addMigrations(DatabaseMigrations.MIGRATION_1_2)
            .addCallback(GymDatabase.createCallback())
            .allowMainThreadQueries()
            .build()

        try {
            val mMuscleRepo = MuscleRepository(migratedDb.muscleDao())
            val mExerciseRepo = ExerciseRepository(migratedDb.exerciseDao(), migratedDb.muscleDao())
            val mWorkoutRepo = WorkoutRepository(migratedDb.workoutDao())

            // ARMS is gone; BICEPS, TRICEPS, FOREARMS are top-level groups
            assertNull(mMuscleRepo.getMuscleByCode("ARMS"))
            val biceps = mMuscleRepo.getMuscleByCode("BICEPS")!!
            val triceps = mMuscleRepo.getMuscleByCode("TRICEPS")!!
            val forearms = mMuscleRepo.getMuscleByCode("FOREARMS")!!
            assertNull(biceps.parentId)
            assertNull(triceps.parentId)
            assertNull(forearms.parentId)
            assertEquals(0, biceps.depth)
            assertEquals("/${biceps.id}/", biceps.path)

            val bicepsShort = mMuscleRepo.getMuscleByCode("BICEPS_SHORT")!!
            assertEquals(1, bicepsShort.depth)
            assertEquals("/${biceps.id}/${bicepsShort.id}/", bicepsShort.path)

            // Seeded Preacher Curl moved to BICEPS_SHORT; Custom Arm Superset remapped from ARMS -> BICEPS
            val preacher = mExerciseRepo.getExerciseById(10L)!!
            assertEquals("BICEPS_SHORT", preacher.primaryMuscle.code)
            val customArm = mExerciseRepo.getExerciseById(11L)!!
            assertEquals("BICEPS", customArm.primaryMuscle.code)

            // User Concentration Curl and its logged sets are 100% intact
            val sessions = mWorkoutRepo.observeAllSessions().first()
            assertEquals(1, sessions.size)
            assertEquals(2, sessions.first().exercises.first().sets.size)
            assertEquals(17.5, sessions.first().exercises.first().sets[1].weightKg, 0.001)

            // Roll-up volume for BICEPS includes User Concentration Curl (12*15 + 10*17.5 = 355 kg)
            val bicepsStatus = mMuscleRepo.observeMuscleStatuses { LocalDate.of(2026, 11, 12) }.first()[biceps.id]!!
            assertEquals(355.0, bicepsStatus.totalVolumeKg, 0.001)

            // Old v1 JSON backup with ARMS code still imports cleanly
            val settings = SettingsRepository(context)
            val backupRepo = BackupRepository(migratedDb, migratedDb.muscleDao(), migratedDb.exerciseDao(), migratedDb.workoutDao(), settings)
            val v1LegacyJson = """
                {
                  "schemaVersion": 1,
                  "exportedAt": 1000,
                  "appVersion": "1.0.0",
                  "settings": { "weightUnit": "KG", "restTimerSeconds": 90, "theme": "DARK", "keepScreenAwake": true },
                  "exercises": [
                    { "originalId": 1, "name": "Legacy Arm Curl", "primaryMuscleCode": "ARMS", "secondaryMuscleCodes": [], "isArchived": false, "isSeeded": false, "createdAt": 1000 }
                  ],
                  "sessions": []
                }
            """.trimIndent()
            val importResult = backupRepo.importFromJson(v1LegacyJson)
            assertTrue(importResult.isSuccess)
            assertNotNull(
                mExerciseRepo.observeActiveExercises().first().firstOrNull { it.name == "Legacy Arm Curl" }
            )
        } finally {
            migratedDb.close()
            dbFile.delete()
        }
    }
}
