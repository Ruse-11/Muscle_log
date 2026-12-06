package com.musclelog.app.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Idempotent, recursive database seeder for the muscle hierarchy tree and starter exercises.
 * Supports arbitrary tree depth via MuscleNodeSeed.
 */
object DatabaseSeeder {

    data class MuscleNodeSeed(
        val code: String,
        val name: String,
        val sortOrder: Int,
        val children: List<MuscleNodeSeed> = emptyList()
    )

    data class ExerciseSeed(
        val name: String,
        val primaryCode: String,
        val secondaryCodes: List<String> = emptyList(),
        val equipment: String? = null
    )

    val muscleTree: List<MuscleNodeSeed> = listOf(
        MuscleNodeSeed(
            code = "CHEST",
            name = "Chest",
            sortOrder = 1,
            children = listOf(
                MuscleNodeSeed("CHEST_UPPER", "Upper Chest", 101),
                MuscleNodeSeed("CHEST_MID", "Mid Chest", 102),
                MuscleNodeSeed("CHEST_LOWER", "Lower Chest", 103)
            )
        ),
        MuscleNodeSeed(
            code = "SHOULDERS",
            name = "Shoulders",
            sortOrder = 2,
            children = listOf(
                MuscleNodeSeed("DELT_FRONT", "Front Delts", 201),
                MuscleNodeSeed("DELT_SIDE", "Side Delts", 202),
                MuscleNodeSeed("DELT_REAR", "Rear Delts", 203)
            )
        ),
        MuscleNodeSeed(
            code = "BICEPS",
            name = "Biceps",
            sortOrder = 3,
            children = listOf(
                MuscleNodeSeed("BICEPS_LONG", "Long Head", 301),
                MuscleNodeSeed("BICEPS_SHORT", "Short Head", 302),
                MuscleNodeSeed("BICEPS_BRACHIALIS", "Brachialis", 303)
            )
        ),
        MuscleNodeSeed(
            code = "TRICEPS",
            name = "Triceps",
            sortOrder = 4,
            children = listOf(
                MuscleNodeSeed("TRICEPS_LONG", "Long Head", 401),
                MuscleNodeSeed("TRICEPS_LATERAL", "Lateral Head", 402),
                MuscleNodeSeed("TRICEPS_MEDIAL", "Medial Head", 403)
            )
        ),
        MuscleNodeSeed(
            code = "LEGS",
            name = "Legs",
            sortOrder = 5,
            children = listOf(
                MuscleNodeSeed(
                    code = "QUADS",
                    name = "Quads",
                    sortOrder = 501,
                    children = listOf(
                        MuscleNodeSeed("QUADS_RECTUS_FEMORIS", "Rectus Femoris", 5011),
                        MuscleNodeSeed("QUADS_VASTUS_LATERALIS", "Vastus Lateralis", 5012),
                        MuscleNodeSeed("QUADS_VASTUS_MEDIALIS", "Vastus Medialis", 5013),
                        MuscleNodeSeed("QUADS_VASTUS_INTERMEDIUS", "Vastus Intermedius", 5014)
                    )
                ),
                MuscleNodeSeed("HAMSTRINGS", "Hamstrings", 502),
                MuscleNodeSeed("GLUTES", "Glutes", 503),
                MuscleNodeSeed("CALVES", "Calves", 504),
                MuscleNodeSeed("ADDUCTORS", "Adductors", 505),
                MuscleNodeSeed("ABDUCTORS", "Abductors", 506)
            )
        ),
        MuscleNodeSeed(
            code = "BACK",
            name = "Back",
            sortOrder = 6,
            children = listOf(
                MuscleNodeSeed("LATS", "Lats", 601),
                MuscleNodeSeed("TRAPS", "Traps", 602),
                MuscleNodeSeed("RHOMBOIDS", "Rhomboids", 603),
                MuscleNodeSeed("LOWER_BACK", "Lower Back", 604)
            )
        ),
        MuscleNodeSeed(
            code = "CORE",
            name = "Core",
            sortOrder = 7,
            children = listOf(
                MuscleNodeSeed("ABS", "Abs", 701),
                MuscleNodeSeed("OBLIQUES", "Obliques", 702)
            )
        ),
        MuscleNodeSeed(
            code = "FOREARMS",
            name = "Forearms",
            sortOrder = 8
        )
    )

    val starterExercises: List<ExerciseSeed> = listOf(
        // Chest
        ExerciseSeed("Barbell Bench Press", "CHEST_MID", listOf("DELT_FRONT", "TRICEPS_LATERAL"), "Barbell"),
        ExerciseSeed("Incline Dumbbell Press", "CHEST_UPPER", listOf("DELT_FRONT", "TRICEPS_LATERAL"), "Dumbbell"),
        ExerciseSeed("Cable Fly", "CHEST_MID", listOf("CHEST_UPPER"), "Cable"),
        ExerciseSeed("Decline Press", "CHEST_LOWER", listOf("TRICEPS_LATERAL"), "Barbell"),

        // Back
        ExerciseSeed("Pull-up", "LATS", listOf("BICEPS", "RHOMBOIDS"), "Bodyweight"),
        ExerciseSeed("Lat Pulldown", "LATS", listOf("BICEPS"), "Cable"),
        ExerciseSeed("Barbell Row", "RHOMBOIDS", listOf("LATS", "BICEPS", "LOWER_BACK"), "Barbell"),
        ExerciseSeed("Seated Cable Row", "RHOMBOIDS", listOf("LATS", "BICEPS"), "Cable"),
        ExerciseSeed("Deadlift", "LOWER_BACK", listOf("GLUTES", "HAMSTRINGS", "TRAPS"), "Barbell"),
        ExerciseSeed("Back Extension", "LOWER_BACK", listOf("GLUTES", "HAMSTRINGS"), "Bodyweight"),

        // Shoulders
        ExerciseSeed("Overhead Press", "DELT_FRONT", listOf("DELT_SIDE", "TRICEPS_LONG"), "Barbell"),
        ExerciseSeed("Lateral Raise", "DELT_SIDE", emptyList(), "Dumbbell"),
        ExerciseSeed("Face Pull", "DELT_REAR", listOf("TRAPS", "RHOMBOIDS"), "Cable"),
        ExerciseSeed("Rear Delt Fly", "DELT_REAR", listOf("RHOMBOIDS"), "Dumbbell"),

        // Biceps, Triceps, Forearms
        ExerciseSeed("Barbell Curl", "BICEPS", listOf("FOREARMS"), "Barbell"),
        ExerciseSeed("Incline Dumbbell Curl", "BICEPS_LONG", listOf("FOREARMS"), "Dumbbell"),
        ExerciseSeed("Preacher Curl", "BICEPS_SHORT", listOf("FOREARMS"), "Barbell"),
        ExerciseSeed("Hammer Curl", "BICEPS_BRACHIALIS", listOf("FOREARMS"), "Dumbbell"),
        ExerciseSeed("Triceps Pushdown", "TRICEPS_LATERAL", emptyList(), "Cable"),
        ExerciseSeed("Skull Crusher", "TRICEPS_LONG", emptyList(), "Barbell"),
        ExerciseSeed("Wrist Curl", "FOREARMS", emptyList(), "Dumbbell"),

        // Core
        ExerciseSeed("Crunch", "ABS", emptyList(), "Bodyweight"),
        ExerciseSeed("Hanging Leg Raise", "ABS", emptyList(), "Bodyweight"),
        ExerciseSeed("Plank", "ABS", listOf("OBLIQUES"), "Bodyweight"),
        ExerciseSeed("Russian Twist", "OBLIQUES", listOf("ABS"), "Bodyweight"),

        // Legs
        ExerciseSeed("Back Squat", "QUADS", listOf("GLUTES", "HAMSTRINGS"), "Barbell"),
        ExerciseSeed("Leg Press", "QUADS", listOf("GLUTES"), "Machine"),
        ExerciseSeed("Leg Extension", "QUADS", emptyList(), "Machine"),
        ExerciseSeed("Romanian Deadlift", "HAMSTRINGS", listOf("GLUTES", "LOWER_BACK"), "Barbell"),
        ExerciseSeed("Leg Curl", "HAMSTRINGS", emptyList(), "Machine"),
        ExerciseSeed("Hip Thrust", "GLUTES", listOf("HAMSTRINGS"), "Barbell"),
        ExerciseSeed("Standing Calf Raise", "CALVES", emptyList(), "Machine")
    )

    /** Extra starter exercises (added to existing installs too, by name, once). */
    private val moreExercises: List<ExerciseSeed> = listOf(
        // Chest
        ExerciseSeed("Flat Dumbbell Press", "CHEST_MID", listOf("DELT_FRONT", "TRICEPS_LATERAL"), "Dumbbell"),
        ExerciseSeed("Incline Barbell Press", "CHEST_UPPER", listOf("DELT_FRONT", "TRICEPS_LATERAL"), "Barbell"),
        ExerciseSeed("Machine Chest Press", "CHEST_MID", listOf("TRICEPS_LATERAL"), "Machine"),
        ExerciseSeed("Push-up", "CHEST_MID", listOf("DELT_FRONT", "TRICEPS_LATERAL"), "Bodyweight"),
        ExerciseSeed("Pec Deck Fly", "CHEST_MID", emptyList(), "Machine"),
        ExerciseSeed("Low-to-High Cable Fly", "CHEST_UPPER", emptyList(), "Cable"),
        ExerciseSeed("High-to-Low Cable Fly", "CHEST_LOWER", emptyList(), "Cable"),
        ExerciseSeed("Incline Dumbbell Fly", "CHEST_UPPER", emptyList(), "Dumbbell"),
        ExerciseSeed("Chest Dip", "CHEST_LOWER", listOf("TRICEPS_LATERAL"), "Bodyweight"),
        // Back
        ExerciseSeed("Chin-up", "LATS", listOf("BICEPS"), "Bodyweight"),
        ExerciseSeed("One-Arm Dumbbell Row", "LATS", listOf("BICEPS", "RHOMBOIDS"), "Dumbbell"),
        ExerciseSeed("Close-Grip Pulldown", "LATS", listOf("BICEPS"), "Cable"),
        ExerciseSeed("Straight-Arm Pulldown", "LATS", emptyList(), "Cable"),
        ExerciseSeed("T-Bar Row", "RHOMBOIDS", listOf("LATS", "BICEPS"), "Barbell"),
        ExerciseSeed("Chest-Supported Row", "RHOMBOIDS", listOf("LATS", "DELT_REAR"), "Machine"),
        ExerciseSeed("Inverted Row", "RHOMBOIDS", listOf("BICEPS"), "Bodyweight"),
        ExerciseSeed("Barbell Shrug", "TRAPS", emptyList(), "Barbell"),
        ExerciseSeed("Dumbbell Shrug", "TRAPS", emptyList(), "Dumbbell"),
        ExerciseSeed("Rack Pull", "TRAPS", listOf("LOWER_BACK", "GLUTES"), "Barbell"),
        ExerciseSeed("Good Morning", "LOWER_BACK", listOf("HAMSTRINGS", "GLUTES"), "Barbell"),
        // Shoulders
        ExerciseSeed("Dumbbell Shoulder Press", "DELT_FRONT", listOf("DELT_SIDE", "TRICEPS_LONG"), "Dumbbell"),
        ExerciseSeed("Arnold Press", "DELT_FRONT", listOf("DELT_SIDE"), "Dumbbell"),
        ExerciseSeed("Machine Shoulder Press", "DELT_FRONT", listOf("DELT_SIDE", "TRICEPS_LONG"), "Machine"),
        ExerciseSeed("Front Raise", "DELT_FRONT", emptyList(), "Dumbbell"),
        ExerciseSeed("Cable Lateral Raise", "DELT_SIDE", emptyList(), "Cable"),
        ExerciseSeed("Upright Row", "DELT_SIDE", listOf("TRAPS"), "Barbell"),
        ExerciseSeed("Reverse Pec Deck", "DELT_REAR", listOf("RHOMBOIDS"), "Machine"),
        ExerciseSeed("Bent-Over Lateral Raise", "DELT_REAR", emptyList(), "Dumbbell"),
        // Biceps
        ExerciseSeed("Dumbbell Curl", "BICEPS", listOf("FOREARMS"), "Dumbbell"),
        ExerciseSeed("EZ-Bar Curl", "BICEPS", listOf("FOREARMS"), "Barbell"),
        ExerciseSeed("Cable Curl", "BICEPS", emptyList(), "Cable"),
        ExerciseSeed("Bayesian Cable Curl", "BICEPS_LONG", emptyList(), "Cable"),
        ExerciseSeed("Concentration Curl", "BICEPS_SHORT", emptyList(), "Dumbbell"),
        ExerciseSeed("Spider Curl", "BICEPS_SHORT", emptyList(), "Dumbbell"),
        ExerciseSeed("Cross-Body Hammer Curl", "BICEPS_BRACHIALIS", listOf("FOREARMS"), "Dumbbell"),
        ExerciseSeed("Reverse Curl", "BICEPS_BRACHIALIS", listOf("FOREARMS"), "Barbell"),
        // Triceps
        ExerciseSeed("Rope Pushdown", "TRICEPS_LATERAL", emptyList(), "Cable"),
        ExerciseSeed("Reverse-Grip Pushdown", "TRICEPS_MEDIAL", emptyList(), "Cable"),
        ExerciseSeed("Overhead Triceps Extension", "TRICEPS_LONG", emptyList(), "Dumbbell"),
        ExerciseSeed("Cable Overhead Extension", "TRICEPS_LONG", emptyList(), "Cable"),
        ExerciseSeed("Close-Grip Bench Press", "TRICEPS_LATERAL", listOf("CHEST_MID"), "Barbell"),
        ExerciseSeed("Triceps Dip", "TRICEPS_LATERAL", listOf("CHEST_LOWER"), "Bodyweight"),
        ExerciseSeed("Bench Dip", "TRICEPS_MEDIAL", emptyList(), "Bodyweight"),
        ExerciseSeed("Triceps Kickback", "TRICEPS_LATERAL", emptyList(), "Dumbbell"),
        ExerciseSeed("Diamond Push-up", "TRICEPS_MEDIAL", listOf("CHEST_MID"), "Bodyweight"),
        // Forearms
        ExerciseSeed("Reverse Wrist Curl", "FOREARMS", emptyList(), "Dumbbell"),
        ExerciseSeed("Farmer's Carry", "FOREARMS", listOf("TRAPS"), "Dumbbell"),
        ExerciseSeed("Dead Hang", "FOREARMS", listOf("LATS"), "Bodyweight"),
        ExerciseSeed("Plate Pinch", "FOREARMS", emptyList(), "Other"),
        // Core
        ExerciseSeed("Cable Crunch", "ABS", emptyList(), "Cable"),
        ExerciseSeed("Ab Wheel Rollout", "ABS", listOf("OBLIQUES"), "Other"),
        ExerciseSeed("Decline Sit-up", "ABS", emptyList(), "Bodyweight"),
        ExerciseSeed("Dead Bug", "ABS", emptyList(), "Bodyweight"),
        ExerciseSeed("Mountain Climber", "ABS", emptyList(), "Bodyweight"),
        ExerciseSeed("Bicycle Crunch", "OBLIQUES", listOf("ABS"), "Bodyweight"),
        ExerciseSeed("Side Plank", "OBLIQUES", emptyList(), "Bodyweight"),
        ExerciseSeed("Cable Woodchop", "OBLIQUES", listOf("ABS"), "Cable"),
        ExerciseSeed("Pallof Press", "OBLIQUES", listOf("ABS"), "Cable"),
        // Legs
        ExerciseSeed("Front Squat", "QUADS", listOf("GLUTES"), "Barbell"),
        ExerciseSeed("Goblet Squat", "QUADS", listOf("GLUTES"), "Dumbbell"),
        ExerciseSeed("Hack Squat", "QUADS", listOf("GLUTES"), "Machine"),
        ExerciseSeed("Smith Machine Squat", "QUADS", listOf("GLUTES"), "Machine"),
        ExerciseSeed("Bulgarian Split Squat", "QUADS", listOf("GLUTES", "HAMSTRINGS"), "Dumbbell"),
        ExerciseSeed("Walking Lunge", "QUADS", listOf("GLUTES", "HAMSTRINGS"), "Dumbbell"),
        ExerciseSeed("Stiff-Leg Deadlift", "HAMSTRINGS", listOf("GLUTES", "LOWER_BACK"), "Barbell"),
        ExerciseSeed("Seated Leg Curl", "HAMSTRINGS", emptyList(), "Machine"),
        ExerciseSeed("Lying Leg Curl", "HAMSTRINGS", emptyList(), "Machine"),
        ExerciseSeed("Nordic Curl", "HAMSTRINGS", emptyList(), "Bodyweight"),
        ExerciseSeed("Glute Bridge", "GLUTES", listOf("HAMSTRINGS"), "Bodyweight"),
        ExerciseSeed("Cable Kickback", "GLUTES", emptyList(), "Cable"),
        ExerciseSeed("Step-up", "GLUTES", listOf("QUADS"), "Dumbbell"),
        ExerciseSeed("Sumo Deadlift", "GLUTES", listOf("ADDUCTORS", "HAMSTRINGS", "LOWER_BACK"), "Barbell"),
        ExerciseSeed("Seated Calf Raise", "CALVES", emptyList(), "Machine"),
        ExerciseSeed("Donkey Calf Raise", "CALVES", emptyList(), "Machine"),
        ExerciseSeed("Leg Press Calf Raise", "CALVES", emptyList(), "Machine"),
        ExerciseSeed("Adductor Machine", "ADDUCTORS", emptyList(), "Machine"),
        ExerciseSeed("Copenhagen Plank", "ADDUCTORS", listOf("OBLIQUES"), "Bodyweight"),
        ExerciseSeed("Abductor Machine", "ABDUCTORS", listOf("GLUTES"), "Machine"),
        ExerciseSeed("Lateral Band Walk", "ABDUCTORS", listOf("GLUTES"), "Other")
    )

    private const val EXERCISE_SEED_VERSION = 2

    /**
     * One-time top-up for databases created before the larger exercise list existed.
     * Inserts only names that are missing, then records a marker so exercises the user later
     * deletes do not come back.
     */
    fun topUpExercises(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS seed_meta (name TEXT NOT NULL PRIMARY KEY, value INTEGER NOT NULL)")
        val done = db.query("SELECT value FROM seed_meta WHERE name = 'exercises'").use {
            it.moveToFirst() && it.getInt(0) >= EXERCISE_SEED_VERSION
        }
        if (done) return
        if (queryCount(db, "SELECT COUNT(*) FROM muscle") == 0) return

        db.beginTransaction()
        try {
            val codeToId = mutableMapOf<String, Long>()
            db.query("SELECT id, code FROM muscle").use { c ->
                while (c.moveToNext()) codeToId[c.getString(1)] = c.getLong(0)
            }
            val existing = mutableSetOf<String>()
            db.query("SELECT name FROM exercise").use { c ->
                while (c.moveToNext()) existing += c.getString(0).lowercase()
            }
            val now = System.currentTimeMillis()
            for (ex in starterExercises + moreExercises) {
                if (ex.name.lowercase() in existing) continue
                insertExercise(db, ex, codeToId, now)
                existing += ex.name.lowercase()
            }
            db.execSQL("INSERT OR REPLACE INTO seed_meta(name, value) VALUES ('exercises', $EXERCISE_SEED_VERSION)")
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertExercise(
        db: SupportSQLiteDatabase,
        ex: ExerciseSeed,
        codeToId: Map<String, Long>,
        now: Long
    ) {
        val primaryId = codeToId[ex.primaryCode] ?: return
        val values = ContentValues().apply {
            put("name", ex.name)
            put("primaryMuscleId", primaryId)
            if (ex.equipment != null) put("equipment", ex.equipment) else putNull("equipment")
            putNull("notes")
            put("isArchived", 0)
            put("isSeeded", 1)
            put("createdAt", now)
        }
        val exId = db.insert("exercise", SQLiteDatabase.CONFLICT_IGNORE, values)
        if (exId > 0L) {
            for (secCode in ex.secondaryCodes) {
                val secId = codeToId[secCode] ?: continue
                db.insert(
                    "exercise_secondary_muscle", SQLiteDatabase.CONFLICT_IGNORE,
                    ContentValues().apply { put("exerciseId", exId); put("muscleId", secId) }
                )
            }
        }
    }

    fun seedIfEmpty(db: SupportSQLiteDatabase) {
        val muscleCount = queryCount(db, "SELECT COUNT(*) FROM muscle")
        val exerciseCount = queryCount(db, "SELECT COUNT(*) FROM exercise")
        if (muscleCount > 0 && exerciseCount > 0) return

        db.beginTransaction()
        try {
            val codeToId = mutableMapOf<String, Long>()
            if (muscleCount == 0) {
                for (root in muscleTree) {
                    insertNodeRecursively(
                        db = db,
                        node = root,
                        parentId = null,
                        parentPath = "/",
                        depth = 0,
                        codeToId = codeToId
                    )
                }
            } else {
                db.query("SELECT id, code FROM muscle").use { cursor ->
                    while (cursor.moveToNext()) {
                        codeToId[cursor.getString(1)] = cursor.getLong(0)
                    }
                }
            }

            if (exerciseCount == 0) {
                val now = System.currentTimeMillis()
                for (ex in starterExercises) {
                    val primaryId = codeToId[ex.primaryCode] ?: continue
                    val exValues = ContentValues().apply {
                        put("name", ex.name)
                        put("primaryMuscleId", primaryId)
                        if (ex.equipment != null) put("equipment", ex.equipment) else putNull("equipment")
                        putNull("notes")
                        put("isArchived", 0)
                        put("isSeeded", 1)
                        put("createdAt", now)
                    }
                    val exId = db.insert("exercise", SQLiteDatabase.CONFLICT_IGNORE, exValues)
                    if (exId > 0L) {
                        for (secCode in ex.secondaryCodes) {
                            val secId = codeToId[secCode] ?: continue
                            val refValues = ContentValues().apply {
                                put("exerciseId", exId)
                                put("muscleId", secId)
                            }
                            db.insert("exercise_secondary_muscle", SQLiteDatabase.CONFLICT_IGNORE, refValues)
                        }
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertNodeRecursively(
        db: SupportSQLiteDatabase,
        node: MuscleNodeSeed,
        parentId: Long?,
        parentPath: String,
        depth: Int,
        codeToId: MutableMap<String, Long>
    ) {
        val values = ContentValues().apply {
            put("code", node.code)
            put("name", node.name)
            if (parentId != null) put("parentId", parentId) else putNull("parentId")
            put("sortOrder", node.sortOrder)
            put("depth", depth)
            put("path", "")
        }
        val id = db.insert("muscle", SQLiteDatabase.CONFLICT_IGNORE, values)
        if (id <= 0L) return

        val nodePath = "$parentPath$id/"
        db.execSQL(
            "UPDATE muscle SET path = ? WHERE id = ?",
            arrayOf<Any>(nodePath, id)
        )
        codeToId[node.code] = id

        for (child in node.children) {
            insertNodeRecursively(
                db = db,
                node = child,
                parentId = id,
                parentPath = nodePath,
                depth = depth + 1,
                codeToId = codeToId
            )
        }
    }

    private fun queryCount(db: SupportSQLiteDatabase, sql: String): Int {
        db.query(sql).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }
}
