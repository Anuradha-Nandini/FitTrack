package com.example.fittrack.feature.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.local.ExerciseEntity
import com.example.fittrack.data.local.WorkoutEntryEntity
import com.example.fittrack.data.local.WorkoutSessionEntity
import com.example.fittrack.data.local.WorkoutSessionWithEntries
import com.example.fittrack.data.preferences.UserPreferencesRepository
import com.example.fittrack.data.repository.WorkoutRepository
import com.example.fittrack.domain.model.DraftWorkoutEntry
import com.example.fittrack.domain.util.UnitConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class LogWorkoutFormState(
    val editingSessionId: Long = 0L,
    val title: String = "",
    val category: String = "Strength",
    val dateTimeMillis: Long = System.currentTimeMillis(),
    val durationMinutes: String = "45",
    val notes: String = "",
    val entries: List<DraftWorkoutEntry> = emptyList(),
    val errorMessage: String? = null,
    val useMetricUnits: Boolean = true,
    val savedSessionId: Long? = null
)

class WorkoutViewModel(
    private val workoutRepository: WorkoutRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val allExercises: StateFlow<List<ExerciseEntity>> = workoutRepository.observeAllExercises()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allSessions: StateFlow<List<WorkoutSessionWithEntries>> = workoutRepository.observeAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _form = MutableStateFlow(LogWorkoutFormState())
    val form: StateFlow<LogWorkoutFormState> = _form.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _form.update { it.copy(useMetricUnits = prefs.useMetricUnits) }
            }
        }
    }

    fun startNewSession() {
        viewModelScope.launch {
            val metric = preferencesRepository.preferencesFlow.first().useMetricUnits
            _form.value = LogWorkoutFormState(
                dateTimeMillis = System.currentTimeMillis(),
                useMetricUnits = metric
            )
        }
    }

    fun loadSessionForEdit(sessionId: Long) {
        viewModelScope.launch {
            val metric = preferencesRepository.preferencesFlow.first().useMetricUnits
            val existing = workoutRepository.getSessionById(sessionId) ?: return@launch
            val drafts = existing.entries.map { e ->
                DraftWorkoutEntry(
                    tempId = UUID.randomUUID().toString(),
                    exerciseId = e.exerciseId,
                    exerciseName = e.exerciseName,
                    category = existing.session.category,
                    sets = e.sets?.toString().orEmpty(),
                    repetitions = e.repetitions?.toString().orEmpty(),
                    weightInput = e.weightKg?.let { UnitConverter.formatNumber(UnitConverter.kgToDisplay(it, metric)) }.orEmpty(),
                    distanceInput = e.distanceKm?.let { UnitConverter.formatNumber(UnitConverter.kmToDisplay(it, metric), 2) }.orEmpty(),
                    durationMinutes = e.durationMinutes?.toString().orEmpty(),
                    notes = e.notes.orEmpty()
                )
            }
            _form.value = LogWorkoutFormState(
                editingSessionId = existing.session.id,
                title = existing.session.title,
                category = existing.session.category,
                dateTimeMillis = existing.session.dateTime,
                durationMinutes = existing.session.durationMinutes.toString(),
                notes = existing.session.notes.orEmpty(),
                entries = drafts,
                useMetricUnits = metric
            )
        }
    }

    fun updateTitle(v: String) = _form.update { it.copy(title = v, errorMessage = null) }
    fun updateCategory(v: String) = _form.update { it.copy(category = v, errorMessage = null) }
    fun updateDateTime(millis: Long) = _form.update { it.copy(dateTimeMillis = millis) }
    fun updateDuration(v: String) = _form.update { it.copy(durationMinutes = v, errorMessage = null) }
    fun updateNotes(v: String) = _form.update { it.copy(notes = v) }

    fun addExerciseFromLibrary(exercise: ExerciseEntity) {
        val draft = DraftWorkoutEntry(
            tempId = UUID.randomUUID().toString(),
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            category = exercise.category
        )
        _form.update { it.copy(entries = it.entries + draft, errorMessage = null) }
    }

    fun addManualExercise(name: String, category: String) {
        if (name.isBlank()) return
        val draft = DraftWorkoutEntry(
            tempId = UUID.randomUUID().toString(),
            exerciseId = null,
            exerciseName = name.trim(),
            category = category
        )
        _form.update { it.copy(entries = it.entries + draft, errorMessage = null) }
    }

    fun updateEntry(tempId: String, transform: (DraftWorkoutEntry) -> DraftWorkoutEntry) {
        _form.update { state ->
            state.copy(
                entries = state.entries.map { if (it.tempId == tempId) transform(it) else it },
                errorMessage = null
            )
        }
    }

    fun removeEntry(tempId: String) {
        _form.update { state -> state.copy(entries = state.entries.filterNot { it.tempId == tempId }) }
    }

    fun saveWorkout() {
        val state = _form.value
        val trimmedTitle = state.title.trim()

        if (trimmedTitle.isBlank() && state.entries.isEmpty()) {
            _form.update { it.copy(errorMessage = "Please enter a workout title or add at least one exercise.") }
            return
        }

        val sessionDuration = state.durationMinutes.trim().let {
            if (it.isEmpty()) 0 else it.toIntOrNull()
        }
        if (sessionDuration == null || sessionDuration < 0) {
            _form.update { it.copy(errorMessage = "Duration must be a non-negative whole number.") }
            return
        }

        val parsedEntries = mutableListOf<WorkoutEntryEntity>()
        for (entry in state.entries) {
            val sets = entry.sets.trim().let { if (it.isEmpty()) null else it.toIntOrNull() }
            if (entry.sets.isNotBlank() && (sets == null || sets < 0)) {
                _form.update { it.copy(errorMessage = "Sets for \"${entry.exerciseName}\" cannot be negative or invalid.") }
                return
            }
            val reps = entry.repetitions.trim().let { if (it.isEmpty()) null else it.toIntOrNull() }
            if (entry.repetitions.isNotBlank() && (reps == null || reps < 0)) {
                _form.update { it.copy(errorMessage = "Repetitions for \"${entry.exerciseName}\" cannot be negative or invalid.") }
                return
            }
            val weightDisplay = entry.weightInput.trim().let { if (it.isEmpty()) null else it.toDoubleOrNull() }
            if (entry.weightInput.isNotBlank() && (weightDisplay == null || weightDisplay < 0.0)) {
                _form.update { it.copy(errorMessage = "Weight for \"${entry.exerciseName}\" cannot be negative or invalid.") }
                return
            }
            val distDisplay = entry.distanceInput.trim().let { if (it.isEmpty()) null else it.toDoubleOrNull() }
            if (entry.distanceInput.isNotBlank() && (distDisplay == null || distDisplay < 0.0)) {
                _form.update { it.copy(errorMessage = "Distance for \"${entry.exerciseName}\" cannot be negative or invalid.") }
                return
            }
            val exDur = entry.durationMinutes.trim().let { if (it.isEmpty()) null else it.toIntOrNull() }
            if (entry.durationMinutes.isNotBlank() && (exDur == null || exDur < 0)) {
                _form.update { it.copy(errorMessage = "Duration for \"${entry.exerciseName}\" cannot be negative or invalid.") }
                return
            }

            parsedEntries.add(
                WorkoutEntryEntity(
                    sessionId = state.editingSessionId,
                    exerciseId = entry.exerciseId,
                    exerciseName = entry.exerciseName,
                    sets = sets,
                    repetitions = reps,
                    weightKg = weightDisplay?.let { UnitConverter.displayToKg(it, state.useMetricUnits) },
                    distanceKm = distDisplay?.let { UnitConverter.displayToKm(it, state.useMetricUnits) },
                    durationMinutes = exDur,
                    notes = entry.notes.trim().ifBlank { null }
                )
            )
        }

        val finalTitle = trimmedTitle.ifBlank {
            "${state.category} Session"
        }

        viewModelScope.launch {
            val id = workoutRepository.saveSessionWithEntries(
                session = WorkoutSessionEntity(
                    id = state.editingSessionId,
                    dateTime = state.dateTimeMillis,
                    title = finalTitle,
                    category = state.category,
                    durationMinutes = sessionDuration,
                    notes = state.notes.trim().ifBlank { null }
                ),
                entries = parsedEntries
            )
            _form.update { it.copy(savedSessionId = id, errorMessage = null) }
        }
    }

    fun consumeSavedEvent() = _form.update { it.copy(savedSessionId = null) }

    fun observeSession(sessionId: Long): StateFlow<WorkoutSessionWithEntries?> =
        workoutRepository.observeSessionById(sessionId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun deleteSession(sessionId: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            workoutRepository.deleteSessionById(sessionId)
            onDone()
        }
    }

    companion object {
        fun factory(
            workoutRepository: WorkoutRepository,
            preferencesRepository: UserPreferencesRepository
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                WorkoutViewModel(workoutRepository, preferencesRepository) as T
        }
    }
}
