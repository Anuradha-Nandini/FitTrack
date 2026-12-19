package com.example.fittrack.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fittrack.di.AppContainer
import com.example.fittrack.feature.dashboard.DashboardScreen
import com.example.fittrack.feature.dashboard.DashboardViewModel
import com.example.fittrack.feature.exercise.ExerciseLibraryScreen
import com.example.fittrack.feature.exercise.ExerciseViewModel
import com.example.fittrack.feature.foodrecognition.FoodConfirmationScreen
import com.example.fittrack.feature.foodrecognition.PortionNutritionScreen
import com.example.fittrack.feature.history.HistoryScreen
import com.example.fittrack.feature.history.HistoryViewModel
import com.example.fittrack.feature.meal.AddMealScreen
import com.example.fittrack.feature.meal.FoodDiaryScreen
import com.example.fittrack.feature.meal.MealViewModel
import com.example.fittrack.feature.nutrition.NutritionSummaryScreen
import com.example.fittrack.feature.nutrition.NutritionViewModel
import com.example.fittrack.feature.progress.ProgressScreen
import com.example.fittrack.feature.progress.ProgressViewModel
import com.example.fittrack.feature.settings.SettingsScreen
import com.example.fittrack.feature.settings.SettingsViewModel
import com.example.fittrack.feature.workout.LogWorkoutScreen
import com.example.fittrack.feature.workout.WorkoutDetailScreen
import com.example.fittrack.feature.workout.WorkoutViewModel

object Routes {
    const val DASHBOARD = "dashboard"
    const val DIARY = "diary"
    const val PROGRESS = "progress"
    const val LOG_WORKOUT = "log_workout"
    const val EDIT_WORKOUT = "edit_workout/{sessionId}"
    const val WORKOUT_DETAIL = "workout_detail/{sessionId}"
    const val EXERCISES = "exercises"
    const val ADD_MEAL = "add_meal"
    const val FOOD_CONFIRMATION = "food_confirmation"
    const val PORTION_NUTRITION = "portion_nutrition"
    const val NUTRITION_SUMMARY = "nutrition_summary"
    const val HISTORY = "history"
    const val SETTINGS = "settings"

    fun workoutDetail(id: Long) = "workout_detail/$id"
    fun editWorkout(id: Long) = "edit_workout/$id"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(Routes.DASHBOARD, "Dashboard", Icons.Rounded.Home),
    BottomTab(Routes.HISTORY, "History", Icons.Rounded.FitnessCenter),
    BottomTab(Routes.DIARY, "Diary", Icons.Rounded.Restaurant),
    BottomTab(Routes.PROGRESS, "Progress", Icons.Rounded.ShowChart)
)

@Composable
fun FitTrackNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val showBottomBar = bottomTabs.any { tab -> currentDest?.route == tab.route }

    // Shared ViewModels scoped to the NavHost activity owner for smooth multi-step flows
    val workoutVm: WorkoutViewModel = viewModel(
        factory = WorkoutViewModel.factory(container.workoutRepository, container.preferencesRepository)
    )
    val mealVm: MealViewModel = viewModel(
        factory = MealViewModel.factory(container.nutritionRepository, container.foodClassifier)
    )
    val mealDraft by mealVm.draft.collectAsStateWithLifecycle()

    LaunchedEffect(mealDraft.savedSuccessfully) {
        if (mealDraft.savedSuccessfully) {
            mealVm.consumeSavedEvent()
            mealVm.startNewMealDraft()
            navController.navigate(Routes.DIARY) {
                popUpTo(Routes.DASHBOARD) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.DASHBOARD) {
                val vm: DashboardViewModel = viewModel(
                    factory = DashboardViewModel.factory(
                        container.workoutRepository,
                        container.nutritionRepository,
                        container.goalRepository,
                        container.preferencesRepository
                    )
                )
                DashboardScreen(
                    viewModel = vm,
                    onLogWorkout = { navController.navigate(Routes.LOG_WORKOUT) },
                    onAddMeal = {
                        mealVm.startNewMealDraft()
                        navController.navigate(Routes.ADD_MEAL)
                    },
                    onOpenExercises = { navController.navigate(Routes.EXERCISES) },
                    onOpenNutritionSummary = { navController.navigate(Routes.NUTRITION_SUMMARY) },
                    onOpenHistory = { navController.navigate(Routes.HISTORY) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenWorkoutDetail = { id -> navController.navigate(Routes.workoutDetail(id)) },
                    onOpenDiary = { navController.navigate(Routes.DIARY) }
                )
            }

            composable(Routes.LOG_WORKOUT) {
                LogWorkoutScreen(
                    viewModel = workoutVm,
                    editingSessionId = null,
                    onSaved = { id ->
                        navController.navigate(Routes.workoutDetail(id)) {
                            popUpTo(Routes.DASHBOARD) { inclusive = false }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.EDIT_WORKOUT,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { entry ->
                val sessionId = entry.arguments?.getLong("sessionId") ?: 0L
                LogWorkoutScreen(
                    viewModel = workoutVm,
                    editingSessionId = sessionId,
                    onSaved = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.WORKOUT_DETAIL,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { entry ->
                val sessionId = entry.arguments?.getLong("sessionId") ?: 0L
                WorkoutDetailScreen(
                    sessionId = sessionId,
                    viewModel = workoutVm,
                    onEdit = { id -> navController.navigate(Routes.editWorkout(id)) },
                    onDeleted = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.EXERCISES) {
                val vm: ExerciseViewModel = viewModel(
                    factory = ExerciseViewModel.factory(container.workoutRepository)
                )
                ExerciseLibraryScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ADD_MEAL) {
                AddMealScreen(
                    viewModel = mealVm,
                    onOpenPhotoConfirmation = { navController.navigate(Routes.FOOD_CONFIRMATION) },
                    onOpenPortionNutrition = { navController.navigate(Routes.PORTION_NUTRITION) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FOOD_CONFIRMATION) {
                FoodConfirmationScreen(
                    viewModel = mealVm,
                    onConfirmedFood = { navController.navigate(Routes.PORTION_NUTRITION) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PORTION_NUTRITION) {
                PortionNutritionScreen(
                    viewModel = mealVm,
                    onSavedMeal = { /* Handled reactively by LaunchedEffect above */ },
                    onAddAnotherItem = {
                        navController.navigate(Routes.ADD_MEAL) {
                            popUpTo(Routes.ADD_MEAL) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DIARY) {
                FoodDiaryScreen(
                    viewModel = mealVm,
                    onAddMeal = {
                        mealVm.startNewMealDraft()
                        navController.navigate(Routes.ADD_MEAL)
                    },
                    onOpenNutritionSummary = { navController.navigate(Routes.NUTRITION_SUMMARY) }
                )
            }

            composable(Routes.NUTRITION_SUMMARY) {
                val vm: NutritionViewModel = viewModel(
                    factory = NutritionViewModel.factory(container.nutritionRepository, container.goalRepository)
                )
                NutritionSummaryScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.HISTORY) {
                val vm: HistoryViewModel = viewModel(
                    factory = HistoryViewModel.factory(container.workoutRepository, container.nutritionRepository)
                )
                HistoryScreen(
                    viewModel = vm,
                    onOpenWorkoutDetail = { id -> navController.navigate(Routes.workoutDetail(id)) }
                )
            }

            composable(Routes.PROGRESS) {
                val vm: ProgressViewModel = viewModel(
                    factory = ProgressViewModel.factory(
                        container.workoutRepository,
                        container.nutritionRepository,
                        container.preferencesRepository
                    )
                )
                ProgressScreen(viewModel = vm)
            }

            composable(Routes.SETTINGS) {
                val vm: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.factory(
                        container.preferencesRepository,
                        container.goalRepository,
                        container.workoutRepository,
                        container.nutritionRepository,
                        container.foodClassifier
                    )
                )
                SettingsScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
