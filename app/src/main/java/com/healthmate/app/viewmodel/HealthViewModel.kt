package com.healthmate.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.healthmate.app.HealthApplication
import com.healthmate.app.data.*
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Enum for time period filtering
 */
enum class FilterPeriod {
    ALL_TIME,
    LAST_7_DAYS,
    LAST_30_DAYS
}

/**
 * Enhanced HealthViewModel with goal tracking and advanced filtering
 */
class HealthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as HealthApplication).repository
    
    // Existing entries flow
    val allEntries: LiveData<List<HealthEntry>> = repository.allEntries.asLiveData()
    val todayEntries: LiveData<List<HealthEntry>> = repository.todayEntries.asLiveData()
    
    // Goals
    val allActiveGoals: LiveData<List<GoalEntry>> = repository.activeGoals.asLiveData()
    val allGoalsHistory: LiveData<List<GoalEntry>> = repository.allGoalsHistory.asLiveData()
    
    // Current Effective Goal for Today (calculated via priority)
    private val _currentEffectiveGoal = MutableLiveData<GoalEntry?>()
    val currentEffectiveGoal: LiveData<GoalEntry?> = _currentEffectiveGoal
    
    // Current aggregate totals for today
    val todayTotals: LiveData<DailyTotals>

    // Filtered Averages Logic
    private val _filterPeriod = MutableLiveData(FilterPeriod.ALL_TIME)
    val filterPeriod: LiveData<FilterPeriod> = _filterPeriod
    
    // Filtered entries based on selected period
    val filteredEntries: LiveData<List<HealthEntry>>
    
    // Filtered averages based on selected period
    val filteredAverages: LiveData<HealthAverages>

    // Only needed for legacy support or settings migration
    private val goalsPreferences = GoalsPreferences(application)

    init {
        android.util.Log.d("HealthViewModel", "Initializing HealthViewModel")
        
        // Calculate today's totals from todayEntries
        todayTotals = repository.todayEntries.map { entries ->
            calculateTotals(entries)
        }.asLiveData()
        
        // Switch between different filtered flows based on filterPeriod
        filteredEntries = _filterPeriod.switchMap { period ->
            android.util.Log.d("HealthViewModel", "Switching filter period to: $period")
            when (period) {
                FilterPeriod.ALL_TIME -> repository.allEntries.asLiveData()
                FilterPeriod.LAST_7_DAYS -> repository.last7DaysEntries.asLiveData()
                FilterPeriod.LAST_30_DAYS -> repository.last30DaysEntries.asLiveData()
            }
        }

        // Calculate averages from filtered entries
        filteredAverages = filteredEntries.map { entries ->
            android.util.Log.d("HealthViewModel", "Filtered entries updated: ${entries.size}")
            calculateAverages(entries)
        }
        
        refreshTodayData()
    }
    
    fun refreshTodayData() {
        viewModelScope.launch {
            // Calculate effective goal for "now"
            val goal = repository.getEffectiveGoalForDate(System.currentTimeMillis())
            _currentEffectiveGoal.postValue(goal)
            
            // If no goal found in DB (fresh install state), try migration or fallback
            if (goal == null) {
                migrateLegacyGoalsIfNeeded()
            }
        }
    }
    
    private suspend fun migrateLegacyGoalsIfNeeded() {
        // Migration logic: If DB empty but Prefs exist, create a Daily goal
        // This is a simple check.
        val activeGoals = repository.activeGoals.firstOrNull()
        if (activeGoals.isNullOrEmpty() && goalsPreferences.hasCustomGoals()) {
            val legacy = goalsPreferences.getGoals()
            val newGoal = GoalEntry(
                type = "DAILY",
                name = "My Daily Goals",
                stepsGoal = legacy.stepsGoal,
                waterGoal = legacy.waterGoal,
                sleepGoal = legacy.sleepGoal,
                caloriesGoal = legacy.caloriesGoal
            )
            repository.insertGoal(newGoal)
            refreshTodayData()
        } else if (activeGoals.isNullOrEmpty()) {
            // Create default daily goal if absolutely nothing exists
            val defaultGoal = GoalEntry(
                type = "DAILY",
                name = "Default Goals",
                stepsGoal = 10000,
                waterGoal = 2000,
                sleepGoal = 8.0f,
                caloriesGoal = 2000
            )
            repository.insertGoal(defaultGoal)
            refreshTodayData()
        }
    }

    // Goal CRUD
    fun addGoal(goal: GoalEntry) = viewModelScope.launch {
        repository.insertGoal(goal)
        refreshTodayData() // Re-evaluate effective goal
    }
    
    fun updateGoal(goal: GoalEntry) = viewModelScope.launch {
        repository.updateGoal(goal)
        refreshTodayData()
    }
    
    fun deleteGoal(goal: GoalEntry) = viewModelScope.launch {
        repository.deleteGoal(goal)
        refreshTodayData()
    }

    /**
     * Update filter period
     */
    fun setFilterPeriod(period: FilterPeriod) {
        android.util.Log.d("HealthViewModel", "Setting filter period: $period")
        _filterPeriod.value = period
    }

    /**
     * Calculate totals from a list of entries
     */
    private fun calculateTotals(entries: List<HealthEntry>): DailyTotals {
        if (entries.isEmpty()) {
            return DailyTotals()
        }

        return DailyTotals(
            totalSteps = entries.sumOf { it.steps },
            totalWater = entries.sumOf { it.waterIntake },
            totalSleep = entries.sumOf { it.sleep.toDouble() }.toFloat(),
            totalCalories = entries.sumOf { it.calories },
            entryCount = entries.size
        )
    }

    /**
     * Calculate averages from a list of entries with metadata
     */
    private fun calculateAverages(entries: List<HealthEntry>): HealthAverages {
        if (entries.isEmpty()) {
            return HealthAverages()
        }

        val startDate = entries.minOfOrNull { it.date }
        val endDate = entries.maxOfOrNull { it.date }

        return HealthAverages(
            avgWeight = entries.map { it.weight }.average().toFloat(),
            avgSteps = entries.map { it.steps }.average().toInt(),
            avgWater = entries.map { it.waterIntake }.average().toInt(),
            avgSleep = entries.map { it.sleep }.average().toFloat(),
            avgCalories = entries.map { it.calories }.average().toInt(),
            entryCount = entries.size,
            startDate = startDate,
            endDate = endDate
        )
    }

    /**
     * Calculate progress percentage for a metric
     * @return Progress as percentage (0-100+)
     */
    fun calculateProgress(current: Int, goal: Int): Int {
        if (goal == 0) return 0
        return ((current.toFloat() / goal) * 100).toInt()
    }

    fun calculateProgress(current: Float, goal: Float): Int {
        if (goal == 0f) return 0
        return ((current / goal) * 100).toInt()
    }

    /**
     * Get color state based on progress percentage
     * @return 0 = red (<50%), 1 = yellow (50-99%), 2 = green (100%+)
     */
    fun getProgressColorState(progress: Int): Int {
        return when {
            progress >= 100 -> 2  // Green
            progress >= 50 -> 1   // Yellow
            else -> 0             // Red
        }
    }

    // CRUD operations for health entries
    fun insert(entry: HealthEntry) = viewModelScope.launch {
        repository.insert(entry)
        refreshTodayData()
    }
    
    fun update(entry: HealthEntry) = viewModelScope.launch {
        repository.update(entry)
        refreshTodayData()
    }
    
    fun delete(entry: HealthEntry) = viewModelScope.launch {
        repository.delete(entry)
        refreshTodayData()
    }
}
