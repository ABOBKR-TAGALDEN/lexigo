package com.example.lexigo.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Route {
    @Serializable
    data object Onboarding : Route

    @Serializable
    data object Home : Route

    @Serializable
    data object WorldMap : Route

    @Serializable
    data class Level(val levelId: Int) : Route

    @Serializable
    data class Lesson(val levelId: Int, val lessonId: Int) : Route

    @Serializable
    data class Results(val xp: Int, val coins: Int, val stars: Int) : Route

    @Serializable
    data object Achievements : Route

    @Serializable
    data object Profile : Route
}
