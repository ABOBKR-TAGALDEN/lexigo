package com.example.lexigo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lexigo.data.local.entity.LevelProgress
import com.example.lexigo.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldMapScreen(
    onNavigateToLevel: (Int) -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    val levels by viewModel.levels.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Adventure Map", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            contentPadding = PaddingValues(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(levels) { index, level ->
                LevelNode(
                    level = level,
                    isLeft = index % 2 == 0,
                    onClick = { if (level.unlocked) onNavigateToLevel(level.levelId) }
                )
                if (index < levels.size - 1) {
                    PathConnector()
                }
            }
        }
    }
}

@Composable
fun LevelNode(
    level: LevelProgress,
    isLeft: Boolean,
    onClick: () -> Unit
) {
    val horizontalBias = if (isLeft) -0.6f else 0.6f
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = BiasAlignment(horizontalBias, 0f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (level.unlocked) MaterialTheme.colorScheme.primary 
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                    .clickable(enabled = level.unlocked, onClick = onClick)
                    .size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                if (level.unlocked) {
                    Text(
                        text = level.levelId.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = level.title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            
            if (level.unlocked && level.isCompleted) {
                Row {
                    repeat(level.stars) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.Yellow,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PathConnector() {
    Box(
        modifier = Modifier
            .height(40.dp)
            .width(4.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Preview(showBackground = true)
@Composable
fun WorldMapPreview() {
    val mockLevels = listOf(
        LevelProgress(1, "Alphabet: A-M", "Alphabet", unlocked = true, isCompleted = true, stars = 3),
        LevelProgress(2, "Alphabet: N-Z", "Alphabet", unlocked = true, isCompleted = false),
        LevelProgress(3, "Numbers: 1-10", "Numbers", unlocked = false)
    )
    MaterialTheme {
        Scaffold { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .background(Color(0xFFF0F4F8)),
                contentPadding = PaddingValues(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                itemsIndexed(mockLevels) { index, level ->
                    LevelNode(level, index % 2 == 0, {})
                    if (index < mockLevels.size - 1) PathConnector()
                }
            }
        }
    }
}
