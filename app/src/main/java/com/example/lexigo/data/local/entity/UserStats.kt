package com.example.lexigo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 0,
    val name: String = "",
    val xp: Int = 0,
    val coins: Int = 0,
    val lives: Int = 5,
    val streak: Int = 0,
    val lastCheckInDate: Long = 0,
    val isOnboardingCompleted: Boolean = false
)
