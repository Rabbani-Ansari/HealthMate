package com.healthmate.app

import android.app.Application
import com.healthmate.app.data.AppDatabase
import com.healthmate.app.data.HealthRepository

class HealthApplication : Application() {
    
    // Database instance
    val database by lazy { AppDatabase.getDatabase(this) }
    
    // Repository instance
    val repository by lazy { 
        HealthRepository(
            database.healthDao(),
            database.goalsDao()
        ) 
    }
}
