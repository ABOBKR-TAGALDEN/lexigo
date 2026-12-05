package com.example.lexigo.data

import com.example.lexigo.data.model.CurriculumTask
import com.example.lexigo.data.model.TaskType

object CurriculumProvider {
    fun getTasksForLesson(levelId: Int, lessonId: Int): List<CurriculumTask> {
        return when (levelId) {
            1 -> listOf(
                CurriculumTask("1_1_1", TaskType.LEARN, "Learn the letter A", "A"),
                CurriculumTask("1_1_2", TaskType.LISTEN, "Listen and tap A", "A"),
                CurriculumTask("1_1_3", TaskType.CHOOSE, "Choose the letter A", "A", listOf("A", "B", "C")),
                CurriculumTask("1_1_4", TaskType.LEARN, "Learn the letter B", "B"),
                CurriculumTask("1_1_5", TaskType.CHOOSE, "Choose the letter B", "B", listOf("A", "B", "C"))
            )
            2 -> listOf(
                CurriculumTask("2_1_1", TaskType.LEARN, "Learn the word: Hello", "Hello"),
                CurriculumTask("2_1_2", TaskType.CHOOSE, "Choose: Hello", "Hello", listOf("Hello", "Goodbye", "Yes")),
                CurriculumTask("2_1_3", TaskType.LEARN, "Learn the word: Goodbye", "Goodbye"),
                CurriculumTask("2_1_4", TaskType.CHOOSE, "Choose: Goodbye", "Goodbye", listOf("Hello", "Goodbye", "No")),
                CurriculumTask("2_1_5", TaskType.LEARN, "Learn the word: Yes", "Yes"),
                CurriculumTask("2_1_6", TaskType.CHOOSE, "Choose: Yes", "Yes", listOf("Yes", "No", "Please")),
                CurriculumTask("2_1_7", TaskType.LEARN, "Learn the word: No", "No"),
                CurriculumTask("2_1_8", TaskType.CHOOSE, "Choose: No", "No", listOf("Yes", "No", "Sorry")),
                CurriculumTask("2_1_9", TaskType.LEARN, "Learn the word: Please", "Please"),
                CurriculumTask("2_1_10", TaskType.LEARN, "Learn the word: Thank you", "Thank you"),
                CurriculumTask("2_1_11", TaskType.CHOOSE, "Choose: Thank you", "Thank you", listOf("Please", "Thank you", "Sorry")),
                CurriculumTask("2_1_12", TaskType.LEARN, "Learn the word: Sorry", "Sorry"),
                CurriculumTask("2_1_13", TaskType.LEARN, "Learn the word: Good morning", "Good morning"),
                CurriculumTask("2_1_14", TaskType.LEARN, "Learn the word: Good night", "Good night"),
                CurriculumTask("2_1_15", TaskType.CHOOSE, "Choose: Good night", "Good night", listOf("Good morning", "Good night", "Hello"))
            )
            else -> listOf(
                CurriculumTask("default_1", TaskType.LEARN, "Learn the word Apple", "Apple"),
                CurriculumTask("default_2", TaskType.CHOOSE, "Choose Apple", "Apple", listOf("Apple", "Banana", "Cherry"))
            )
        }
    }
}
