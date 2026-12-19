package com.example.fittrack.data.repository

import com.example.fittrack.data.local.FitnessGoalEntity
import com.example.fittrack.data.local.GoalDao
import kotlinx.coroutines.flow.Flow

class GoalRepository(private val goalDao: GoalDao) {

    fun observeActiveGoals(): Flow<List<FitnessGoalEntity>> = goalDao.observeActiveGoals()

    suspend fun setGoal(goalType: String, targetValue: Double) {
        val existing = goalDao.getGoalByType(goalType)
        goalDao.upsertGoal(
            FitnessGoalEntity(
                id = existing?.id ?: 0L,
                goalType = goalType,
                targetValue = targetValue,
                startDate = System.currentTimeMillis(),
                isActive = true
            )
        )
    }

    suspend fun clearGoal(goalType: String) {
        goalDao.deactivateGoal(goalType)
    }
}
