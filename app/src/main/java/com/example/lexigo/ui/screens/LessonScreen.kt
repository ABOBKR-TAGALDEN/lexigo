package com.example.lexigo.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lexigo.data.model.CurriculumTask
import com.example.lexigo.data.model.TaskType
import com.example.lexigo.ui.LessonViewModel
import com.example.lexigo.ui.MainViewModel
import com.example.lexigo.util.TextToSpeechHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    levelId: Int,
    lessonId: Int,
    onBack: () -> Unit,
    onComplete: (xp: Int, coins: Int, stars: Int) -> Unit,
    viewModel: LessonViewModel = viewModel(),
    mainViewModel: MainViewModel = viewModel()
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val currentIndex by viewModel.currentIndex.collectAsStateWithLifecycle()
    val isCompleted by viewModel.isCompleted.collectAsStateWithLifecycle()
    val earnedXp by viewModel.earnedXp.collectAsStateWithLifecycle()
    val earnedCoins by viewModel.earnedCoins.collectAsStateWithLifecycle()
    val earnedStars by viewModel.earnedStars.collectAsStateWithLifecycle()
    val stats by mainViewModel.userStats.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val tts = remember { TextToSpeechHelper(context) }

    LaunchedEffect(levelId, lessonId) {
        viewModel.loadLesson(levelId, lessonId)
    }

    LaunchedEffect(isCompleted) {
        if (isCompleted) {
            onComplete(earnedXp, earnedCoins, earnedStars)
        }
    }

    DisposableEffect(Unit) {
        onDispose { tts.shutdown() }
    }

    if (tasks.isNotEmpty()) {
        val currentTask = tasks[currentIndex]
        
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        val progress = (currentIndex + 1).toFloat() / tasks.size
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 16.dp)
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.Red)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${stats?.lives ?: 5}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                AnimatedContent(
                    targetState = currentTask,
                    transitionSpec = {
                        slideInHorizontally { it } + fadeIn() togetherWith
                                slideOutHorizontally { -it } + fadeOut()
                    },
                    label = "TaskTransition"
                ) { task ->
                    TaskContent(
                        task = task,
                        onAnswer = { isCorrect -> viewModel.submitAnswer(isCorrect) },
                        tts = tts
                    )
                }
            }
        }
    }
}

@Composable
fun TaskContent(
    task: CurriculumTask,
    onAnswer: (Boolean) -> Unit,
    tts: TextToSpeechHelper
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = task.prompt,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(32.dp))

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            when (task.type) {
                TaskType.LEARN -> LearnTask(task, onAnswer, tts)
                TaskType.LISTEN -> ListenTask(task, onAnswer, tts)
                TaskType.CHOOSE -> ChooseTask(task, onAnswer, tts)
                TaskType.MATCH -> MatchTask(task, onAnswer, tts)
            }
        }
    }
}

@Composable
fun LearnTask(task: CurriculumTask, onAnswer: (Boolean) -> Unit, tts: TextToSpeechHelper) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 200.dp, max = 300.dp)
                .padding(horizontal = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text(
                    text = task.target,
                    fontSize = if (task.target.length > 10) 32.sp else if (task.target.length > 5) 48.sp else 80.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = if (task.target.length > 10) 40.sp else 60.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = { tts.speak(task.target) },
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Listen")
        }
        
        Spacer(modifier = Modifier.height(64.dp))
        
        Button(
            onClick = { onAnswer(true) },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text("Continue")
        }
    }
}

@Composable
fun ListenTask(task: CurriculumTask, onAnswer: (Boolean) -> Unit, tts: TextToSpeechHelper) {
    LaunchedEffect(task) {
        tts.speak(task.target)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = { tts.speak(task.target) },
            modifier = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
        ) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Replay", modifier = Modifier.size(64.dp))
        }

        Spacer(modifier = Modifier.height(64.dp))

        Button(
            onClick = { onAnswer(true) },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text("I heard it!")
        }
    }
}

@Composable
fun ChooseTask(task: CurriculumTask, onAnswer: (Boolean) -> Unit, tts: TextToSpeechHelper) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        task.options.forEach { option ->
            OutlinedButton(
                onClick = { 
                    val isCorrect = option == task.target
                    if (isCorrect) {
                        tts.speak("Correct!")
                    } else {
                        tts.speak("Try again")
                    }
                    onAnswer(isCorrect)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(text = option, fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun MatchTask(task: CurriculumTask, onAnswer: (Boolean) -> Unit, tts: TextToSpeechHelper) {
    ChooseTask(task, onAnswer, tts)
}

@Composable
fun LessonCompleteScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Check, 
            contentDescription = null, 
            modifier = Modifier.size(100.dp),
            tint = Color(0xFF4CAF50)
        )
        Text(
            text = "Lesson Complete!",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "You've earned 10 XP!",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Finish")
        }
    }
}
