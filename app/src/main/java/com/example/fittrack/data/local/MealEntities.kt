package com.example.fittrack.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateTime: Long,
    val mealType: String, // Breakfast, Lunch, Dinner, Snack
    val photoPath: String? = null,
    val notes: String? = null
)

@Entity(
    tableName = "meal_items",
    foreignKeys = [
        ForeignKey(
            entity = MealEntity::class,
            parentColumns = ["id"],
            childColumns = ["mealId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FoodItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["foodItemId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("mealId"), Index("foodItemId")]
)
data class MealItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val mealId: Long,
    val foodItemId: Long? = null,
    val suggestedFoodName: String? = null,
    val foodName: String,
    val quantityGrams: Double? = null,
    val estimatedCalories: Double? = null,
    val estimatedProtein: Double? = null,
    val estimatedCarbohydrates: Double? = null,
    val estimatedFat: Double? = null,
    val recognitionConfidence: Double? = null,
    val foodGroup: String = "Other",
    val dataSource: String? = null
)
