package com.example.mindarena.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindarena.data.repository.AuthRepository
import com.example.mindarena.ui.arena.LiveArenaRoomScreen
import com.example.mindarena.ui.components.AuthDialog
import com.example.mindarena.ui.components.LiquidGlassBottomNavigation
import com.example.mindarena.ui.components.NavigationTab
import com.example.mindarena.ui.create.CreateScreen
import com.example.mindarena.ui.explore.ExploreScreen
import com.example.mindarena.ui.explore.QuizItemData
import com.example.mindarena.ui.home.HomeScreen
import com.example.mindarena.ui.profile.ProfileScreen
import com.example.mindarena.ui.quiz.QuizPlayScreen
import com.example.mindarena.ui.quiz.QuizResultsScreen
import com.example.mindarena.ui.theme.WarmCream
import com.example.mindarena.ui.viewmodel.AuthViewModel
import com.example.mindarena.ui.viewmodel.QuizViewModel

@Composable
fun MainContainer(
    modifier: Modifier = Modifier,
    quizViewModel: QuizViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val quizzes by quizViewModel.allQuizzes.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val isAuthLoading by authViewModel.isLoading.collectAsState()
    val authError by authViewModel.errorMessage.collectAsState()
    val authSuccess by authViewModel.successMessage.collectAsState()

    var showAuthDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(NavigationTab.HOME) }
    var activeQuiz by remember { mutableStateOf<QuizItemData?>(null) }
    var activeArenaRoomCode by remember { mutableStateOf<String?>(null) }
    var quizScore by remember { mutableIntStateOf(0) }
    var totalQuestionsCount by remember { mutableIntStateOf(4) }
    var isQuizCompleted by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        val currentRoomCode = activeArenaRoomCode
        val currentQuiz = activeQuiz

        if (currentRoomCode != null) {
            // Live Arena Multiplayer Room Lobby & Match Screen
            LiveArenaRoomScreen(
                initialRoomCode = currentRoomCode,
                onBackClick = { activeArenaRoomCode = null }
            )
        } else if (currentQuiz != null) {
            if (!isQuizCompleted) {
                // Interactive Quiz Gameplay Screen
                QuizPlayScreen(
                    quizItem = currentQuiz,
                    onBackClick = {
                        activeQuiz = null
                        isQuizCompleted = false
                    },
                    onQuizComplete = { score, total ->
                        quizScore = score
                        totalQuestionsCount = total
                        isQuizCompleted = true
                    }
                )
            } else {
                // Quiz Results Summary Screen
                QuizResultsScreen(
                    score = quizScore,
                    totalQuestions = totalQuestionsCount,
                    quizItem = currentQuiz,
                    onTryAgain = {
                        isQuizCompleted = false
                    },
                    onBackToHome = {
                        activeQuiz = null
                        isQuizCompleted = false
                        selectedTab = NavigationTab.HOME
                    }
                )
            }
        } else {
            // Render active tab screen
            when (selectedTab) {
                NavigationTab.HOME -> {
                    HomeScreen(
                        quizzes = quizzes,
                        onNavigateToExplore = { selectedTab = NavigationTab.EXPLORE },
                        onNavigateToCreate = { selectedTab = NavigationTab.CREATE },
                        onJoinArenaRoom = { roomCode -> activeArenaRoomCode = roomCode },
                        onStartQuiz = { quiz -> activeQuiz = quiz },
                        onProfileClick = { showAuthDialog = true }
                    )
                }
                NavigationTab.EXPLORE -> {
                    ExploreScreen(
                        quizzes = quizzes,
                        onQuizClick = { quiz -> activeQuiz = quiz },
                        onProfileClick = { showAuthDialog = true }
                    )
                }
                NavigationTab.CREATE -> {
                    CreateScreen(
                        onProfileClick = { showAuthDialog = true },
                        onChallengePublished = { title, subject, difficulty, durationMinutes, questions ->
                            quizViewModel.publishChallenge(
                                title = title,
                                subject = subject,
                                difficulty = difficulty,
                                durationMinutes = durationMinutes,
                                questions = questions,
                                onSuccess = {
                                    selectedTab = NavigationTab.EXPLORE
                                }
                            )
                        }
                    )
                }
                NavigationTab.PROFILE -> {
                    ProfileScreen(
                        userProfile = currentUser ?: AuthRepository.DEFAULT_GUEST_PROFILE,
                        onSignInClick = { showAuthDialog = true },
                        onSignOutClick = { authViewModel.signOut() }
                    )
                }
            }

            // Floating Liquid Glass Bottom Navigation Overlay
            LiquidGlassBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Auth Dialog
            AuthDialog(
                isOpen = showAuthDialog,
                onDismiss = {
                    showAuthDialog = false
                    authViewModel.clearMessages()
                },
                isLoading = isAuthLoading,
                errorMessage = authError,
                successMessage = authSuccess,
                onSignIn = { email, pass ->
                    authViewModel.signIn(email, pass) {
                        showAuthDialog = false
                    }
                },
                onSignUp = { name, email, pass ->
                    authViewModel.signUp(name, email, pass) {
                        showAuthDialog = false
                    }
                },
                onForgotPassword = { email ->
                    authViewModel.resetPassword(email)
                }
            )
        }
    }
}
