package com.musclelog.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.musclelog.app.data.local.dao.ExerciseDao
import com.musclelog.app.data.local.dao.MuscleDao
import com.musclelog.app.data.local.dao.WorkoutDao
import com.musclelog.app.data.local.entity.ExerciseEntity
import com.musclelog.app.data.local.entity.ExerciseSecondaryMuscleEntity
import com.musclelog.app.data.local.entity.MuscleEntity
import com.musclelog.app.data.local.entity.SessionExerciseEntity
import com.musclelog.app.data.local.entity.SetEntryEntity
import com.musclelog.app.data.local.entity.WorkoutSessionEntity

@Database(
    entities = [
        MuscleEntity::class,
        ExerciseEntity::class,
        ExerciseSecondaryMuscleEntity::class,
        WorkoutSessionEntity::class,
        SessionExerciseEntity::class,
        SetEntryEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun muscleDao(): MuscleDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutDao(): WorkoutDao

    companion object {
        const val DATABASE_NAME = "musclelog.db"

        fun createCallback(): Callback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                DatabaseSeeder.seedIfEmpty(db)
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                db.execSQL("PRAGMA foreign_keys = ON;")
                DatabaseSeeder.seedIfEmpty(db)
                DatabaseSeeder.topUpExercises(db)
            }
        }
    }
}
