package com.example.fittrack.feature.nutrition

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.ui.components.EstimateBadge
import com.example.fittrack.ui.components.FitCard
import com.example.fittrack.ui.components.InfoBanner
import com.example.fittrack.ui.components.MacroDonutChart
import com.example.fittrack.ui.components.SimpleLineChart
import com.example.fittrack.ui.theme.AmberSecondary
import com.example.fittrack.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionSummaryScreen(
    viewModel: NutritionViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nutrition Summary") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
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
            item {
                InfoBanner(
                    text = "Food calories consumed are displayed separately from exercise activity and are never automatically subtracted. All values are estimates based on your confirmed entries."
                )
            }

            item {
                FitCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Today's Estimated Intake", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                if (state.todayTotals.itemCount > 0) "~${state.todayTotals.calories.toInt()} kcal" else "—",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            state.userCalorieRef?.let {
                                Text(
                                    "Your configured reference: ${it.toInt()} kcal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        EstimateBadge()
                    }
                    if (state.todayTotals.missingNutritionItemCount > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Note: ${state.todayTotals.missingNutritionItemCount} logged item(s) have incomplete nutrition data.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    MacroDonutChart(
                        proteinG = state.todayTotals.protein,
                        carbsG = state.todayTotals.carbohydrates,
                        fatG = state.todayTotals.fat
                    )
                    state.userProteinRef?.let { pRef ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Your protein reference: ${"%.0f".format(state.todayTotals.protein)} / ${pRef.toInt()} g",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                FitCard {
                    Text("Meal-by-Meal Breakdown", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    state.mealTypeCalories.forEach { (type, kcal) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(type, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                if (kcal > 0.0) "~${kcal.toInt()} kcal" else "—",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (kcal > 0.0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                FitCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("7-Day Estimated Intake Trend", style = MaterialTheme.typography.titleMedium)
                        EstimateBadge("kcal/day")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SimpleLineChart(
                        points = state.sevenDayCalories,
                        lineColor = AmberSecondary
                    )
                }
            }

            item {
                Text("General Meal-Balance Observations", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Educational observations based only on today's logged foods — not a medical assessment.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(state.observations) { obs ->
                FitCard {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (obs.isPresent) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (obs.isPresent) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp)
                        )
                        Column {
                            Text(obs.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                obs.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}
