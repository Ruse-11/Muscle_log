package com.musclelog.app.di

import android.content.Context
import androidx.room.Room
import com.musclelog.app.data.local.DatabaseMigrations
import com.musclelog.app.data.local.GymDatabase
import com.musclelog.app.data.local.dao.ExerciseDao
import com.musclelog.app.data.local.dao.MuscleDao
import com.musclelog.app.data.local.dao.WorkoutDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideGymDatabase(@ApplicationContext context: Context): GymDatabase {
        return Room.databaseBuilder(
            context,
            GymDatabase::class.java,
            GymDatabase.DATABASE_NAME
        )
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .addCallback(GymDatabase.createCallback())
            .build()
    }

    @Provides
    fun provideMuscleDao(database: GymDatabase): MuscleDao = database.muscleDao()

    @Provides
    fun provideExerciseDao(database: GymDatabase): ExerciseDao = database.exerciseDao()

    @Provides
    fun provideWorkoutDao(database: GymDatabase): WorkoutDao = database.workoutDao()
}
