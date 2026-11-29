package com.example.mindarena.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Science
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.mindarena.ui.components.DifficultyLevel

/**
 * Question Model used for both gameplay, creation, and cloud storage.
 */
data class Question(
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val correctAnswerIndex: Int = 0,
    val mediaUrl: String? = null
)

/**
 * Firebase Firestore & Cloud Storage Serializable Entity.
 * Free of any Android UI framework types like ImageVector.
 */
data class QuizFirestoreEntity(
    val id: String = "",
    val title: String = "",
    val subject: String = "General Knowledge",
    val difficulty: String = "Medium",
    val questionCount: Int = 0,
    val durationMinutes: Int = 5,
    val iconKey: String = "globe",
    val coverImageUrl: String? = null,
    val author: String? = null,
    val authorId: String? = null,
    val questionType: String = "MCQ",
    val isPopular: Boolean = false,
    val isNew: Boolean = false,
    val isLive: Boolean = false,
    val roomCode: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val questions: List<Question> = emptyList()
)

/**
 * Maps an iconKey string (stored in Firestore) to a Material Compose ImageVector for rendering.
 */
fun resolveQuizIcon(iconKey: String, subject: String): ImageVector {
    return when (iconKey.lowercase()) {
        "code", "programming", "technology" -> Icons.Outlined.Code
        "math", "calculate", "mathematics" -> Icons.Outlined.Calculate
        "science", "biology", "physics" -> Icons.Outlined.Science
        "heart", "health", "favorite" -> Icons.Outlined.FavoriteBorder
        "language", "globe", "world" -> Icons.Outlined.Language
        else -> when (subject.lowercase()) {
            "technology" -> Icons.Outlined.Code
            "mathematics" -> Icons.Outlined.Calculate
            "science" -> Icons.Outlined.Science
            "general knowledge" -> Icons.Outlined.Language
            else -> Icons.AutoMirrored.Outlined.HelpOutline
        }
    }
}
