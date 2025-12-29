package com.healthmate.app.data

/**
 * Data class representing calculated health averages for a filtered time period
 * Includes metadata about the period and entry count
 */
data class HealthAverages(
    val avgWeight: Float = 0f,
    val avgSteps: Int = 0,
    val avgWater: Int = 0,
    val avgSleep: Float = 0f,
    val avgCalories: Int = 0,
    val entryCount: Int = 0,
    val startDate: Long? = null,    // Timestamp of period start
    val endDate: Long? = null       // Timestamp of period end
)
