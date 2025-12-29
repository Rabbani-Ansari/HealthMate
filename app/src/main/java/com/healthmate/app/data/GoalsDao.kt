package com.healthmate.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntry): Long

    @Update
    suspend fun updateGoal(goal: GoalEntry)

    @Delete
    suspend fun deleteGoal(goal: GoalEntry)

    @Query("SELECT * FROM goal_entries WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllActiveGoals(): Flow<List<GoalEntry>>

    @Query("SELECT * FROM goal_entries WHERE isActive = 1 ORDER BY createdAt DESC")
    suspend fun getActiveGoalsList(): List<GoalEntry>

    @Query("SELECT * FROM goal_entries ORDER BY createdAt DESC")
    fun getAllGoalsHistory(): Flow<List<GoalEntry>>
    
    @Query("SELECT * FROM goal_entries WHERE id = :id")
    suspend fun getGoalById(id: Long): GoalEntry?
    
    // Helper queries for specific types (optional usage)
    @Query("SELECT * FROM goal_entries WHERE type = 'DAILY' AND isActive = 1 LIMIT 1")
    suspend fun getDailyGoal(): GoalEntry?
}
