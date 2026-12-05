package com.example.lexigo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgress(
    @PrimaryKey val levelId: Int,
    val title: String,
    val category: String,
    val isCompleted: Boolean = false,
    val stars: Int = 0,
    val unlocked: Boolean = false
)
