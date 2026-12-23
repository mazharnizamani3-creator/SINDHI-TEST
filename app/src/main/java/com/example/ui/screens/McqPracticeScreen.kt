package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.QuestionEntity
import com.example.ui.ActiveQuizState
import com.example.ui.AiExplanationUiState
import com.example.ui.AppText
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.DarkExplanationBorder
import com.example.ui.theme.DarkExplanationSurface
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExplanationBorder
import com.example.ui.theme.ExplanationTextDark
import com.example.ui.theme.ExplanationYellow
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedContainer

@Composable
fun McqPracticeScreen(
    language: AppLanguage,
    darkTheme: Boolean,
    quizState: ActiveQuizState,
    aiExplanationState: AiExplanationUiState,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onToggleBookmark: () -> Unit,
    onExplainWithAi: (QuestionEntity, Int?) -> Unit,
    onOpenSettings: () -> Unit,
    onExitConfirmed: () -> Unit
) {
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler {
        showExitDialog = true
    }

    val headerTitle = quizState.config?.let {
        if (language == AppLanguage.SINDHI) it.titleSd else it.titleEn
    } ?: AppText.mcqsPracticeTitle(language)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("mcq_practice_screen")
    ) {
        EmeraldHeaderBar(
            title = headerTitle,
            onBackClick = { showExitDialog = true }
        )

        if (quizState.isLoading || quizState.currentQuestion == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            val question = quizState.currentQuestion!!
            val total = quizState.questions.size
            val qNumber = quizState.currentIndex + 1
            val progress = qNumber.toFloat() / total.toFloat()
            val selectedIndex = quizState.selectedAnswers[question.id]
            val answered = selectedIndex != null
            val letters = listOf("A", "B", "C", "D")

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Progress & Timer Row (matching screenshot: Q. 1 / 50  [bar]  00:19:42)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Q. $qNumber / $total",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        color = EmeraldBright,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = "Timer",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = formatTimer(quizState.remainingSeconds),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (quizState.remainingSeconds < 60) {
                                    WrongRed
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                }
                            )
                        )
                    }
                }

                // Question Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (question.isPastPaper && question.pastPaperYear != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.padding(bottom = 10.dp)
                            ) {
                                Text(
                                    text = "Past Paper ${question.pastPaperYear}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = question.questionText(language),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 32.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Options A, B, C, D
                val options = question.options(language)
                options.forEachIndexed { idx, optionText ->
                    val isCorrectOption = idx == question.correctIndex
                    val isSelected = selectedIndex == idx

                    val borderColor = when {
                        !answered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)
                        isCorrectOption -> EmeraldBright
                        isSelected && !isCorrectOption -> WrongRed
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    }

                    val bgColor = when {
                        !answered -> MaterialTheme.colorScheme.surface
                        isCorrectOption -> if (darkTheme) EmeraldPrimary.copy(alpha = 0.35f) else EmeraldLightContainer.copy(alpha = 0.55f)
                        isSelected && !isCorrectOption -> if (darkTheme) WrongRed.copy(alpha = 0.25f) else WrongRedContainer
                        else -> MaterialTheme.colorScheme.surface
                    }

                    val badgeBg = when {
                        answered && isCorrectOption -> EmeraldBright
                        answered && isSelected && !isCorrectOption -> WrongRed
                        isSelected -> EmeraldPrimary
                        else -> Color(0xFF1F2B24)
                    }

                    Surface(
                        onClick = { onSelectOption(idx) },
                        shape = RoundedCornerShape(26.dp),
                        color = bgColor,
                        border = BorderStroke(
                            width = if (answered && (isCorrectOption || isSelected)) 2.dp else 1.2.dp,
                            color = borderColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("option_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(badgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    answered && isCorrectOption -> Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Correct",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    answered && isSelected && !isCorrectOption -> Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Incorrect",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    else -> Text(
                                        text = letters.getOrElse(idx) { "" },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (answered && (isCorrectOption || isSelected)) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Medium
                                    }
                                ),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.width(34.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Action Row: Bookmark button + Next Question pill button (matching screenshot)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleBookmark,
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(
                            1.3.dp,
                            if (question.isBookmarked) EmeraldBright else MaterialTheme.colorScheme.outline
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = if (question.isBookmarked) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(0.95f)
                            .height(52.dp)
                            .testTag("bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (question.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark question",
                            tint = if (question.isBookmarked) EmeraldPrimary else Color(0xFF1976D2),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (question.isBookmarked) AppText.bookmarked(language) else AppText.bookmark(language),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = onNextQuestion,
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.15f)
                            .height(52.dp)
                            .testTag("next_question_button")
                    ) {
                        Text(
                            text = if (qNumber == total) AppText.finishQuiz(language) else AppText.nextQuestion(language),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontSize = 15.sp
                            ),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Warm yellow Explanation card revealed after answering (matching screenshot!)
                AnimatedVisibility(
                    visible = answered,
                    enter = fadeIn() + expandVertically()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (darkTheme) DarkExplanationSurface else ExplanationYellow,
                            border = BorderStroke(
                                1.2.dp,
                                if (darkTheme) DarkExplanationBorder else ExplanationBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("explanation_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = "Explanation",
                                    tint = GoldDeep,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = question.explanationText(language),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (darkTheme) Color(0xFFFFE590) else ExplanationTextDark,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 22.sp
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // "AI کان وڌيڪ سمجھو" (Explain with AI) Button directly below yellow explanation box
                        val aiText = aiExplanationState.explanations[question.id]
                        val isAiLoading = aiExplanationState.loadingQuestionId == question.id
                        val aiError = aiExplanationState.errors[question.id]

                        if (aiText == null) {
                            Surface(
                                onClick = { if (!isAiLoading) onExplainWithAi(question, selectedIndex) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (darkTheme) EmeraldDark else EmeraldPrimary,
                                border = BorderStroke(1.3.dp, GoldAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("explain_with_ai_button")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (isAiLoading) {
                                        CircularProgressIndicator(
                                            color = GoldAccent,
                                            strokeWidth = 2.4.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = AppText.explainingWithAi(language),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = AppText.explainWithAi(language),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        if (aiError != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                border = BorderStroke(1.dp, WrongRed.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(
                                            imageVector = Icons.Filled.ErrorOutline,
                                            contentDescription = null,
                                            tint = WrongRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = aiError,
                                            style = MaterialTheme.typography.bodyMedium.copy(color = WrongRed)
                                        )
                                    }
                                    if (aiError.contains("Settings", ignoreCase = true) || aiError.contains("سيٽنگز")) {
                                        TextButton(
                                            onClick = onOpenSettings,
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Text(AppText.openSettingsAction(language))
                                        }
                                    }
                                }
                            }
                        }

                        if (aiText != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.4.dp, GoldAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_explanation_card")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = GoldDeep,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = AppText.aiTutorTitle(language),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = aiText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 23.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(if (language == AppLanguage.SINDHI) "ٽيسٽ بند ڪريو؟" else "Exit Practice?")
            },
            text = {
                Text(
                    if (language == AppLanguage.SINDHI) {
                        "ڇا توهان واقعي هي ٽيسٽ ڇڏي واپس وڃڻ چاهيو ٿا؟"
                    } else {
                        "Are you sure you want to leave this test session?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onExitConfirmed()
                    }
                ) {
                    Text(if (language == AppLanguage.SINDHI) "ها، واپس وڃو" else "Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(if (language == AppLanguage.SINDHI) "جاري رکو" else "Continue")
                }
            }
        )
    }
}

private fun formatTimer(seconds: Int): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        "%02d:%02d:%02d".format(hrs, mins, secs)
    } else {
        "00:%02d:%02d".format(mins, secs)
    }
}
