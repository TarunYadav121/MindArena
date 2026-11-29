package com.example.mindarena.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindarena.data.model.UserProfile
import com.example.mindarena.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository.getInstance()
) : ViewModel() {

    val currentUser: StateFlow<UserProfile?> = repository.currentUserFlow

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    fun signIn(email: String, pass: String, onSuccess: () -> Unit = {}) {
        if (email.isBlank() || pass.isBlank()) {
            _errorMessage.value = "Please enter both email and password."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.signIn(email, pass)
            _isLoading.value = false
            if (result.isSuccess) {
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to sign in."
            }
        }
    }

    fun signUp(name: String, email: String, pass: String, onSuccess: () -> Unit = {}) {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            _errorMessage.value = "Please complete all registration fields."
            return
        }
        if (pass.length < 6) {
            _errorMessage.value = "Password must be at least 6 characters long."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.signUp(name, email, pass)
            _isLoading.value = false
            if (result.isSuccess) {
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Registration failed."
            }
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _errorMessage.value = "Please enter your email to reset password."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.resetPassword(email)
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "Password reset email sent. Check your inbox."
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to send reset link."
            }
        }
    }

    fun signOut() {
        repository.signOut()
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
