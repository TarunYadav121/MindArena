package com.example.mindarena.data.model

/**
 * Live Multiplayer Arena Participant model.
 * Serializable for Cloud Firestore document synchronization.
 */
data class ArenaParticipant(
    val id: String = "",
    val name: String = "",
    val score: Int = 0,
    val isHost: Boolean = false,
    val isUser: Boolean = false
)

/**
 * Live Multiplayer Arena Room state.
 * Contains live room settings, synced questions, and real connected participants.
 */
data class ArenaRoom(
    val roomCode: String = "",
    val quizId: String = "",
    val title: String = "Live Speed Arena",
    val subject: String = "General Knowledge",
    val difficulty: String = "Medium",
    val durationMinutes: Int = 15,
    val status: String = "LOBBY", // LOBBY, MATCH_STARTED, FINISHED
    val hostId: String = "",
    val hostName: String = "",
    val startTime: Long = 0L,
    val participants: List<ArenaParticipant> = emptyList(),
    val questions: List<Question> = emptyList()
)
