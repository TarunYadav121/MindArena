package com.example.mindarena.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindarena.ui.components.MindArenaHeader
import com.example.mindarena.ui.explore.QuizCardItem
import com.example.mindarena.ui.explore.QuizItemData
import com.example.mindarena.ui.theme.DmSansFontFamily
import com.example.mindarena.ui.theme.DmSerifDisplayFontFamily
import com.example.mindarena.ui.theme.Espresso
import com.example.mindarena.ui.theme.Terracotta
import com.example.mindarena.ui.theme.WarmCream
import java.util.Calendar

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    quizzes: List<QuizItemData> = emptyList(),
    userInitials: String? = null,
    onNavigateToExplore: () -> Unit = {},
    onNavigateToCreate: () -> Unit = {},
    onJoinArenaRoom: (String) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onStartQuiz: (QuizItemData) -> Unit = {}
) {
    val scrollState = rememberScrollState()

    // Determine Daily Challenge deterministically based on calendar day
    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val dailyChallengeQuiz = if (quizzes.isNotEmpty()) {
        quizzes[dayOfYear % quizzes.size]
    } else null

    // Determine active live quiz if any is hosted
    val liveQuiz = quizzes.firstOrNull { it.isLive && it.roomCode != null }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        // Shared Header
        MindArenaHeader(
            userInitials = userInitials,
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

            // 1. Daily Challenge Card (Refreshes each day based on calendar)
            DailyChallengeCard(
                quiz = dailyChallengeQuiz,
                onStartChallenge = {
                    dailyChallengeQuiz?.let { onStartQuiz(it) } ?: onNavigateToCreate()
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Live in the Arena Section
            LiveInArenaSection(
                liveQuiz = liveQuiz,
                onJoinRoom = { roomCode -> onJoinArenaRoom(roomCode) }
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 3. Featured / Recent Quizzes (Minimal and clean)
            if (quizzes.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Challenges",
                        color = Espresso,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSansFontFamily
                    )

                    Text(
                        text = "Explore All",
                        color = Terracotta,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSansFontFamily,
                        modifier = Modifier.clickable { onNavigateToExplore() }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                quizzes.take(3).forEach { quiz ->
                    QuizCardItem(
                        quiz = quiz,
                        onClick = { onStartQuiz(quiz) },
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
