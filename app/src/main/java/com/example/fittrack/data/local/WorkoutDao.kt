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
interface WorkoutDao {

    @Transaction
    @Query("SELECT * FROM workout_sessions ORDER BY dateTime DESC")
    fun observeAllSessions(): Flow<List<WorkoutSessionWithEntries>>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE dateTime BETWEEN :startMillis AND :endMillis ORDER BY dateTime DESC")
    fun observeSessionsBetween(startMillis: Long, endMillis: Long): Flow<List<WorkoutSessionWithEntries>>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
    fun observeSessionById(sessionId: Long): Flow<WorkoutSessionWithEntries?>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): WorkoutSessionWithEntries?

    @Transaction
    @Query("SELECT * FROM workout_sessions ORDER BY dateTime DESC")
    suspend fun getAllSessionsOnce(): List<WorkoutSessionWithEntries>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Delete
    suspend fun deleteSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<WorkoutEntryEntity>)

    @Query("DELETE FROM workout_entries WHERE sessionId = :sessionId")
    suspend fun deleteEntriesForSession(sessionId: Long)

    @Query("SELECT * FROM workout_entries ORDER BY id DESC")
    fun observeAllEntries(): Flow<List<WorkoutEntryEntity>>

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun observeAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchExercises(query: String): Flow<List<ExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    @Delete
    suspend fun deleteExercise(exercise: ExerciseEntity)

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun countExercises(): Int
}
