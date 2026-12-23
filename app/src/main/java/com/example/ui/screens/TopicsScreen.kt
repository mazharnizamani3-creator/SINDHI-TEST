package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.SubjectId
import com.example.ui.AppText
import com.example.ui.components.AiTutorFab
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.AccentComputer
import com.example.ui.theme.AccentGK
import com.example.ui.theme.AccentIslamiat
import com.example.ui.theme.AccentMath
import com.example.ui.theme.AccentScience
import com.example.ui.theme.AccentSindhi
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright

@Composable
fun TopicsScreen(
    language: AppLanguage,
    questionCountsBySubject: Map<String, Int>,
    onBack: () -> Unit,
    onSelectSubject: (SubjectId) -> Unit,
    onStartMockTest: () -> Unit,
    onOpenAiGenerator: () -> Unit,
    onOpenAiTutor: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("topics_screen")
    ) {
        EmeraldHeaderBar(
            title = AppText.topicsTitle(language),
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(SubjectId.entries) { subject ->
                    val count = questionCountsBySubject[subject.name] ?: 6
                    SubjectRowCard(
                        subject = subject,
                        language = language,
                        questionCount = count,
                        onClick = { onSelectSubject(subject) }
                    )
                }
            }

            // Bottom action buttons: AI MCQ Generator + Full Mock Test
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenAiGenerator,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.3.dp, GoldAccent),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldDark,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("topics_ai_generator_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.SINDHI) "AI سوال" else "AI MCQs",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onStartMockTest,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(54.dp)
                        .testTag("boost_prep_button")
                ) {
                    Text(
                        text = AppText.boostPrep(language),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }

    AiTutorFab(
        label = AppText.aiTutorTitle(language),
        onClick = onOpenAiTutor,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 16.dp, bottom = 78.dp)
    )
    }
}

@Composable
private fun SubjectRowCard(
    subject: SubjectId,
    language: AppLanguage,
    questionCount: Int,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_card_${subject.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SubjectIconBadge(subject = subject)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.title(language),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = "${subject.subtitle(language)} • $questionCount MCQs",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open ${subject.titleEn}",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SubjectIconBadge(subject: SubjectId) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        when (subject) {
            SubjectId.ENGLISH -> Image(
                painter = painterResource(id = R.drawable.ic_flag_uk),
                contentDescription = "English flag",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 36.dp, height = 26.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            SubjectId.PAKISTAN_STUDIES -> Image(
                painter = painterResource(id = R.drawable.ic_flag_pakistan),
                contentDescription = "Pakistan flag",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 36.dp, height = 26.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            SubjectId.SINDHI -> Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = "Sindhi",
                tint = AccentSindhi,
                modifier = Modifier.size(30.dp)
            )

            SubjectId.GENERAL_KNOWLEDGE -> Icon(
                imageVector = Icons.Filled.Public,
                contentDescription = "General Knowledge",
                tint = AccentGK,
                modifier = Modifier.size(30.dp)
            )

            SubjectId.MATHEMATICS -> Icon(
                imageVector = Icons.Filled.Calculate,
                contentDescription = "Mathematics",
                tint = AccentMath,
                modifier = Modifier.size(30.dp)
            )

            SubjectId.SCIENCE -> Icon(
                imageVector = Icons.Filled.Science,
                contentDescription = "Science",
                tint = AccentScience,
                modifier = Modifier.size(30.dp)
            )

            SubjectId.COMPUTER -> Icon(
                imageVector = Icons.Filled.Computer,
                contentDescription = "Computer",
                tint = AccentComputer,
                modifier = Modifier.size(30.dp)
            )

            SubjectId.ISLAMIAT -> Icon(
                imageVector = Icons.Filled.Mosque,
                contentDescription = "Islamiat",
                tint = AccentIslamiat,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}
