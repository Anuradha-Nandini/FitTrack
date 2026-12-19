package com.example.fittrack.domain.model

object WorkoutCategories {
    val ALL = listOf("Strength", "Cardio", "Flexibility", "Sports", "Other")
}

object MealTypes {
    val ALL = listOf("Breakfast", "Lunch", "Dinner", "Snack")
}

object FoodGroups {
    val ALL = listOf("Protein", "Carbohydrate", "Vegetable", "Fruit", "Dairy", "Fat", "Mixed", "Other")
}

object GoalTypes {
    const val WORKOUTS_PER_WEEK = "WORKOUTS_PER_WEEK"
    const val DAILY_CALORIES_REF = "DAILY_CALORIES_REF"
    const val DAILY_PROTEIN_REF = "DAILY_PROTEIN_REF"
}

data class DailyNutritionTotals(
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbohydrates: Double = 0.0,
    val fat: Double = 0.0,
    val itemCount: Int = 0,
    val missingNutritionItemCount: Int = 0
)

data class FoodPrediction(
    val label: String,
    val confidence: Float, // Model confidence — NOT nutrition accuracy
    val matchedFoodId: Long? = null
)

data class ClassificationResult(
    val predictions: List<FoodPrediction>,
    val isNeuralModelActive: Boolean,
    val statusMessage: String
)

data class DraftMealItem(
    val tempId: String,
    val foodItemId: Long?,
    val suggestedFoodName: String?,
    val foodName: String,
    val foodGroup: String,
    val quantityGrams: Double,
    val estimatedCalories: Double?,
    val estimatedProtein: Double?,
    val estimatedCarbohydrates: Double?,
    val estimatedFat: Double?,
    val recognitionConfidence: Double?,
    val dataSource: String?
)

data class DraftWorkoutEntry(
    val tempId: String,
    val exerciseId: Long?,
    val exerciseName: String,
    val category: String,
    val sets: String = "",
    val repetitions: String = "",
    val weightInput: String = "",
    val distanceInput: String = "",
    val durationMinutes: String = "",
    val notes: String = ""
)

data class PersonalRecord(
    val exerciseName: String,
    val metricLabel: String,
    val valueText: String,
    val dateMillis: Long
)

data class ChartPoint(
    val label: String,
    val value: Float,
    val secondaryValue: Float = 0f
)

data class MealBalanceObservation(
    val title: String,
    val message: String,
    val isPresent: Boolean
)
