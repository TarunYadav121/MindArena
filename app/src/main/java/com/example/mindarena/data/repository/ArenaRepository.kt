package com.example.mindarena.data.repository

import com.example.mindarena.data.firebase.FirebaseProvider
import com.example.mindarena.data.model.ArenaParticipant
import com.example.mindarena.data.model.ArenaRoom
import com.example.mindarena.data.model.Question
import com.example.mindarena.data.model.QuizFirestoreEntity
import com.example.mindarena.ui.explore.QuizItemData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Repository handling Live Multiplayer Arena Room state and real player presence.
 * Synchronizes real participants, quiz questions, and scores via Cloud Firestore.
 */
class ArenaRepository private constructor() {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val localRooms = mutableMapOf<String, MutableStateFlow<ArenaRoom>>()

    fun observeRoom(
        roomCode: String,
        currentUser: ArenaParticipant,
        initialQuiz: QuizItemData? = null
    ): Flow<ArenaRoom> {
        val firestore = FirebaseProvider.firestore
        if (firestore != null) {
            return callbackFlow {
                val docRef = firestore.collection(FirebaseProvider.ARENAS_COLLECTION).document(roomCode)

                val listener = docRef.addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    if (snapshot != null && snapshot.exists()) {
                        val room = snapshot.toObject(ArenaRoom::class.java)
                        if (room != null) {
                            // If current user is not in participants, add them to Firestore
                            if (currentUser.id.isNotBlank() && room.participants.none { it.id == currentUser.id }) {
                                val isHost = room.hostId.isBlank() || room.hostId == currentUser.id
                                val userToAdd = currentUser.copy(isHost = isHost)
                                val updatedParticipants = room.participants + userToAdd
                                repositoryScope.launch {
                                    try {
                                        docRef.update("participants", updatedParticipants).await()
                                    } catch (_: Exception) {}
                                }
                            }

                            // Mark isUser flag for current client
                            val clientRoom = room.copy(
                                participants = room.participants.map {
                                    it.copy(isUser = it.id == currentUser.id)
                                }
                            )
                            trySend(clientRoom)
                        }
                    } else {
                        // Room does not exist yet: create room in Firestore
                        repositoryScope.launch {
                            var questions = initialQuiz?.questions ?: emptyList()
                            var title = initialQuiz?.title ?: "Live Speed Arena"
                            var subject = initialQuiz?.subject ?: "General Knowledge"
                            var durationMinutes = initialQuiz?.durationMinutes ?: 15
                            var quizId = initialQuiz?.id ?: ""

                            // If initialQuiz was not passed, check if quiz exists in quizzes collection
                            if (questions.isEmpty()) {
                                try {
                                    val quizDocs = firestore.collection(FirebaseProvider.QUIZZES_COLLECTION)
                                        .whereEqualTo("roomCode", roomCode)
                                        .limit(1)
                                        .get()
                                        .await()
                                    val firstQuiz = quizDocs.documents.firstOrNull()?.toObject(QuizFirestoreEntity::class.java)
                                    if (firstQuiz != null) {
                                        questions = firstQuiz.questions
                                        title = firstQuiz.title
                                        subject = firstQuiz.subject
                                        durationMinutes = firstQuiz.durationMinutes
                                        quizId = firstQuiz.id
                                    }
                                } catch (_: Exception) {}
                            }

                            val initialRoom = ArenaRoom(
                                roomCode = roomCode,
                                quizId = quizId,
                                title = title,
                                subject = subject,
                                durationMinutes = durationMinutes,
                                status = "LOBBY",
                                hostId = currentUser.id,
                                hostName = currentUser.name.removeSuffix(" (You)").removeSuffix(" (Host)"),
                                participants = listOf(currentUser.copy(isHost = true, isUser = true)),
                                questions = questions
                            )
                            try {
                                docRef.set(initialRoom).await()
                                trySend(initialRoom)
                            } catch (_: Exception) {}
                        }
                    }
                }
                awaitClose { listener.remove() }
            }
        } else {
            // Local fallback simulation (strictly no fake bots)
            val roomFlow = localRooms.getOrPut(roomCode) {
                val initialRoom = ArenaRoom(
                    roomCode = roomCode,
                    quizId = initialQuiz?.id ?: "",
                    title = initialQuiz?.title ?: "Live Speed Arena",
                    subject = initialQuiz?.subject ?: "General Knowledge",
                    durationMinutes = initialQuiz?.durationMinutes ?: 15,
                    status = "LOBBY",
                    hostId = currentUser.id,
                    hostName = currentUser.name,
                    participants = listOf(currentUser.copy(isHost = true, isUser = true)),
                    questions = initialQuiz?.questions ?: emptyList()
                )
                MutableStateFlow(initialRoom)
            }

            // Ensure current user is in local participants
            val current = roomFlow.value
            if (currentUser.id.isNotBlank() && current.participants.none { it.id == currentUser.id }) {
                roomFlow.value = current.copy(
                    participants = current.participants + currentUser.copy(isUser = true)
                )
            }
            return roomFlow
        }
    }

    suspend fun updatePlayerScore(roomCode: String, playerId: String, pointsEarned: Int) {
        val firestore = FirebaseProvider.firestore
        if (firestore != null) {
            try {
                val docRef = firestore.collection(FirebaseProvider.ARENAS_COLLECTION).document(roomCode)
                val snapshot = docRef.get().await()
                val room = snapshot.toObject(ArenaRoom::class.java)
                if (room != null) {
                    val updatedParticipants = room.participants.map {
                        if (it.id == playerId) it.copy(score = it.score + pointsEarned) else it
                    }
                    docRef.update("participants", updatedParticipants).await()
                }
            } catch (_: Exception) {}
        } else {
            val roomFlow = localRooms[roomCode] ?: return
            val current = roomFlow.value
            val updated = current.participants.map {
                if (it.id == playerId) it.copy(score = it.score + pointsEarned) else it
            }
            roomFlow.value = current.copy(participants = updated)
        }
    }

    suspend fun setMatchStarted(roomCode: String, isStarted: Boolean) {
        val firestore = FirebaseProvider.firestore
        val status = if (isStarted) "MATCH_STARTED" else "FINISHED"
        val startTime = if (isStarted) System.currentTimeMillis() else 0L
        if (firestore != null) {
            try {
                firestore.collection(FirebaseProvider.ARENAS_COLLECTION).document(roomCode)
                    .update(
                        mapOf(
                            "status" to status,
                            "startTime" to startTime
                        )
                    ).await()
            } catch (_: Exception) {}
        } else {
            val roomFlow = localRooms[roomCode] ?: return
            roomFlow.value = roomFlow.value.copy(
                status = status,
                startTime = startTime
            )
        }
    }

    suspend fun updateRoomDuration(roomCode: String, durationMinutes: Int) {
        val firestore = FirebaseProvider.firestore
        if (firestore != null) {
            try {
                firestore.collection(FirebaseProvider.ARENAS_COLLECTION).document(roomCode)
                    .update("durationMinutes", durationMinutes).await()
            } catch (_: Exception) {}
        } else {
            val roomFlow = localRooms[roomCode] ?: return
            roomFlow.value = roomFlow.value.copy(durationMinutes = durationMinutes)
        }
    }

    suspend fun updateRoomQuestions(roomCode: String, questions: List<Question>) {
        val firestore = FirebaseProvider.firestore
        if (firestore != null) {
            try {
                firestore.collection(FirebaseProvider.ARENAS_COLLECTION).document(roomCode)
                    .update("questions", questions).await()
            } catch (_: Exception) {}
        } else {
            val roomFlow = localRooms[roomCode] ?: return
            roomFlow.value = roomFlow.value.copy(questions = questions)
        }
    }

    suspend fun reopenRoom(roomCode: String) {
        val firestore = FirebaseProvider.firestore
        if (firestore != null) {
            try {
                firestore.collection(FirebaseProvider.ARENAS_COLLECTION).document(roomCode)
                    .update(
                        mapOf(
                            "status" to "LOBBY",
                            "startTime" to 0L
                        )
                    ).await()
            } catch (_: Exception) {}
        } else {
            val roomFlow = localRooms[roomCode] ?: return
            roomFlow.value = roomFlow.value.copy(status = "LOBBY", startTime = 0L)
        }
    }

    companion object {
        @Volatile
        private var instance: ArenaRepository? = null

        fun getInstance(): ArenaRepository {
            return instance ?: synchronized(this) {
                instance ?: ArenaRepository().also { instance = it }
            }
        }
    }
}
