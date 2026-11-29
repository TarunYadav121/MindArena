package com.example.mindarena.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindarena.data.model.ArenaParticipant
import com.example.mindarena.data.model.ArenaRoom
import com.example.mindarena.data.repository.ArenaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ArenaViewModel(
    private val repository: ArenaRepository = ArenaRepository.getInstance()
) : ViewModel() {

    private val _roomCode = MutableStateFlow("SPEED-402")
    val roomCode: StateFlow<String> = _roomCode.asStateFlow()

    private val _room = MutableStateFlow(ArenaRoom())
    val room: StateFlow<ArenaRoom> = _room.asStateFlow()

    private var roomJob: Job? = null
    private var currentUserId = "1"

    fun initRoom(code: String, userName: String, userId: String = "1") {
        _roomCode.value = code
        currentUserId = userId
        val userParticipant = ArenaParticipant(
            id = userId,
            name = "$userName (You)",
            score = 0,
            isReady = true,
            isUser = true
        )

        roomJob?.cancel()
        roomJob = viewModelScope.launch {
            repository.observeRoom(code, userParticipant).collect { roomData ->
                _room.value = roomData
            }
        }
    }

    fun submitAnswer(isCorrect: Boolean, responseTimeSeconds: Int) {
        if (!isCorrect) return
        val points = maxOf(10, 100 - (responseTimeSeconds * 3))
        viewModelScope.launch {
            repository.updatePlayerScore(_roomCode.value, currentUserId, points)
        }
    }

    fun startMatch() {
        viewModelScope.launch {
            repository.setMatchStarted(_roomCode.value, true)
        }
    }

    fun finishMatch() {
        viewModelScope.launch {
            repository.setMatchStarted(_roomCode.value, false)
        }
    }
}
