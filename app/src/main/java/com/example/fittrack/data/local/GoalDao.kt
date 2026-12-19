package com.example.fittrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {

    @Query("SELECT * FROM fitness_goals WHERE isActive = 1")
    fun observeActiveGoals(): Flow<List<FitnessGoalEntity>>

    @Query("SELECT * FROM fitness_goals WHERE goalType = :goalType LIMIT 1")
    suspend fun getGoalByType(goalType: String): FitnessGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(goal: FitnessGoalEntity): Long

    @Query("UPDATE fitness_goals SET isActive = 0 WHERE goalType = :goalType")
    suspend fun deactivateGoal(goalType: String)
}
