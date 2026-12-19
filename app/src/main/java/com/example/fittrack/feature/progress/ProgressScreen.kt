package com.example.fittrack.feature.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.domain.util.DateTimeUtils
import com.example.fittrack.ui.components.EmptyStateView
import com.example.fittrack.ui.components.EstimateBadge
import com.example.fittrack.ui.components.FitCard
import com.example.fittrack.ui.components.SimpleBarChart
import com.example.fittrack.ui.components.SimpleLineChart
import com.example.fittrack.ui.components.StatTile
import com.example.fittrack.ui.theme.AmberSecondary
import com.example.fittrack.ui.theme.TealPrimary

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Progress & Trends", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Based solely on your locally recorded workouts and meal estimates.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    label = "This week",
                    value = "${state.workoutsThisWeek}",
                    subtitle = "sessions",
                    icon = Icons.Rounded.FitnessCenter,
                    accent = TealPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "This month",
                    value = "${state.workoutsThisMonth}",
                    subtitle = "sessions",
                    icon = Icons.Rounded.CalendarMonth,
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Total time",
                    value = "${state.totalRecordedMinutes}",
                    subtitle = "minutes",
                    icon = Icons.Rounded.Timer,
                    accent = AmberSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            FitCard {
                Text("Weekly Workout Duration (min)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))
                SimpleBarChart(
                    points = state.weeklyWorkoutBars,
                    barColor = TealPrimary,
                    unitSuffix = "m"
                )
            }
        }

        item {
            FitCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("7-Day Estimated Calorie Intake", style = MaterialTheme.typography.titleMedium)
                    EstimateBadge()
                }
                Spacer(modifier = Modifier.height(12.dp))
                SimpleLineChart(
                    points = state.sevenDayIntakeLine,
                    lineColor = AmberSecondary
                )
            }
        }

        item {
            FitCard {
                Text("Exercise Progression", style = MaterialTheme.typography.titleMedium)
                if (state.availableExercises.isEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Log workouts with weights, reps, or distances to track progression over time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.availableExercises) { name ->
                            FilterChip(
                                selected = state.selectedExercise == name,
                                onClick = { viewModel.selectExercise(name) },
                                label = { Text(name) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        state.exerciseMetricLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SimpleLineChart(
                        points = state.exerciseProgressPoints,
                        lineColor = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }

        item {
            Text("Personal Records (User-Entered)", style = MaterialTheme.typography.titleMedium)
        }
        if (state.personalRecords.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.EmojiEvents,
                    title = "No personal records yet",
                    message = "Your best weight, distance, or reps per exercise will appear here."
                )
            }
        } else {
            items(state.personalRecords) { pr ->
                FitCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(pr.exerciseName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${pr.metricLabel} · ${DateTimeUtils.formatShortDate(pr.dateMillis)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            pr.valueText,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
