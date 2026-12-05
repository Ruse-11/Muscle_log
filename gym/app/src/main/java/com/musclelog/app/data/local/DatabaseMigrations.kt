package com.musclelog.app.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Room database migrations.
 *
 * Phase 3 extensibility note:
 * When adding Phase 3 (weight & calories), increment GymDatabase version to 3 and add
 * MIGRATION_2_3 with strictly additive CREATE TABLE statements for:
 *   - body_weight_entry(id, date, weightKg, note, createdAt)
 *   - food_entry(id, date, mealType, name, kcal, proteinG, carbsG, fatG, createdAt)
 *   - calorie_goal(id, effectiveFromDate, dailyKcal, proteinG, carbsG, fatG)
 * Never use fallbackToDestructiveMigration().
 */
object DatabaseMigrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 1. Add depth and path columns + path index to muscle table
            db.execSQL("ALTER TABLE muscle ADD COLUMN depth INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE muscle ADD COLUMN path TEXT NOT NULL DEFAULT ''")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_muscle_path ON muscle(path)")

            // 2. Promote BICEPS, TRICEPS, FOREARMS to top-level groups
            db.execSQL(
                "UPDATE muscle SET parentId = NULL WHERE code IN ('BICEPS', 'TRICEPS', 'FOREARMS')"
            )

            // 3. Remap any exercises or secondary muscle links pointing at old ARMS group -> BICEPS
            val armsId = queryIdByCode(db, "ARMS")
            val bicepsId = queryIdByCode(db, "BICEPS")
            if (armsId != null && bicepsId != null) {
                db.execSQL(
                    "UPDATE exercise SET primaryMuscleId = ? WHERE primaryMuscleId = ?",
                    arrayOf<Any>(bicepsId, armsId)
                )
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO exercise_secondary_muscle (exerciseId, muscleId)
                    SELECT exerciseId, ? FROM exercise_secondary_muscle WHERE muscleId = ?
                    """.trimIndent(),
                    arrayOf<Any>(bicepsId, armsId)
                )
                db.execSQL(
                    "DELETE FROM exercise_secondary_muscle WHERE muscleId = ?",
                    arrayOf<Any>(armsId)
                )
            }
            if (armsId != null) {
                db.execSQL("DELETE FROM muscle WHERE id = ?", arrayOf<Any>(armsId))
            }

            // 4. Upsert full recursive hierarchy structure (inserts missing sub-parts, updates sortOrders)
            val codeToId = mutableMapOf<String, Long>()
            db.query("SELECT id, code FROM muscle").use { cursor ->
                while (cursor.moveToNext()) {
                    codeToId[cursor.getString(1)] = cursor.getLong(0)
                }
            }

            fun ensureNodeRecursively(
                node: DatabaseSeeder.MuscleNodeSeed,
                parentId: Long?,
                parentPath: String,
                depth: Int
            ) {
                val existingId = codeToId[node.code]
                val nodeId = if (existingId != null) {
                    if (parentId != null) {
                        db.execSQL(
                            "UPDATE muscle SET name = ?, parentId = ?, sortOrder = ?, depth = ? WHERE id = ?",
                            arrayOf<Any>(node.name, parentId, node.sortOrder, depth, existingId)
                        )
                    } else {
                        db.execSQL(
                            "UPDATE muscle SET name = ?, parentId = NULL, sortOrder = ?, depth = ? WHERE id = ?",
                            arrayOf<Any>(node.name, node.sortOrder, depth, existingId)
                        )
                    }
                    existingId
                } else {
                    val values = ContentValues().apply {
                        put("code", node.code)
                        put("name", node.name)
                        if (parentId != null) put("parentId", parentId) else putNull("parentId")
                        put("sortOrder", node.sortOrder)
                        put("depth", depth)
                        put("path", "")
                    }
                    val inserted = db.insert("muscle", SQLiteDatabase.CONFLICT_IGNORE, values)
                    codeToId[node.code] = inserted
                    inserted
                }

                if (nodeId > 0L) {
                    val nodePath = "$parentPath$nodeId/"
                    db.execSQL(
                        "UPDATE muscle SET path = ? WHERE id = ?",
                        arrayOf<Any>(nodePath, nodeId)
                    )
                    for (child in node.children) {
                        ensureNodeRecursively(child, nodeId, nodePath, depth + 1)
                    }
                }
            }

            for (root in DatabaseSeeder.muscleTree) {
                ensureNodeRecursively(root, null, "/", 0)
            }

            // 5. Re-tag seeded starter exercises (preserving user-created exercises and all logged history)
            val retagMap = mapOf(
                "Preacher Curl" to "BICEPS_SHORT",
                "Hammer Curl" to "BICEPS_BRACHIALIS",
                "Skull Crusher" to "TRICEPS_LONG",
                "Triceps Pushdown" to "TRICEPS_LATERAL"
            )
            for ((exerciseName, targetCode) in retagMap) {
                val targetId = codeToId[targetCode] ?: continue
                db.execSQL(
                    "UPDATE exercise SET primaryMuscleId = ? WHERE isSeeded = 1 AND name = ?",
                    arrayOf<Any>(targetId, exerciseName)
                )
            }

            // Add Incline Dumbbell Curl to starter set if not already present
            val bicepsLongId = codeToId["BICEPS_LONG"]
            val forearmsId = codeToId["FOREARMS"]
            if (bicepsLongId != null) {
                val exists = queryCount(
                    db,
                    "SELECT COUNT(*) FROM exercise WHERE LOWER(TRIM(name)) = 'incline dumbbell curl' AND isArchived = 0"
                )
                if (exists == 0) {
                    val values = ContentValues().apply {
                        put("name", "Incline Dumbbell Curl")
                        put("primaryMuscleId", bicepsLongId)
                        put("equipment", "Dumbbell")
                        putNull("notes")
                        put("isArchived", 0)
                        put("isSeeded", 1)
                        put("createdAt", System.currentTimeMillis())
                    }
                    val newExId = db.insert("exercise", SQLiteDatabase.CONFLICT_IGNORE, values)
                    if (newExId > 0L && forearmsId != null) {
                        val secValues = ContentValues().apply {
                            put("exerciseId", newExId)
                            put("muscleId", forearmsId)
                        }
                        db.insert("exercise_secondary_muscle", SQLiteDatabase.CONFLICT_IGNORE, secValues)
                    }
                }
            }
        }

        private fun queryIdByCode(db: SupportSQLiteDatabase, code: String): Long? {
            db.query("SELECT id FROM muscle WHERE code = ? LIMIT 1", arrayOf<Any>(code)).use { c ->
                return if (c.moveToFirst()) c.getLong(0) else null
            }
        }

        private fun queryCount(db: SupportSQLiteDatabase, sql: String): Int {
            db.query(sql).use { c ->
                return if (c.moveToFirst()) c.getInt(0) else 0
            }
        }
    }

    val ALL_MIGRATIONS: Array<Migration> = arrayOf(
        MIGRATION_1_2
    )
}
