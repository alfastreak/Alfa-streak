package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AlfaStreakDao {

    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getUserProfileSync(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserProfile(profile: UserProfile)

    // --- Habit Tasks ---
    @Query("SELECT * FROM habit_tasks WHERE dateString = :dateString")
    fun getTasksForDate(dateString: String): Flow<List<HabitTask>>

    @Query("SELECT * FROM habit_tasks WHERE dateString = :dateString")
    suspend fun getTasksForDateSync(dateString: String): List<HabitTask>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: HabitTask)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<HabitTask>)

    @Update
    suspend fun updateTask(task: HabitTask)

    @Query("DELETE FROM habit_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)

    // --- Focus Sessions ---
    @Query("SELECT * FROM focus_sessions ORDER BY timestamp DESC")
    fun getAllFocusSessions(): Flow<List<FocusSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSession)

    // --- History Logs ---
    @Query("SELECT * FROM history_logs WHERE dateString = :dateString")
    fun getHistoryLogForDate(dateString: String): Flow<HistoryLog?>

    @Query("SELECT * FROM history_logs WHERE dateString = :dateString")
    suspend fun getHistoryLogForDateSync(dateString: String): HistoryLog?

    @Query("SELECT * FROM history_logs ORDER BY dateString DESC")
    fun getAllHistoryLogs(): Flow<List<HistoryLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryLog(log: HistoryLog)
}
