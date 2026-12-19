package com.example.fittrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fitness_goals")
data class FitnessGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val goalType: String, // WORKOUTS_PER_WEEK, DAILY_CALORIES_REF, DAILY_PROTEIN_REF
    val targetValue: Double,
    val startDate: Long,
    val isActive: Boolean = true
)
