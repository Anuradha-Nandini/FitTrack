package com.example.fittrack.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.domain.util.DateTimeUtils
import com.example.fittrack.ui.components.EstimateBadge
import com.example.fittrack.ui.components.FitCard
import com.example.fittrack.ui.components.MacroDonutChart
import com.example.fittrack.ui.components.SectionHeader
import com.example.fittrack.ui.components.StatTile
import com.example.fittrack.ui.theme.AmberSecondary
import com.example.fittrack.ui.theme.TealPrimary
import java.time.LocalDate

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onLogWorkout: () -> Unit,
    onAddMeal: () -> Unit,
    onOpenExercises: () -> Unit,
    onOpenNutritionSummary: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWorkoutDetail: (Long) -> Unit,
    onOpenDiary: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Greeting header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DateTimeUtils.formatDate(LocalDate.now()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (state.userName.isNotBlank()) "Hi, ${state.userName}" else "FitTrack Logbook",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row {
                    IconButton(onClick = onOpenExercises) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = "Exercise Library")
                    }
                    IconButton(onClick = onOpenHistory) {
                        Icon(Icons.Rounded.History, contentDescription = "History")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                    }
                }
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLogWorkout,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Workout", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onAddMeal,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Meal", maxLines = 1)
                }
            }
        }

        // 2x2 Summary KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        label = "Workouts this week",
                        value = "${state.workoutsThisWeek}",
                        subtitle = state.weeklyWorkoutGoal?.let { "Goal: $it / week" } ?: "${state.workoutsToday} today",
                        icon = Icons.Rounded.FitnessCenter,
                        accent = TealPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Exercise duration",
                        value = "${state.weeklyWorkoutDurationMin} min",
                        subtitle = "This week",
                        icon = Icons.Rounded.Timer,
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        label = "Est. intake today",
                        value = if (state.todayNutrition.itemCount > 0) "${state.todayNutrition.calories.toInt()} kcal" else "—",
                        subtitle = state.dailyCalorieTarget?.let { "User ref: ${it.toInt()} kcal" } ?: "Approximate",
                        icon = Icons.Rounded.LocalFireDepartment,
                        accent = AmberSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Meals logged today",
                        value = "${state.mealsToday}",
                        subtitle = if (state.todayNutrition.missingNutritionItemCount > 0)
                            "${state.todayNutrition.missingNutritionItemCount} missing data"
                        else "Food diary",
                        icon = Icons.Rounded.Restaurant,
                        accent = AmberSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Optional User-Configured Weekly Goal Progress
        state.weeklyWorkoutGoal?.let { target ->
            if (target > 0) {
                item {
                    FitCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Weekly workout goal", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${state.workoutsThisWeek} / $target",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (state.workoutsThisWeek.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // Nutrition & Macro Overview
        item {
            FitCard(onClick = onOpenNutritionSummary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Today's Macro Overview", style = MaterialTheme.typography.titleMedium)
                    EstimateBadge()
                }
                Spacer(modifier = Modifier.height(12.dp))
                MacroDonutChart(
                    proteinG = state.todayNutrition.protein,
                    carbsG = state.todayNutrition.carbohydrates,
                    fatG = state.todayNutrition.fat
                )
                Spacer(modifier = Modifier.height(10.dp))
                val topNote = state.balanceObservations.firstOrNull()
                if (topNote != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = topNote.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Food calories are shown separately from exercise activity. Tap for summary & observations.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Recent Workouts
        item {
            SectionHeader(
                title = "Recent Workouts",
                actionLabel = "See all",
                onActionClick = onOpenHistory
            )
        }
        if (state.recentWorkouts.isEmpty()) {
            item {
                FitCard(onClick = onLogWorkout) {
                    Text("No workouts recorded yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "Tap Log Workout to record strength sets, a run, yoga, or sports.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.recentWorkouts, key = { "w_${it.session.id}" }) { sw ->
                FitCard(onClick = { onOpenWorkoutDetail(sw.session.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sw.session.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${sw.session.category} · ${sw.entries.size} exercise${if (sw.entries.size == 1) "" else "s"} · ${DateTimeUtils.formatShortDate(sw.session.dateTime)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${sw.session.durationMinutes} min",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Recent Meals
        item {
            SectionHeader(
                title = "Recent Meals",
                actionLabel = "Food diary",
                onActionClick = onOpenDiary
            )
        }
        if (state.recentMeals.isEmpty()) {
            item {
                FitCard(onClick = onAddMeal) {
                    Text("No meals logged yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "Tap Add Meal to take a photo or search the offline food database.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.recentMeals, key = { "m_${it.meal.id}" }) { mw ->
                val estKcal = mw.items.sumOf { it.estimatedCalories ?: 0.0 }
                val hasMissing = mw.items.any { it.estimatedCalories == null }
                FitCard(onClick = onOpenDiary) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Restaurant,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mw.meal.mealType,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = mw.items.joinToString(", ") { it.foodName }.ifBlank { "No items" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (hasMissing && estKcal == 0.0) "Missing" else "~${estKcal.toInt()} kcal",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = DateTimeUtils.formatTime(mw.meal.dateTime),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
