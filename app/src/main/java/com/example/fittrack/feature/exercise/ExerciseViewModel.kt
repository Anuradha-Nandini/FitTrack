package com.example.fittrack.feature.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.local.ExerciseEntity
import com.example.fittrack.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExerciseUiState(
    val query: String = "",
    val selectedCategory: String = "All",
    val exercises: List<ExerciseEntity> = emptyList()
)

class ExerciseViewModel(
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val categoryFlow = MutableStateFlow("All")

    val uiState: StateFlow<ExerciseUiState> = combine(
        workoutRepository.observeAllExercises(),
        queryFlow,
        categoryFlow
    ) { all, q, cat ->
        val filtered = all.filter { ex ->
            val matchCat = cat == "All" || ex.category.equals(cat, ignoreCase = true)
            val matchQuery = q.isBlank() || ex.name.contains(q.trim(), ignoreCase = true)
            matchCat && matchQuery
        }
        ExerciseUiState(query = q, selectedCategory = cat, exercises = filtered)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExerciseUiState())

    fun updateQuery(q: String) {
        queryFlow.value = q
    }

    fun selectCategory(cat: String) {
        categoryFlow.value = cat
    }

    fun addCustomExercise(name: String, category: String, instructions: String, notes: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            workoutRepository.saveExercise(
                ExerciseEntity(
                    name = name.trim(),
                    category = category,
                    instructions = instructions.trim().ifBlank { null },
                    notes = notes.trim().ifBlank { null },
                    isCustom = true
                )
            )
        }
    }

    fun updateExercise(exercise: ExerciseEntity) {
        viewModelScope.launch {
            workoutRepository.updateExercise(exercise)
        }
    }

    fun deleteExercise(exercise: ExerciseEntity) {
        viewModelScope.launch {
            workoutRepository.deleteExercise(exercise)
        }
    }

    companion object {
        fun factory(repo: WorkoutRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ExerciseViewModel(repo) as T
        }
    }
}
