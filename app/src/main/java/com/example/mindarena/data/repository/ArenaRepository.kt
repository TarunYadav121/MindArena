package com.example.mindarena.data.repository

import com.example.mindarena.data.firebase.FirebaseProvider
import com.example.mindarena.data.model.ArenaParticipant
import com.example.mindarena.data.model.ArenaRoom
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
 * Repository handling Live Multiplayer Arena Room state and player presence.
 */
class ArenaRepository private constructor() {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val localRooms = mutableMapOf<String, MutableStateFlow<ArenaRoom>>()

    fun observeRoom(roomCode: String, currentUser: ArenaParticipant): Flow<ArenaRoom> {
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
                            trySend(room)
                        }
                    } else {
                        // Create room if it doesn't exist
                        val initialRoom = createDefaultRoom(roomCode, currentUser)
                        docRef.set(initialRoom)
                        trySend(initialRoom)
                    }
                }
                awaitClose { listener.remove() }
            }
        } else {
            // Local fallback simulation
            val roomFlow = localRooms.getOrPut(roomCode) {
                MutableStateFlow(createDefaultRoom(roomCode, currentUser))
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
        if (firestore != null) {
            try {
                firestore.collection(FirebaseProvider.ARENAS_COLLECTION).document(roomCode)
                    .update("status", status).await()
            } catch (_: Exception) {}
        } else {
            val roomFlow = localRooms[roomCode] ?: return
            roomFlow.value = roomFlow.value.copy(status = status)
        }
    }

    private fun createDefaultRoom(roomCode: String, user: ArenaParticipant): ArenaRoom {
        return ArenaRoom(
            roomCode = roomCode,
            title = "Live Arena Speed Challenge",
            status = "LOBBY",
            hostId = user.id,
            participants = listOf(
                user.copy(isUser = true),
                ArenaParticipant("p2", "Elena Vance", score = 0, isReady = true),
                ArenaParticipant("p3", "Marcus Chen", score = 0, isReady = true),
                ArenaParticipant("p4", "Sophia Ray", score = 0, isReady = true)
            )
        )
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
