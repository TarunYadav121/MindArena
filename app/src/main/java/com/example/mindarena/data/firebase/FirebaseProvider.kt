package com.example.mindarena.data.firebase

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Firebase Access Provider Abstraction
 * Holds safe instances for FirebaseAuth and Cloud Firestore database references.
 */
object FirebaseProvider {
    const val USERS_COLLECTION = "users"
    const val QUIZZES_COLLECTION = "quizzes"
    const val ARENAS_COLLECTION = "live_arenas"

    val isFirebaseInitialized: Boolean
        get() = try {
            FirebaseApp.getInstance()
            true
        } catch (_: Exception) {
            false
        }

    val auth: FirebaseAuth?
        get() = if (isFirebaseInitialized) {
            try { FirebaseAuth.getInstance() } catch (_: Exception) { null }
        } else null

    val firestore: FirebaseFirestore?
        get() = if (isFirebaseInitialized) {
            try { FirebaseFirestore.getInstance() } catch (_: Exception) { null }
        } else null

    fun mapFirebaseException(e: Exception): String {
        val msg = e.localizedMessage ?: "An unexpected connection error occurred."
        return when {
            msg.contains("network", ignoreCase = true) -> "Network error. Please check your internet connection."
            msg.contains("password", ignoreCase = true) -> "Invalid credentials. Please verify email and password."
            msg.contains("user-not-found", ignoreCase = true) -> "Account does not exist. Please register first."
            else -> msg
        }
    }
}
