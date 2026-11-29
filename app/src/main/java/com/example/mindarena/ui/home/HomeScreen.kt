package com.example.mindarena.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindarena.ui.components.MindArenaHeader
import com.example.mindarena.ui.explore.mockQuizzes
import com.example.mindarena.ui.explore.QuizItemData
import com.example.mindarena.ui.theme.DmSerifDisplayFontFamily
import com.example.mindarena.ui.theme.Espresso
import com.example.mindarena.ui.theme.WarmCream

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    quizzes: List<QuizItemData> = emptyList(),
    onNavigateToExplore: () -> Unit = {},
    onNavigateToCreate: () -> Unit = {},
    onJoinArenaRoom: (String) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onStartQuiz: (QuizItemData) -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val sourceQuizzes = if (quizzes.isNotEmpty()) quizzes else mockQuizzes
    val dailyChallengeQuiz = sourceQuizzes.firstOrNull() ?: mockQuizzes[0]

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        // Shared Header
        MindArenaHeader(
            onNotificationClick = onNotificationClick,
            onProfileClick = onProfileClick
        )

        // Scrollable Content Column
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(bottom = 100.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Editorial Welcome Heading
            Text(
                text = "Every answer moves you\nup.",
                color = Espresso,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                fontFamily = DmSerifDisplayFontFamily
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Daily Challenge Card
            DailyChallengeCard(
                onStartChallenge = { onStartQuiz(dailyChallengeQuiz) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Live in the Arena
            LiveInArenaSection(
                onJoinRoom = { onJoinArenaRoom("SPEED-402") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Access Section (All 3 items)
            QuickAccessSection(
                onJoinLiveQuiz = { onStartQuiz(dailyChallengeQuiz) },
                onCreateChallenge = onNavigateToCreate,
                onPracticeSolo = { onStartQuiz(sourceQuizzes.getOrElse(1) { dailyChallengeQuiz }) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Your Progress Section
            YourProgressSection()

            Spacer(modifier = Modifier.height(24.dp))

            // Daily Streak Card
            DailyStreakCard()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
