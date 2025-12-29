package com.healthmate.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goal_entries")
data class GoalEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // Goal Type: "DAILY", "WEEKLY", "CUSTOM"
    val type: String,
    
    // Optional name (e.g., "Vacation", "Weekend")
    val name: String? = null,
    
    // Metric Targets
    val stepsGoal: Int,
    val waterGoal: Int, // ml
    val sleepGoal: Float, // hours
    val caloriesGoal: Int,
    
    // Schedule Configuration
    val startDate: Long? = null, // For CUSTOM type
    val endDate: Long? = null,   // For CUSTOM type
    val dayOfWeek: Int? = null,  // 1-7 (Calendar.SUNDAY = 1), For WEEKLY type
    
    // Metadata
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
