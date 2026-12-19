package com.example.fittrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    @Transaction
    @Query("SELECT * FROM meals ORDER BY dateTime DESC")
    fun observeAllMeals(): Flow<List<MealWithItems>>

    @Transaction
    @Query("SELECT * FROM meals WHERE dateTime BETWEEN :startMillis AND :endMillis ORDER BY dateTime ASC")
    fun observeMealsBetween(startMillis: Long, endMillis: Long): Flow<List<MealWithItems>>

    @Transaction
    @Query("SELECT * FROM meals WHERE id = :mealId")
    fun observeMealById(mealId: Long): Flow<MealWithItems?>

    @Transaction
    @Query("SELECT * FROM meals WHERE id = :mealId")
    suspend fun getMealById(mealId: Long): MealWithItems?

    @Transaction
    @Query("SELECT * FROM meals ORDER BY dateTime DESC")
    suspend fun getAllMealsOnce(): List<MealWithItems>

    @Query("SELECT photoPath FROM meals WHERE photoPath IS NOT NULL")
    suspend fun getAllPhotoPaths(): List<String>

    @Query("UPDATE meals SET photoPath = NULL")
    suspend fun clearAllPhotoPaths()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntity): Long

    @Update
    suspend fun updateMeal(meal: MealEntity)

    @Delete
    suspend fun deleteMeal(meal: MealEntity)

    @Query("DELETE FROM meals WHERE id = :mealId")
    suspend fun deleteMealById(mealId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealItems(items: List<MealItemEntity>)

    @Query("DELETE FROM meal_items WHERE mealId = :mealId")
    suspend fun deleteItemsForMeal(mealId: Long)
}
