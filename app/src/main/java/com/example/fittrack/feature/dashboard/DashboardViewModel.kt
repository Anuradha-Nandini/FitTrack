package com.example.fittrack.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.local.MealWithItems
import com.example.fittrack.data.local.WorkoutSessionWithEntries
import com.example.fittrack.data.preferences.UserPreferences
import com.example.fittrack.data.preferences.UserPreferencesRepository
import com.example.fittrack.data.repository.GoalRepository
import com.example.fittrack.data.repository.NutritionRepository
import com.example.fittrack.data.repository.WorkoutRepository
import com.example.fittrack.domain.model.DailyNutritionTotals
import com.example.fittrack.domain.model.GoalTypes
import com.example.fittrack.domain.model.MealBalanceObservation
import com.example.fittrack.domain.util.DateTimeUtils
import com.example.fittrack.domain.util.MealBalanceAnalyzer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val userName: String = "",
    val workoutsToday: Int = 0,
    val workoutsThisWeek: Int = 0,
    val weeklyWorkoutDurationMin: Int = 0,
    val mealsToday: Int = 0,
    val todayNutrition: DailyNutritionTotals = DailyNutritionTotals(),
    val balanceObservations: List<MealBalanceObservation> = emptyList(),
    val recentWorkouts: List<WorkoutSessionWithEntries> = emptyList(),
    val recentMeals: List<MealWithItems> = emptyList(),
    val weeklyWorkoutGoal: Int? = null,
    val dailyCalorieTarget: Double? = null,
    val useMetricUnits: Boolean = true
)

class DashboardViewModel(
    workoutRepository: WorkoutRepository,
    nutritionRepository: NutritionRepository,
    goalRepository: GoalRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        workoutRepository.observeAllSessions(),
        nutritionRepository.observeAllMeals(),
        goalRepository.observeActiveGoals(),
        preferencesRepository.preferencesFlow
    ) { sessions, meals, goals, prefs: UserPreferences ->
        val todayStart = DateTimeUtils.startOfDayMillis()
        val todayEnd = DateTimeUtils.endOfDayMillis()
        val weekStart = DateTimeUtils.startOfWeekMillis()

        val workoutsToday = sessions.count { it.session.dateTime in todayStart..todayEnd }
        val weekSessions = sessions.filter { it.session.dateTime >= weekStart }
        val todayMeals = meals.filter { it.meal.dateTime in todayStart..todayEnd }
        val todayItems = todayMeals.flatMap { it.items }

        val totals = DailyNutritionTotals(
            calories = todayItems.sumOf { it.estimatedCalories ?: 0.0 },
            protein = todayItems.sumOf { it.estimatedProtein ?: 0.0 },
            carbohydrates = todayItems.sumOf { it.estimatedCarbohydrates ?: 0.0 },
            fat = todayItems.sumOf { it.estimatedFat ?: 0.0 },
            itemCount = todayItems.size,
            missingNutritionItemCount = todayItems.count { it.estimatedCalories == null }
        )

        val workoutGoal = goals.firstOrNull { it.goalType == GoalTypes.WORKOUTS_PER_WEEK }?.targetValue?.toInt()
        val calGoal = goals.firstOrNull { it.goalType == GoalTypes.DAILY_CALORIES_REF }?.targetValue

        DashboardUiState(
            userName = prefs.userName,
            workoutsToday = workoutsToday,
            workoutsThisWeek = weekSessions.size,
            weeklyWorkoutDurationMin = weekSessions.sumOf { it.session.durationMinutes },
            mealsToday = todayMeals.size,
            todayNutrition = totals,
            balanceObservations = MealBalanceAnalyzer.analyzeDay(todayItems),
            recentWorkouts = sessions.take(3),
            recentMeals = meals.take(3),
            weeklyWorkoutGoal = workoutGoal,
            dailyCalorieTarget = calGoal,
            useMetricUnits = prefs.useMetricUnits
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    companion object {
        fun factory(
            workoutRepository: WorkoutRepository,
            nutritionRepository: NutritionRepository,
            goalRepository: GoalRepository,
            preferencesRepository: UserPreferencesRepository
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                DashboardViewModel(workoutRepository, nutritionRepository, goalRepository, preferencesRepository) as T
        }
    }
}
