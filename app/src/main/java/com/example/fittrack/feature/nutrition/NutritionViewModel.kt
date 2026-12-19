package com.example.fittrack.feature.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.repository.GoalRepository
import com.example.fittrack.data.repository.NutritionRepository
import com.example.fittrack.domain.model.ChartPoint
import com.example.fittrack.domain.model.DailyNutritionTotals
import com.example.fittrack.domain.model.GoalTypes
import com.example.fittrack.domain.model.MealBalanceObservation
import com.example.fittrack.domain.util.DateTimeUtils
import com.example.fittrack.domain.util.MealBalanceAnalyzer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class NutritionSummaryUiState(
    val todayTotals: DailyNutritionTotals = DailyNutritionTotals(),
    val mealTypeCalories: List<Pair<String, Double>> = emptyList(),
    val sevenDayCalories: List<ChartPoint> = emptyList(),
    val observations: List<MealBalanceObservation> = emptyList(),
    val userCalorieRef: Double? = null,
    val userProteinRef: Double? = null
)

class NutritionViewModel(
    nutritionRepository: NutritionRepository,
    goalRepository: GoalRepository
) : ViewModel() {

    val uiState: StateFlow<NutritionSummaryUiState> = combine(
        nutritionRepository.observeAllMeals(),
        goalRepository.observeActiveGoals()
    ) { allMeals, goals ->
        val today = LocalDate.now()
        val todayStart = DateTimeUtils.startOfDayMillis(today)
        val todayEnd = DateTimeUtils.endOfDayMillis(today)
        val todayMeals = allMeals.filter { it.meal.dateTime in todayStart..todayEnd }
        val todayItems = todayMeals.flatMap { it.items }

        val totals = DailyNutritionTotals(
            calories = todayItems.sumOf { it.estimatedCalories ?: 0.0 },
            protein = todayItems.sumOf { it.estimatedProtein ?: 0.0 },
            carbohydrates = todayItems.sumOf { it.estimatedCarbohydrates ?: 0.0 },
            fat = todayItems.sumOf { it.estimatedFat ?: 0.0 },
            itemCount = todayItems.size,
            missingNutritionItemCount = todayItems.count { it.estimatedCalories == null }
        )

        val mealBreakdown = listOf("Breakfast", "Lunch", "Dinner", "Snack").map { type ->
            val kcal = todayMeals
                .filter { it.meal.mealType.equals(type, true) }
                .flatMap { it.items }
                .sumOf { it.estimatedCalories ?: 0.0 }
            type to kcal
        }

        val trend = (6 downTo 0).map { daysAgo ->
            val d = today.minusDays(daysAgo.toLong())
            val s = DateTimeUtils.startOfDayMillis(d)
            val e = DateTimeUtils.endOfDayMillis(d)
            val sumKcal = allMeals
                .filter { it.meal.dateTime in s..e }
                .flatMap { it.items }
                .sumOf { it.estimatedCalories ?: 0.0 }
            ChartPoint(label = DateTimeUtils.formatDayLabel(d), value = sumKcal.toFloat())
        }

        NutritionSummaryUiState(
            todayTotals = totals,
            mealTypeCalories = mealBreakdown,
            sevenDayCalories = trend,
            observations = MealBalanceAnalyzer.analyzeDay(todayItems),
            userCalorieRef = goals.firstOrNull { it.goalType == GoalTypes.DAILY_CALORIES_REF }?.targetValue,
            userProteinRef = goals.firstOrNull { it.goalType == GoalTypes.DAILY_PROTEIN_REF }?.targetValue
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NutritionSummaryUiState())

    companion object {
        fun factory(nutritionRepository: NutritionRepository, goalRepository: GoalRepository) =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    NutritionViewModel(nutritionRepository, goalRepository) as T
            }
    }
}
