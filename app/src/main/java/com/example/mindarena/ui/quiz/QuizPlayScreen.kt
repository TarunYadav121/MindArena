package com.example.mindarena.ui.quiz

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindarena.data.model.Question
import com.example.mindarena.ui.components.DifficultyBadge
import com.example.mindarena.ui.components.DifficultyLevel
import com.example.mindarena.ui.components.PrimaryTerracottaButton
import com.example.mindarena.ui.explore.QuizItemData
import com.example.mindarena.ui.theme.BadgeEasyBg
import com.example.mindarena.ui.theme.BadgeEasyText
import com.example.mindarena.ui.theme.BadgeHardBg
import com.example.mindarena.ui.theme.BadgeHardText
import com.example.mindarena.ui.theme.DmSansFontFamily
import com.example.mindarena.ui.theme.DmSerifDisplayFontFamily
import com.example.mindarena.ui.theme.Espresso
import com.example.mindarena.ui.theme.MutedTaupe
import com.example.mindarena.ui.theme.PaperWhite
import com.example.mindarena.ui.theme.SandBorder
import com.example.mindarena.ui.theme.SelectedBackground
import com.example.mindarena.ui.theme.TagBackground
import com.example.mindarena.ui.theme.Terracotta
import com.example.mindarena.ui.theme.WarmCream
import kotlinx.coroutines.delay

val sampleQuestions = listOf(
    Question(
        prompt = "Which element has the chemical symbol 'Au' on the periodic table?",
        options = listOf("Silver", "Gold", "Copper", "Aluminum"),
        correctAnswerIndex = 1
    ),
    Question(
        prompt = "What is the speed of light in a vacuum approximately?",
        options = listOf("150,000 km/s", "300,000 km/s", "450,000 km/s", "600,000 km/s"),
        correctAnswerIndex = 1
    ),
    Question(
        prompt = "Which planet in our solar system is known as the Red Planet?",
        options = listOf("Venus", "Jupiter", "Mars", "Saturn"),
        correctAnswerIndex = 2
    ),
    Question(
        prompt = "What process do plants use to convert sunlight into food energy?",
        options = listOf("Respiration", "Photosynthesis", "Fermentation", "Transpiration"),
        correctAnswerIndex = 1
    )
)

@Composable
fun QuizPlayScreen(
    quizItem: QuizItemData,
    onBackClick: () -> Unit,
    onQuizComplete: (score: Int, totalQuestions: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isAnswerSubmitted by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(30) }

    val activeQuestions = remember(quizItem.id) {
        (if (quizItem.questions.isNotEmpty()) quizItem.questions else sampleQuestions).shuffled()
    }
    val currentQuestion = activeQuestions.getOrElse(currentQuestionIndex) { activeQuestions[0] }
    val totalQuestions = activeQuestions.size
    val progress = (currentQuestionIndex + 1).toFloat() / totalQuestions

    // 30s Countdown Timer per question
    LaunchedEffect(currentQuestionIndex, isAnswerSubmitted) {
        if (!isAnswerSubmitted) {
            timeRemaining = 30
            while (timeRemaining > 0) {
                delay(1000L)
                timeRemaining--
            }
            // Auto-submit on timeout
            if (timeRemaining == 0) {
                isAnswerSubmitted = true
            }
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        // Top Navigation & Timer Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(1.dp, SandBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = Espresso
                )
            }

            // Subject & Difficulty Badge
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = quizItem.subject,
                    color = MutedTaupe,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )
                Spacer(modifier = Modifier.width(8.dp))
                DifficultyBadge(difficulty = quizItem.difficulty)
            }

            // Live Timer Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (timeRemaining <= 5) BadgeHardBg else SelectedBackground)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Timer,
                    contentDescription = "Timer",
                    tint = if (timeRemaining <= 5) BadgeHardText else Terracotta,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${timeRemaining}s",
                    color = if (timeRemaining <= 5) BadgeHardText else Terracotta,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )
            }
        }

        // Animated Progress Indicator Bar
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = Terracotta,
            trackColor = SandBorder
        )

        // Scrollable Quiz Body
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {
            // Question Progress Header
            Text(
                text = "QUESTION ${currentQuestionIndex + 1} OF $totalQuestions",
                color = Terracotta,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                fontFamily = DmSansFontFamily
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Question Prompt Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PaperWhite)
                    .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
                    .padding(20.dp)
            ) {
                Text(
                    text = currentQuestion.prompt,
                    color = Espresso,
                    fontSize = 22.sp,
                    lineHeight = 30.sp,
                    fontFamily = DmSerifDisplayFontFamily
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Option Choices List
            currentQuestion.options.forEachIndexed { optIndex, optionText ->
                val optionLabel = listOf("A", "B", "C", "D").getOrElse(optIndex) { "" }
                val isSelected = selectedOptionIndex == optIndex
                val isCorrect = optIndex == currentQuestion.correctAnswerIndex

                // Feedback Colors
                val bgColor by animateColorAsState(
                    targetValue = when {
                        isAnswerSubmitted && isCorrect -> BadgeEasyBg
                        isAnswerSubmitted && isSelected && !isCorrect -> BadgeHardBg
                        isSelected -> SelectedBackground
                        else -> PaperWhite
                    },
                    label = "OptionBg"
                )

                val borderColor by animateColorAsState(
                    targetValue = when {
                        isAnswerSubmitted && isCorrect -> BadgeEasyText
                        isAnswerSubmitted && isSelected && !isCorrect -> BadgeHardText
                        isSelected -> Terracotta
                        else -> SandBorder
                    },
                    label = "OptionBorder"
                )

                val textColor = when {
                    isAnswerSubmitted && isCorrect -> BadgeEasyText
                    isAnswerSubmitted && isSelected && !isCorrect -> BadgeHardText
                    else -> Espresso
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                        .clickable(enabled = !isAnswerSubmitted) {
                            selectedOptionIndex = optIndex
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Option Label Pill (A, B, C, D)
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isSelected || (isAnswerSubmitted && isCorrect)) Terracotta else TagBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = optionLabel,
                            color = if (isSelected || (isAnswerSubmitted && isCorrect)) PaperWhite else Espresso,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = DmSansFontFamily
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Text(
                        text = optionText,
                        color = textColor,
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontFamily = DmSansFontFamily,
                        modifier = Modifier.weight(1f)
                    )

                    // Submission Feedback Icons
                    if (isAnswerSubmitted) {
                        if (isCorrect) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = "Correct",
                                tint = BadgeEasyText,
                                modifier = Modifier.size(22.dp)
                            )
                        } else if (isSelected) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Incorrect",
                                tint = BadgeHardText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Submit / Next Question Action Button
            if (!isAnswerSubmitted) {
                PrimaryTerracottaButton(
                    text = "Submit Answer",
                    onClick = {
                        if (selectedOptionIndex != null) {
                            isAnswerSubmitted = true
                            if (selectedOptionIndex == currentQuestion.correctAnswerIndex) {
                                score++
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                PrimaryTerracottaButton(
                    text = if (currentQuestionIndex < totalQuestions - 1) "Next Question" else "View Results",
                    onClick = {
                        if (currentQuestionIndex < totalQuestions - 1) {
                            currentQuestionIndex++
                            selectedOptionIndex = null
                            isAnswerSubmitted = false
                        } else {
                            onQuizComplete(score, totalQuestions)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
