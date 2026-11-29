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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindarena.data.model.UserProfile
import com.example.mindarena.data.repository.AuthRepository
import com.example.mindarena.ui.components.MindArenaHeader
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
fun ProfileScreen(
    modifier: Modifier = Modifier,
    userProfile: UserProfile = AuthRepository.DEFAULT_GUEST_PROFILE,
    myQuizzes: List<QuizItemData> = emptyList(),
    onNotificationClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onSignInClick: () -> Unit = {},
    onSignOutClick: () -> Unit = {},
    onNavigateToMyQuizzes: () -> Unit = {},
    onCreateQuizClick: () -> Unit = {}
) {
    val liveCount = myQuizzes.count { it.isLive }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        // Shared Header with safe insets
        MindArenaHeader(
            userInitials = userProfile.initials,
            onNotificationClick = onNotificationClick,
            onProfileClick = {}
        )

        // Profile Content Container
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(bottom = 100.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // 1. Profile Banner Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PaperWhite)
                    .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // User Avatar Circle with Initials
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(SelectedBackground)
                        .border(1.dp, Terracotta, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userProfile.initials,
                        color = Terracotta,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSansFontFamily
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // User Name & Email
                Text(
                    text = userProfile.displayName.ifBlank { "Learner" },
                    color = Espresso,
                    fontSize = 24.sp,
                    fontFamily = DmSerifDisplayFontFamily
                )

                if (userProfile.email.isNotBlank()) {
                    Text(
                        text = userProfile.email,
                        color = MutedTaupe,
                        fontSize = 13.sp,
                        fontFamily = DmSansFontFamily,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stats Summary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ProfileStatItem("Quizzes Created", "${myQuizzes.size}")
                    ProfileStatItem("Score Points", "${userProfile.totalPoints}")
                    ProfileStatItem("Player Level", "Lv. ${userProfile.level}")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. "My Quizzes" Dedicated Access Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PaperWhite)
                    .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
            ) {
                // Main Button: My Quizzes
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToMyQuizzes() }
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SelectedBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CollectionsBookmark,
                            contentDescription = "My Quizzes",
                            tint = Terracotta,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "My Quizzes",
                                color = Espresso,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = DmSansFontFamily
                            )
                            if (liveCount > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusTag(text = "$liveCount LIVE", isLive = true)
                            }
                        }
                        Text(
                            text = "${myQuizzes.size} Challenges • Tap to view, manage, and host",
                            color = MutedTaupe,
                            fontSize = 12.sp,
                            fontFamily = DmSansFontFamily
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = "Open",
                        tint = Terracotta,
                        modifier = Modifier.size(22.dp)
                    )
                }

                HorizontalDivider(color = SandBorder, thickness = 1.dp, modifier = Modifier.padding(horizontal = 18.dp))

                // Create New Challenge Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCreateQuizClick() }
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(TagBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Create",
                            tint = Terracotta,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Text(
                        text = "Create New Quiz Challenge",
                        color = Espresso,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = DmSansFontFamily,
                        modifier = Modifier.weight(1f)
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MutedTaupe,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Essential Account & Settings Options
            Text(
                text = "Account",
                color = Espresso,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = DmSansFontFamily
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PaperWhite)
                    .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
            ) {
                ProfileOptionRow(
                    title = if (userProfile.uid.isBlank()) "Sign In / Register Account" else "Sign Out (${userProfile.email.ifBlank { userProfile.displayName }})",
                    icon = if (userProfile.uid.isBlank()) Icons.Outlined.Person else Icons.AutoMirrored.Outlined.Logout,
                    onClick = if (userProfile.uid.isBlank()) onSignInClick else onSignOutClick,
                    showDivider = true
                )

                ProfileOptionRow(
                    title = "App Info • MindArena v1.0",
                    icon = Icons.AutoMirrored.Outlined.HelpOutline,
                    onClick = onSettingsClick,
                    showDivider = false
                )
            }
        }
    }
}

@Composable
private fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = Espresso,
            fontSize = 20.sp,
            fontFamily = DmSerifDisplayFontFamily
        )
        Text(
            text = label,
            color = MutedTaupe,
            fontSize = 12.sp,
            fontFamily = DmSansFontFamily
        )
    }
}

@Composable
private fun ProfileOptionRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(TagBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Terracotta,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = title,
                color = Espresso,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = DmSansFontFamily,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MutedTaupe,
                modifier = Modifier.size(18.dp)
            )
        }

        if (showDivider) {
            HorizontalDivider(
                color = SandBorder,
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }
    }
}
