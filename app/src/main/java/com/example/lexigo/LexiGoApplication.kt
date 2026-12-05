package com.example.lexigo

import android.app.Application
import androidx.room.Room
import com.example.lexigo.data.local.AppDatabase
import com.example.lexigo.data.repository.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class LexiGoApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())

    val database: AppDatabase by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "lexigo_db")
            .fallbackToDestructiveMigration()
            .build()
    }

    val repository: AppRepository by lazy {
        AppRepository(
            database.userDao(),
            database.levelDao(),
            database.achievementDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        applicationScope.launch {
            repository.populateInitialData()
        }
    }

    companion object {
        lateinit var instance: LexiGoApplication
            private set
    }
}
