package com.example.lexigo.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.lexigo.data.local.entity.UserStats
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_stats WHERE id = 0")
    fun getUserStats(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 0")
    suspend fun getUserStatsSync(): UserStats?

    @Upsert
    suspend fun upsertUserStats(stats: UserStats)
}
