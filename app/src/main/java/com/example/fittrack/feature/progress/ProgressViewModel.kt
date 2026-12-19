package com.example.fittrack.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.preferences.UserPreferencesRepository
import com.example.fittrack.data.repository.NutritionRepository
import com.example.fittrack.data.repository.WorkoutRepository
import com.example.fittrack.domain.model.ChartPoint
import com.example.fittrack.domain.model.PersonalRecord
import com.example.fittrack.domain.util.DateTimeUtils
import com.example.fittrack.domain.util.UnitConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class ProgressUiState(
    val workoutsThisWeek: Int = 0,
    val workoutsThisMonth: Int = 0,
    val totalRecordedMinutes: Int = 0,
    val weeklyWorkoutBars: List<ChartPoint> = emptyList(),
    val sevenDayIntakeLine: List<ChartPoint> = emptyList(),
    val availableExercises: List<String> = emptyList(),
    val selectedExercise: String? = null,
    val exerciseProgressPoints: List<ChartPoint> = emptyList(),
    val exerciseMetricLabel: String = "",
    val personalRecords: List<PersonalRecord> = emptyList(),
    val useMetricUnits: Boolean = true
)

class ProgressViewModel(
    workoutRepository: WorkoutRepository,
    nutritionRepository: NutritionRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val selectedExerciseFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProgressUiState> = combine(
        workoutRepository.observeAllSessions(),
        nutritionRepository.observeAllMeals(),
        preferencesRepository.preferencesFlow,
        selectedExerciseFlow
    ) { sessions, meals, prefs, chosenExercise ->
        val today = LocalDate.now()
        val weekStart = DateTimeUtils.startOfWeekMillis(today)
        val monthStart = DateTimeUtils.startOfMonthMillis(today)
        val useMetric = prefs.useMetricUnits

        val weekCount = sessions.count { it.session.dateTime >= weekStart }
        val monthCount = sessions.count { it.session.dateTime >= monthStart }
        val totalMin = sessions.sumOf { it.session.durationMinutes }

        // Last 7 days workout duration bar chart
        val weeklyBars = (6 downTo 0).map { daysAgo ->
            val d = today.minusDays(daysAgo.toLong())
            val s = DateTimeUtils.startOfDayMillis(d)
            val e = DateTimeUtils.endOfDayMillis(d)
            val mins = sessions.filter { it.session.dateTime in s..e }.sumOf { it.session.durationMinutes }
            ChartPoint(label = DateTimeUtils.formatDayLabel(d), value = mins.toFloat())
        }

        // Last 7 days nutrition intake line chart
        val intakeLine = (6 downTo 0).map { daysAgo ->
            val d = today.minusDays(daysAgo.toLong())
            val s = DateTimeUtils.startOfDayMillis(d)
            val e = DateTimeUtils.endOfDayMillis(d)
            val kcal = meals.filter { it.meal.dateTime in s..e }
                .flatMap { it.items }
                .sumOf { it.estimatedCalories ?: 0.0 }
            ChartPoint(label = DateTimeUtils.formatDayLabel(d), value = kcal.toFloat())
        }

        // Exercise progression & personal records (derived strictly from user-entered data)
        val flatEntries = sessions.sortedBy { it.session.dateTime }.flatMap { sw ->
            sw.entries.map { entry -> sw.session.dateTime to entry }
        }
        val exerciseNames = flatEntries.map { it.second.exerciseName }.distinct().sorted()
        val activeExercise = chosenExercise?.takeIf { it in exerciseNames } ?: exerciseNames.firstOrNull()

        var metricLabel = ""
        val exPoints = if (activeExercise != null) {
            val matching = flatEntries.filter { it.second.exerciseName == activeExercise }
            val hasWeight = matching.any { (it.second.weightKg ?: 0.0) > 0.0 }
            val hasDist = matching.any { (it.second.distanceKm ?: 0.0) > 0.0 }
            metricLabel = when {
                hasWeight -> "Max weight (${UnitConverter.weightUnit(useMetric)})"
                hasDist -> "Distance (${UnitConverter.distanceUnit(useMetric)})"
                else -> "Repetitions / min"
            }
            matching.takeLast(8).map { (ts, e) ->
                val v = when {
                    hasWeight -> UnitConverter.kgToDisplay(e.weightKg ?: 0.0, useMetric).toFloat()
                    hasDist -> UnitConverter.kmToDisplay(e.distanceKm ?: 0.0, useMetric).toFloat()
                    else -> (e.repetitions ?: e.durationMinutes ?: 0).toFloat()
                }
                ChartPoint(label = DateTimeUtils.formatShortDate(ts), value = v)
            }
        } else emptyList()

        val prs = mutableListOf<PersonalRecord>()
        flatEntries.groupBy { it.second.exerciseName }.forEach { (name, records) ->
            val maxWeight = records.maxByOrNull { it.second.weightKg ?: -1.0 }
            if (maxWeight != null && (maxWeight.second.weightKg ?: 0.0) > 0.0) {
                prs.add(
                    PersonalRecord(
                        exerciseName = name,
                        metricLabel = "Max weight",
                        valueText = UnitConverter.formatWeight(maxWeight.second.weightKg!!, useMetric),
                        dateMillis = maxWeight.first
                    )
                )
            } else {
                val maxDist = records.maxByOrNull { it.second.distanceKm ?: -1.0 }
                if (maxDist != null && (maxDist.second.distanceKm ?: 0.0) > 0.0) {
                    prs.add(
                        PersonalRecord(
                            exerciseName = name,
                            metricLabel = "Longest distance",
                            valueText = UnitConverter.formatDistance(maxDist.second.distanceKm!!, useMetric),
                            dateMillis = maxDist.first
                        )
                    )
                } else {
                    val maxReps = records.maxByOrNull { it.second.repetitions ?: -1 }
                    if (maxReps != null && (maxReps.second.repetitions ?: 0) > 0) {
                        prs.add(
                            PersonalRecord(
                                exerciseName = name,
                                metricLabel = "Best reps",
                                valueText = "${maxReps.second.repetitions} reps",
                                dateMillis = maxReps.first
                            )
                        )
                    }
                }
            }
        }

        ProgressUiState(
            workoutsThisWeek = weekCount,
            workoutsThisMonth = monthCount,
            totalRecordedMinutes = totalMin,
            weeklyWorkoutBars = weeklyBars,
            sevenDayIntakeLine = intakeLine,
            availableExercises = exerciseNames,
            selectedExercise = activeExercise,
            exerciseProgressPoints = exPoints,
            exerciseMetricLabel = metricLabel,
            personalRecords = prs.take(6),
            useMetricUnits = useMetric
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressUiState())

    fun selectExercise(name: String) { selectedExerciseFlow.value = name }

    companion object {
        fun factory(
            w: WorkoutRepository,
            n: NutritionRepository,
            p: UserPreferencesRepository
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ProgressViewModel(w, n, p) as T
        }
    }
}
