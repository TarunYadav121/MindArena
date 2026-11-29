package com.example.mindarena.ui.create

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.mindarena.data.model.Question
import com.example.mindarena.ui.components.DifficultyLevel
import com.example.mindarena.ui.components.MindArenaHeader
import com.example.mindarena.ui.components.PrimaryTerracottaButton
import com.example.mindarena.ui.explore.BrowseSubjectsRow
import com.example.mindarena.ui.theme.DmSansFontFamily
import com.example.mindarena.ui.theme.DmSerifDisplayFontFamily
import com.example.mindarena.ui.theme.Espresso
import com.example.mindarena.ui.theme.MutedTaupe
import com.example.mindarena.ui.theme.PaperWhite
import com.example.mindarena.ui.theme.SandBorder
import com.example.mindarena.ui.theme.TagBackground
import com.example.mindarena.ui.theme.Terracotta
import com.example.mindarena.ui.theme.WarmCream

data class QuestionDraft(
    val questionText: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val correctAnswerIndex: Int = 0
)

@Composable
fun CreateScreen(
    userInitials: String? = null,
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onChallengePublished: (
        title: String,
        subject: String,
        difficulty: DifficultyLevel,
        durationMinutes: Int,
        questions: List<Question>
    ) -> Unit = { _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var quizTitle by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf<String?>("Science") }
    var selectedDifficulty by remember { mutableStateOf(DifficultyLevel.MEDIUM) }
    var selectedDuration by remember { mutableStateOf("10 min") }
    val questions = remember { mutableStateListOf(QuestionDraft()) }
    val scrollState = rememberScrollState()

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

        // Scrollable Form Container
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(bottom = 100.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Screen Heading
            Text(
                text = "Create Challenge",
                color = Espresso,
                fontSize = 32.sp,
                fontFamily = DmSerifDisplayFontFamily
            )

            Text(
                text = "Build a custom quiz for solo practice or live rooms.",
                color = MutedTaupe,
                fontSize = 14.sp,
                fontFamily = DmSansFontFamily,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 1. Quiz Details Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PaperWhite)
                    .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
                    .padding(18.dp)
            ) {
                Text(
                    text = "Quiz Details",
                    color = Espresso,
                    fontSize = 18.sp,
                    fontFamily = DmSerifDisplayFontFamily
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Quiz Title Field
                Text(
                    text = "Quiz Title",
                    color = Espresso,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(TagBackground)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = quizTitle,
                        onValueChange = { quizTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        cursorBrush = SolidColor(Espresso),
                        textStyle = TextStyle(
                            color = Espresso,
                            fontSize = 14.sp,
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        decorationBox = { innerTextField ->
                            if (quizTitle.isEmpty()) {
                                Text(
                                    text = "e.g., Quantum Physics Essentials",
                                    color = MutedTaupe,
                                    fontSize = 14.sp,
                                    fontFamily = DmSansFontFamily
                                )
                            }
                            innerTextField()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Select Subject Section
                Text(
                    text = "Select Subject",
                    color = Espresso,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )

                Spacer(modifier = Modifier.height(8.dp))

                BrowseSubjectsRow(
                    selectedSubject = selectedSubject,
                    onSubjectSelect = { selectedSubject = it }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Difficulty Selector
                Text(
                    text = "Difficulty Level",
                    color = Espresso,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DifficultyLevel.entries.forEach { level ->
                        val isSelected = selectedDifficulty == level
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) level.bgColor else TagBackground)
                                .clickable { selectedDifficulty = level }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = level.label,
                                color = if (isSelected) level.textColor else Espresso,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = DmSansFontFamily
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Duration Selector
                Text(
                    text = "Time Limit",
                    color = Espresso,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("5 min", "10 min", "15 min", "Untimed").forEach { time ->
                        val isSelected = selectedDuration == time
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Terracotta else TagBackground)
                                .clickable { selectedDuration = time }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = time,
                                color = if (isSelected) PaperWhite else Espresso,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = DmSansFontFamily
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Question Builder Section
            Text(
                text = "Questions (${questions.size})",
                color = Espresso,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = DmSansFontFamily
            )

            Spacer(modifier = Modifier.height(12.dp))

            questions.forEachIndexed { index, question ->
                QuestionBuilderCard(
                    questionNumber = index + 1,
                    question = question,
                    onUpdateQuestion = { updated -> questions[index] = updated }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Add Question Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PaperWhite)
                    .border(1.dp, SandBorder, RoundedCornerShape(14.dp))
                    .clickable { questions.add(QuestionDraft()) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add",
                        tint = Terracotta,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add Another Question",
                        color = Terracotta,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSansFontFamily
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Publish Action
            PrimaryTerracottaButton(
                text = "Publish Challenge",
                onClick = {
                    val durationInt = selectedDuration.filter { it.isDigit() }.toIntOrNull() ?: 10
                    val questionList = questions.mapIndexed { idx, draft ->
                        Question(
                            prompt = draft.questionText.ifBlank { "Question ${idx + 1}" },
                            options = draft.options.mapIndexed { oIdx, opt ->
                                opt.ifBlank { "Option ${listOf("A", "B", "C", "D").getOrElse(oIdx) { "" }}" }
                            },
                            correctAnswerIndex = draft.correctAnswerIndex
                        )
                    }
                    onChallengePublished(
                        quizTitle.ifBlank { "Community Challenge" },
                        selectedSubject ?: "General Knowledge",
                        selectedDifficulty,
                        durationInt,
                        questionList
                    )
                }
            )
        }
    }
}

@Composable
private fun QuestionBuilderCard(
    questionNumber: Int,
    question: QuestionDraft,
    onUpdateQuestion: (QuestionDraft) -> Unit
) {
    var qText by remember { mutableStateOf(question.questionText) }
    val options = remember { mutableStateListOf(*question.options.toTypedArray()) }
    var correctIndex by remember { mutableIntStateOf(question.correctAnswerIndex) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PaperWhite)
            .border(1.dp, SandBorder, RoundedCornerShape(18.dp))
            .padding(18.dp)
    ) {
        Text(
            text = "Question $questionNumber",
            color = Espresso,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = DmSansFontFamily
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Question Input Field
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(TagBackground)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = qText,
                onValueChange = {
                    qText = it
                    onUpdateQuestion(question.copy(questionText = it, options = options.toList(), correctAnswerIndex = correctIndex))
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                cursorBrush = SolidColor(Espresso),
                textStyle = TextStyle(
                    color = Espresso,
                    fontSize = 14.sp,
                    fontFamily = DmSansFontFamily
                ),
                decorationBox = { innerTextField ->
                    if (qText.isEmpty()) {
                        Text(
                            text = "Enter question prompt...",
                            color = MutedTaupe,
                            fontSize = 14.sp,
                            fontFamily = DmSansFontFamily
                        )
                    }
                    innerTextField()
                }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Options (select correct answer)",
            color = MutedTaupe,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = DmSansFontFamily
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 4 Options (A, B, C, D)
        options.forEachIndexed { optIndex, optValue ->
            val isCorrect = optIndex == correctIndex
            val optionLabel = listOf("A", "B", "C", "D").getOrElse(optIndex) { "" }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Correct Answer Toggle Icon
                Icon(
                    imageVector = if (isCorrect) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = "Select Correct",
                    tint = if (isCorrect) Terracotta else MutedTaupe,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable {
                            correctIndex = optIndex
                            onUpdateQuestion(question.copy(questionText = qText, options = options.toList(), correctAnswerIndex = optIndex))
                        }
                )

                Spacer(modifier = Modifier.width(10.dp))

                // Option Input Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isCorrect) WarmCream else TagBackground)
                        .border(1.dp, if (isCorrect) Terracotta else SandBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = optValue,
                        onValueChange = { newTxt ->
                            options[optIndex] = newTxt
                            onUpdateQuestion(question.copy(questionText = qText, options = options.toList(), correctAnswerIndex = correctIndex))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        cursorBrush = SolidColor(Espresso),
                        textStyle = TextStyle(
                            color = Espresso,
                            fontSize = 13.sp,
                            fontFamily = DmSansFontFamily
                        ),
                        decorationBox = { innerTextField ->
                            if (optValue.isEmpty()) {
                                Text(
                                    text = "Option $optionLabel",
                                    color = MutedTaupe,
                                    fontSize = 13.sp,
                                    fontFamily = DmSansFontFamily
                                )
                            }
                            innerTextField()
                        }
                    )
                }
            }
        }
    }
}
