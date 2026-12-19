package com.example.fittrack.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "food_items",
    indices = [Index(value = ["name"], unique = false)]
)
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val foodGroup: String, // Protein, Carbohydrate, Vegetable, Fruit, Dairy, Fat, Mixed, Other
    val servingDescription: String,
    val servingGrams: Double? = null,
    val caloriesPer100g: Double? = null,
    val proteinPer100g: Double? = null,
    val carbohydratesPer100g: Double? = null,
    val fatPer100g: Double? = null,
    val dataSource: String? = null,
    val isCustom: Boolean = false
)
