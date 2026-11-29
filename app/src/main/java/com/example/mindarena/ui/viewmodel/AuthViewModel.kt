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

    fun signUpWithVerification(name: String, email: String, pass: String, onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            _errorMessage.value = "Please fill in all fields."
            return
        }
        if (!email.contains("@") || !email.contains(".")) {
            _errorMessage.value = "Please enter a valid email address."
            return
        }
        if (pass.length < 6) {
            _errorMessage.value = "Password must be at least 6 characters."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.signUpWithEmailVerification(name, email, pass)
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "Verification email sent. Please check your inbox."
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Registration failed."
            }
        }
    }

    fun checkVerificationStatus(email: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.checkEmailVerified(email, pass)
            _isLoading.value = false
            if (result.isSuccess) {
                val isVerified = result.getOrNull() == true
                if (isVerified) {
                    _successMessage.value = "Email verified successfully! Welcome to MindArena."
                }
                onResult(isVerified, null)
            } else {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Verification check failed."
                _errorMessage.value = err
                onResult(false, err)
            }
        }
    }

    fun resendVerificationEmail(onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.resendVerificationEmail()
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "New verification email sent. Please check your inbox."
                onResult(true, null)
            } else {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Failed to resend verification email."
                _errorMessage.value = err
                onResult(false, err)
            }
        }
    }

    fun sendPasswordReset(email: String, onResult: (Boolean, String?) -> Unit) {
        if (email.isBlank() || !email.contains("@") || !email.contains(".")) {
            _errorMessage.value = "Please enter a valid email address."
            onResult(false, "Please enter a valid email address.")
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.sendPasswordReset(email)
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "Password reset email sent to $email. Please check your inbox."
                onResult(true, null)
            } else {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Failed to send reset email."
                _errorMessage.value = err
                onResult(false, err)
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
