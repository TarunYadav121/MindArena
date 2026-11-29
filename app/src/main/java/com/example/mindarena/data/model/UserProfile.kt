package com.example.mindarena.data.model

/**
 * Domain & Cloud Firestore model for authenticated user profiles.
 */
data class UserProfile(
    val uid: String = "",
    val displayName: String = "Learner",
    val email: String = "",
    val avatarUrl: String? = null,
    val level: Int = 1,
    val totalPoints: Int = 0,
    val completedQuizzesCount: Int = 0,
    val accuracyPercentage: Int = 0,
    val currentStreakDays: Int = 1,
    val globalRank: Int = 100
) {
    val initials: String
        get() = displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .map { it.first().uppercase() }
            .joinToString("")
            .ifBlank { "M" }
}
