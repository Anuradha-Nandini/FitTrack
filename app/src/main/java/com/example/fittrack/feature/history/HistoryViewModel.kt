package com.example.fittrack.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.local.MealWithItems
import com.example.fittrack.data.local.WorkoutSessionWithEntries
import com.example.fittrack.data.repository.NutritionRepository
import com.example.fittrack.data.repository.WorkoutRepository
import com.example.fittrack.domain.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class HistoryUiState(
    val selectedTab: Int = 0, // 0 = Workouts, 1 = Meals
    val query: String = "",
    val selectedCategory: String = "All",
    val daysFilter: Int = 0, // 0 = All, 7 = Last 7 days, 30 = Last 30 days
    val workouts: List<WorkoutSessionWithEntries> = emptyList(),
    val meals: List<MealWithItems> = emptyList()
)

class HistoryViewModel(
    workoutRepository: WorkoutRepository,
    nutritionRepository: NutritionRepository
) : ViewModel() {

    private val tabFlow = MutableStateFlow(0)
    private val queryFlow = MutableStateFlow("")
    private val categoryFlow = MutableStateFlow("All")
    private val daysFlow = MutableStateFlow(0)

    val uiState: StateFlow<HistoryUiState> = combine(
        workoutRepository.observeAllSessions(),
        nutritionRepository.observeAllMeals(),
        tabFlow,
        queryFlow,
        combine(categoryFlow, daysFlow) { cat, days -> cat to days }
    ) { workouts, meals, tab, q, (cat, days) ->
        val minMillis = if (days > 0) DateTimeUtils.startOfDayMillis(LocalDate.now().minusDays((days - 1).toLong())) else 0L

        val filteredWorkouts = workouts.filter { sw ->
            val matchDate = sw.session.dateTime >= minMillis
            val matchCat = cat == "All" || sw.session.category.equals(cat, true)
            val matchQ = q.isBlank() ||
                sw.session.title.contains(q, true) ||
                sw.entries.any { it.exerciseName.contains(q, true) }
            matchDate && matchCat && matchQ
        }

        val filteredMeals = meals.filter { mw ->
            val matchDate = mw.meal.dateTime >= minMillis
            val matchCat = cat == "All" || mw.meal.mealType.equals(cat, true)
            val matchQ = q.isBlank() ||
                mw.items.any { it.foodName.contains(q, true) } ||
                mw.meal.notes?.contains(q, true) == true
            matchDate && matchCat && matchQ
        }

        HistoryUiState(
            selectedTab = tab,
            query = q,
            selectedCategory = cat,
            daysFilter = days,
            workouts = filteredWorkouts,
            meals = filteredMeals
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun selectTab(tab: Int) {
        tabFlow.value = tab
        categoryFlow.value = "All"
    }

    fun updateQuery(q: String) { queryFlow.value = q }
    fun selectCategory(cat: String) { categoryFlow.value = cat }
    fun selectDays(days: Int) { daysFlow.value = days }

    companion object {
        fun factory(w: WorkoutRepository, n: NutritionRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HistoryViewModel(w, n) as T
        }
    }
}
