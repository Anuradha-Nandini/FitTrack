package com.example.fittrack.feature.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.local.FitnessGoalEntity
import com.example.fittrack.data.preferences.UserPreferences
import com.example.fittrack.data.preferences.UserPreferencesRepository
import com.example.fittrack.data.repository.GoalRepository
import com.example.fittrack.data.repository.NutritionRepository
import com.example.fittrack.data.repository.WorkoutRepository
import com.example.fittrack.domain.model.GoalTypes
import com.example.fittrack.domain.util.CsvExporter
import com.example.fittrack.domain.util.SecurityUtils
import com.example.fittrack.ml.FoodClassifier
import com.example.fittrack.worker.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsUiState(
    val prefs: UserPreferences = UserPreferences(),
    val activeGoals: List<FitnessGoalEntity> = emptyList(),
    val isNeuralModelAvailable: Boolean = false,
    val statusMessage: String? = null
)

class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val goalRepository: GoalRepository,
    private val workoutRepository: WorkoutRepository,
    private val nutritionRepository: NutritionRepository,
    private val foodClassifier: FoodClassifier
) : ViewModel() {

    private val messageFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.preferencesFlow,
        goalRepository.observeActiveGoals(),
        messageFlow
    ) { prefs, goals, msg ->
        SettingsUiState(
            prefs = prefs,
            activeGoals = goals,
            isNeuralModelAvailable = foodClassifier.isNeuralModelAvailable,
            statusMessage = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun clearMessage() { messageFlow.value = null }

    fun setUseMetricUnits(metric: Boolean) = viewModelScope.launch {
        preferencesRepository.setUseMetricUnits(metric)
    }

    fun setThemeMode(mode: String) = viewModelScope.launch {
        preferencesRepository.setThemeMode(mode)
    }

    fun setWorkoutReminder(context: Context, enabled: Boolean, hour: Int, minute: Int) = viewModelScope.launch {
        preferencesRepository.setWorkoutReminder(enabled, hour, minute)
        ReminderScheduler.scheduleWorkoutReminder(context, enabled, hour, minute)
        messageFlow.value = if (enabled) "Workout reminder scheduled." else "Workout reminder turned off."
    }

    fun setMealReminder(context: Context, enabled: Boolean, hour: Int, minute: Int) = viewModelScope.launch {
        preferencesRepository.setMealReminder(enabled, hour, minute)
        ReminderScheduler.scheduleMealReminder(context, enabled, hour, minute)
        messageFlow.value = if (enabled) "Meal reminder scheduled." else "Meal reminder turned off."
    }

    fun setGoals(workoutsPerWeek: String, dailyCalRef: String, dailyProteinRef: String) = viewModelScope.launch {
        val w = workoutsPerWeek.trim().toDoubleOrNull()
        if (w != null && w > 0) goalRepository.setGoal(GoalTypes.WORKOUTS_PER_WEEK, w)
        else goalRepository.clearGoal(GoalTypes.WORKOUTS_PER_WEEK)

        val c = dailyCalRef.trim().toDoubleOrNull()
        if (c != null && c > 0) goalRepository.setGoal(GoalTypes.DAILY_CALORIES_REF, c)
        else goalRepository.clearGoal(GoalTypes.DAILY_CALORIES_REF)

        val p = dailyProteinRef.trim().toDoubleOrNull()
        if (p != null && p > 0) goalRepository.setGoal(GoalTypes.DAILY_PROTEIN_REF, p)
        else goalRepository.clearGoal(GoalTypes.DAILY_PROTEIN_REF)

        messageFlow.value = "Optional goals updated."
    }

    fun enablePin(pin: String) = viewModelScope.launch {
        if (pin.length == 4 && pin.all { it.isDigit() }) {
            val salt = SecurityUtils.generateSalt()
            val hash = SecurityUtils.hashPin(pin, salt)
            preferencesRepository.setPinLock(true, hash, salt)
            messageFlow.value = "Local 4-digit PIN enabled."
        } else {
            messageFlow.value = "PIN must be exactly 4 digits."
        }
    }

    fun disablePin() = viewModelScope.launch {
        preferencesRepository.setPinLock(false)
        messageFlow.value = "Local PIN & biometric lock disabled."
    }

    fun setBiometricEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setBiometricEnabled(enabled)
    }

    fun deleteAllMealPhotos() = viewModelScope.launch {
        val count = nutritionRepository.deleteAllMealPhotos()
        messageFlow.value = "Deleted $count locally stored meal photo(s)."
    }

    fun exportCsvToUri(context: Context, uri: Uri) = viewModelScope.launch {
        val ok = withContext(Dispatchers.IO) {
            runCatching {
                val workouts = workoutRepository.getAllSessionsOnce()
                val meals = nutritionRepository.getAllMealsOnce()
                val csv = CsvExporter.buildExportCsv(workouts, meals)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                }
                true
            }.getOrDefault(false)
        }
        messageFlow.value = if (ok) "Local CSV export saved." else "Failed to export CSV."
    }

    companion object {
        fun factory(
            prefs: UserPreferencesRepository,
            goals: GoalRepository,
            workouts: WorkoutRepository,
            nutrition: NutritionRepository,
            classifier: FoodClassifier
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SettingsViewModel(prefs, goals, workouts, nutrition, classifier) as T
        }
    }
}
