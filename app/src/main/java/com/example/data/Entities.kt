package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: Int,
    val subjectId: String,
    val categoryId: String,
    val questionSd: String,
    val questionEn: String,
    val optionASd: String,
    val optionBSd: String,
    val optionCSd: String,
    val optionDSd: String,
    val optionAEn: String,
    val optionBEn: String,
    val optionCEn: String,
    val optionDEn: String,
    val correctIndex: Int, // 0..3
    val explanationSd: String,
    val explanationEn: String,
    val isPastPaper: Boolean = false,
    val pastPaperYear: Int? = null,
    val isBookmarked: Boolean = false
) {
    fun questionText(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) questionSd else questionEn

    fun options(lang: AppLanguage): List<String> =
        if (lang == AppLanguage.SINDHI) {
            listOf(optionASd, optionBSd, optionCSd, optionDSd)
        } else {
            listOf(optionAEn, optionBEn, optionCEn, optionDEn)
        }

    fun explanationText(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) explanationSd else explanationEn
}

@Entity(tableName = "test_attempts")
data class TestAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleSd: String,
    val titleEn: String,
    val subjectId: String?,
    val categoryId: String?,
    val mode: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val percentage: Int,
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_users")
data class LocalUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phoneOrEmail: String,
    val passwordHash: String,
    val salt: String,
    val isGuest: Boolean = false,
    val isPremiumMember: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lectures")
data class LectureEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: String,
    val titleSd: String,
    val titleEn: String,
    val teacherName: String,
    val duration: String,
    val youtubeUrl: String,
    val descriptionSd: String = "",
    val descriptionEn: String = "",
    val isWatched: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun title(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) titleSd.ifBlank { titleEn } else titleEn.ifBlank { titleSd }

    fun description(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) descriptionSd.ifBlank { descriptionEn } else descriptionEn.ifBlank { descriptionSd }
}
