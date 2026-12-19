package com.example.fittrack.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class WorkoutSessionWithEntries(
    @Embedded val session: WorkoutSessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val entries: List<WorkoutEntryEntity>
)

data class MealWithItems(
    @Embedded val meal: MealEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "mealId"
    )
    val items: List<MealItemEntity>
)
