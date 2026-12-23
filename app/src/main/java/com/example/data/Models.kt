package com.example.data

enum class AppLanguage(val code: String, val nativeLabel: String, val englishLabel: String) {
    SINDHI("sd", "سنڌي", "Sindhi"),
    ENGLISH("en", "English", "English");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: SINDHI
    }
}

enum class SubjectId(
    val titleSd: String,
    val titleEn: String,
    val subtitleSd: String,
    val subtitleEn: String
) {
    SINDHI("سنڌي", "Sindhi", "گرامر ۽ ادب", "Grammar & Literature"),
    ENGLISH("English", "English", "گرامر ۽ لفظي ذخيرو", "Grammar & Vocabulary"),
    GENERAL_KNOWLEDGE("جنرل نالج", "General Knowledge", "دنيا ۽ پاڪستان", "World & Pakistan"),
    MATHEMATICS("رياضي", "Mathematics", "انگ ۽ فارمولا", "Numbers & Formulas"),
    SCIENCE("سائنس", "Science", "حياتيات ۽ فزڪس", "Biology & Physics"),
    COMPUTER("ڪمپيوٽر", "Computer", "آءِ ٽي ۽ ٽيڪنالاجي", "IT & Technology"),
    PAKISTAN_STUDIES("پاڪستان اسٽڊيز", "Pakistan Studies", "تاريخ ۽ جاگرافي", "History & Geography"),
    ISLAMIAT("اسلاميات", "Islamiat", "اسلامي معلومات", "Islamic Knowledge");

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) titleSd else titleEn
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) subtitleSd else subtitleEn
}

enum class ExamCategoryId(
    val titleSd: String,
    val titleEn: String,
    val subtitleSd: String,
    val subtitleEn: String
) {
    STS("STS", "STS", "سيبا ٽيسٽنگ سروس", "SIBA Testing Service"),
    SPSC("SPSC", "SPSC", "سنڌ پبلڪ سروس ڪميشن", "Sindh Public Service Comm."),
    SINDH_POLICE("Sindh Police", "Sindh Police", "ڪانسٽيبل ۽ اي ايس آءِ", "Constable & ASI Exams"),
    TEACHING("Teaching", "Teaching", "پي ايس ٽي، جي اي ايس ٽي", "PST, JEST & HST"),
    IBA_SUKKUR("IBA Sukkur", "IBA Sukkur", "داخلا ۽ جاب ٽيسٽ", "Entry & Screening Tests"),
    OTHER_GOVT("ٻيا سرڪاري امتحان", "Other Govt Exams", "مختلف کاتا", "Federal & Provincial");

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) titleSd else titleEn
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) subtitleSd else subtitleEn
}

enum class QuizMode {
    MCQS_PRACTICE,
    MOCK_TEST,
    PAST_PAPERS,
    BOOKMARKS,
    AI_GENERATED
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.SINDHI,
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val offlineModeEnabled: Boolean = true,
    val loggedInUserId: Int? = null,
    val isLoggedIn: Boolean = false,
    val geminiApiKey: String = ""
)

data class QuizSessionConfig(
    val titleSd: String,
    val titleEn: String,
    val mode: QuizMode,
    val subjectId: SubjectId? = null,
    val categoryId: ExamCategoryId? = null,
    val durationSeconds: Int = 1200
)

data class StudySummary(
    val completedTests: Int = 0,
    val totalMinutes: Int = 0,
    val averagePercentage: Int = 0
)
