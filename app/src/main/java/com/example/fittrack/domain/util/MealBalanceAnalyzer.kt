package com.example.fittrack.domain.util

import com.example.fittrack.data.local.MealItemEntity
import com.example.fittrack.domain.model.MealBalanceObservation

/**
 * Provides simple, general, non-medical observations about logged food groups.
 * Never labels a whole diet as healthy/unhealthy, never diagnoses deficiencies,
 * and never prescribes diets.
 */
object MealBalanceAnalyzer {

    fun analyzeDay(items: List<MealItemEntity>): List<MealBalanceObservation> {
        if (items.isEmpty()) {
            return listOf(
                MealBalanceObservation(
                    title = "No meals logged yet",
                    message = "Log a meal manually or with a photo to see general food-group observations for the day.",
                    isPresent = false
                )
            )
        }

        val groups = items.map { it.foodGroup.lowercase() }.toSet()
        val names = items.joinToString(" ") { it.foodName.lowercase() }

        val hasProtein = groups.contains("protein") ||
            groups.contains("dairy") ||
            items.any { (it.estimatedProtein ?: 0.0) >= 8.0 }

        val hasCarbs = groups.contains("carbohydrate") ||
            groups.contains("mixed") ||
            items.any { (it.estimatedCarbohydrates ?: 0.0) >= 15.0 }

        val hasVegOrFruit = groups.contains("vegetable") ||
            groups.contains("fruit") ||
            listOf("salad", "spinach", "broccoli", "sambar", "sabzi", "tomato", "cucumber", "carrot", "apple", "banana", "orange", "mango", "papaya", "berry").any { names.contains(it) }

        val hasFruit = groups.contains("fruit")
        val hasVeg = groups.contains("vegetable") || listOf("salad", "sambar", "sabzi", "spinach", "broccoli").any { names.contains(it) }
        val distinctGroups = groups.filter { it != "other" }.toSet().size

        return listOf(
            MealBalanceObservation(
                title = "Protein source",
                message = if (hasProtein) {
                    "Your log includes at least one source of protein today."
                } else {
                    "No dedicated protein source has been recorded yet. You may want to add options like eggs, lentils, yogurt, tofu, paneer, or lean meat if they fit your routine."
                },
                isPresent = hasProtein
            ),
            MealBalanceObservation(
                title = "Vegetables & fruit",
                message = when {
                    hasVeg && hasFruit -> "Your log includes both vegetables and fruit today."
                    hasVeg -> "Your log includes vegetables. No fruit has been recorded yet."
                    hasFruit -> "Your log includes fruit. No vegetables have been recorded yet."
                    else -> "No vegetables or fruit have been recorded yet. You may want to add some to broaden today's meal variety."
                },
                isPresent = hasVegOrFruit
            ),
            MealBalanceObservation(
                title = "Carbohydrate source",
                message = if (hasCarbs) {
                    "Your log includes a carbohydrate source today."
                } else {
                    "No primary carbohydrate source has been recorded yet."
                },
                isPresent = hasCarbs
            ),
            MealBalanceObservation(
                title = "Food-group variety",
                message = if (distinctGroups >= 3) {
                    "Your log spans $distinctGroups food groups across the day so far."
                } else {
                    "Your log currently reflects $distinctGroups food group${if (distinctGroups == 1) "" else "s"}. Meal balance depends on full-day intake, portions, and individual needs."
                },
                isPresent = distinctGroups >= 3
            )
        )
    }
}
