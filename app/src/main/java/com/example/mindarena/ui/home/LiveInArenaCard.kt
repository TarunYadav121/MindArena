package com.example.mindarena.ui.home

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material3.Icon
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
import com.example.mindarena.ui.components.PrimaryTerracottaButton
import com.example.mindarena.ui.components.StatusTag
import com.example.mindarena.ui.explore.QuizItemData
import com.example.mindarena.ui.theme.DmSansFontFamily
import com.example.mindarena.ui.theme.Espresso
import com.example.mindarena.ui.theme.MutedTaupe
import com.example.mindarena.ui.theme.PaperWhite
import com.example.mindarena.ui.theme.SandBorder
import com.example.mindarena.ui.theme.SelectedBackground
import com.example.mindarena.ui.theme.TagBackground
import com.example.mindarena.ui.theme.Terracotta
import com.example.mindarena.ui.theme.WarmCream

@Composable
fun LiveInArenaSection(
    liveQuiz: QuizItemData? = null,
    onJoinRoom: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeRoomCode = liveQuiz?.roomCode ?: "SPEED-402"
    val arenaTitle = liveQuiz?.title ?: "Live Speed Arena Lobby"
    var roomCodeInput by remember { mutableStateOf("") }
    var isEnteringCode by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Section Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Terracotta)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Live in the Arena",
                    color = Espresso,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )
            }

            StatusTag(text = if (liveQuiz != null) "CODE: $activeRoomCode" else "MULTIPLAYER", isLive = true)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // White Card Surface
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(PaperWhite)
                .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusTag(text = "LIVE MATCH")

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = if (liveQuiz != null) "• Hosted room ready" else "• Real-time competition",
                        color = MutedTaupe,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = DmSansFontFamily
                    )
                }

                Text(
                    text = if (isEnteringCode) "Quick Join" else "Enter Code",
                    color = Terracotta,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily,
                    modifier = Modifier.clickable { isEnteringCode = !isEnteringCode }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!isEnteringCode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = arenaTitle,
                        color = Espresso,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSansFontFamily,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    PrimaryTerracottaButton(
                        text = "Join Room",
                        onClick = { onJoinRoom(activeRoomCode) },
                        fullWidth = false,
                        useChevron = true
                    )
                }
            } else {
                // Room Code Direct Input Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(TagBackground)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (roomCodeInput.isEmpty()) {
                            Text(
                                text = "e.g. SPEED-402",
                                color = MutedTaupe,
                                fontSize = 13.sp,
                                fontFamily = DmSansFontFamily
                            )
                        }
                        BasicTextField(
                            value = roomCodeInput,
                            onValueChange = { roomCodeInput = it.uppercase().trim() },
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

                    Spacer(modifier = Modifier.width(10.dp))

                    PrimaryTerracottaButton(
                        text = "Join",
                        onClick = {
                            val code = roomCodeInput.ifBlank { activeRoomCode }
                            onJoinRoom(code)
                        },
                        fullWidth = false
                    )
                }
            }
        }
    }
}
