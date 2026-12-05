package com.example.lexigo.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.lexigo.data.local.entity.LevelProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface LevelDao {
    @Query("SELECT * FROM level_progress ORDER BY levelId ASC")
    fun getAllLevels(): Flow<List<LevelProgress>>

    @Query("SELECT COUNT(*) FROM level_progress")
    suspend fun getLevelCount(): Int

    @Query("SELECT * FROM level_progress WHERE levelId = :id")
    suspend fun getLevelById(id: Int): LevelProgress?

    @Upsert
    suspend fun upsertLevel(level: LevelProgress)

    @Upsert
    suspend fun upsertLevels(levels: List<LevelProgress>)
}
