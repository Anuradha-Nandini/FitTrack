package com.example.fittrack.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        WorkoutSessionEntity::class,
        ExerciseEntity::class,
        WorkoutEntryEntity::class,
        FoodItemEntity::class,
        MealEntity::class,
        MealItemEntity::class,
        FitnessGoalEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun foodDao(): FoodDao
    abstract fun mealDao(): MealDao
    abstract fun goalDao(): GoalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { db ->
                    INSTANCE = db
                }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "fittrack_database.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        scope.launch {
                            INSTANCE?.let { database ->
                                seedIfEmpty(database)
                            }
                        }
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        scope.launch {
                            INSTANCE?.let { database ->
                                seedIfEmpty(database)
                            }
                        }
                    }
                })
                .build()
        }

        private suspend fun seedIfEmpty(db: AppDatabase) {
            if (db.workoutDao().countExercises() == 0) {
                db.workoutDao().insertExercises(SeedData.starterExercises)
            }
            if (db.foodDao().countFoods() == 0) {
                db.foodDao().insertFoods(SeedData.starterFoods)
            }
        }
    }
}
