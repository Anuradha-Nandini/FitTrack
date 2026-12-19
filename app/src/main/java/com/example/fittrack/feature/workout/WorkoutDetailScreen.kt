package com.example.fittrack.feature.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.domain.util.DateTimeUtils
import com.example.fittrack.domain.util.UnitConverter
import com.example.fittrack.ui.components.ConfirmDeleteDialog
import com.example.fittrack.ui.components.FitCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    sessionId: Long,
    viewModel: WorkoutViewModel,
    onEdit: (Long) -> Unit,
    onDeleted: () -> Unit,
    onBack: () -> Unit
) {
    val sessionWithEntries by remember(sessionId) {
        viewModel.observeSession(sessionId)
    }.collectAsStateWithLifecycle()
    val formState by viewModel.form.collectAsStateWithLifecycle()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Workout Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onEdit(sessionId) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit workout")
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete workout", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        val data = sessionWithEntries
        if (data == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
            ) {
                Text("Loading workout...", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    FitCard {
                        Text(data.session.title, style = MaterialTheme.typography.headlineSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "${data.session.category} · ${data.session.durationMinutes} min",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            DateTimeUtils.formatDateTime(data.session.dateTime),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!data.session.notes.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(data.session.notes, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                item {
                    Text(
                        "Recorded Exercises (${data.entries.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(data.entries, key = { it.id }) { e ->
                    FitCard {
                        Text(e.exerciseName, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            e.sets?.let { Text("Sets: $it", style = MaterialTheme.typography.bodyMedium) }
                            e.repetitions?.let { Text("Reps: $it", style = MaterialTheme.typography.bodyMedium) }
                            e.weightKg?.let {
                                Text(
                                    "Weight: ${UnitConverter.formatWeight(it, formState.useMetricUnits)}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            e.durationMinutes?.let { Text("Time: $it min", style = MaterialTheme.typography.bodyMedium) }
                            e.distanceKm?.let {
                                Text(
                                    "Distance: ${UnitConverter.formatDistance(it, formState.useMetricUnits)}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        if (!e.notes.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                e.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        ConfirmDeleteDialog(
            title = "Delete workout session?",
            message = "This will permanently remove this workout and its recorded exercises from your local database.",
            onConfirm = {
                showDeleteConfirm = false
                viewModel.deleteSession(sessionId, onDeleted)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}
