package com.example.mindarena

import com.example.mindarena.data.model.ArenaParticipant
import com.example.mindarena.data.repository.ArenaRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArenaRepositoryTest {

    @Test
    fun testArenaRoomObservationAndScoreUpdate() = runBlocking {
        val repo = ArenaRepository.getInstance()
        val user = ArenaParticipant(id = "user_test", name = "Tester", score = 0, isUser = true)

        val room = repo.observeRoom("SPEED-TEST", user).first()
        assertEquals("SPEED-TEST", room.roomCode)
        assertTrue(room.participants.any { it.id == "user_test" })

        // Update score
        repo.updatePlayerScore("SPEED-TEST", "user_test", 50)
        val updatedRoom = repo.observeRoom("SPEED-TEST", user).first()
        val player = updatedRoom.participants.find { it.id == "user_test" }
        assertEquals(50, player?.score)
    }

    @Test
    fun testMatchStateTransitions() = runBlocking {
        val repo = ArenaRepository.getInstance()
        val user = ArenaParticipant(id = "host_1", name = "Host", isUser = true)

        repo.observeRoom("MATCH-01", user).first()
        repo.setMatchStarted("MATCH-01", true)

        val activeRoom = repo.observeRoom("MATCH-01", user).first()
        assertEquals("MATCH_STARTED", activeRoom.status)
    }
}
