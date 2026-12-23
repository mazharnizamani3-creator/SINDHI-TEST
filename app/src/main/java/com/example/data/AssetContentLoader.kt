package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class PastPaperMeta(
    val id: String,
    val categoryId: String,
    val year: Int,
    val titleSd: String,
    val titleEn: String,
    val totalMcqs: Int
)

data class AppAnnouncementItem(
    val titleSd: String,
    val titleEn: String,
    val bodySd: String,
    val bodyEn: String
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) titleSd else titleEn
    fun body(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) bodySd else bodyEn
}

data class AppReleaseInfo(
    val version: String = "1.0.0",
    val releaseDate: String = "2026-12-22",
    val headlineSd: String = "سنڌ ٽيسٽ تياري v1.0.0",
    val headlineEn: String = "Sindh Test Tayari v1.0.0",
    val announcements: List<AppAnnouncementItem> = emptyList()
)

object AssetContentLoader {

    fun loadLecturesFromAssets(context: Context): List<LectureEntity> {
        return runCatching {
            val raw = context.assets.open("data/lectures.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        LectureEntity(
                            id = obj.optInt("id", 0),
                            subjectId = obj.optString("subjectId", SubjectId.GENERAL_KNOWLEDGE.name),
                            titleSd = obj.optString("titleSd"),
                            titleEn = obj.optString("titleEn"),
                            teacherName = obj.optString("teacherName", "Sindh Education"),
                            duration = obj.optString("duration", "15:00"),
                            youtubeUrl = obj.optString("youtubeUrl"),
                            descriptionSd = obj.optString("descriptionSd"),
                            descriptionEn = obj.optString("descriptionEn"),
                            isWatched = false
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun loadExtraQuestionsFromAssets(context: Context): List<QuestionEntity> {
        return runCatching {
            val raw = context.assets.open("data/questions.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        QuestionEntity(
                            id = obj.optInt("id", 1000 + i),
                            subjectId = obj.optString("subjectId", SubjectId.GENERAL_KNOWLEDGE.name),
                            categoryId = obj.optString("categoryId", ExamCategoryId.STS.name),
                            questionSd = obj.optString("questionSd"),
                            questionEn = obj.optString("questionEn"),
                            optionASd = obj.optString("optionASd"),
                            optionBSd = obj.optString("optionBSd"),
                            optionCSd = obj.optString("optionCSd"),
                            optionDSd = obj.optString("optionDSd"),
                            optionAEn = obj.optString("optionAEn"),
                            optionBEn = obj.optString("optionBEn"),
                            optionCEn = obj.optString("optionCEn"),
                            optionDEn = obj.optString("optionDEn"),
                            correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                            explanationSd = obj.optString("explanationSd"),
                            explanationEn = obj.optString("explanationEn"),
                            isPastPaper = obj.optBoolean("isPastPaper", false),
                            pastPaperYear = if (obj.has("pastPaperYear") && !obj.isNull("pastPaperYear")) {
                                obj.optInt("pastPaperYear")
                            } else {
                                null
                            }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun loadPastPapersFromAssets(context: Context): List<PastPaperMeta> {
        return runCatching {
            val raw = context.assets.open("data/past_papers.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        PastPaperMeta(
                            id = obj.optString("id"),
                            categoryId = obj.optString("categoryId"),
                            year = obj.optInt("year", 2024),
                            titleSd = obj.optString("titleSd"),
                            titleEn = obj.optString("titleEn"),
                            totalMcqs = obj.optInt("totalMcqs", 50)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun loadReleaseInfo(context: Context): AppReleaseInfo {
        return runCatching {
            val raw = context.assets.open("data/announcements.json").bufferedReader().use { it.readText() }
            val obj = JSONObject(raw)
            val arr = obj.optJSONArray("announcements") ?: JSONArray()
            val items = buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    add(
                        AppAnnouncementItem(
                            titleSd = item.optString("titleSd"),
                            titleEn = item.optString("titleEn"),
                            bodySd = item.optString("bodySd"),
                            bodyEn = item.optString("bodyEn")
                        )
                    )
                }
            }
            AppReleaseInfo(
                version = obj.optString("version", "1.0.0"),
                releaseDate = obj.optString("releaseDate", "2026-12-22"),
                headlineSd = obj.optString("headlineSd"),
                headlineEn = obj.optString("headlineEn"),
                announcements = items
            )
        }.getOrDefault(AppReleaseInfo())
    }

    fun exportLecturesJson(lectures: List<LectureEntity>): String {
        val arr = JSONArray()
        lectures.forEach { l ->
            arr.put(
                JSONObject().apply {
                    put("id", l.id)
                    put("subjectId", l.subjectId)
                    put("titleSd", l.titleSd)
                    put("titleEn", l.titleEn)
                    put("teacherName", l.teacherName)
                    put("duration", l.duration)
                    put("youtubeUrl", l.youtubeUrl)
                    put("descriptionSd", l.descriptionSd)
                    put("descriptionEn", l.descriptionEn)
                }
            )
        }
        return arr.toString(2)
    }

    fun exportQuestionsJson(questions: List<QuestionEntity>): String {
        val arr = JSONArray()
        questions.forEach { q ->
            arr.put(
                JSONObject().apply {
                    put("id", q.id)
                    put("subjectId", q.subjectId)
                    put("categoryId", q.categoryId)
                    put("questionSd", q.questionSd)
                    put("questionEn", q.questionEn)
                    put("optionASd", q.optionASd)
                    put("optionBSd", q.optionBSd)
                    put("optionCSd", q.optionCSd)
                    put("optionDSd", q.optionDSd)
                    put("optionAEn", q.optionAEn)
                    put("optionBEn", q.optionBEn)
                    put("optionCEn", q.optionCEn)
                    put("optionDEn", q.optionDEn)
                    put("correctIndex", q.correctIndex)
                    put("explanationSd", q.explanationSd)
                    put("explanationEn", q.explanationEn)
                    put("isPastPaper", q.isPastPaper)
                    put("pastPaperYear", q.pastPaperYear ?: JSONObject.NULL)
                }
            )
        }
        return arr.toString(2)
    }

    private val YOUTUBE_ID_REGEX = Regex(
        """(?:youtu\.be/|youtube\.com/(?:embed/|v/|watch\?v=|shorts/))([A-Za-z0-9_-]{11})"""
    )

    fun extractYouTubeId(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.matches(Regex("^[A-Za-z0-9_-]{11}$"))) return trimmed
        return YOUTUBE_ID_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
    }

    fun isSafeYouTubeUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        return trimmed.startsWith("https://") && extractYouTubeId(trimmed) != null
    }
}
