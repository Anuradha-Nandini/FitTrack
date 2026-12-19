package com.example.fittrack.data.repository

import com.example.fittrack.data.local.FoodDao
import com.example.fittrack.data.local.FoodItemEntity
import com.example.fittrack.data.local.MealDao
import com.example.fittrack.data.local.MealEntity
import com.example.fittrack.data.local.MealItemEntity
import com.example.fittrack.data.local.MealWithItems
import kotlinx.coroutines.flow.Flow
import java.io.File

class NutritionRepository(
    private val mealDao: MealDao,
    private val foodDao: FoodDao
) {
    fun observeAllMeals(): Flow<List<MealWithItems>> = mealDao.observeAllMeals()

    fun observeMealsBetween(startMillis: Long, endMillis: Long): Flow<List<MealWithItems>> =
        mealDao.observeMealsBetween(startMillis, endMillis)

    fun observeMealById(mealId: Long): Flow<MealWithItems?> = mealDao.observeMealById(mealId)

    suspend fun getAllMealsOnce(): List<MealWithItems> = mealDao.getAllMealsOnce()

    fun observeAllFoods(): Flow<List<FoodItemEntity>> = foodDao.observeAllFoods()

    fun searchFoods(query: String): Flow<List<FoodItemEntity>> = foodDao.searchFoods(query)

    suspend fun findFoodByNameApprox(name: String): List<FoodItemEntity> =
        foodDao.findByNameApprox(name)

    suspend fun getFoodById(id: Long): FoodItemEntity? = foodDao.getFoodById(id)

    suspend fun saveFood(food: FoodItemEntity): Long = foodDao.insertFood(food)

    suspend fun deleteFood(food: FoodItemEntity) = foodDao.deleteFood(food)

    suspend fun saveMealWithItems(meal: MealEntity, items: List<MealItemEntity>): Long {
        val mealId = if (meal.id == 0L) {
            mealDao.insertMeal(meal)
        } else {
            mealDao.updateMeal(meal)
            mealDao.deleteItemsForMeal(meal.id)
            meal.id
        }
        val mapped = items.map { it.copy(id = 0L, mealId = mealId) }
        if (mapped.isNotEmpty()) {
            mealDao.insertMealItems(mapped)
        }
        return mealId
    }

    suspend fun deleteMealAndPhoto(mealId: Long) {
        val meal = mealDao.getMealById(mealId)?.meal
        meal?.photoPath?.let { path ->
            runCatching { File(path).takeIf { it.exists() }?.delete() }
        }
        mealDao.deleteMealById(mealId)
    }

    suspend fun deleteAllMealPhotos(): Int {
        val paths = mealDao.getAllPhotoPaths()
        var deleted = 0
        paths.forEach { path ->
            runCatching {
                val f = File(path)
                if (f.exists() && f.delete()) deleted++
            }
        }
        mealDao.clearAllPhotoPaths()
        return deleted
    }
}
