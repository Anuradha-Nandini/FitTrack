package com.example.fittrack.feature.foodrecognition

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.feature.meal.MealViewModel
import com.example.fittrack.ui.components.EstimateBadge
import com.example.fittrack.ui.components.FitCard
import com.example.fittrack.ui.components.InfoBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortionNutritionScreen(
    viewModel: MealViewModel,
    onSavedMeal: () -> Unit,
    onAddAnotherItem: () -> Unit,
    onBack: () -> Unit
) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val food = draft.selectedFood
    val baseServing = food?.servingGrams ?: 100.0

    var selectedPreset by remember { mutableStateOf("Medium") }
    var gramsText by remember(baseServing) { mutableStateOf(baseServing.toInt().toString()) }
    var overrideCalories by remember { mutableStateOf("") }
    var overrideProtein by remember { mutableStateOf("") }
    var overrideCarbs by remember { mutableStateOf("") }
    var overrideFat by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val grams = gramsText.toDoubleOrNull()
    val factor = if (grams != null && grams > 0) grams / 100.0 else 0.0

    val estCalories = overrideCalories.toDoubleOrNull() ?: food?.caloriesPer100g?.let { it * factor }
    val estProtein = overrideProtein.toDoubleOrNull() ?: food?.proteinPer100g?.let { it * factor }
    val estCarbs = overrideCarbs.toDoubleOrNull() ?: food?.carbohydratesPer100g?.let { it * factor }
    val estFat = overrideFat.toDoubleOrNull() ?: food?.fatPer100g?.let { it * factor }

    fun applyPreset(label: String, multiplier: Double) {
        selectedPreset = label
        gramsText = (baseServing * multiplier).toInt().coerceAtLeast(1).toString()
        errorMsg = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Portion & Nutrition") },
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
                FitCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                food?.name ?: draft.pendingFoodName.ifBlank { "Selected food" },
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                "${draft.mealType} · ${food?.foodGroup ?: "Other"} · Ref: ${food?.servingDescription ?: "100 g"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        EstimateBadge("Estimate")
                    }
                    if (!draft.pendingSuggestedName.isNullOrBlank() && draft.pendingSuggestedName != food?.name) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Corrected from photo suggestion: \"${draft.pendingSuggestedName}\"",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (food?.caloriesPer100g == null) {
                item {
                    InfoBanner(
                        text = "Nutrition data is unavailable for this item in the local database. You can leave values blank (flagged as missing) or enter packaging values below.",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                item {
                    InfoBanner(
                        text = "Values are approximate estimates from ${food.dataSource ?: "local database"}. Actual nutrition varies with oil, sugar, recipe, and portion weight."
                    )
                }
            }

            errorMsg?.let {
                item { InfoBanner(text = it, tint = MaterialTheme.colorScheme.error) }
            }

            item {
                FitCard {
                    Text("Portion size", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Small" to 0.7, "Medium" to 1.0, "Large" to 1.5, "2×" to 2.0).forEach { (label, mult) ->
                            FilterChip(
                                selected = selectedPreset == label,
                                onClick = { applyPreset(label, mult) },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = gramsText,
                        onValueChange = {
                            gramsText = it
                            selectedPreset = "Custom"
                            errorMsg = null
                        },
                        label = { Text("Quantity (grams)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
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
                        Text("Estimated Nutrition", style = MaterialTheme.typography.titleMedium)
                        EstimateBadge()
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        NutrientMetric("Calories", estCalories?.let { "~${it.toInt()} kcal" } ?: "Missing")
                        NutrientMetric("Protein", estProtein?.let { "${"%.1f".format(it)} g" } ?: "—")
                        NutrientMetric("Carbs", estCarbs?.let { "${"%.1f".format(it)} g" } ?: "—")
                        NutrientMetric("Fat", estFat?.let { "${"%.1f".format(it)} g" } ?: "—")
                    }
                }
            }

            item {
                FitCard {
                    Text("Adjust Values (Optional)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Use reliable food packaging or recipe details if you have them.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = overrideCalories,
                            onValueChange = { overrideCalories = it },
                            label = { Text("kcal") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = overrideProtein,
                            onValueChange = { overrideProtein = it },
                            label = { Text("Protein g") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = overrideCarbs,
                            onValueChange = { overrideCarbs = it },
                            label = { Text("Carbs g") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = overrideFat,
                            onValueChange = { overrideFat = it },
                            label = { Text("Fat g") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val g = gramsText.toDoubleOrNull()
                            if (g == null || g <= 0.0) {
                                errorMsg = "Please enter a valid positive portion weight in grams."
                                return@Button
                            }
                            val item = viewModel.buildDraftItemFromSelection(
                                quantityGrams = g,
                                customCalories = overrideCalories.toDoubleOrNull()?.takeIf { it >= 0 },
                                customProtein = overrideProtein.toDoubleOrNull()?.takeIf { it >= 0 },
                                customCarbs = overrideCarbs.toDoubleOrNull()?.takeIf { it >= 0 },
                                customFat = overrideFat.toDoubleOrNull()?.takeIf { it >= 0 }
                            )
                            viewModel.saveMeal(immediateItem = item)
                            onSavedMeal()
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text("Save to ${draft.mealType}", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            val g = gramsText.toDoubleOrNull()
                            if (g == null || g <= 0.0) {
                                errorMsg = "Please enter a valid positive portion weight in grams."
                                return@OutlinedButton
                            }
                            val item = viewModel.buildDraftItemFromSelection(
                                quantityGrams = g,
                                customCalories = overrideCalories.toDoubleOrNull()?.takeIf { it >= 0 },
                                customProtein = overrideProtein.toDoubleOrNull()?.takeIf { it >= 0 },
                                customCarbs = overrideCarbs.toDoubleOrNull()?.takeIf { it >= 0 },
                                customFat = overrideFat.toDoubleOrNull()?.takeIf { it >= 0 }
                            )
                            viewModel.addDraftItem(item)
                            onAddAnotherItem()
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Add Another Food to This Meal")
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun NutrientMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
