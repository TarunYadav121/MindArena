package com.example.mindarena.data.repository

import com.example.mindarena.data.firebase.FirebaseProvider
import com.example.mindarena.data.model.QuizFirestoreEntity
import com.example.mindarena.ui.explore.QuizItemData
import com.example.mindarena.ui.explore.mockQuizzes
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
 * Bridges local in-memory dataset with Cloud Firestore snapshot listeners and Cloud Storage.
 */
class QuizRepository private constructor() {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _quizzesFlow = MutableStateFlow<List<QuizItemData>>(mockQuizzes)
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
                    if (remoteList.isNotEmpty()) {
                        // Merge remote items with local defaults, avoiding duplicates by id
                        val merged = (remoteList + _quizzesFlow.value).distinctBy { it.id }
                        _quizzesFlow.value = merged
                    }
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

    fun addQuiz(quiz: QuizItemData) {
        repositoryScope.launch {
            publishQuiz(quiz)
        }
    }

    fun getQuizById(id: String): QuizItemData? {
        return _quizzesFlow.value.find { it.id == id }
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
