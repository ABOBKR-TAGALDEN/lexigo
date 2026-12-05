package com.example.lexigo.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class TaskType {
    LEARN, LISTEN, CHOOSE, MATCH
}

@Serializable
data class CurriculumTask(
    val id: String,
    val type: TaskType,
    val prompt: String,
    val target: String,
    val options: List<String> = emptyList(),
    val imageUrl: String? = null,
    val audioUrl: String? = null
)

@Serializable
data class LevelCurriculum(
    val levelId: Int,
    val tasks: List<CurriculumTask>
)
