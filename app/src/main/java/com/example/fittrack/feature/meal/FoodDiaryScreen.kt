package com.example.fittrack.feature.meal

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.data.local.MealWithItems
import com.example.fittrack.domain.model.MealTypes
import com.example.fittrack.domain.util.DateTimeUtils
import com.example.fittrack.ui.components.ConfirmDeleteDialog
import com.example.fittrack.ui.components.EmptyStateView
import com.example.fittrack.ui.components.EstimateBadge
import com.example.fittrack.ui.components.FitCard
import com.example.fittrack.ui.components.LocalPhotoImage

@Composable
fun FoodDiaryScreen(
    viewModel: MealViewModel,
    onAddMeal: () -> Unit,
    onOpenNutritionSummary: () -> Unit
) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val meals by viewModel.mealsForSelectedDate.collectAsStateWithLifecycle()
    var mealToDelete by remember { mutableStateOf<MealWithItems?>(null) }

    val allItems = meals.flatMap { it.items }
    val dayCalories = allItems.sumOf { it.estimatedCalories ?: 0.0 }
    val missingCount = allItems.count { it.estimatedCalories == null }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddMeal) {
                Icon(Icons.Rounded.Add, contentDescription = "Add meal")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Food Diary", style = MaterialTheme.typography.headlineMedium)
                    IconButton(onClick = onOpenNutritionSummary) {
                        Icon(Icons.Rounded.Analytics, contentDescription = "Nutrition summary")
                    }
                }
            }

            // Day switcher
            item {
                FitCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = viewModel::previousDay) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous day")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(DateTimeUtils.formatDate(selectedDate), style = MaterialTheme.typography.titleMedium)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    if (allItems.isEmpty()) "No intake logged" else "~${dayCalories.toInt()} kcal",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                if (allItems.isNotEmpty()) EstimateBadge()
                            }
                            if (missingCount > 0) {
                                Text(
                                    "$missingCount item${if (missingCount == 1) "" else "s"} missing nutrition data",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        IconButton(onClick = viewModel::nextDay) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next day")
                        }
                    }
                }
            }

            if (meals.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.Restaurant,
                        title = "Nothing logged for this day",
                        message = "Tap + to capture a food photo or add a meal manually."
                    )
                }
            } else {
                val grouped = MealTypes.ALL.mapNotNull { type ->
                    val list = meals.filter { it.meal.mealType.equals(type, true) }
                    if (list.isEmpty()) null else type to list
                }
                grouped.forEach { (type, list) ->
                    item(key = "hdr_$type") {
                        Text(type, style = MaterialTheme.typography.titleMedium)
                    }
                    items(list, key = { it.meal.id }) { mw ->
                        FitCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                if (!mw.meal.photoPath.isNullOrBlank()) {
                                    LocalPhotoImage(
                                        photoPath = mw.meal.photoPath,
                                        contentDescription = "Meal photo",
                                        modifier = Modifier.size(64.dp),
                                        cornerRadius = 12.dp,
                                        maxDimension = 256
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        DateTimeUtils.formatTime(mw.meal.dateTime),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    mw.items.forEach { item ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "${item.foodName} (${item.quantityGrams?.toInt() ?: 0}g)",
                                                style = MaterialTheme.typography.bodyLarge,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                item.estimatedCalories?.let { "~${it.toInt()} kcal" } ?: "Missing",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (item.estimatedCalories != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    if (!mw.meal.notes.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            mw.meal.notes,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { mealToDelete = mw }) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Delete meal",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    mealToDelete?.let { mw ->
        ConfirmDeleteDialog(
            title = "Delete meal?",
            message = "This removes the meal record and any locally saved photo attached to it.",
            onConfirm = {
                viewModel.deleteMeal(mw.meal.id)
                mealToDelete = null
            },
            onDismiss = { mealToDelete = null }
        )
    }
}
