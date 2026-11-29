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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Star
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
    onNotificationClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onSignInClick: () -> Unit = {},
    onSignOutClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        // Shared Header
        MindArenaHeader(
            onNotificationClick = onNotificationClick,
            onProfileClick = {}
        )

        // Scrollable Profile Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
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
                        .background(SelectedBackground),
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

                // User Name & Rank Title
                Text(
                    text = userProfile.displayName,
                    color = Espresso,
                    fontSize = 24.sp,
                    fontFamily = DmSerifDisplayFontFamily
                )

                Text(
                    text = "Level ${userProfile.level}  •  Arena Scholar",
                    color = Terracotta,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Stats Summary Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ProfileStatItem("Quizzes", "${userProfile.completedQuizzesCount}")
                    ProfileStatItem("Global Rank", "#${userProfile.globalRank}")
                    ProfileStatItem("Win Rate", "${userProfile.accuracyPercentage}%")
                    ProfileStatItem("Streak", "${userProfile.currentStreakDays} Days")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Achievements Section
            Text(
                text = "Achievements",
                color = Espresso,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = DmSansFontFamily
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AchievementBadgeItem(
                    title = "Trivia Titan",
                    subtitle = "100 Wins",
                    icon = Icons.Outlined.EmojiEvents,
                    modifier = Modifier.weight(1f)
                )

                AchievementBadgeItem(
                    title = "Streak Legend",
                    subtitle = "7 Days Active",
                    icon = Icons.Outlined.LocalFireDepartment,
                    modifier = Modifier.weight(1f)
                )

                AchievementBadgeItem(
                    title = "Science Pro",
                    subtitle = "Top Scholar",
                    icon = Icons.Outlined.Star,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Settings & Preferences List
            Text(
                text = "Account Settings",
                color = Espresso,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = DmSansFontFamily
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PaperWhite)
                    .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
            ) {
                ProfileOptionRow(
                    title = "Notifications & Reminders",
                    icon = Icons.Outlined.Notifications,
                    onClick = {}
                )

                ProfileOptionRow(
                    title = "App Preferences & Theme",
                    icon = Icons.Outlined.Settings,
                    onClick = onSettingsClick
                )

                ProfileOptionRow(
                    title = "Privacy & Security",
                    icon = Icons.Outlined.Shield,
                    onClick = {}
                )

                ProfileOptionRow(
                    title = "Help & Support",
                    icon = Icons.AutoMirrored.Outlined.HelpOutline,
                    onClick = {},
                    showDivider = true
                )

                ProfileOptionRow(
                    title = if (userProfile.uid.startsWith("guest")) "Sign In / Register Account" else "Sign Out (${userProfile.email})",
                    icon = if (userProfile.uid.startsWith("guest")) Icons.Outlined.Person else Icons.AutoMirrored.Outlined.Logout,
                    onClick = if (userProfile.uid.startsWith("guest")) onSignInClick else onSignOutClick,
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
            fontSize = 18.sp,
            fontFamily = DmSerifDisplayFontFamily
        )
        Text(
            text = label,
            color = MutedTaupe,
            fontSize = 11.sp,
            fontFamily = DmSansFontFamily
        )
    }
}

@Composable
private fun AchievementBadgeItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(PaperWhite)
            .border(1.dp, SandBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SelectedBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Terracotta,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            color = Espresso,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = DmSansFontFamily
        )

        Text(
            text = subtitle,
            color = MutedTaupe,
            fontSize = 10.sp,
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
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TagBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Espresso,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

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
                modifier = Modifier.size(20.dp)
            )
        }

        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(SandBorder.copy(alpha = 0.6f))
            )
        }
    }
}
