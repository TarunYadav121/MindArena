package com.example.mindarena.data.repository

import com.example.mindarena.data.firebase.FirebaseProvider
import com.example.mindarena.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Authentication and User Profile Repository.
 * Handles Firebase Auth authentication and Cloud Firestore user profile synchronization.
 */
class AuthRepository private constructor() {

    private val authScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _currentUserFlow = MutableStateFlow<UserProfile?>(DEFAULT_GUEST_PROFILE)
    val currentUserFlow: StateFlow<UserProfile?> = _currentUserFlow.asStateFlow()

    init {
        listenToAuthState()
    }

    private fun listenToAuthState() {
        val auth = FirebaseProvider.auth ?: return
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            if (user != null) {
                authScope.launch {
                    fetchFirestoreUserProfile(user.uid, user.displayName ?: "Learner", user.email ?: "")
                }
            } else {
                _currentUserFlow.value = DEFAULT_GUEST_PROFILE
            }
        }
    }

    private suspend fun fetchFirestoreUserProfile(uid: String, fallbackName: String, fallbackEmail: String) {
        val firestore = FirebaseProvider.firestore
        if (firestore != null) {
            try {
                val doc = firestore.collection(FirebaseProvider.USERS_COLLECTION).document(uid).get().await()
                if (doc.exists()) {
                    val profile = doc.toObject(UserProfile::class.java)
                    if (profile != null) {
                        _currentUserFlow.value = profile
                        return
                    }
                }
            } catch (_: Exception) {
                // Fallback to basic profile
            }
        }
        _currentUserFlow.value = UserProfile(
            uid = uid,
            displayName = fallbackName,
            email = fallbackEmail,
            level = 14,
            totalPoints = 1420,
            completedQuizzesCount = 24,
            accuracyPercentage = 88,
            currentStreakDays = 7,
            globalRank = 94
        )
    }

    suspend fun signIn(email: String, password: String): Result<UserProfile> {
        val auth = FirebaseProvider.auth
        if (auth == null) {
            // Local fallback simulation when offline / pre-google-services
            val simulatedProfile = UserProfile(
                uid = "simulated_user_1",
                displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() },
                email = email,
                level = 14,
                totalPoints = 1420,
                completedQuizzesCount = 24,
                accuracyPercentage = 88,
                currentStreakDays = 7,
                globalRank = 94
            )
            _currentUserFlow.value = simulatedProfile
            return Result.success(simulatedProfile)
        }

        return try {
            val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = authResult.user ?: throw IllegalStateException("Authentication failed: User is null.")
            fetchFirestoreUserProfile(user.uid, user.displayName ?: "Learner", user.email ?: email)
            Result.success(_currentUserFlow.value ?: DEFAULT_GUEST_PROFILE)
        } catch (e: Exception) {
            Result.failure(Exception(FirebaseProvider.mapFirebaseException(e)))
        }
    }

    suspend fun signUp(displayName: String, email: String, password: String): Result<UserProfile> {
        val auth = FirebaseProvider.auth
        val firestore = FirebaseProvider.firestore

        if (auth == null) {
            val simulatedProfile = UserProfile(
                uid = "simulated_user_1",
                displayName = displayName.ifBlank { "Learner" },
                email = email,
                level = 1,
                totalPoints = 100,
                completedQuizzesCount = 0,
                accuracyPercentage = 100,
                currentStreakDays = 1,
                globalRank = 500
            )
            _currentUserFlow.value = simulatedProfile
            return Result.success(simulatedProfile)
        }

        return try {
            val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = authResult.user ?: throw IllegalStateException("Registration failed: User is null.")

            // Update Auth Display Name
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(displayName)
                .build()
            user.updateProfile(profileUpdates).await()

            // Create initial Firestore Profile Document
            val initialProfile = UserProfile(
                uid = user.uid,
                displayName = displayName,
                email = email,
                level = 1,
                totalPoints = 100,
                completedQuizzesCount = 0,
                accuracyPercentage = 100,
                currentStreakDays = 1,
                globalRank = 500
            )

            firestore?.collection(FirebaseProvider.USERS_COLLECTION)
                ?.document(user.uid)
                ?.set(initialProfile)
                ?.await()

            _currentUserFlow.value = initialProfile
            Result.success(initialProfile)
        } catch (e: Exception) {
            Result.failure(Exception(FirebaseProvider.mapFirebaseException(e)))
        }
    }

    fun signOut() {
        FirebaseProvider.auth?.signOut()
        _currentUserFlow.value = DEFAULT_GUEST_PROFILE
    }

    suspend fun resetPassword(email: String): Result<Unit> {
        val auth = FirebaseProvider.auth ?: return Result.success(Unit)
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(FirebaseProvider.mapFirebaseException(e)))
        }
    }

    companion object {
        val DEFAULT_GUEST_PROFILE = UserProfile(
            uid = "guest_alex",
            displayName = "Alex Thorne",
            email = "alex.thorne@example.com",
            level = 14,
            totalPoints = 1420,
            completedQuizzesCount = 24,
            accuracyPercentage = 88,
            currentStreakDays = 7,
            globalRank = 94
        )

        @Volatile
        private var instance: AuthRepository? = null

        fun getInstance(): AuthRepository {
            return instance ?: synchronized(this) {
                instance ?: AuthRepository().also { instance = it }
            }
        }
    }
}
