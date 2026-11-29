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
 * Handles Firebase Auth authentication, real email verification, and Cloud Firestore synchronization.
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
            if (user != null && user.isEmailVerified) {
                authScope.launch {
                    fetchFirestoreUserProfile(user.uid, user.displayName ?: "Learner", user.email ?: "")
                }
            } else if (user != null && !user.isEmailVerified) {
                // User logged in but not yet email verified
                _currentUserFlow.value = DEFAULT_GUEST_PROFILE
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
            } catch (_: Exception) {}
        }

        // Fallback default user profile
        _currentUserFlow.value = UserProfile(
            uid = uid,
            displayName = fallbackName,
            email = fallbackEmail,
            level = 1,
            totalPoints = 0,
            completedQuizzesCount = 0,
            accuracyPercentage = 0,
            currentStreakDays = 1,
            globalRank = 100
        )
    }

    suspend fun signIn(email: String, password: String): Result<UserProfile> {
        val auth = FirebaseProvider.auth
        if (auth == null) {
            val simulatedProfile = UserProfile(
                uid = "simulated_user_1",
                displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() },
                email = email,
                level = 1,
                totalPoints = 120,
                completedQuizzesCount = 1,
                accuracyPercentage = 100,
                currentStreakDays = 1,
                globalRank = 500
            )
            _currentUserFlow.value = simulatedProfile
            return Result.success(simulatedProfile)
        }

        return try {
            val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = authResult.user ?: throw IllegalStateException("Authentication failed: User is null.")
            
            // Verify email was clicked
            if (!user.isEmailVerified) {
                user.reload().await()
                if (!user.isEmailVerified) {
                    throw IllegalStateException("Please verify your email address. Check your inbox and click the verification link.")
                }
            }

            fetchFirestoreUserProfile(user.uid, user.displayName ?: "Learner", user.email ?: email)
            Result.success(_currentUserFlow.value ?: DEFAULT_GUEST_PROFILE)
        } catch (e: Exception) {
            Result.failure(Exception(FirebaseProvider.mapFirebaseException(e)))
        }
    }

    suspend fun signUpWithEmailVerification(
        displayName: String,
        email: String,
        password: String
    ): Result<Boolean> {
        val auth = FirebaseProvider.auth
        val firestore = FirebaseProvider.firestore

        if (auth == null) {
            val simulatedProfile = UserProfile(
                uid = "simulated_user_" + System.currentTimeMillis().toString().takeLast(5),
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
            return Result.success(true)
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

            // Send actual email verification via Firebase
            user.sendEmailVerification().await()

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(Exception(FirebaseProvider.mapFirebaseException(e)))
        }
    }

    suspend fun checkEmailVerified(email: String, password: String): Result<Boolean> {
        val auth = FirebaseProvider.auth ?: return Result.success(true)
        return try {
            val user = auth.currentUser
            if (user != null) {
                user.reload().await()
                if (user.isEmailVerified) {
                    fetchFirestoreUserProfile(user.uid, user.displayName ?: "Learner", user.email ?: "")
                    return Result.success(true)
                }
            } else if (email.isNotBlank() && password.isNotBlank()) {
                val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
                val loggedUser = result.user
                if (loggedUser != null && loggedUser.isEmailVerified) {
                    fetchFirestoreUserProfile(loggedUser.uid, loggedUser.displayName ?: "Learner", loggedUser.email ?: "")
                    return Result.success(true)
                }
            }
            Result.success(false)
        } catch (e: Exception) {
            Result.failure(Exception(FirebaseProvider.mapFirebaseException(e)))
        }
    }

    suspend fun resendVerificationEmail(): Result<Unit> {
        val auth = FirebaseProvider.auth ?: return Result.success(Unit)
        val user = auth.currentUser ?: return Result.failure(Exception("No active registration found. Please sign up again."))
        return try {
            user.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(FirebaseProvider.mapFirebaseException(e)))
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        val auth = FirebaseProvider.auth ?: return Result.success(Unit)
        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(Exception("Please enter a valid email address."))
        }
        return try {
            auth.sendPasswordResetEmail(cleanEmail).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(FirebaseProvider.mapFirebaseException(e)))
        }
    }

    fun signOut() {
        FirebaseProvider.auth?.signOut()
        _currentUserFlow.value = DEFAULT_GUEST_PROFILE
    }

    companion object {
        val DEFAULT_GUEST_PROFILE = UserProfile(
            uid = "",
            displayName = "Guest Learner",
            email = "",
            level = 1,
            totalPoints = 0,
            completedQuizzesCount = 0,
            accuracyPercentage = 0,
            currentStreakDays = 0,
            globalRank = 0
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
