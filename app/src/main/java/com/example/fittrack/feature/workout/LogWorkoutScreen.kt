package com.example.fittrack.feature.workout

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.data.local.ExerciseEntity
import com.example.fittrack.domain.model.WorkoutCategories
import com.example.fittrack.domain.util.DateTimeUtils
import com.example.fittrack.domain.util.UnitConverter
import com.example.fittrack.ui.components.FitCard
import com.example.fittrack.ui.components.InfoBanner
import com.example.fittrack.ui.components.RestTimerDialog
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogWorkoutScreen(
    viewModel: WorkoutViewModel,
    editingSessionId: Long? = null,
    onSaved: (Long) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.form.collectAsStateWithLifecycle()
    val exercises by viewModel.allExercises.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showPicker by remember { mutableStateOf(false) }
    var showRestTimer by remember { mutableStateOf(false) }

    LaunchedEffect(editingSessionId) {
        if (editingSessionId != null && editingSessionId > 0L) {
            viewModel.loadSessionForEdit(editingSessionId)
        } else {
            viewModel.startNewSession()
        }
    }

    LaunchedEffect(state.savedSessionId) {
        val id = state.savedSessionId
        if (id != null) {
            viewModel.consumeSavedEvent()
            onSaved(id)
        }
    }

    fun openDateTimePicker() {
        val dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(state.dateTimeMillis), ZoneId.systemDefault())
        DatePickerDialog(
            context,
            { _, year, month, day ->
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        val updated = LocalDateTime.of(year, month + 1, day, hour, minute)
                        viewModel.updateDateTime(updated.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                    },
                    dt.hour,
                    dt.minute,
                    false
                ).show()
            },
            dt.year,
            dt.monthValue - 1,
            dt.dayOfMonth
        ).show()
    }

    val weightUnit = UnitConverter.weightUnit(state.useMetricUnits)
    val distanceUnit = UnitConverter.distanceUnit(state.useMetricUnits)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.editingSessionId > 0L) "Edit Workout" else "Log Workout") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showRestTimer = true }) {
                        Icon(Icons.Rounded.Timer, contentDescription = "Rest timer")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.errorMessage?.let { err ->
                item {
                    InfoBanner(text = err, tint = MaterialTheme.colorScheme.error)
                }
            }

            item {
                FitCard {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = viewModel::updateTitle,
                        label = { Text("Workout title") },
                        placeholder = { Text("e.g., Upper Body, Morning Run") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Workout type", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WorkoutCategories.ALL) { cat ->
                            FilterChip(
                                selected = state.category == cat,
                                onClick = { viewModel.updateCategory(cat) },
                                label = { Text(cat) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = state.durationMinutes,
                            onValueChange = viewModel::updateDuration,
                            label = { Text("Duration (min)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { openDateTimePicker() },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(56.dp)
                        ) {
                            Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                DateTimeUtils.formatShortDate(state.dateTimeMillis) + " · " + DateTimeUtils.formatTime(state.dateTimeMillis),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = viewModel::updateNotes,
                        label = { Text("Session notes (optional)") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Exercises (${state.entries.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedButton(onClick = { showPicker = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Exercise")
                    }
                }
            }

            if (state.entries.isEmpty()) {
                item {
                    InfoBanner(
                        text = "Tap \"Add Exercise\" to record sets, reps, weight (for strength) or duration and distance (for cardio)."
                    )
                }
            } else {
                items(state.entries, key = { it.tempId }) { entry ->
                    val isCardio = entry.category.equals("Cardio", true) || state.category.equals("Cardio", true)
                    val isFlex = entry.category.equals("Flexibility", true) || state.category.equals("Flexibility", true)
                    FitCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.exerciseName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    entry.category,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { viewModel.removeEntry(entry.tempId) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (isCardio) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = entry.durationMinutes,
                                    onValueChange = { v -> viewModel.updateEntry(entry.tempId) { it.copy(durationMinutes = v) } },
                                    label = { Text("Minutes") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = entry.distanceInput,
                                    onValueChange = { v -> viewModel.updateEntry(entry.tempId) { it.copy(distanceInput = v) } },
                                    label = { Text("Distance ($distanceUnit)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else if (isFlex) {
                            OutlinedTextField(
                                value = entry.durationMinutes,
                                onValueChange = { v -> viewModel.updateEntry(entry.tempId) { it.copy(durationMinutes = v) } },
                                label = { Text("Duration (min)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            // Adaptive strength / sports fields
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = entry.sets,
                                    onValueChange = { v -> viewModel.updateEntry(entry.tempId) { it.copy(sets = v) } },
                                    label = { Text("Sets") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = entry.repetitions,
                                    onValueChange = { v -> viewModel.updateEntry(entry.tempId) { it.copy(repetitions = v) } },
                                    label = { Text("Reps") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = entry.weightInput,
                                    onValueChange = { v -> viewModel.updateEntry(entry.tempId) { it.copy(weightInput = v) } },
                                    label = { Text(weightUnit) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = entry.notes,
                            onValueChange = { v -> viewModel.updateEntry(entry.tempId) { it.copy(notes = v) } },
                            label = { Text("Exercise notes (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { viewModel.saveWorkout() },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        if (state.editingSessionId > 0L) "Save Changes" else "Save Workout",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showPicker) {
        ExercisePickerDialog(
            exercises = exercises,
            defaultCategory = state.category,
            onSelectLibrary = { ex ->
                viewModel.addExerciseFromLibrary(ex)
                showPicker = false
            },
            onAddManual = { name, cat ->
                viewModel.addManualExercise(name, cat)
                showPicker = false
            },
            onDismiss = { showPicker = false }
        )
    }

    if (showRestTimer) {
        RestTimerDialog(onDismiss = { showRestTimer = false })
    }
}

@Composable
private fun ExercisePickerDialog(
    exercises: List<ExerciseEntity>,
    defaultCategory: String,
    onSelectLibrary: (ExerciseEntity) -> Unit,
    onAddManual: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, exercises) {
        exercises.filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Exercise") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search or type new name...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (query.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { onAddManual(query, defaultCategory) }) {
                        Text("+ Add \"${query.trim()}\" as custom entry")
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(modifier = Modifier.height(280.dp)) {
                    items(filtered, key = { it.id }) { ex ->
                        Surface(
                            onClick = { onSelectLibrary(ex) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)) {
                                Text(ex.name, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    ex.category,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
