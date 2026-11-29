package com.example.mindarena

import com.example.mindarena.data.model.Question
import com.example.mindarena.data.model.resolveQuizIcon
import com.example.mindarena.data.repository.QuizRepository
import com.example.mindarena.ui.components.DifficultyLevel
import com.example.mindarena.ui.explore.QuizItemData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizRepositoryTest {

    @Test
    fun testAddQuizAndRetrieveById() = runBlocking {
        val repo = QuizRepository.getInstance()
        val customQuiz = QuizItemData(
            id = "test_101",
            title = "Quantum Physics 101",
            subject = "Science",
            difficulty = DifficultyLevel.HARD,
            questionCount = 1,
            durationMinutes = 15,
            icon = resolveQuizIcon("science", "Science"),
            questions = listOf(
                Question(
                    prompt = "What is Planck's constant approximately?",
                    options = listOf("6.626e-34 J*s", "3.00e8 m/s", "9.8 m/s^2", "1.602e-19 C"),
                    correctAnswerIndex = 0
                )
            )
        )

        repo.publishQuiz(customQuiz)

        val retrieved = repo.getQuizById("test_101")
        assertNotNull(retrieved)
        assertEquals("Quantum Physics 101", retrieved?.title)
        assertEquals("Science", retrieved?.subject)
        assertEquals(1, retrieved?.questions?.size)
    }

    @Test
    fun testQuizFirestoreEntityConversion() {
        val quiz = QuizItemData(
            id = "test_doc",
            title = "Test Algorithms",
            subject = "Technology",
            difficulty = DifficultyLevel.MEDIUM,
            questionCount = 5,
            durationMinutes = 8,
            icon = resolveQuizIcon("code", "Technology"),
            iconKey = "code"
        )

        val entity = quiz.toFirestoreEntity()
        assertEquals("test_doc", entity.id)
        assertEquals("Test Algorithms", entity.title)
        assertEquals("MEDIUM", entity.difficulty)
        assertEquals("code", entity.iconKey)
    }
}
