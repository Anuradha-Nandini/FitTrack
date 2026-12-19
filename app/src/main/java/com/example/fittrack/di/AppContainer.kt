package com.example.fittrack.di

import android.content.Context
import com.example.fittrack.data.local.AppDatabase
import com.example.fittrack.data.preferences.UserPreferencesRepository
import com.example.fittrack.data.repository.GoalRepository
import com.example.fittrack.data.repository.NutritionRepository
import com.example.fittrack.data.repository.WorkoutRepository
import com.example.fittrack.ml.FoodClassifier

class AppContainer(context: Context) {
    private val database: AppDatabase = AppDatabase.getInstance(context)

    val workoutRepository: WorkoutRepository by lazy {
        WorkoutRepository(database.workoutDao())
    }

    val nutritionRepository: NutritionRepository by lazy {
        NutritionRepository(database.mealDao(), database.foodDao())
    }

    val goalRepository: GoalRepository by lazy {
        GoalRepository(database.goalDao())
    }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context)
    }

    val foodClassifier: FoodClassifier by lazy {
        FoodClassifier(context.applicationContext, database.foodDao())
    }
}
