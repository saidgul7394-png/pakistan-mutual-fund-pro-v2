package com.example

import android.app.Application
import com.example.data.db.AppDatabase
import com.example.data.repository.FundRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FundApplication : Application() {
    
    // Core dependencies initialized lazily
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { FundRepository(database.fundDao()) }

    private val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        
        // Seed the database asynchronously on startup
        applicationScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }
}
