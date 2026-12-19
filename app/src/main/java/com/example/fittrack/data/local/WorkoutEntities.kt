package com.example.fittrack.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateTime: Long,
    val title: String,
    val category: String, // Strength, Cardio, Flexibility, Sports, Other
    val durationMinutes: Int,
    val notes: String? = null
)

@Entity(
    tableName = "exercises",
    indices = [Index(value = ["name"], unique = false)]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val category: String, // Strength, Cardio, Flexibility, Sports
    val instructions: String? = null,
    val notes: String? = null,
    val isCustom: Boolean = false
)

@Entity(
    tableName = "workout_entries",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
data class WorkoutEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sessionId: Long,
    val exerciseId: Long? = null,
    val exerciseName: String,
    val sets: Int? = null,
    val repetitions: Int? = null,
    val weightKg: Double? = null,
    val distanceKm: Double? = null,
    val durationMinutes: Int? = null,
    val notes: String? = null
)
