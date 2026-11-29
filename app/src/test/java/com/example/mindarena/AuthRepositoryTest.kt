package com.example.mindarena

import com.example.mindarena.data.model.UserProfile
import com.example.mindarena.data.repository.AuthRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryTest {

    @Test
    fun testUserProfileInitials() {
        val user1 = UserProfile(displayName = "Alex Thorne")
        assertEquals("AT", user1.initials)

        val user2 = UserProfile(displayName = "Marcus")
        assertEquals("M", user2.initials)

        val user3 = UserProfile(displayName = "")
        assertEquals("M", user3.initials)
    }

    @Test
    fun testSignInAndSignOutOfflineFallback() = runBlocking {
        val repo = AuthRepository.getInstance()

        val signInResult = repo.signIn("alex@example.com", "password123")
        assertTrue(signInResult.isSuccess)

        val current = repo.currentUserFlow.value
        assertNotNull(current)
        assertEquals("Alex", current?.displayName)

        repo.signOut()
        assertEquals(AuthRepository.DEFAULT_GUEST_PROFILE.displayName, repo.currentUserFlow.value?.displayName)
    }
}
