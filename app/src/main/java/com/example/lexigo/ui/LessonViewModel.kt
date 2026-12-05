package com.example.lexigo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lexigo.LexiGoApplication
import com.example.lexigo.data.CurriculumProvider
import com.example.lexigo.data.model.CurriculumTask
import com.example.lexigo.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LessonViewModel(
    private val repository: AppRepository = LexiGoApplication.instance.repository
) : ViewModel() {
    private val _tasks = MutableStateFlow<List<CurriculumTask>>(emptyList())
    val tasks: StateFlow<List<CurriculumTask>> = _tasks.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted.asStateFlow()

    private val _earnedXp = MutableStateFlow(0)
    val earnedXp: StateFlow<Int> = _earnedXp.asStateFlow()

    private val _earnedCoins = MutableStateFlow(0)
    val earnedCoins: StateFlow<Int> = _earnedCoins.asStateFlow()

    private val _earnedStars = MutableStateFlow(0)
    val earnedStars: StateFlow<Int> = _earnedStars.asStateFlow()

    private val _correctAnswers = MutableStateFlow(0)
    val correctAnswers: StateFlow<Int> = _correctAnswers.asStateFlow()

    private val _wrongAnswers = MutableStateFlow(0)
    val wrongAnswers: StateFlow<Int> = _wrongAnswers.asStateFlow()

    private var currentLevelId: Int = 1

    fun loadLesson(levelId: Int, lessonId: Int) {
        currentLevelId = levelId
        _tasks.value = CurriculumProvider.getTasksForLesson(levelId, lessonId)
        _currentIndex.value = 0
        _isCompleted.value = false
        _correctAnswers.value = 0
        _wrongAnswers.value = 0
    }

    fun submitAnswer(isCorrect: Boolean) {
        if (isCorrect) {
            _correctAnswers.value += 1
            nextTask()
        } else {
            _wrongAnswers.value += 1
            viewModelScope.launch {
                repository.deductLife()
            }
            // For now, we still move forward or allow retries?
            // Usually, wrong answers might mean you don't advance until correct.
            // But the requirement says "deduct life on wrong answer".
        }
    }

    fun nextTask() {
        if (_currentIndex.value < _tasks.value.size - 1) {
            _currentIndex.value += 1
        } else {
            completeLesson()
        }
    }

    private fun completeLesson() {
        val total = _tasks.value.size
        val correct = _correctAnswers.value
        val percentage = (correct.toFloat() / total) * 100

        val stars = when {
            percentage >= 100 -> 3
            percentage >= 80 -> 2
            percentage >= 50 -> 1
            else -> 0
        }

        val xp = 10 + (if (stars == 3) 5 else 0)
        val coins = 10 + (if (stars == 3) 5 else 0)

        _earnedXp.value = xp
        _earnedCoins.value = coins
        _earnedStars.value = stars

        viewModelScope.launch {
            repository.addRewards(xp, coins)
            repository.updateLevelProgress(currentLevelId, stars)
            _isCompleted.value = true
        }
    }
}
