package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ExamCategoryId
import com.example.data.StudySummary
import com.example.ui.AppText
import com.example.ui.components.AiTutorFab
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.AccentEnglish
import com.example.ui.theme.AccentNavy
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright

@Composable
fun HomeScreen(
    language: AppLanguage,
    studySummary: StudySummary,
    bookmarkedCount: Int,
    lecturesCount: Int,
    onOpenMcqs: () -> Unit,
    onOpenMockTest: () -> Unit,
    onOpenPastPapers: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenLectures: () -> Unit,
    onOpenCategory: (ExamCategoryId) -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenAiGenerator: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    var showStudyTips by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen")
    ) {
        EmeraldHeaderBar(
            title = AppText.appName(language),
            leadingContent = {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Settings menu",
                        tint = Color.White
                    )
                }
            },
            trailingContent = {
                IconButton(
                    onClick = { showAlertsDialog = true },
                    modifier = Modifier.testTag("home_notifications_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = "Study reminders",
                        tint = Color.White
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero emerald banner with graduation cap & stacked books
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)
                            )
                        )
                        .clickable(onClick = onOpenMockTest)
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                        .testTag("home_hero_banner")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppText.heroTitle(language),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 29.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = GoldAccent,
                                onClick = onToggleLanguage
                            ) {
                                Text(
                                    text = if (language == AppLanguage.SINDHI) "English Mode" else "سنڌي موڊ",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = EmeraldDark,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Image(
                            painter = painterResource(id = R.drawable.ic_hero_study),
                            contentDescription = "Graduation cap and stacked books",
                            modifier = Modifier.size(width = 114.dp, height = 98.dp)
                        )
                    }
                }
            }

            // 2x2 Quick Action Grid (matching screenshot)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeActionTile(
                            title = AppText.mcqsTitle(language),
                            subtitle = AppText.mcqsSubtitle(language),
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            accentColor = EmeraldPrimary,
                            onClick = onOpenMcqs,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_mcqs")
                        )
                        HomeActionTile(
                            title = AppText.mockTestsTitle(language),
                            subtitle = AppText.mockTestsSubtitle(language),
                            icon = Icons.Filled.Assignment,
                            accentColor = EmeraldBright,
                            onClick = onOpenMockTest,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_mock_tests")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeActionTile(
                            title = AppText.pastPapersTitle(language),
                            subtitle = AppText.pastPapersSubtitle(language),
                            icon = Icons.Filled.Description,
                            accentColor = EmeraldPrimary,
                            onClick = onOpenPastPapers,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_past_papers")
                        )
                        HomeActionTile(
                            title = AppText.myProgressTitle(language),
                            subtitle = if (studySummary.completedTests > 0) {
                                "${studySummary.averagePercentage}% • ${studySummary.completedTests}"
                            } else {
                                AppText.myProgressSubtitle(language)
                            },
                            icon = Icons.Filled.TrendingUp,
                            accentColor = EmeraldBright,
                            onClick = onOpenProgress,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_my_progress")
                        )
                    }
                }
            }

            // Video Lectures (ليڪچرز) Featured Card
            item {
                Card(
                    onClick = onOpenLectures,
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_video_lectures")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayCircleOutline,
                                contentDescription = AppText.lecturesTitle(language),
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppText.lecturesTitle(language),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "${AppText.lecturesSubtitle(language)} • $lecturesCount",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GoldAccent
                        ) {
                            Text(
                                text = if (language == AppLanguage.SINDHI) "نئون" else "NEW",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Gold-trimmed AI MCQ Generator Banner Card
            item {
                Surface(
                    onClick = onOpenAiGenerator,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.6.dp, GoldAccent),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_ai_generator_card")
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = AppText.aiGeneratorTitle(language),
                                tint = GoldBright,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppText.aiGeneratorTitle(language),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = AppText.aiGeneratorSubtitle(language),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White.copy(alpha = 0.92f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = GoldBright
                        )
                    }
                }
            }

            // Gold-trimmed Study Tips Banner
            item {
                Surface(
                    onClick = { showStudyTips = true },
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_study_guide")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = "Study guide",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppText.studyPackTitle(language),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = AppText.studyPackSubtitle(language),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Exam Categories Header
            item {
                Text(
                    text = AppText.examCategories(language),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    textAlign = TextAlign.Center
                )
            }

            // Exam Categories Grouped White Card (matching screenshot)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ExamCategoryId.entries.forEachIndexed { index, category ->
                            val (icon, tint) = categoryVisual(category)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenCategory(category) }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("category_${category.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(tint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = category.title(language),
                                        tint = tint,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = category.title(language),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = category.subtitle(language),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (index < ExamCategoryId.entries.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(74.dp)) }
        }
    }

    AiTutorFab(
        label = AppText.aiTutorTitle(language),
        onClick = onOpenAiTutor,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 16.dp, bottom = 14.dp)
    )
    }

    if (showStudyTips) {
        AlertDialog(
            onDismissRequest = { showStudyTips = false },
            title = { Text(AppText.studyPackTitle(language)) },
            text = {
                Text(
                    if (language == AppLanguage.SINDHI) {
                        "• روزانو گهٽ ۾ گهٽ 1 مڪمل Mock Test ڏيو.\n" +
                            "• ڏکين سوالن کي علامت (Bookmark) لڳايو ۽ ٻيهر پڙهو.\n" +
                            "• سنڌي، انگلش، جنرل نالج ۽ رياضي تي خاص ڌيان ڏيو.\n" +
                            "• گذريل پيپرز (2021–2024) حل ڪرڻ سان ڪاميابي يقيني ٿئي ٿي.\n" +
                            "• محفوظ سوال: $bookmarkedCount"
                    } else {
                        "• Take at least 1 timed Mock Test daily.\n" +
                            "• Bookmark tricky MCQs and revisit them before exam day.\n" +
                            "• Balance Sindhi, English, General Knowledge, and Math.\n" +
                            "• Review solved Past Papers (2021–2024) for repeating patterns.\n" +
                            "• Saved questions: $bookmarkedCount"
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showStudyTips = false }) {
                    Text(if (language == AppLanguage.SINDHI) "ٺيڪ آهي" else "Got It")
                }
            }
        )
    }

    if (showAlertsDialog) {
        AlertDialog(
            onDismissRequest = { showAlertsDialog = false },
            title = { Text(AppText.notifications(language)) },
            text = {
                Text(
                    if (language == AppLanguage.SINDHI) {
                        "سمورا 48 اهم سوال آف لائين تيار آهن. پنهنجي اڄوڪي STS ۽ SPSC مشق شروع ڪريو!"
                    } else {
                        "All 48 verified bilingual MCQs are ready offline. Start your daily STS & SPSC practice session!"
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showAlertsDialog = false }) {
                    Text(if (language == AppLanguage.SINDHI) "بند ڪريو" else "Close")
                }
            }
        )
    }
}

@Composable
private fun HomeActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = modifier.height(114.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun categoryVisual(category: ExamCategoryId): Pair<ImageVector, Color> = when (category) {
    ExamCategoryId.STS -> Icons.Filled.Star to GoldAccent
    ExamCategoryId.SPSC -> Icons.Filled.Security to AccentEnglish
    ExamCategoryId.SINDH_POLICE -> Icons.Filled.LocalPolice to AccentNavy
    ExamCategoryId.TEACHING -> Icons.Filled.School to EmeraldPrimary
    ExamCategoryId.IBA_SUKKUR -> Icons.Filled.AccountBalance to AccentEnglish
    ExamCategoryId.OTHER_GOVT -> Icons.Filled.Groups to AccentOrange
}
