package com.example.lexigo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.lexigo.data.local.dao.AchievementDao
import com.example.lexigo.data.local.dao.LevelDao
import com.example.lexigo.data.local.dao.UserDao
import com.example.lexigo.data.local.entity.Achievement
import com.example.lexigo.data.local.entity.LevelProgress
import com.example.lexigo.data.local.entity.UserStats

@Database(
    entities = [UserStats::class, LevelProgress::class, Achievement::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun levelDao(): LevelDao
    abstract fun achievementDao(): AchievementDao
}
