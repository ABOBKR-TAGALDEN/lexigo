package com.example.lexigo.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import androidx.window.core.layout.WindowWidthSizeClass
import com.example.lexigo.LexiGoApplication
import com.example.lexigo.ui.MainViewModel
import com.example.lexigo.ui.screens.*
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(
    mainViewModel: MainViewModel = viewModel()
) {
    val stats by mainViewModel.userStats.collectAsState()
    val scope = rememberCoroutineScope()
    val repository = LexiGoApplication.instance.repository

    val backStack = remember(stats) {
        val initialRoute = if (stats != null && !stats!!.isOnboardingCompleted) {
            Route.Onboarding
        } else {
            Route.Home
        }
        mutableStateListOf<Any>(initialRoute)
    }

    val currentRoute = backStack.lastOrNull() ?: Route.Home
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val isWideScreen = adaptiveInfo.windowSizeClass.windowWidthSizeClass != WindowWidthSizeClass.COMPACT
    
    val showNavigation = when (currentRoute) {
        is Route.Home, is Route.WorldMap, is Route.Profile, is Route.Achievements -> true
        else -> false
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (isWideScreen && showNavigation) {
                AppNavigationRail(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        backStack.clear()
                        backStack.add(route)
                    }
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        NavDisplay(
                            backStack = backStack,
                            onBack = { backStack.removeLastOrNull() },
                            entryProvider = { key: Any ->
                                when (key) {
                                    is Route.Onboarding -> NavEntry(key) {
                                        OnboardingScreen(
                                            onComplete = { name ->
                                                scope.launch {
                                                    repository.setOnboardingCompleted(name)
                                                    backStack.clear()
                                                    backStack.add(Route.Home)
                                                }
                                            }
                                        )
                                    }
                                    is Route.Home -> NavEntry(key) {
                                        HomeScreen(
                                            onNavigateToLevels = { backStack.add(Route.WorldMap) },
                                            onNavigateToProfile = { backStack.add(Route.Profile) },
                                            onNavigateToAchievements = { backStack.add(Route.Achievements) }
                                        )
                                    }
                                    is Route.WorldMap -> NavEntry(key) {
                                        WorldMapScreen(
                                            onNavigateToLevel = { id -> backStack.add(Route.Level(id)) }
                                        )
                                    }
                                    is Route.Level -> NavEntry(key) {
                                        LevelScreen(
                                            levelId = key.levelId,
                                            onNavigateToLesson = { lessonId: Int -> backStack.add(Route.Lesson(key.levelId, lessonId)) },
                                            onBack = { backStack.removeLastOrNull() }
                                        )
                                    }
                                    is Route.Lesson -> NavEntry(key) {
                                        LessonScreen(
                                            levelId = key.levelId,
                                            lessonId = key.lessonId,
                                            onBack = { backStack.removeLastOrNull() },
                                            onComplete = { xp, coins, stars ->
                                                backStack.removeAt(backStack.lastIndex)
                                                backStack.add(Route.Results(xp, coins, stars))
                                            }
                                        )
                                    }
                                    is Route.Results -> NavEntry(key) {
                                        ResultsScreen(
                                            xp = key.xp,
                                            coins = key.coins,
                                            stars = key.stars,
                                            onContinue = { backStack.removeLastOrNull() }
                                        )
                                    }
                                    is Route.Achievements -> NavEntry(key) {
                                        AchievementsScreen(
                                            onBack = { backStack.removeLastOrNull() }
                                        )
                                    }
                                    is Route.Profile -> NavEntry(key) {
                                        ProfileScreen(
                                            onBack = { backStack.removeLastOrNull() }
                                        )
                                    }
                                    else -> error("Unknown route: $key")
                                }
                            }
                        )
                    }

                    if (!isWideScreen && showNavigation) {
                        AppBottomBar(
                            currentRoute = currentRoute,
                            onNavigate = { route ->
                                backStack.clear()
                                backStack.add(route)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigationRail(
    currentRoute: Any,
    onNavigate: (Route) -> Unit
) {
    NavigationRail {
        NavigationRailItem(
            selected = currentRoute is Route.Home,
            onClick = { onNavigate(Route.Home) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationRailItem(
            selected = currentRoute is Route.WorldMap,
            onClick = { onNavigate(Route.WorldMap) },
            icon = { Icon(Icons.Default.Map, contentDescription = "Map") },
            label = { Text("Quests") }
        )
        NavigationRailItem(
            selected = currentRoute is Route.Achievements,
            onClick = { onNavigate(Route.Achievements) },
            icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Achievements") },
            label = { Text("Awards") }
        )
        NavigationRailItem(
            selected = currentRoute is Route.Profile,
            onClick = { onNavigate(Route.Profile) },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") }
        )
    }
}

@Composable
fun AppBottomBar(
    currentRoute: Any,
    onNavigate: (Route) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute is Route.Home,
            onClick = { onNavigate(Route.Home) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = currentRoute is Route.WorldMap,
            onClick = { onNavigate(Route.WorldMap) },
            icon = { Icon(Icons.Default.Map, contentDescription = "Map") },
            label = { Text("Quests") }
        )
        NavigationBarItem(
            selected = currentRoute is Route.Achievements,
            onClick = { onNavigate(Route.Achievements) },
            icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Achievements") },
            label = { Text("Awards") }
        )
        NavigationBarItem(
            selected = currentRoute is Route.Profile,
            onClick = { onNavigate(Route.Profile) },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") }
        )
    }
}
