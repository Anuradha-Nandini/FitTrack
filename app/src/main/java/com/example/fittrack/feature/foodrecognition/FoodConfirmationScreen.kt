package com.example.fittrack.feature.foodrecognition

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.feature.meal.MealViewModel
import com.example.fittrack.ui.components.EstimateBadge
import com.example.fittrack.ui.components.FitCard
import com.example.fittrack.ui.components.InfoBanner
import com.example.fittrack.ui.components.LocalPhotoImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodConfirmationScreen(
    viewModel: MealViewModel,
    onConfirmedFood: () -> Unit,
    onBack: () -> Unit
) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val allFoods by viewModel.allFoods.collectAsStateWithLifecycle()
    var manualQuery by remember { mutableStateOf("") }

    val manualResults = remember(manualQuery, allFoods) {
        if (manualQuery.isBlank()) emptyList()
        else allFoods.filter { it.name.contains(manualQuery.trim(), ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Confirm Food Item") },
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
            if (!draft.photoPath.isNullOrBlank()) {
                item {
                    LocalPhotoImage(
                        photoPath = draft.photoPath,
                        contentDescription = "Captured meal photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        cornerRadius = 20.dp
                    )
                }
            }

            if (draft.isClassifying) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Analyzing photo on device...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                draft.classificationResult?.let { result ->
                    item {
                        InfoBanner(
                            text = result.statusMessage,
                            tint = if (result.isNeuralModelActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Suggested matches", style = MaterialTheme.typography.titleMedium)
                            EstimateBadge("Confidence ≠ accuracy")
                        }
                    }

                    items(result.predictions) { pred ->
                        FitCard(
                            onClick = { viewModel.selectPrediction(pred, onConfirmedFood) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pred.label, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Model score: ${(pred.confidence * 100).toInt()}% · Tap to confirm & set portion",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "Select",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text("Or correct it manually", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = manualQuery,
                    onValueChange = { manualQuery = it },
                    placeholder = { Text("Search local food database...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(manualResults, key = { it.id }) { food ->
                Surface(
                    onClick = {
                        viewModel.selectFoodManually(
                            food,
                            suggestedFromModel = draft.classificationResult?.predictions?.firstOrNull()?.label
                        )
                        onConfirmedFood()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)) {
                        Text(food.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "${food.foodGroup} · ${food.servingDescription}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            }
        }
    }
}
