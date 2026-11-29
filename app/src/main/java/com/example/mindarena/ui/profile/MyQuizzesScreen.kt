package com.example.mindarena.ui.profile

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.mindarena.data.model.UserProfile
import com.example.mindarena.data.repository.AuthRepository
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

@Composable
fun MyQuizzesScreen(
    myQuizzes: List<QuizItemData>,
    currentUser: UserProfile = AuthRepository.DEFAULT_GUEST_PROFILE,
    onBackClick: () -> Unit,
    onCreateNewClick: () -> Unit,
    onQuizClick: (QuizItemData) -> Unit,
    onJoinLiveRoom: (String) -> Unit,
    onUpdateQuiz: (QuizItemData) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") } // "All", "Live", "Closed"
    var selectedQuizToManage by remember { mutableStateOf<QuizItemData?>(null) }

    // Host Management Modal
    selectedQuizToManage?.let { quiz ->
        HostQuizManageDialog(
            quiz = quiz,
            currentUser = currentUser,
            onDismiss = { selectedQuizToManage = null },
            onSaveQuizUpdates = { updated ->
                onUpdateQuiz(updated)
                selectedQuizToManage = updated
            },
            onEnterLiveRoom = { code ->
                onJoinLiveRoom(code)
                selectedQuizToManage = null
            }
        )
    }

    val filteredQuizzes = remember(myQuizzes, searchQuery, selectedFilter) {
        myQuizzes.filter { quiz ->
            val matchesSearch = searchQuery.isBlank() ||
                quiz.title.contains(searchQuery, ignoreCase = true) ||
                quiz.subject.contains(searchQuery, ignoreCase = true) ||
                (quiz.roomCode != null && quiz.roomCode.contains(searchQuery.trim(), ignoreCase = true))

            val matchesFilter = when (selectedFilter) {
                "Live" -> quiz.isLive
                "Closed" -> !quiz.isLive
                else -> true
            }

            matchesSearch && matchesFilter
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        // Top App Bar with safe insets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PaperWhite)
                        .border(1.dp, SandBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = Espresso,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "My Quizzes",
                        color = Espresso,
                        fontSize = 22.sp,
                        fontFamily = DmSerifDisplayFontFamily
                    )
                    Text(
                        text = "${myQuizzes.size} Challenges Created",
                        color = MutedTaupe,
                        fontSize = 12.sp,
                        fontFamily = DmSansFontFamily
                    )
                }
            }

            // Create New Quiz Button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Terracotta)
                    .clickable { onCreateNewClick() }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    tint = PaperWhite,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "New",
                    color = PaperWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar & Filter Chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            // Search Input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PaperWhite)
                    .border(1.dp, SandBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = MutedTaupe,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search by title, subject, or room ID...",
                            color = MutedTaupe,
                            fontSize = 13.sp,
                            fontFamily = DmSansFontFamily
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        cursorBrush = SolidColor(Espresso),
                        textStyle = TextStyle(
                            color = Espresso,
                            fontSize = 13.sp,
                            fontFamily = DmSansFontFamily
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips (All, Live, Closed)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Live", "Closed").forEach { filter ->
                    val isSelected = selectedFilter == filter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) Terracotta else PaperWhite)
                            .border(1.dp, if (isSelected) Terracotta else SandBorder, RoundedCornerShape(20.dp))
                            .clickable { selectedFilter = filter }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = filter,
                            color = if (isSelected) PaperWhite else Espresso,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontFamily = DmSansFontFamily
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quiz Items List
        if (filteredQuizzes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (searchQuery.isNotBlank()) "No Matching Quizzes Found" else "No Quizzes Yet",
                        color = Espresso,
                        fontSize = 18.sp,
                        fontFamily = DmSerifDisplayFontFamily
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (searchQuery.isNotBlank()) "Try searching with another keyword or room code." else "Create and publish your first challenge to get a shareable room code!",
                        color = MutedTaupe,
                        fontSize = 13.sp,
                        fontFamily = DmSansFontFamily
                    )
                    if (searchQuery.isBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        PrimaryTerracottaButton(
                            text = "Create Challenge Now",
                            onClick = onCreateNewClick,
                            fullWidth = false
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredQuizzes) { quiz ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(PaperWhite)
                            .border(1.dp, SandBorder, RoundedCornerShape(16.dp))
                            .clickable { selectedQuizToManage = quiz }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = quiz.subject.uppercase(),
                                color = MutedTaupe,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = DmSansFontFamily
                            )

                            if (quiz.isLive && quiz.roomCode != null) {
                                StatusTag(text = "LIVE: ${quiz.roomCode}", isLive = true)
                            } else {
                                StatusTag(text = "CLOSED", isLive = false)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = quiz.title,
                            color = Espresso,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = DmSansFontFamily
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${quiz.questionCount} Questions  •  ${quiz.durationMinutes} min",
                                color = MutedTaupe,
                                fontSize = 12.sp,
                                fontFamily = DmSansFontFamily
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Manage Button
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SelectedBackground)
                                        .clickable { selectedQuizToManage = quiz }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.Tune,
                                            contentDescription = "Manage",
                                            tint = Terracotta,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Manage",
                                            color = Terracotta,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = DmSansFontFamily
                                        )
                                    }
                                }

                                if (quiz.isLive && quiz.roomCode != null) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Terracotta)
                                            .clickable { onJoinLiveRoom(quiz.roomCode) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Outlined.Sensors,
                                                contentDescription = null,
                                                tint = PaperWhite,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Host",
                                                color = PaperWhite,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = DmSansFontFamily
                                            )
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SelectedBackground)
                                            .clickable {
                                                val code = quiz.roomCode ?: ("SPEED-" + (100..999).random())
                                                val reopened = quiz.copy(isLive = true, roomCode = code)
                                                onUpdateQuiz(reopened)
                                                onJoinLiveRoom(code)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Outlined.RestartAlt,
                                                contentDescription = "Reopen",
                                                tint = Terracotta,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Reopen",
                                                color = Terracotta,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = DmSansFontFamily
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(TagBackground)
                                        .clickable { onQuizClick(quiz) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.PlayArrow,
                                            contentDescription = "Play",
                                            tint = Espresso,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Play",
                                            color = Espresso,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = DmSansFontFamily
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}
