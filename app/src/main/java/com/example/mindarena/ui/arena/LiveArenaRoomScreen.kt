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
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Star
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindarena.data.model.ArenaParticipant
import com.example.mindarena.data.model.UserProfile
import com.example.mindarena.data.repository.AuthRepository
import com.example.mindarena.ui.components.DifficultyBadge
import com.example.mindarena.ui.components.DifficultyLevel
import com.example.mindarena.ui.components.PrimaryTerracottaButton
import com.example.mindarena.ui.components.StatusTag
import com.example.mindarena.ui.explore.QuizItemData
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

@Composable
fun LiveArenaRoomScreen(
    initialRoomCode: String = "SPEED-402",
    currentUser: UserProfile = AuthRepository.DEFAULT_GUEST_PROFILE,
    initialQuiz: QuizItemData? = null,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    arenaViewModel: ArenaViewModel = viewModel()
) {
    val clipboardManager = LocalClipboardManager.current
    var copiedCodeNotice by remember { mutableStateOf(false) }

    val currentUserId = remember(currentUser) {
        if (currentUser.uid.isNotBlank()) currentUser.uid else "guest_" + currentUser.displayName.hashCode()
    }
    val currentUserName = remember(currentUser) {
        currentUser.displayName.ifBlank { "Learner" }
    }

    // Initialize or join the room with real user profile
    LaunchedEffect(initialRoomCode, currentUserId) {
        arenaViewModel.initRoom(
            code = initialRoomCode,
            userName = currentUserName,
            userId = currentUserId,
            initialQuiz = initialQuiz
        )
    }

    val roomState by arenaViewModel.room.collectAsState()
    val isMatchStarted = roomState.status == "MATCH_STARTED"

    // Only host can start the match
    val isHost = roomState.hostId.isBlank() || roomState.hostId == currentUserId

    // Real joined participants
    val participants = roomState.participants

    // Individual shuffled order for each player:
    // Every player receives all the questions of the quiz, but in an individual randomized sequence!
    val activeQuestions = remember(roomState.questions, roomState.status, currentUserId) {
        val baseQuestions = if (roomState.questions.isNotEmpty()) {
            roomState.questions
        } else if (initialQuiz?.questions?.isNotEmpty() == true) {
            initialQuiz.questions
        } else {
            sampleQuestions
        }
        val seed = currentUserId.hashCode() + (if (roomState.startTime > 0) roomState.startTime.hashCode() else 42)
        baseQuestions.shuffled(java.util.Random(seed.toLong()))
    }

    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isAnswerSubmitted by remember { mutableStateOf(false) }
    var timeRemaining by remember { mutableIntStateOf(20) }

    val totalQuestions = activeQuestions.size.coerceAtLeast(1)
    val currentQuestion = activeQuestions.getOrElse(currentQuestionIndex) { activeQuestions[0] }

    // Synchronized countdown timer per question
    LaunchedEffect(isMatchStarted, currentQuestionIndex) {
        if (isMatchStarted && !isAnswerSubmitted) {
            timeRemaining = 20
            selectedOptionIndex = null
            while (timeRemaining > 0) {
                delay(1000L)
                timeRemaining--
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

            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusTag(text = if (isMatchStarted) "MATCH LIVE" else "LOBBY", isLive = true)
                Spacer(modifier = Modifier.width(8.dp))
                DifficultyBadge(difficulty = DifficultyLevel.MEDIUM)
            }

            // Room Code Pill with Copy Action
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(TagBackground)
                    .clickable {
                        clipboardManager.setText(AnnotatedString(roomState.roomCode.ifBlank { initialRoomCode }))
                        copiedCodeNotice = true
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = roomState.roomCode.ifBlank { initialRoomCode },
                    color = Espresso,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy Room Code",
                    tint = Terracotta,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        // LOBBY VIEW
        if (!isMatchStarted) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp)
            ) {
                // Quiz Details Banner Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(PaperWhite)
                        .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        text = roomState.title.ifBlank { initialQuiz?.title ?: "Live Arena Challenge" },
                        color = Espresso,
                        fontSize = 22.sp,
                        fontFamily = DmSerifDisplayFontFamily
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Subject: ${roomState.subject.ifBlank { initialQuiz?.subject ?: "General Knowledge" }}  •  ${roomState.durationMinutes} min  •  ${totalQuestions} Questions",
                        color = MutedTaupe,
                        fontSize = 13.sp,
                        fontFamily = DmSansFontFamily
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(TagBackground)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ROOM ID (SHARE WITH PLAYERS)",
                                color = MutedTaupe,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                fontFamily = DmSansFontFamily
                            )
                            Text(
                                text = roomState.roomCode.ifBlank { initialRoomCode },
                                color = Espresso,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = DmSansFontFamily
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SelectedBackground)
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(roomState.roomCode.ifBlank { initialRoomCode }))
                                    copiedCodeNotice = true
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy",
                                tint = Terracotta,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (copiedCodeNotice) "Copied!" else "Copy",
                                color = Terracotta,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = DmSansFontFamily
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Real Connected Players Header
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

                    if (isHost) {
                        Text(
                            text = "You are Host",
                            color = Terracotta,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = DmSansFontFamily
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Real Participants List (NO fake bots)
                if (participants.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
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
                                .background(SelectedBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = Terracotta,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "$currentUserName (You)",
                            color = Espresso,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = DmSansFontFamily,
                            modifier = Modifier.weight(1f)
                        )
                        if (isHost) {
                            StatusTag(text = "HOST", isLive = true)
                        }
                    }
                } else {
                    participants.forEach { player ->
                        val isCurrentClient = player.id == currentUserId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PaperWhite)
                                .border(1.dp, if (isCurrentClient) Terracotta else SandBorder, RoundedCornerShape(14.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isCurrentClient) SelectedBackground else TagBackground),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = player.name,
                                    tint = if (isCurrentClient) Terracotta else Espresso,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = if (isCurrentClient) "${player.name.removeSuffix(" (You)")} (You)" else player.name,
                                color = Espresso,
                                fontSize = 15.sp,
                                fontWeight = if (isCurrentClient) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = DmSansFontFamily,
                                modifier = Modifier.weight(1f)
                            )

                            if (player.isHost || player.id == roomState.hostId) {
                                StatusTag(text = "HOST", isLive = true)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Host Starting Authority vs Participant Waiting View
                if (isHost) {
                    PrimaryTerracottaButton(
                        text = "Start Quiz for Everyone",
                        onClick = {
                            arenaViewModel.startMatch()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "As the host, starting launches the quiz on all connected players' screens at the same time.",
                        color = MutedTaupe,
                        fontSize = 12.sp,
                        fontFamily = DmSansFontFamily
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(PaperWhite)
                            .border(1.dp, SandBorder, RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.HourglassEmpty,
                                contentDescription = null,
                                tint = Terracotta,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Waiting for host to start the quiz...",
                                color = Espresso,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = DmSansFontFamily
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "The quiz will start on your screen automatically once the host launches it.",
                            color = MutedTaupe,
                            fontSize = 12.sp,
                            fontFamily = DmSansFontFamily
                        )
                    }
                }
            }
        } else {
            // LIVE MULTIPLAYER MATCH GAMEPLAY VIEW
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp)
            ) {
                // Real-time Live Scoreboard
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LIVE SCOREBOARD",
                        color = Terracotta,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        fontFamily = DmSansFontFamily
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = Terracotta,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${timeRemaining}s",
                            color = Terracotta,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = DmSansFontFamily
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Real Connected Competitor Scores
                val sortedList = participants.sortedByDescending { it.score }
                if (sortedList.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sortedList.forEachIndexed { rankIndex, player ->
                            val isClient = player.id == currentUserId
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isClient) SelectedBackground else PaperWhite)
                                    .border(1.dp, if (isClient) Terracotta else SandBorder, RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "#${rankIndex + 1} ${player.name.removeSuffix(" (You)").split(" ")[0]}",
                                    color = Espresso,
                                    fontSize = 11.sp,
                                    fontWeight = if (isClient) FontWeight.Bold else FontWeight.Normal,
                                    fontFamily = DmSansFontFamily,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${player.score} pts",
                                    color = if (isClient) Terracotta else MutedTaupe,
                                    fontSize = 13.sp,
                                    fontFamily = DmSerifDisplayFontFamily
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Question Prompt (from actual quiz questions)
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

                // Answer Options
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
                        text = "Submit Answer",
                        onClick = {
                            if (selectedOptionIndex != null) {
                                isAnswerSubmitted = true
                                val isCorrect = selectedOptionIndex == currentQuestion.correctAnswerIndex
                                if (isCorrect) {
                                    arenaViewModel.submitAnswer(true, 20 - timeRemaining)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    PrimaryTerracottaButton(
                        text = if (currentQuestionIndex < totalQuestions - 1) "Next Question" else "Finish Match",
                        onClick = {
                            if (currentQuestionIndex < totalQuestions - 1) {
                                currentQuestionIndex++
                                selectedOptionIndex = null
                                isAnswerSubmitted = false
                            } else {
                                if (isHost) {
                                    arenaViewModel.finishMatch()
                                }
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
