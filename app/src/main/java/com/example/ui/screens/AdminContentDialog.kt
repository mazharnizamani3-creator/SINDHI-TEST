package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppLanguage
import com.example.data.SubjectId
import com.example.ui.AppText
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.WrongRed

private const val DEFAULT_ADMIN_PIN = "1234"

@Composable
fun AdminPinDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AdminPanelSettings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(AppText.adminPinTitle(language))
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (language == AppLanguage.SINDHI) {
                        "ڊفالٽ مقامي PIN: 1234"
                    } else {
                        "Default local PIN: 1234"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it
                        error = null
                    },
                    placeholder = { Text("PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )
                if (error != null) {
                    Text(text = error.orEmpty(), color = WrongRed, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (pin.trim() == DEFAULT_ADMIN_PIN) {
                        onUnlocked()
                    } else {
                        error = if (language == AppLanguage.SINDHI) "غلط PIN" else "Incorrect PIN"
                    }
                },
                modifier = Modifier.testTag("admin_pin_confirm")
            ) {
                Text(if (language == AppLanguage.SINDHI) "کوليو" else "Unlock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (language == AppLanguage.SINDHI) "منسوخ" else "Cancel")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminContentManagerDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onAddLecture: (
        subject: SubjectId,
        title: String,
        teacher: String,
        duration: String,
        youtubeUrl: String,
        description: String,
        callback: (Boolean, String) -> Unit
    ) -> Unit,
    onAddMcq: (
        subject: SubjectId,
        question: String,
        optA: String,
        optB: String,
        optC: String,
        optD: String,
        correctIdx: Int,
        explanation: String,
        callback: (Boolean, String) -> Unit
    ) -> Unit,
    onExportLecturesJson: ((String) -> Unit) -> Unit,
    onExportQuestionsJson: ((String) -> Unit) -> Unit,
    onPreviewLectures: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        if (language == AppLanguage.SINDHI) "ليڪچر شامل" else "Add Lecture",
        if (language == AppLanguage.SINDHI) "MCQ شامل" else "Add MCQ",
        if (language == AppLanguage.SINDHI) "JSON ايڪسپورٽ" else "Export JSON"
    )

    // Lecture form
    var lecSubject by remember { mutableStateOf(SubjectId.SINDHI) }
    var lecTitle by remember { mutableStateOf("") }
    var lecTeacher by remember { mutableStateOf("") }
    var lecDuration by remember { mutableStateOf("15:00") }
    var lecUrl by remember { mutableStateOf("") }
    var lecDesc by remember { mutableStateOf("") }

    // MCQ form
    var mcqSubject by remember { mutableStateOf(SubjectId.GENERAL_KNOWLEDGE) }
    var mcqQuestion by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var mcqExplanation by remember { mutableStateOf("") }

    // Export JSON preview
    var exportedFileName by remember { mutableStateOf("") }
    var exportedJson by remember { mutableStateOf("") }
    var formFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, GoldAccent),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("admin_manager_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = GoldDeep
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppText.adminMenuTitle(language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = {
                                selectedTab = idx
                                formFeedback = null
                            },
                            text = { Text(label, maxLines = 1) }
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            Text(
                                text = AppText.topicsTitle(language),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SubjectId.entries.forEach { s ->
                                    FilterChip(
                                        selected = s == lecSubject,
                                        onClick = { lecSubject = s },
                                        label = { Text(s.title(language)) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = lecTitle,
                                onValueChange = { lecTitle = it },
                                label = { Text("Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = lecTeacher,
                                onValueChange = { lecTeacher = it },
                                label = { Text("Teacher / Channel") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = lecDuration,
                                onValueChange = { lecDuration = it },
                                label = { Text("Duration (e.g. 18:30)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = lecUrl,
                                onValueChange = { lecUrl = it },
                                label = { Text("YouTube URL (https://...)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = lecDesc,
                                onValueChange = { lecDesc = it },
                                label = { Text("Short Description (optional)") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    onAddLecture(
                                        lecSubject, lecTitle, lecTeacher, lecDuration, lecUrl, lecDesc
                                    ) { ok, msg ->
                                        formFeedback = ok to msg
                                        if (ok) {
                                            lecTitle = ""
                                            lecTeacher = ""
                                            lecUrl = ""
                                            lecDesc = ""
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(AppText.saveKey(language), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onPreviewLectures,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_preview_lectures_button")
                            ) {
                                Text(
                                    if (language == AppLanguage.SINDHI) "ليڪچرز ڏسو (Preview)" else "Preview Lectures"
                                )
                            }
                        }

                        1 -> {
                            Text(
                                text = AppText.topicsTitle(language),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SubjectId.entries.forEach { s ->
                                    FilterChip(
                                        selected = s == mcqSubject,
                                        onClick = { mcqSubject = s },
                                        label = { Text(s.title(language)) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = mcqQuestion,
                                onValueChange = { mcqQuestion = it },
                                label = { Text("Question") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = optA,
                                onValueChange = { optA = it },
                                label = { Text("Option A") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = optB,
                                onValueChange = { optB = it },
                                label = { Text("Option B") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = optC,
                                onValueChange = { optC = it },
                                label = { Text("Option C") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = optD,
                                onValueChange = { optD = it },
                                label = { Text("Option D") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Correct Option", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("A", "B", "C", "D").forEachIndexed { idx, letter ->
                                    FilterChip(
                                        selected = correctIdx == idx,
                                        onClick = { correctIdx = idx },
                                        label = { Text(letter) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = mcqExplanation,
                                onValueChange = { mcqExplanation = it },
                                label = { Text("Explanation (optional)") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    onAddMcq(
                                        mcqSubject, mcqQuestion, optA, optB, optC, optD, correctIdx, mcqExplanation
                                    ) { ok, msg ->
                                        formFeedback = ok to msg
                                        if (ok) {
                                            mcqQuestion = ""
                                            optA = ""
                                            optB = ""
                                            optC = ""
                                            optD = ""
                                            mcqExplanation = ""
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(AppText.saveKey(language), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        else -> {
                            Text(
                                text = if (language == AppLanguage.SINDHI) {
                                    "اپڊيٽ ٿيل JSON کي ڪاپي يا شيئر ڪري پنهنجي GitHub repo جي assets/data/ فولڊر ۾ پيسٽ ڪريو."
                                } else {
                                    "Generate updated JSON to copy or share straight into your GitHub repo's app/src/main/assets/data/ folder."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onExportLecturesJson {
                                            exportedFileName = "lectures.json"
                                            exportedJson = it
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("admin_export_lectures_button")
                                ) {
                                    Text("lectures.json", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onExportQuestionsJson {
                                            exportedFileName = "questions.json"
                                            exportedJson = it
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("admin_export_questions_button")
                                ) {
                                    Text("questions.json", maxLines = 1)
                                }
                            }

                            if (exportedJson.isNotBlank()) {
                                Text(
                                    text = "assets/data/$exportedFileName",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                OutlinedTextField(
                                    value = exportedJson,
                                    onValueChange = {},
                                    readOnly = true,
                                    maxLines = 8,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText(exportedFileName.ifBlank { "SindhTestJSON" }, exportedJson))
                                            onShowToast(
                                                if (language == AppLanguage.SINDHI) "JSON ڪاپي ٿي ويو" else "$exportedFileName copied to clipboard"
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("admin_copy_json_button")
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (language == AppLanguage.SINDHI) "ڪاپي" else "Copy")
                                    }
                                    Button(
                                        onClick = {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "application/json"
                                                putExtra(Intent.EXTRA_SUBJECT, exportedFileName)
                                                putExtra(Intent.EXTRA_TEXT, exportedJson)
                                            }
                                            runCatching {
                                                context.startActivity(Intent.createChooser(shareIntent, "Export $exportedFileName"))
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("admin_share_json_button")
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (language == AppLanguage.SINDHI) "شيئر" else "Share", color = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    formFeedback?.let { (ok, msg) ->
                        Text(
                            text = msg,
                            color = if (ok) MaterialTheme.colorScheme.primary else WrongRed,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    }
}
