package com.healthmate.app.data

/**
 * Data class representing aggregated health metrics for today
 * Used to track current day's progress against goals
 */
data class DailyTotals(
    val totalSteps: Int = 0,
    val totalWater: Int = 0,
    val totalSleep: Float = 0f,
    val totalCalories: Int = 0,
    val entryCount: Int = 0
)
