package com.example.mindarena.data.repository

import com.example.mindarena.data.firebase.FirebaseProvider
import com.example.mindarena.data.model.ArenaParticipant
import com.example.mindarena.data.model.ArenaRoom
import com.example.mindarena.data.model.QuizFirestoreEntity
import com.example.mindarena.ui.explore.QuizItemData
import com.example.mindarena.ui.explore.toQuizItemData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Repository layer handling Quizzes and Challenges.
 * Bridges local in-memory dataset with Cloud Firestore snapshot listeners and Arena rooms.
 */
class QuizRepository private constructor() {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _quizzesFlow = MutableStateFlow<List<QuizItemData>>(emptyList())
    val quizzesFlow: StateFlow<List<QuizItemData>> = _quizzesFlow.asStateFlow()

    init {
        listenToFirestoreUpdates()
    }

    private fun listenToFirestoreUpdates() {
        val firestore = FirebaseProvider.firestore ?: return
        try {
            firestore.collection(FirebaseProvider.QUIZZES_COLLECTION)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    val remoteList = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(QuizFirestoreEntity::class.java)?.copy(id = doc.id)?.toQuizItemData()
                    }
                    _quizzesFlow.value = remoteList.sortedByDescending { it.createdAt }
                }
        } catch (_: Exception) {
            // Graceful fallback to in-memory state
        }
    }

    suspend fun publishQuiz(quiz: QuizItemData): Result<QuizItemData> {
        return try {
            // Persist to Cloud Firestore if connected
            val firestore = FirebaseProvider.firestore
            if (firestore != null) {
                val entity = quiz.toFirestoreEntity()
                firestore.collection(FirebaseProvider.QUIZZES_COLLECTION)
                    .document(entity.id)
                    .set(entity)
                    .await()

                // If this is a live arena quiz with roomCode, also create the arena room document immediately
                if (quiz.isLive && !quiz.roomCode.isNullOrBlank()) {
                    val arenaRoom = ArenaRoom(
                        roomCode = quiz.roomCode,
                        quizId = quiz.id,
                        title = quiz.title,
                        subject = quiz.subject,
                        difficulty = quiz.difficulty.name,
                        durationMinutes = quiz.durationMinutes,
                        status = "LOBBY",
                        hostId = quiz.authorId ?: "",
                        hostName = quiz.author ?: "Host",
                        participants = if (!quiz.authorId.isNullOrBlank()) {
                            listOf(
                                ArenaParticipant(
                                    id = quiz.authorId,
                                    name = quiz.author ?: "Host",
                                    score = 0,
                                    isHost = true,
                                    isUser = true
                                )
                            )
                        } else emptyList(),
                        questions = quiz.questions
                    )
                    firestore.collection(FirebaseProvider.ARENAS_COLLECTION)
                        .document(quiz.roomCode)
                        .set(arenaRoom)
                        .await()
                }
            }

            // Update local StateFlow immediately
            val current = _quizzesFlow.value.toMutableList()
            current.removeAll { it.id == quiz.id }
            current.add(0, quiz)
            _quizzesFlow.value = current

            Result.success(quiz)
        } catch (e: Exception) {
            // Fallback: still save locally
            val current = _quizzesFlow.value.toMutableList()
            current.removeAll { it.id == quiz.id }
            current.add(0, quiz)
            _quizzesFlow.value = current
            Result.success(quiz)
        }
    }

    suspend fun updateQuiz(quiz: QuizItemData): Result<QuizItemData> {
        return try {
            val firestore = FirebaseProvider.firestore
            if (firestore != null) {
                val entity = quiz.toFirestoreEntity()
                firestore.collection(FirebaseProvider.QUIZZES_COLLECTION)
                    .document(entity.id)
                    .set(entity)
                    .await()

                if (!quiz.roomCode.isNullOrBlank()) {
                    firestore.collection(FirebaseProvider.ARENAS_COLLECTION)
                        .document(quiz.roomCode)
                        .update(
                            mapOf(
                                "title" to quiz.title,
                                "durationMinutes" to quiz.durationMinutes,
                                "questions" to quiz.questions
                            )
                        ).await()
                }
            }

            val current = _quizzesFlow.value.toMutableList()
            val index = current.indexOfFirst { it.id == quiz.id }
            if (index != -1) {
                current[index] = quiz
            } else {
                current.add(0, quiz)
            }
            _quizzesFlow.value = current

            Result.success(quiz)
        } catch (e: Exception) {
            val current = _quizzesFlow.value.toMutableList()
            val index = current.indexOfFirst { it.id == quiz.id }
            if (index != -1) {
                current[index] = quiz
            } else {
                current.add(0, quiz)
            }
            _quizzesFlow.value = current
            Result.success(quiz)
        }
    }

    fun addQuiz(quiz: QuizItemData) {
        repositoryScope.launch {
            publishQuiz(quiz)
        }
    }

    fun getQuizById(id: String): QuizItemData? {
        return _quizzesFlow.value.find { it.id == id }
    }

    fun getQuizByRoomCode(roomCode: String): QuizItemData? {
        return _quizzesFlow.value.find { it.roomCode.equals(roomCode.trim(), ignoreCase = true) }
    }

    companion object {
        @Volatile
        private var instance: QuizRepository? = null

        fun getInstance(): QuizRepository {
            return instance ?: synchronized(this) {
                instance ?: QuizRepository().also { instance = it }
            }
        }
    }
}
