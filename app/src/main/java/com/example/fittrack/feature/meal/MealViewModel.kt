package com.example.fittrack.feature.meal

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.local.FoodItemEntity
import com.example.fittrack.data.local.MealEntity
import com.example.fittrack.data.local.MealItemEntity
import com.example.fittrack.data.local.MealWithItems
import com.example.fittrack.data.repository.NutritionRepository
import com.example.fittrack.domain.model.ClassificationResult
import com.example.fittrack.domain.model.DraftMealItem
import com.example.fittrack.domain.model.FoodPrediction
import com.example.fittrack.domain.util.DateTimeUtils
import com.example.fittrack.ml.FoodClassifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.util.UUID

data class MealDraftState(
    val mealType: String = "Lunch",
    val dateTimeMillis: Long = System.currentTimeMillis(),
    val photoPath: String? = null,
    val notes: String = "",
    val isClassifying: Boolean = false,
    val classificationResult: ClassificationResult? = null,
    val selectedFood: FoodItemEntity? = null,
    val pendingFoodName: String = "",
    val pendingSuggestedName: String? = null,
    val pendingConfidence: Float? = null,
    val draftItems: List<DraftMealItem> = emptyList(),
    val savedSuccessfully: Boolean = false,
    val errorMessage: String? = null
)

class MealViewModel(
    private val nutritionRepository: NutritionRepository,
    private val foodClassifier: FoodClassifier
) : ViewModel() {

    val allFoods: StateFlow<List<FoodItemEntity>> = nutritionRepository.observeAllFoods()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    val mealsForSelectedDate: StateFlow<List<MealWithItems>> = combine(
        nutritionRepository.observeAllMeals(),
        _selectedDate
    ) { allMeals, date ->
        val start = DateTimeUtils.startOfDayMillis(date)
        val end = DateTimeUtils.endOfDayMillis(date)
        allMeals.filter { it.meal.dateTime in start..end }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _draft = MutableStateFlow(MealDraftState())
    val draft: StateFlow<MealDraftState> = _draft.asStateFlow()

    fun startNewMealDraft(defaultType: String = inferMealType()) {
        _draft.value = MealDraftState(
            mealType = defaultType,
            dateTimeMillis = System.currentTimeMillis()
        )
    }

    private fun inferMealType(): String {
        val hour = java.time.LocalTime.now().hour
        return when {
            hour < 11 -> "Breakfast"
            hour < 16 -> "Lunch"
            hour < 21 -> "Dinner"
            else -> "Snack"
        }
    }

    fun updateMealType(type: String) = _draft.update { it.copy(mealType = type) }
    fun updateNotes(notes: String) = _draft.update { it.copy(notes = notes) }

    fun setPhotoAndClassify(path: String) {
        _draft.update {
            it.copy(
                photoPath = path,
                isClassifying = true,
                classificationResult = null,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            val result = foodClassifier.classifyPhoto(path)
            _draft.update {
                it.copy(
                    isClassifying = false,
                    classificationResult = result
                )
            }
        }
    }

    suspend fun copyUriToPrivatePhoto(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "meal_photos").apply { mkdirs() }
            val dest = File(dir, "meal_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            if (dest.exists() && dest.length() > 0L) dest.absolutePath else null
        }.getOrNull()
    }

    fun selectPrediction(prediction: FoodPrediction, onReady: () -> Unit) {
        viewModelScope.launch {
            val matched = prediction.matchedFoodId?.let { nutritionRepository.getFoodById(it) }
                ?: nutritionRepository.findFoodByNameApprox(prediction.label.substringBefore("(").trim()).firstOrNull()
            _draft.update {
                it.copy(
                    selectedFood = matched,
                    pendingFoodName = matched?.name ?: prediction.label,
                    pendingSuggestedName = prediction.label,
                    pendingConfidence = prediction.confidence
                )
            }
            onReady()
        }
    }

    fun selectFoodManually(food: FoodItemEntity, suggestedFromModel: String? = null) {
        _draft.update {
            it.copy(
                selectedFood = food,
                pendingFoodName = food.name,
                pendingSuggestedName = suggestedFromModel ?: it.pendingSuggestedName,
                errorMessage = null
            )
        }
    }

    fun createAndSelectCustomFood(
        name: String,
        foodGroup: String,
        servingGrams: Double,
        caloriesPer100g: Double?,
        proteinPer100g: Double?,
        carbsPer100g: Double?,
        fatPer100g: Double?,
        onReady: () -> Unit
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val entity = FoodItemEntity(
                name = name.trim(),
                foodGroup = foodGroup,
                servingDescription = "1 serving (${servingGrams.toInt()} g)",
                servingGrams = servingGrams,
                caloriesPer100g = caloriesPer100g,
                proteinPer100g = proteinPer100g,
                carbohydratesPer100g = carbsPer100g,
                fatPer100g = fatPer100g,
                dataSource = if (caloriesPer100g != null) "User-entered custom food" else "Unverified / missing nutrition",
                isCustom = true
            )
            val id = nutritionRepository.saveFood(entity)
            _draft.update {
                it.copy(
                    selectedFood = entity.copy(id = id),
                    pendingFoodName = entity.name,
                    pendingSuggestedName = null,
                    pendingConfidence = null
                )
            }
            onReady()
        }
    }

    fun addDraftItem(item: DraftMealItem) {
        _draft.update { it.copy(draftItems = it.draftItems + item, errorMessage = null) }
    }

    fun removeDraftItem(tempId: String) {
        _draft.update { it.copy(draftItems = it.draftItems.filterNot { item -> item.tempId == tempId }) }
    }

    fun saveMeal(immediateItem: DraftMealItem? = null) {
        val current = _draft.value
        val itemsToSave = if (immediateItem != null) current.draftItems + immediateItem else current.draftItems
        if (itemsToSave.isEmpty()) {
            _draft.update { it.copy(errorMessage = "Please confirm at least one food item before saving.") }
            return
        }
        viewModelScope.launch {
            val meal = MealEntity(
                dateTime = current.dateTimeMillis,
                mealType = current.mealType,
                photoPath = current.photoPath,
                notes = current.notes.trim().ifBlank { null }
            )
            val entities = itemsToSave.map { d ->
                MealItemEntity(
                    mealId = 0L,
                    foodItemId = d.foodItemId,
                    suggestedFoodName = d.suggestedFoodName,
                    foodName = d.foodName,
                    quantityGrams = d.quantityGrams,
                    estimatedCalories = d.estimatedCalories,
                    estimatedProtein = d.estimatedProtein,
                    estimatedCarbohydrates = d.estimatedCarbohydrates,
                    estimatedFat = d.estimatedFat,
                    recognitionConfidence = d.recognitionConfidence,
                    foodGroup = d.foodGroup,
                    dataSource = d.dataSource
                )
            }
            nutritionRepository.saveMealWithItems(meal, entities)
            _draft.update { it.copy(savedSuccessfully = true, errorMessage = null) }
        }
    }

    fun consumeSavedEvent() = _draft.update { it.copy(savedSuccessfully = false) }

    fun previousDay() { _selectedDate.value = _selectedDate.value.minusDays(1) }
    fun nextDay() { _selectedDate.value = _selectedDate.value.plusDays(1) }
    fun goToToday() { _selectedDate.value = LocalDate.now() }

    fun deleteMeal(mealId: Long) {
        viewModelScope.launch {
            nutritionRepository.deleteMealAndPhoto(mealId)
        }
    }

    fun buildDraftItemFromSelection(
        quantityGrams: Double,
        customCalories: Double?,
        customProtein: Double?,
        customCarbs: Double?,
        customFat: Double?
    ): DraftMealItem {
        val current = _draft.value
        val food = current.selectedFood
        val factor = quantityGrams / 100.0
        return DraftMealItem(
            tempId = UUID.randomUUID().toString(),
            foodItemId = food?.id,
            suggestedFoodName = current.pendingSuggestedName,
            foodName = food?.name ?: current.pendingFoodName.ifBlank { "Unnamed food" },
            foodGroup = food?.foodGroup ?: "Other",
            quantityGrams = quantityGrams,
            estimatedCalories = customCalories ?: food?.caloriesPer100g?.let { it * factor },
            estimatedProtein = customProtein ?: food?.proteinPer100g?.let { it * factor },
            estimatedCarbohydrates = customCarbs ?: food?.carbohydratesPer100g?.let { it * factor },
            estimatedFat = customFat ?: food?.fatPer100g?.let { it * factor },
            recognitionConfidence = current.pendingConfidence?.toDouble(),
            dataSource = food?.dataSource
        )
    }

    companion object {
        fun factory(
            nutritionRepository: NutritionRepository,
            foodClassifier: FoodClassifier
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MealViewModel(nutritionRepository, foodClassifier) as T
        }
    }
}
