package com.example.lexigo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lexigo.LexiGoApplication
import com.example.lexigo.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private val repository: AppRepository = LexiGoApplication.instance.repository

    init {
        viewModelScope.launch {
            repository.updateStreak()
        }
    }

    val userStats = repository.userStats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val levels = repository.allLevels.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
}
