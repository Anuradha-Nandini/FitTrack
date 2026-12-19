package com.example.fittrack.feature.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.domain.model.GoalTypes
import com.example.fittrack.domain.util.DateTimeUtils
import com.example.fittrack.ui.components.ConfirmDeleteDialog
import com.example.fittrack.ui.components.FitCard
import com.example.fittrack.ui.components.InfoBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.prefs

    var showPinDialog by remember { mutableStateOf(false) }
    var showGoalsDialog by remember { mutableStateOf(false) }
    var showDeletePhotosDialog by remember { mutableStateOf(false) }

    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) viewModel.exportCsvToUri(context, uri)
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* User chooses whether to grant notifications */ }

    val biometricAvailable = remember {
        val mgr = BiometricManager.from(context)
        mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
            BiometricManager.BIOMETRIC_SUCCESS
    }

    fun requestNotifPermIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Privacy") },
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
            state.statusMessage?.let { msg ->
                item {
                    InfoBanner(text = msg)
                }
            }

            // Units & Theme (Jetpack DataStore)
            item {
                FitCard {
                    Text("Preferences (DataStore)", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Units", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.useMetricUnits,
                            onClick = { viewModel.setUseMetricUnits(true) },
                            label = { Text("Metric (kg / km)") }
                        )
                        FilterChip(
                            selected = !prefs.useMetricUnits,
                            onClick = { viewModel.setUseMetricUnits(false) },
                            label = { Text("Imperial (lb / mi)") }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Appearance", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SYSTEM" to "System", "LIGHT" to "Light", "DARK" to "Dark").forEach { (key, label) ->
                            FilterChip(
                                selected = prefs.themeMode == key,
                                onClick = { viewModel.setThemeMode(key) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            // Optional User-Defined Goals (No default weight-loss / calorie target imposed)
            item {
                val wkGoal = state.activeGoals.firstOrNull { it.goalType == GoalTypes.WORKOUTS_PER_WEEK }?.targetValue?.toInt()
                val calGoal = state.activeGoals.firstOrNull { it.goalType == GoalTypes.DAILY_CALORIES_REF }?.targetValue?.toInt()
                val protGoal = state.activeGoals.firstOrNull { it.goalType == GoalTypes.DAILY_PROTEIN_REF }?.targetValue?.toInt()
                FitCard {
                    Text("Optional Personal Goals", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "No weight-loss or calorie targets are imposed by default. Set your own references only if you want them.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Workouts/week: ${wkGoal ?: "Off"} · Calorie ref: ${calGoal?.let { "$it kcal" } ?: "Off"} · Protein ref: ${protGoal?.let { "${it} g" } ?: "Off"}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { showGoalsDialog = true }) {
                        Text("Configure Goals")
                    }
                }
            }

            // Optional Local Authentication (PIN + Biometrics)
            item {
                FitCard {
                    Text("Security (Optional Local Lock)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Protect your local wellness log with an offline 4-digit PIN (salted SHA-256) and optional biometrics.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Local PIN Lock", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = prefs.pinLockEnabled,
                            onCheckedChange = { enable ->
                                if (enable) showPinDialog = true else viewModel.disablePin()
                            }
                        )
                    }
                    if (prefs.pinLockEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Biometric Unlock", style = MaterialTheme.typography.bodyLarge)
                                if (!biometricAvailable) {
                                    Text(
                                        "No biometric enrolled on this device",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.biometricEnabled,
                                enabled = biometricAvailable,
                                onCheckedChange = viewModel::setBiometricEnabled
                            )
                        }
                        TextButton(onClick = { showPinDialog = true }) {
                            Text("Change PIN")
                        }
                    }
                }
            }

            // WorkManager Reminders
            item {
                FitCard {
                    Text("Reminders (WorkManager)", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    ReminderRow(
                        title = "Workout reminder",
                        timeText = DateTimeUtils.formatHourMinute(prefs.workoutReminderHour, prefs.workoutReminderMinute),
                        enabled = prefs.workoutReminderEnabled,
                        onToggle = { enabled ->
                            if (enabled) requestNotifPermIfNeeded()
                            viewModel.setWorkoutReminder(context, enabled, prefs.workoutReminderHour, prefs.workoutReminderMinute)
                        },
                        onPickTime = {
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    requestNotifPermIfNeeded()
                                    viewModel.setWorkoutReminder(context, true, h, m)
                                },
                                prefs.workoutReminderHour,
                                prefs.workoutReminderMinute,
                                false
                            ).show()
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ReminderRow(
                        title = "Meal check-in reminder",
                        timeText = DateTimeUtils.formatHourMinute(prefs.mealReminderHour, prefs.mealReminderMinute),
                        enabled = prefs.mealReminderEnabled,
                        onToggle = { enabled ->
                            if (enabled) requestNotifPermIfNeeded()
                            viewModel.setMealReminder(context, enabled, prefs.mealReminderHour, prefs.mealReminderMinute)
                        },
                        onPickTime = {
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    requestNotifPermIfNeeded()
                                    viewModel.setMealReminder(context, true, h, m)
                                },
                                prefs.mealReminderHour,
                                prefs.mealReminderMinute,
                                false
                            ).show()
                        }
                    )
                }
            }

            // Privacy, Export & Data Management
            item {
                FitCard {
                    Text("Data & Privacy", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { csvLauncher.launch("fittrack_export.csv") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null)
                            Text(" Export CSV", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showDeletePhotosDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(" Clear Photos", maxLines = 1, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "• Offline-first: No backend, no cloud sync, no internet permission.\n" +
                            "• Nutrition provenance: Bundled local estimates inspired by USDA FoodData Central and IFCT reference tables.\n" +
                            "• On-device ML (LiteRT): ${if (state.isNeuralModelAvailable) "food_classifier.tflite active" else "No .tflite bundled yet (graceful offline fallback active)"}.\n" +
                            "• Wellness disclaimer: FitTrack is a personal logbook, not a medical diagnostic or diet-prescription tool.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showPinDialog) {
        var pin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-Digit Local PIN") },
            text = {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin = it },
                    label = { Text("4-digit PIN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = pin.length == 4,
                    onClick = {
                        viewModel.enablePin(pin)
                        showPinDialog = false
                    }
                ) { Text("Save PIN") }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showGoalsDialog) {
        var wk by remember {
            mutableStateOf(state.activeGoals.firstOrNull { it.goalType == GoalTypes.WORKOUTS_PER_WEEK }?.targetValue?.toInt()?.toString().orEmpty())
        }
        var cal by remember {
            mutableStateOf(state.activeGoals.firstOrNull { it.goalType == GoalTypes.DAILY_CALORIES_REF }?.targetValue?.toInt()?.toString().orEmpty())
        }
        var prot by remember {
            mutableStateOf(state.activeGoals.firstOrNull { it.goalType == GoalTypes.DAILY_PROTEIN_REF }?.targetValue?.toInt()?.toString().orEmpty())
        }
        AlertDialog(
            onDismissRequest = { showGoalsDialog = false },
            title = { Text("Configure Optional Goals") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Leave any field blank to disable that target.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = wk,
                        onValueChange = { wk = it },
                        label = { Text("Workouts per week") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cal,
                        onValueChange = { cal = it },
                        label = { Text("Daily calorie reference (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = prot,
                        onValueChange = { prot = it },
                        label = { Text("Daily protein reference (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.setGoals(wk, cal, prot)
                    showGoalsDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showGoalsDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeletePhotosDialog) {
        ConfirmDeleteDialog(
            title = "Delete all meal photos?",
            message = "This permanently deletes all meal photo files stored in app-private storage. Your text meal logs remain intact.",
            onConfirm = {
                viewModel.deleteAllMealPhotos()
                showDeletePhotosDialog = false
            },
            onDismiss = { showDeletePhotosDialog = false }
        )
    }
}

@Composable
private fun ReminderRow(
    title: String,
    timeText: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            TextButton(
                onClick = onPickTime,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("Time: $timeText", style = MaterialTheme.typography.labelLarge)
            }
        }
        Switch(checked = enabled, onCheckedChange = onToggle)
    }
}
