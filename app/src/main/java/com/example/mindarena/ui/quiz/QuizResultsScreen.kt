package com.example.mindarena.ui.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindarena.ui.components.PrimaryTerracottaButton
import com.example.mindarena.ui.explore.QuizItemData
import com.example.mindarena.ui.theme.DmSansFontFamily
import com.example.mindarena.ui.theme.DmSerifDisplayFontFamily
import com.example.mindarena.ui.theme.Espresso
import com.example.mindarena.ui.theme.MutedTaupe
import com.example.mindarena.ui.theme.PaperWhite
import com.example.mindarena.ui.theme.SandBorder
import com.example.mindarena.ui.theme.SelectedBackground
import com.example.mindarena.ui.theme.Terracotta
import com.example.mindarena.ui.theme.WarmCream

@Composable
fun QuizResultsScreen(
    score: Int,
    totalQuestions: Int,
    quizItem: QuizItemData,
    onTryAgain: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val percentage = ((score.toFloat() / totalQuestions) * 100).toInt()
    val pointsEarned = score * 30
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Trophy Icon Circle
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(SelectedBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.EmojiEvents,
                contentDescription = "Trophy",
                tint = Terracotta,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Title
        Text(
            text = if (percentage >= 70) "Outstanding Performance!" else "Good Effort!",
            color = Espresso,
            fontSize = 26.sp,
            fontFamily = DmSerifDisplayFontFamily
        )

        Text(
            text = "You've completed '${quizItem.title}'",
            color = MutedTaupe,
            fontSize = 14.sp,
            fontFamily = DmSansFontFamily,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Score Card Summary
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(PaperWhite)
                .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$percentage%",
                color = Terracotta,
                fontSize = 48.sp,
                fontFamily = DmSerifDisplayFontFamily
            )

            Text(
                text = "$score out of $totalQuestions Correct",
                color = Espresso,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = DmSansFontFamily,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Breakdown Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                ResultMetricItem(label = "Points Earned", value = "+$pointsEarned")
                ResultMetricItem(label = "Subject", value = quizItem.subject)
                ResultMetricItem(label = "Streak Bonus", value = "+1 Day")
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Actions
        PrimaryTerracottaButton(
            text = "Back to Home",
            onClick = onBackToHome,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(onClick = onTryAgain) {
            Text(
                text = "Try Again",
                color = Terracotta,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = DmSansFontFamily
            )
        }
    }
}

@Composable
private fun ResultMetricItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = Espresso,
            fontSize = 16.sp,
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
