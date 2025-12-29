package com.healthmate.app.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class HealthRepository(
    private val healthDao: HealthDao,
    private val goalsDao: GoalsDao
) {

    val allEntries: Flow<List<HealthEntry>> = healthDao.getAllEntries()
    val activeGoals: Flow<List<GoalEntry>> = goalsDao.getAllActiveGoals()
    val allGoalsHistory: Flow<List<GoalEntry>> = goalsDao.getAllGoalsHistory()

    /**
     * Flow of today's entries (for goal progress tracking)
     * Automatically calculates start and end of today
     */
    val todayEntries: Flow<List<HealthEntry>>
        get() {
            val (startOfDay, endOfDay) = getTodayTimestamps()
            return healthDao.getEntriesForToday(startOfDay, endOfDay)
        }

    /**
     * Flow of entries from the last 7 days
     */
    val last7DaysEntries: Flow<List<HealthEntry>>
        get() {
            val timestamp = getTimestampDaysAgo(7)
            return healthDao.getEntriesForLast7Days(timestamp)
        }

    /**
     * Flow of entries from the last 30 days
     */
    val last30DaysEntries: Flow<List<HealthEntry>>
        get() {
            val timestamp = getTimestampDaysAgo(30)
            return healthDao.getEntriesForLast30Days(timestamp)
        }

    suspend fun insert(entry: HealthEntry) {
        healthDao.insertEntry(entry)
    }

    suspend fun update(entry: HealthEntry) {
        healthDao.updateEntry(entry)
    }

    suspend fun delete(entry: HealthEntry) {
        healthDao.deleteEntry(entry)
    }

    // Goal Methods
    suspend fun insertGoal(goal: GoalEntry) {
        goalsDao.insertGoal(goal)
    }

    suspend fun updateGoal(goal: GoalEntry) {
        goalsDao.updateGoal(goal)
    }

    suspend fun deleteGoal(goal: GoalEntry) {
        goalsDao.deleteGoal(goal)
    }

    /**
     * Determine the effective goal for a specific date based on priority:
     * 1. Custom Date Range (Highest)
     * 2. Weekly Pattern
     * 3. Daily Default (Lowest)
     */
    suspend fun getEffectiveGoalForDate(dateMillis: Long): GoalEntry? {
        // Fetch snapshot of active goals
        val activeGoals = goalsDao.getActiveGoalsList()
        
        // 1. Check for Custom Date Range Goals (CUSTOM)
        // Find specific goal where dateMillis falls between startDate and endDate
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = dateMillis
        // Normalize checking date to start of day for comparison
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val checkDate = calendar.timeInMillis
        
        val customGoal = activeGoals.find { goal ->
            goal.type == "CUSTOM" && 
            goal.startDate != null && 
            goal.endDate != null &&
            checkDate >= goal.startDate && 
            checkDate <= goal.endDate
        }
        if (customGoal != null) return customGoal
        
        // 2. Check for Weekly Goals (WEEKLY)
        // Need to get day of week (1=Sunday, 2=Monday... 7=Saturday)
        // Calendar.DAY_OF_WEEK returns same constants
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        
        val weeklyGoal = activeGoals.find { goal ->
            goal.type == "WEEKLY" && goal.dayOfWeek == dayOfWeek
        }
        if (weeklyGoal != null) return weeklyGoal
        
        // 3. Fallback to Daily Goal (DAILY)
        // Usually there is only one active DAILY goal, but if multiple, take the latest created
        return activeGoals.find { goal -> goal.type == "DAILY" }
    }

    /**
     * Get timestamps for start and end of today
     * @return Pair of (startOfDay, endOfDay) in milliseconds
     */
    private fun getTodayTimestamps(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        
        // Start of today (00:00:00)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        // End of today (23:59:59)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfDay = calendar.timeInMillis
        
        return Pair(startOfDay, endOfDay)
    }

    /**
     * Get timestamp for X days ago from now
     * @param days Number of days to go back
     * @return Timestamp in milliseconds
     */
    private fun getTimestampDaysAgo(days: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -days)
        return calendar.timeInMillis
    }
}
