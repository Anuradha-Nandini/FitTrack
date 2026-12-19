package com.example.fittrack.domain.util

import com.example.fittrack.data.local.MealWithItems
import com.example.fittrack.data.local.WorkoutSessionWithEntries

object CsvExporter {

    private fun escape(value: String?): String {
        val raw = value.orEmpty().replace("\"", "\"\"")
        return "\"$raw\""
    }

    fun buildExportCsv(
        workouts: List<WorkoutSessionWithEntries>,
        meals: List<MealWithItems>
    ): String = buildString {
        appendLine("FitTrack Local Export (Offline Wellness Logbook)")
        appendLine("Note: Nutrition values are estimates based on user-confirmed food items and portions.")
        appendLine()
        appendLine("WORKOUTS")
        appendLine("Date,Title,Category,SessionDurationMin,Exercise,Sets,Reps,WeightKg,DistanceKm,ExerciseDurationMin,Notes")
        workouts.forEach { sw ->
            val date = DateTimeUtils.formatDateTime(sw.session.dateTime)
            if (sw.entries.isEmpty()) {
                appendLine(
                    listOf(
                        escape(date),
                        escape(sw.session.title),
                        escape(sw.session.category),
                        sw.session.durationMinutes.toString(),
                        "", "", "", "", "", "",
                        escape(sw.session.notes)
                    ).joinToString(",")
                )
            } else {
                sw.entries.forEach { e ->
                    appendLine(
                        listOf(
                            escape(date),
                            escape(sw.session.title),
                            escape(sw.session.category),
                            sw.session.durationMinutes.toString(),
                            escape(e.exerciseName),
                            e.sets?.toString().orEmpty(),
                            e.repetitions?.toString().orEmpty(),
                            e.weightKg?.toString().orEmpty(),
                            e.distanceKm?.toString().orEmpty(),
                            e.durationMinutes?.toString().orEmpty(),
                            escape(e.notes ?: sw.session.notes)
                        ).joinToString(",")
                    )
                }
            }
        }
        appendLine()
        appendLine("MEALS (ESTIMATES)")
        appendLine("Date,MealType,FoodName,SuggestedFood,QuantityGrams,EstCaloriesKcal,EstProteinG,EstCarbsG,EstFatG,FoodGroup,DataSource,Notes")
        meals.forEach { mw ->
            val date = DateTimeUtils.formatDateTime(mw.meal.dateTime)
            mw.items.forEach { item ->
                appendLine(
                    listOf(
                        escape(date),
                        escape(mw.meal.mealType),
                        escape(item.foodName),
                        escape(item.suggestedFoodName),
                        item.quantityGrams?.toString().orEmpty(),
                        item.estimatedCalories?.toString().orEmpty(),
                        item.estimatedProtein?.toString().orEmpty(),
                        item.estimatedCarbohydrates?.toString().orEmpty(),
                        item.estimatedFat?.toString().orEmpty(),
                        escape(item.foodGroup),
                        escape(item.dataSource),
                        escape(mw.meal.notes)
                    ).joinToString(",")
                )
            }
        }
    }
}
