package com.example.mindarena.ui.arena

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindarena.data.model.ArenaParticipant
import com.example.mindarena.ui.components.DifficultyBadge
import com.example.mindarena.ui.components.DifficultyLevel
import com.example.mindarena.ui.components.PrimaryTerracottaButton
import com.example.mindarena.ui.components.StatusTag
import com.example.mindarena.ui.quiz.sampleQuestions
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
import com.example.mindarena.ui.viewmodel.ArenaViewModel
import kotlinx.coroutines.delay

typealias PlayerParticipant = ArenaParticipant

@Composable
fun LiveArenaRoomScreen(
    initialRoomCode: String = "SPEED-402",
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    arenaViewModel: ArenaViewModel = viewModel()
) {
    var roomCodeInput by remember { mutableStateOf(initialRoomCode) }
    var isInLobby by remember { mutableStateOf(true) }
    var isMatchStarted by remember { mutableStateOf(false) }

    val roomState by arenaViewModel.room.collectAsState()

    LaunchedEffect(initialRoomCode) {
        arenaViewModel.initRoom(initialRoomCode, "Alex Thorne")
    }

    val defaultParticipants = remember {
        mutableStateListOf(
            PlayerParticipant("1", "Alex Thorne (You)", score = 0, isReady = true, isUser = true),
            PlayerParticipant("2", "Elena Vance", score = 0, isReady = true),
            PlayerParticipant("3", "Marcus Chen", score = 0, isReady = true),
            PlayerParticipant("4", "Sophia Ray", score = 0, isReady = true)
        )
    }

    val participants = if (roomState.participants.isNotEmpty()) roomState.participants else defaultParticipants

    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isAnswerSubmitted by remember { mutableStateOf(false) }
    var timeRemaining by remember { mutableIntStateOf(20) }

    val currentQuestion = sampleQuestions.getOrElse(currentQuestionIndex) { sampleQuestions[0] }
    val totalQuestions = sampleQuestions.size

    // Simulated live score updates from other participants during match
    LaunchedEffect(isMatchStarted, currentQuestionIndex) {
        if (isMatchStarted && !isAnswerSubmitted) {
            timeRemaining = 20
            while (timeRemaining > 0) {
                delay(1000L)
                timeRemaining--

                // Randomly update simulated competitor scores to mirror live network room
                if (timeRemaining % 5 == 0 && defaultParticipants.size > 3) {
                    val randomIdx = (1..3).random()
                    val p = defaultParticipants[randomIdx]
                    defaultParticipants[randomIdx] = p.copy(score = p.score + 25)
                }
            }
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
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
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

            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusTag(text = "LIVE ARENA", isLive = true)
                Spacer(modifier = Modifier.width(8.dp))
                DifficultyBadge(difficulty = DifficultyLevel.MEDIUM)
            }

            // Room Code Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(TagBackground)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = roomCodeInput,
                    color = Espresso,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )
            }
        }

        // LOBBY STATE VIEW
        if (isInLobby) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp)
            ) {
                // Room Banner Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(PaperWhite)
                        .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Speed Trivia: Science & Cosmos",
                            color = Espresso,
                            fontSize = 22.sp,
                            fontFamily = DmSerifDisplayFontFamily,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Real-time multiplayer match. Answer fast to claim top rank!",
                        color = MutedTaupe,
                        fontSize = 13.sp,
                        fontFamily = DmSansFontFamily
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Room Code Input Box
                    Text(
                        text = "Room Code / Room ID",
                        color = Espresso,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSansFontFamily
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(TagBackground)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BasicTextField(
                            value = roomCodeInput,
                            onValueChange = { roomCodeInput = it.uppercase() },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            cursorBrush = SolidColor(Espresso),
                            textStyle = TextStyle(
                                color = Espresso,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = DmSansFontFamily
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Joined Competitors Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Groups,
                            contentDescription = null,
                            tint = Terracotta,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Joined Competitors (${participants.size})",
                            color = Espresso,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = DmSansFontFamily
                        )
                    }

                    Text(
                        text = "Ready to start",
                        color = Terracotta,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSansFontFamily
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Participant List Cards
                participants.forEach { player ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PaperWhite)
                            .border(1.dp, SandBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (player.isUser) SelectedBackground else TagBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = player.name,
                                tint = if (player.isUser) Terracotta else Espresso,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = player.name,
                            color = Espresso,
                            fontSize = 15.sp,
                            fontWeight = if (player.isUser) FontWeight.Bold else FontWeight.Medium,
                            fontFamily = DmSansFontFamily,
                            modifier = Modifier.weight(1f)
                        )

                        StatusTag(text = if (player.isReady) "READY" else "WAITING", isLive = player.isUser)
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Start Match Button
                PrimaryTerracottaButton(
                    text = "Enter Arena & Start Match",
                    onClick = {
                        isInLobby = false
                        isMatchStarted = true
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            // LIVE MULTIPLAYER MATCH GAMEPLAY VIEW
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp)
            ) {
                // Real-time Leaderboard Bar
                Text(
                    text = "LIVE SCOREBOARD",
                    color = Terracotta,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    fontFamily = DmSansFontFamily
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Leaderboard Ranks Row
                val sortedList = participants.sortedByDescending { it.score }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sortedList.forEachIndexed { rankIndex, player ->
                        val isUser = player.isUser
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isUser) SelectedBackground else PaperWhite)
                                .border(1.dp, if (isUser) Terracotta else SandBorder, RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "#${rankIndex + 1} ${player.name.split(" ")[0]}",
                                color = Espresso,
                                fontSize = 11.sp,
                                fontWeight = if (isUser) FontWeight.Bold else FontWeight.Normal,
                                fontFamily = DmSansFontFamily,
                                maxLines = 1
                            )
                            Text(
                                text = "${player.score} pts",
                                color = if (isUser) Terracotta else MutedTaupe,
                                fontSize = 13.sp,
                                fontFamily = DmSerifDisplayFontFamily
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Question Prompt
                Text(
                    text = "QUESTION ${currentQuestionIndex + 1} OF $totalQuestions",
                    color = MutedTaupe,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(PaperWhite)
                        .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
                        .padding(18.dp)
                ) {
                    Text(
                        text = currentQuestion.prompt,
                        color = Espresso,
                        fontSize = 20.sp,
                        lineHeight = 28.sp,
                        fontFamily = DmSerifDisplayFontFamily
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Options
                currentQuestion.options.forEachIndexed { optIndex, optionText ->
                    val isSelected = selectedOptionIndex == optIndex
                    val isCorrect = optIndex == currentQuestion.correctAnswerIndex

                    val bgColor by animateColorAsState(
                        targetValue = when {
                            isAnswerSubmitted && isCorrect -> BadgeEasyBg
                            isAnswerSubmitted && isSelected && !isCorrect -> BadgeHardBg
                            isSelected -> SelectedBackground
                            else -> PaperWhite
                        },
                        label = "MultiBg"
                    )

                    val borderColor by animateColorAsState(
                        targetValue = when {
                            isAnswerSubmitted && isCorrect -> BadgeEasyText
                            isAnswerSubmitted && isSelected && !isCorrect -> BadgeHardText
                            isSelected -> Terracotta
                            else -> SandBorder
                        },
                        label = "MultiBorder"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                            .clickable(enabled = !isAnswerSubmitted) {
                                selectedOptionIndex = optIndex
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = optionText,
                            color = Espresso,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontFamily = DmSansFontFamily,
                            modifier = Modifier.weight(1f)
                        )

                        if (isAnswerSubmitted && isCorrect) {
                            Icon(imageVector = Icons.Outlined.CheckCircle, contentDescription = null, tint = BadgeEasyText)
                        } else if (isAnswerSubmitted && isSelected && !isCorrect) {
                            Icon(imageVector = Icons.Outlined.Close, contentDescription = null, tint = BadgeHardText)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (!isAnswerSubmitted) {
                    PrimaryTerracottaButton(
                        text = "Submit Speed Answer",
                        onClick = {
                            if (selectedOptionIndex != null) {
                                isAnswerSubmitted = true
                                if (selectedOptionIndex == currentQuestion.correctAnswerIndex) {
                                    arenaViewModel.submitAnswer(true, 20 - timeRemaining)
                                    if (defaultParticipants.isNotEmpty()) {
                                        val u = defaultParticipants[0]
                                        defaultParticipants[0] = u.copy(score = u.score + (timeRemaining * 5))
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    PrimaryTerracottaButton(
                        text = if (currentQuestionIndex < totalQuestions - 1) "Next Round" else "Leave Arena",
                        onClick = {
                            if (currentQuestionIndex < totalQuestions - 1) {
                                currentQuestionIndex++
                                selectedOptionIndex = null
                                isAnswerSubmitted = false
                            } else {
                                onBackClick()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
