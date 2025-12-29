package com.healthmate.app.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Utility class for managing health goals using SharedPreferences
 * Provides persistence for user-defined daily targets
 */
class GoalsPreferences(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, 
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val PREFS_NAME = "health_goals_prefs"
        private const val KEY_STEPS_GOAL = "steps_goal"
        private const val KEY_WATER_GOAL = "water_goal"
        private const val KEY_SLEEP_GOAL = "sleep_goal"
        private const val KEY_CALORIES_GOAL = "calories_goal"
        
        // Default values
        private const val DEFAULT_STEPS = 10000
        private const val DEFAULT_WATER = 2000
        private const val DEFAULT_SLEEP = 8.0f
        private const val DEFAULT_CALORIES = 2000
    }
    
    /**
     * Save user's health goals to SharedPreferences
     */
    fun saveGoals(goals: HealthGoals) {
        prefs.edit().apply {
            putInt(KEY_STEPS_GOAL, goals.stepsGoal)
            putInt(KEY_WATER_GOAL, goals.waterGoal)
            putFloat(KEY_SLEEP_GOAL, goals.sleepGoal)
            putInt(KEY_CALORIES_GOAL, goals.caloriesGoal)
            apply()
        }
    }
    
    /**
     * Retrieve user's health goals from SharedPreferences
     * Returns defaults if no goals have been set
     */
    fun getGoals(): HealthGoals {
        return HealthGoals(
            stepsGoal = prefs.getInt(KEY_STEPS_GOAL, DEFAULT_STEPS),
            waterGoal = prefs.getInt(KEY_WATER_GOAL, DEFAULT_WATER),
            sleepGoal = prefs.getFloat(KEY_SLEEP_GOAL, DEFAULT_SLEEP),
            caloriesGoal = prefs.getInt(KEY_CALORIES_GOAL, DEFAULT_CALORIES)
        )
    }
    
    /**
     * Check if user has ever set custom goals
     */
    fun hasCustomGoals(): Boolean {
        return prefs.contains(KEY_STEPS_GOAL)
    }
}
