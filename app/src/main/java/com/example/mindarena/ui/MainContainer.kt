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
import com.example.mindarena.ui.components.ChallengePublishedDialog
import com.example.mindarena.ui.components.LiquidGlassBottomNavigation
import com.example.mindarena.ui.components.NavigationTab
import com.example.mindarena.ui.create.CreateScreen
import com.example.mindarena.ui.explore.ExploreScreen
import com.example.mindarena.ui.explore.QuizItemData
import com.example.mindarena.ui.home.HomeScreen
import com.example.mindarena.ui.profile.MyQuizzesScreen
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
    var publishedQuiz by remember { mutableStateOf<QuizItemData?>(null) }
    var selectedTab by remember { mutableStateOf(NavigationTab.HOME) }
    var activeQuiz by remember { mutableStateOf<QuizItemData?>(null) }
    var activeArenaRoomCode by remember { mutableStateOf<String?>(null) }
    var isMyQuizzesOpen by remember { mutableStateOf(false) }
    var quizScore by remember { mutableIntStateOf(0) }
    var totalQuestionsCount by remember { mutableIntStateOf(4) }
    var isQuizCompleted by remember { mutableStateOf(false) }

    val currentUid = currentUser?.uid
    val currentName = currentUser?.displayName ?: "You"
    val myQuizzes = quizzes.filter {
        (currentUid != null && currentUid.isNotBlank() && it.authorId == currentUid) ||
        it.author == currentName ||
        it.author == "You"
    }

    // Top-right Profile Avatar Click Handler:
    // If logged in -> go straight to Profile Tab
    // If guest -> show Auth dialog
    val onProfileAvatarClicked: () -> Unit = {
        if (currentUser != null && currentUser?.uid?.isNotBlank() == true) {
            selectedTab = NavigationTab.PROFILE
        } else {
            showAuthDialog = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        val currentRoomCode = activeArenaRoomCode
        val currentQuiz = activeQuiz

        if (currentRoomCode != null) {
            val associatedQuiz = quizzes.find { it.roomCode.equals(currentRoomCode, ignoreCase = true) }
            // Live Arena Multiplayer Room Lobby & Match Screen
            LiveArenaRoomScreen(
                initialRoomCode = currentRoomCode,
                currentUser = currentUser ?: AuthRepository.DEFAULT_GUEST_PROFILE,
                initialQuiz = associatedQuiz,
                onBackClick = { activeArenaRoomCode = null }
            )
        } else if (isMyQuizzesOpen) {
            // Dedicated "My Quizzes" Page
            MyQuizzesScreen(
                myQuizzes = myQuizzes,
                currentUser = currentUser ?: AuthRepository.DEFAULT_GUEST_PROFILE,
                onBackClick = { isMyQuizzesOpen = false },
                onCreateNewClick = {
                    isMyQuizzesOpen = false
                    selectedTab = NavigationTab.CREATE
                },
                onQuizClick = { quiz ->
                    isMyQuizzesOpen = false
                    activeQuiz = quiz
                },
                onJoinLiveRoom = { code ->
                    isMyQuizzesOpen = false
                    activeArenaRoomCode = code
                },
                onUpdateQuiz = { updated -> quizViewModel.updateQuiz(updated) }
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
                        userInitials = currentUser?.initials,
                        onNavigateToExplore = { selectedTab = NavigationTab.EXPLORE },
                        onNavigateToCreate = { selectedTab = NavigationTab.CREATE },
                        onJoinArenaRoom = { roomCode -> activeArenaRoomCode = roomCode },
                        onStartQuiz = { quiz -> activeQuiz = quiz },
                        onProfileClick = onProfileAvatarClicked
                    )
                }
                NavigationTab.EXPLORE -> {
                    ExploreScreen(
                        quizzes = quizzes,
                        userInitials = currentUser?.initials,
                        onQuizClick = { quiz -> activeQuiz = quiz },
                        onProfileClick = onProfileAvatarClicked
                    )
                }
                NavigationTab.CREATE -> {
                    CreateScreen(
                        userInitials = currentUser?.initials,
                        onProfileClick = onProfileAvatarClicked,
                        onChallengePublished = { title, subject, difficulty, durationMinutes, questions ->
                            quizViewModel.publishChallenge(
                                title = title,
                                subject = subject,
                                difficulty = difficulty,
                                durationMinutes = durationMinutes,
                                questions = questions,
                                authorName = currentUser?.displayName ?: "You",
                                authorId = currentUser?.uid,
                                onSuccess = { createdQuiz ->
                                    publishedQuiz = createdQuiz
                                }
                            )
                        }
                    )
                }
                NavigationTab.PROFILE -> {
                    ProfileScreen(
                        userProfile = currentUser ?: AuthRepository.DEFAULT_GUEST_PROFILE,
                        myQuizzes = myQuizzes,
                        onSignInClick = { showAuthDialog = true },
                        onSignOutClick = { authViewModel.signOut() },
                        onNavigateToMyQuizzes = { isMyQuizzesOpen = true },
                        onCreateQuizClick = { selectedTab = NavigationTab.CREATE }
                    )
                }
            }

            // Floating Liquid Glass Bottom Navigation Overlay
            LiquidGlassBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Published Challenge Share Modal
            val created = publishedQuiz
            if (created != null) {
                ChallengePublishedDialog(
                    isOpen = true,
                    quizTitle = created.title,
                    roomCode = created.roomCode ?: "SPEED-402",
                    onDismiss = { publishedQuiz = null },
                    onStartLiveMatch = { code ->
                        publishedQuiz = null
                        activeArenaRoomCode = code
                    },
                    onGoToMyQuizzes = {
                        publishedQuiz = null
                        isMyQuizzesOpen = true
                    }
                )
            }

            // Auth Dialog with Real Email Verification & Password Reset Email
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
                onSignUpWithVerification = { name, email, pass, onEmailSent ->
                    authViewModel.signUpWithVerification(name, email, pass) {
                        onEmailSent()
                    }
                },
                onCheckEmailVerified = { email, pass, onVerified ->
                    authViewModel.checkVerificationStatus(email, pass) { isVerified, err ->
                        if (isVerified) {
                            showAuthDialog = false
                        }
                        onVerified(isVerified, err)
                    }
                },
                onResendVerificationEmail = { onSent ->
                    authViewModel.resendVerificationEmail(onSent)
                },
                onSendPasswordResetEmail = { email, onSent ->
                    authViewModel.sendPasswordReset(email, onSent)
                }
            )
        }
    }
}
