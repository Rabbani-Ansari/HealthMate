package com.healthmate.app.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import androidx.room.Entity
import androidx.room.PrimaryKey

@Parcelize
@Entity(tableName = "health_entries")
data class HealthEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long, // Storing date as timestamp
    val weight: Float,
    val steps: Int,
    val waterIntake: Int,
    val sleep: Float, // Hours of sleep
    val calories: Int,
    val mood: String, // Awful, Bad, Okay, Good, Great
    val notes: String?
) : Parcelable
