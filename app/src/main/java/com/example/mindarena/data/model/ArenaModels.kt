package com.example.mindarena.data.model

/**
 * Live Multiplayer Arena Participant model.
 * Serializable for Cloud Firestore document synchronization.
 */
data class ArenaParticipant(
    val id: String = "",
    val name: String = "",
    val score: Int = 0,
    val isReady: Boolean = true,
    val isUser: Boolean = false
)

/**
 * Live Multiplayer Arena Room state.
 */
data class ArenaRoom(
    val roomCode: String = "SPEED-402",
    val title: String = "Speed Trivia Arena",
    val status: String = "LOBBY", // LOBBY, MATCH_STARTED, FINISHED
    val hostId: String = "",
    val participants: List<ArenaParticipant> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val totalQuestions: Int = 4
)
