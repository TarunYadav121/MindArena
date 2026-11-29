package com.example.mindarena.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindarena.data.model.ArenaParticipant
import com.example.mindarena.data.model.UserProfile
import com.example.mindarena.data.repository.ArenaRepository
import com.example.mindarena.ui.components.DifficultyBadge
import com.example.mindarena.ui.components.PrimaryTerracottaButton
import com.example.mindarena.ui.components.StatusTag
import com.example.mindarena.ui.explore.QuizItemData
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HostQuizManageDialog(
    quiz: QuizItemData,
    currentUser: UserProfile,
    onDismiss: () -> Unit,
    onSaveQuizUpdates: (updatedQuiz: QuizItemData) -> Unit,
    onEnterLiveRoom: (roomCode: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()
    var copiedCode by remember { mutableStateOf(false) }

    var selectedDuration by remember { mutableIntStateOf(quiz.durationMinutes) }
    var currentQuestions by remember { mutableStateOf(quiz.questions) }

    // Observe live room state if quiz has roomCode
    val arenaRepo = remember { ArenaRepository.getInstance() }
    val roomCode = quiz.roomCode ?: "SPEED-402"
    val userParticipant = remember(currentUser) {
        ArenaParticipant(
            id = currentUser.uid.ifBlank { "host" },
            name = "${currentUser.displayName} (Host)",
            isHost = true,
            isUser = true
        )
    }

    val liveRoomFlow = remember(roomCode) {
        arenaRepo.observeRoom(roomCode, userParticipant, quiz)
    }
    val liveRoom by liveRoomFlow.collectAsState(initial = null)
    val joinedPlayers = liveRoom?.participants ?: emptyList()
    val isClosed = !quiz.isLive || liveRoom?.status == "FINISHED"

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(WarmCream)
                .border(1.dp, SandBorder, RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            // Header with Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Host Management",
                            color = Terracotta,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            fontFamily = DmSansFontFamily
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusTag(
                            text = if (isClosed) "CLOSED QUIZ" else "LIVE",
                            isLive = !isClosed
                        )
                    }
                    Text(
                        text = quiz.title,
                        color = Espresso,
                        fontSize = 20.sp,
                        fontFamily = DmSerifDisplayFontFamily,
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PaperWhite)
                        .border(1.dp, SandBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = Espresso,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Room ID Pill & Copy
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PaperWhite)
                    .border(1.dp, SandBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ROOM ID",
                        color = MutedTaupe,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSansFontFamily
                    )
                    Text(
                        text = roomCode,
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
                            coroutineScope.launch {
                                clipboard.setClipEntry(null)
                            }
                            copiedCode = true
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy",
                        tint = Terracotta,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (copiedCode) "Copied!" else "Copy Code",
                        color = Terracotta,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSansFontFamily
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. MODIFY TIME / DURATION
            Text(
                text = "QUIZ DURATION",
                color = Espresso,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = DmSansFontFamily
            )

            Spacer(modifier = Modifier.height(6.dp))

            val durationOptions = listOf(5, 10, 15, 20, 30)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                durationOptions.forEach { mins ->
                    val isSelected = selectedDuration == mins
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Terracotta else PaperWhite)
                            .border(1.dp, if (isSelected) Terracotta else SandBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                selectedDuration = mins
                                coroutineScope.launch {
                                    arenaRepo.updateRoomDuration(roomCode, mins)
                                    onSaveQuizUpdates(quiz.copy(durationMinutes = mins))
                                }
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${mins}m",
                            color = if (isSelected) PaperWhite else Espresso,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = DmSansFontFamily
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. PEOPLE WHO JOINED THIS QUIZ (or currently joined)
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
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isClosed) "People who joined this quiz (${joinedPlayers.size})" else "Players currently joined (${joinedPlayers.size})",
                        color = Espresso,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSansFontFamily
                    )
                }
                StatusTag(
                    text = if (isClosed) "CLOSED" else if (joinedPlayers.isNotEmpty()) "ONLINE" else "WAITING",
                    isLive = !isClosed && joinedPlayers.isNotEmpty()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PaperWhite)
                    .border(1.dp, SandBorder, RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                if (joinedPlayers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isClosed) "No player history recorded for this quiz." else "No players joined yet. Share room code to invite!",
                            color = MutedTaupe,
                            fontSize = 11.sp,
                            fontFamily = DmSansFontFamily
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(joinedPlayers) { player ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(TagBackground),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = null,
                                        tint = Terracotta,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = player.name,
                                    color = Espresso,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = DmSansFontFamily,
                                    modifier = Modifier.weight(1f)
                                )
                                if (player.isHost) {
                                    StatusTag(text = "HOST", isLive = true)
                                } else if (player.score > 0) {
                                    Text(
                                        text = "${player.score} pts",
                                        color = Terracotta,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = DmSansFontFamily
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. QUESTIONS COUNT & QUICK SUMMARY
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${currentQuestions.size} Questions Configured",
                    color = Espresso,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )
                DifficultyBadge(difficulty = quiz.difficulty)
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 4. HOST ACTIONS: Reopen vs Enter Live Room
            if (isClosed) {
                PrimaryTerracottaButton(
                    text = "Reopen Quiz & Host Again",
                    onClick = {
                        coroutineScope.launch {
                            arenaRepo.reopenRoom(roomCode)
                            val reopenedQuiz = quiz.copy(isLive = true)
                            onSaveQuizUpdates(reopenedQuiz)
                            onEnterLiveRoom(roomCode)
                            onDismiss()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                PrimaryTerracottaButton(
                    text = "Enter Live Room & Host Match",
                    onClick = {
                        onEnterLiveRoom(roomCode)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
