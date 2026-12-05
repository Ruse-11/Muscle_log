package com.musclelog.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exercise",
    foreignKeys = [
        ForeignKey(
            entity = MuscleEntity::class,
            parentColumns = ["id"],
            childColumns = ["primaryMuscleId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["primaryMuscleId"]),
        Index(value = ["name"])
    ]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val primaryMuscleId: Long,
    val equipment: String? = null,
    val notes: String? = null,
    val isArchived: Boolean = false,
    val isSeeded: Boolean = false,
    val createdAt: Long
)
