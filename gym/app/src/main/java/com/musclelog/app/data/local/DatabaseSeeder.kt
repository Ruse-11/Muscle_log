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
