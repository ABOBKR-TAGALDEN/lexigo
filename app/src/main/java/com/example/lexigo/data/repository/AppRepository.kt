package com.example.lexigo.data.repository

import com.example.lexigo.data.local.dao.AchievementDao
import com.example.lexigo.data.local.dao.LevelDao
import com.example.lexigo.data.local.dao.UserDao
import com.example.lexigo.data.local.entity.Achievement
import com.example.lexigo.data.local.entity.LevelProgress
import com.example.lexigo.data.local.entity.UserStats
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val userDao: UserDao,
    private val levelDao: LevelDao,
    private val achievementDao: AchievementDao
) {
    val userStats: Flow<UserStats?> = userDao.getUserStats()
    val allLevels: Flow<List<LevelProgress>> = levelDao.getAllLevels()
    val allAchievements: Flow<List<Achievement>> = achievementDao.getAllAchievements()

    suspend fun upsertUserStats(stats: UserStats) = userDao.upsertUserStats(stats)
    suspend fun upsertLevels(levels: List<LevelProgress>) = levelDao.upsertLevels(levels)
    suspend fun upsertAchievement(achievement: Achievement) = achievementDao.upsertAchievement(achievement)

    suspend fun addRewards(xp: Int, coins: Int) {
        val currentStats = userDao.getUserStatsSync() ?: UserStats()
        userDao.upsertUserStats(
            currentStats.copy(
                xp = currentStats.xp + xp,
                coins = currentStats.coins + coins
            )
        )
    }

    suspend fun deductLife() {
        val currentStats = userDao.getUserStatsSync() ?: UserStats()
        if (currentStats.lives > 0) {
            userDao.upsertUserStats(currentStats.copy(lives = currentStats.lives - 1))
        }
    }

    suspend fun updateLevelProgress(levelId: Int, stars: Int) {
        val currentLevel = levelDao.getLevelById(levelId) ?: return
        levelDao.upsertLevel(currentLevel.copy(isCompleted = true, stars = stars))
        
        // Unlock next level
        val nextLevelId = levelId + 1
        levelDao.getLevelById(nextLevelId)?.let { nextLevel ->
            levelDao.upsertLevel(nextLevel.copy(unlocked = true))
        }

        // Check achievement: First Step
        if (levelId == 1) {
            unlockAchievement("first_step")
        }
    }

    suspend fun unlockAchievement(id: String) {
        achievementDao.getAchievementById(id)?.let { achievement ->
            if (!achievement.isUnlocked) {
                achievementDao.upsertAchievement(achievement.copy(isUnlocked = true))
            }
        }
    }

    suspend fun updateStreak() {
        val currentStats = userDao.getUserStatsSync() ?: return
        val currentTime = System.currentTimeMillis()
        val lastTime = currentStats.lastCheckInDate
        
        val oneDayMillis = 24 * 60 * 60 * 1000L
        val diff = currentTime - lastTime
        
        if (diff in oneDayMillis..(2 * oneDayMillis)) {
            // Consecutive day
            val newStreak = currentStats.streak + 1
            userDao.upsertUserStats(currentStats.copy(streak = newStreak, lastCheckInDate = currentTime))
            if (newStreak >= 3) {
                unlockAchievement("streak_3")
            }
        } else if (diff > 2 * oneDayMillis) {
            // Streak broken
            userDao.upsertUserStats(currentStats.copy(streak = 1, lastCheckInDate = currentTime))
        } else if (lastTime == 0L) {
            // First time
            userDao.upsertUserStats(currentStats.copy(streak = 1, lastCheckInDate = currentTime))
        }
    }

    suspend fun setOnboardingCompleted(userName: String) {
        val currentStats = userDao.getUserStatsSync() ?: UserStats()
        userDao.upsertUserStats(
            currentStats.copy(
                name = userName,
                isOnboardingCompleted = true
            )
        )
    }

    suspend fun populateInitialData() {
        if (userDao.getUserStatsSync() == null) {
            userDao.upsertUserStats(UserStats(xp = 0, coins = 100, lives = 5, streak = 0))
        }

        if (levelDao.getLevelCount() == 0) {
            val initialLevels = listOf(
                LevelProgress(1, "Alphabet: A-M", "Alphabet", unlocked = true),
                LevelProgress(2, "Basic Words: Hello & Goodbye", "Basic Words"),
                LevelProgress(3, "Alphabet: N-Z", "Alphabet"),
                LevelProgress(4, "Numbers: 1-10", "Numbers"),
                LevelProgress(5, "Basic Greetings", "Basic Words"),
                LevelProgress(6, "Common Objects", "Basic Words"),
                LevelProgress(7, "Colors & Shapes", "Basics"),
                LevelProgress(8, "Family Members", "Relationships"),
                LevelProgress(9, "Action Verbs", "Actions")
            )
            levelDao.upsertLevels(initialLevels)
        }

        val initialAchievements = listOf(
            Achievement("first_step", "First Step", "Complete your first lesson"),
            Achievement("streak_3", "Consistency", "Maintain a 3-day streak", target = 3)
        )
        initialAchievements.forEach { achievementDao.upsertAchievement(it) }
    }
}
