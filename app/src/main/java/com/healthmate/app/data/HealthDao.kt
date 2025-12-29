package com.healthmate.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    @Query("SELECT * FROM health_entries ORDER BY date DESC")
    fun getAllEntries(): Flow<List<HealthEntry>>

    // Get entries for today only (used for goal progress tracking)
    @Query("SELECT * FROM health_entries WHERE date >= :startOfDay AND date < :endOfDay ORDER BY date DESC")
    fun getEntriesForToday(startOfDay: Long, endOfDay: Long): Flow<List<HealthEntry>>

    // Get entries from the last 7 days
    @Query("SELECT * FROM health_entries WHERE date >= :timestamp ORDER BY date DESC")
    fun getEntriesForLast7Days(timestamp: Long): Flow<List<HealthEntry>>

    // Get entries from the last 30 days
    @Query("SELECT * FROM health_entries WHERE date >= :timestamp ORDER BY date DESC")
    fun getEntriesForLast30Days(timestamp: Long): Flow<List<HealthEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: HealthEntry)

    @Update
    suspend fun updateEntry(entry: HealthEntry)

    @Delete
    suspend fun deleteEntry(entry: HealthEntry)
}
