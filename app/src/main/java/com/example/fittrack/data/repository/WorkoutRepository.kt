package com.example.fittrack.data.repository

import com.example.fittrack.data.local.ExerciseEntity
import com.example.fittrack.data.local.WorkoutDao
import com.example.fittrack.data.local.WorkoutEntryEntity
import com.example.fittrack.data.local.WorkoutSessionEntity
import com.example.fittrack.data.local.WorkoutSessionWithEntries
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(private val workoutDao: WorkoutDao) {

    fun observeAllSessions(): Flow<List<WorkoutSessionWithEntries>> =
        workoutDao.observeAllSessions()

    fun observeSessionsBetween(startMillis: Long, endMillis: Long): Flow<List<WorkoutSessionWithEntries>> =
        workoutDao.observeSessionsBetween(startMillis, endMillis)

    fun observeSessionById(sessionId: Long): Flow<WorkoutSessionWithEntries?> =
        workoutDao.observeSessionById(sessionId)

    suspend fun getSessionById(sessionId: Long): WorkoutSessionWithEntries? =
        workoutDao.getSessionById(sessionId)

    suspend fun getAllSessionsOnce(): List<WorkoutSessionWithEntries> =
        workoutDao.getAllSessionsOnce()

    fun observeAllEntries(): Flow<List<WorkoutEntryEntity>> =
        workoutDao.observeAllEntries()

    fun observeAllExercises(): Flow<List<ExerciseEntity>> =
        workoutDao.observeAllExercises()

    fun searchExercises(query: String): Flow<List<ExerciseEntity>> =
        workoutDao.searchExercises(query)

    suspend fun saveSessionWithEntries(
        session: WorkoutSessionEntity,
        entries: List<WorkoutEntryEntity>
    ): Long {
        val sessionId = if (session.id == 0L) {
            workoutDao.insertSession(session)
        } else {
            workoutDao.updateSession(session)
            workoutDao.deleteEntriesForSession(session.id)
            session.id
        }
        val mapped = entries.map { it.copy(id = 0L, sessionId = sessionId) }
        if (mapped.isNotEmpty()) {
            workoutDao.insertEntries(mapped)
        }
        return sessionId
    }

    suspend fun deleteSessionById(sessionId: Long) =
        workoutDao.deleteSessionById(sessionId)

    suspend fun saveExercise(exercise: ExerciseEntity): Long =
        workoutDao.insertExercise(exercise)

    suspend fun updateExercise(exercise: ExerciseEntity) =
        workoutDao.updateExercise(exercise)

    suspend fun deleteExercise(exercise: ExerciseEntity) =
        workoutDao.deleteExercise(exercise)
}
