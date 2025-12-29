package com.healthmate.app.data

/**
 * Data class representing user-defined daily health goals/targets
 * All values represent daily targets the user wants to achieve
 */
data class HealthGoals(
    val stepsGoal: Int = 10000,        // Default: 10,000 steps per day
    val waterGoal: Int = 2000,         // Default: 2,000 ml per day
    val sleepGoal: Float = 8.0f,       // Default: 8.0 hours per day
    val caloriesGoal: Int = 2000       // Default: 2,000 calories per day
)
