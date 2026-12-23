package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

class SindhTestRepository(
    private val context: Context,
    private val database: AppDatabase,
    private val prefsRepo: PreferencesRepository
) {
    private val questionDao = database.questionDao()
    private val attemptDao = database.testAttemptDao()
    private val userDao = database.userDao()
    private val lectureDao = database.lectureDao()

    val userPreferences: Flow<UserPreferences> = prefsRepo.preferences
    val allAttempts: Flow<List<TestAttemptEntity>> = attemptDao.observeAllAttempts()
    val bookmarkedQuestions: Flow<List<QuestionEntity>> = questionDao.observeBookmarkedQuestions()
    val allQuestions: Flow<List<QuestionEntity>> = questionDao.getAllQuestions()
    val allLectures: Flow<List<LectureEntity>> = lectureDao.observeAllLectures()

    val pastPapers: List<PastPaperMeta> by lazy { AssetContentLoader.loadPastPapersFromAssets(context) }
    val releaseInfo: AppReleaseInfo by lazy { AssetContentLoader.loadReleaseInfo(context) }

    val studySummary: Flow<StudySummary> = allAttempts.map { attempts ->
        if (attempts.isEmpty()) {
            StudySummary()
        } else {
            val totalSeconds = attempts.sumOf { it.durationSeconds }
            val avg = attempts.map { it.percentage }.average().toInt()
            StudySummary(
                completedTests = attempts.size,
                totalMinutes = (totalSeconds / 60).coerceAtLeast(1),
                averagePercentage = avg
            )
        }
    }

    fun observeUser(userId: Int): Flow<LocalUserEntity?> = userDao.observeUserById(userId)

    suspend fun ensureSeeded() {
        if (questionDao.getQuestionCount() == 0) {
            questionDao.insertQuestions(QuestionBank.allQuestions)
        }
        val extraQuestions = AssetContentLoader.loadExtraQuestionsFromAssets(context)
        if (extraQuestions.isNotEmpty()) {
            questionDao.insertQuestions(extraQuestions)
        }
        if (lectureDao.getLectureCount() == 0) {
            val lectures = AssetContentLoader.loadLecturesFromAssets(context)
            if (lectures.isNotEmpty()) {
                lectureDao.insertLectures(lectures)
            }
        }
    }

    suspend fun toggleLectureWatched(lectureId: Int, watched: Boolean) {
        lectureDao.setWatched(lectureId, watched)
    }

    suspend fun addAdminLecture(
        subject: SubjectId,
        title: String,
        teacherName: String,
        duration: String,
        youtubeUrl: String,
        description: String
    ): Result<Unit> {
        val cleanTitle = title.trim()
        val cleanUrl = youtubeUrl.trim()
        if (cleanTitle.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter lecture title"))
        }
        if (!AssetContentLoader.isSafeYouTubeUrl(cleanUrl)) {
            return Result.failure(IllegalArgumentException("Please enter a valid https:// YouTube URL"))
        }
        val entity = LectureEntity(
            subjectId = subject.name,
            titleSd = cleanTitle,
            titleEn = cleanTitle,
            teacherName = teacherName.trim().ifBlank { "Sindh Education" },
            duration = duration.trim().ifBlank { "15:00" },
            youtubeUrl = cleanUrl,
            descriptionSd = description.trim(),
            descriptionEn = description.trim()
        )
        lectureDao.insertLecture(entity)
        return Result.success(Unit)
    }

    suspend fun deleteLecture(lectureId: Int) {
        lectureDao.deleteLecture(lectureId)
    }

    suspend fun addAdminMcq(
        subject: SubjectId,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanation: String
    ): Result<Unit> {
        if (questionText.isBlank() || optionA.isBlank() || optionB.isBlank() || optionC.isBlank() || optionD.isBlank()) {
            return Result.failure(IllegalArgumentException("Please fill question and all 4 options"))
        }
        val nextId = (questionDao.getMaxQuestionId() + 1).coerceAtLeast(2000)
        val q = QuestionEntity(
            id = nextId,
            subjectId = subject.name,
            categoryId = ExamCategoryId.STS.name,
            questionSd = questionText.trim(),
            questionEn = questionText.trim(),
            optionASd = optionA.trim(),
            optionBSd = optionB.trim(),
            optionCSd = optionC.trim(),
            optionDSd = optionD.trim(),
            optionAEn = optionA.trim(),
            optionBEn = optionB.trim(),
            optionCEn = optionC.trim(),
            optionDEn = optionD.trim(),
            correctIndex = correctIndex.coerceIn(0, 3),
            explanationSd = explanation.trim().ifBlank { "Correct answer: ${listOf(optionA, optionB, optionC, optionD)[correctIndex.coerceIn(0, 3)]}" },
            explanationEn = explanation.trim().ifBlank { "Correct answer: ${listOf(optionA, optionB, optionC, optionD)[correctIndex.coerceIn(0, 3)]}" },
            isPastPaper = false
        )
        questionDao.insertQuestion(q)
        return Result.success(Unit)
    }

    suspend fun exportLecturesJson(): String =
        AssetContentLoader.exportLecturesJson(lectureDao.getAllLecturesOnce())

    suspend fun exportQuestionsJson(): String =
        AssetContentLoader.exportQuestionsJson(questionDao.getAllQuestionsOnce())

    suspend fun loadQuestions(config: QuizSessionConfig): List<QuestionEntity> {
        ensureSeeded()
        val questions = when {
            config.mode == QuizMode.BOOKMARKS -> questionDao.getBookmarkedQuestions()
            config.mode == QuizMode.PAST_PAPERS -> questionDao.getPastPaperQuestions()
            config.subjectId != null -> questionDao.getQuestionsBySubject(config.subjectId.name)
            config.categoryId != null -> {
                val catQuestions = questionDao.getQuestionsByCategory(config.categoryId.name)
                if (catQuestions.size >= 8) {
                    catQuestions
                } else {
                    val extras = questionDao.getAllQuestionsOnce()
                        .filter { q -> catQuestions.none { it.id == q.id } }
                    (catQuestions + extras).take(12)
                }
            }
            config.mode == QuizMode.MOCK_TEST -> questionDao.getAllQuestionsOnce().shuffled().take(20)
            else -> questionDao.getAllQuestionsOnce()
        }
        return questions
    }

    suspend fun toggleBookmark(questionId: Int, newValue: Boolean) {
        questionDao.setBookmarked(questionId, newValue)
    }

    suspend fun saveAttempt(attempt: TestAttemptEntity): Long {
        return attemptDao.insertAttempt(attempt)
    }

    suspend fun clearHistory() {
        attemptDao.clearAllAttempts()
    }

    suspend fun registerLocalUser(name: String, identifier: String, password: String): Result<LocalUserEntity> {
        val trimmedId = identifier.trim()
        val trimmedName = name.trim().ifBlank { "Student" }
        if (trimmedId.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter phone number or email"))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Password must be at least 4 characters"))
        }
        val existing = userDao.findByIdentifier(trimmedId)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("An account with this ID already exists"))
        }
        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        val newUser = LocalUserEntity(
            name = trimmedName,
            phoneOrEmail = trimmedId,
            passwordHash = hash,
            salt = salt,
            isGuest = false,
            isPremiumMember = false
        )
        val id = userDao.insertUser(newUser).toInt()
        prefsRepo.setLoggedInUser(id)
        return Result.success(newUser.copy(id = id))
    }

    suspend fun loginLocalUser(identifier: String, password: String): Result<LocalUserEntity> {
        val trimmedId = identifier.trim()
        if (trimmedId.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter credentials to continue"))
        }
        val user = userDao.findByIdentifier(trimmedId)
            ?: return Result.failure(IllegalArgumentException("Account not found. Please register first."))
        val computed = hashPassword(password, user.salt)
        if (computed != user.passwordHash) {
            return Result.failure(IllegalArgumentException("Incorrect password"))
        }
        prefsRepo.setLoggedInUser(user.id)
        return Result.success(user)
    }

    suspend fun continueAsGuest(): LocalUserEntity {
        val guestId = "guest@local"
        val existing = userDao.findByIdentifier(guestId)
        val user = if (existing != null) {
            existing
        } else {
            val salt = generateSalt()
            val guest = LocalUserEntity(
                name = "Mazhar Ali",
                phoneOrEmail = guestId,
                passwordHash = hashPassword("guest", salt),
                salt = salt,
                isGuest = true,
                isPremiumMember = false
            )
            val id = userDao.insertUser(guest).toInt()
            guest.copy(id = id)
        }
        prefsRepo.setLoggedInUser(user.id)
        return user
    }

    suspend fun changePassword(userId: Int, currentPassword: String, newPassword: String): Result<Unit> {
        val user = userDao.getUserById(userId)
            ?: return Result.failure(IllegalArgumentException("User not found"))
        if (user.isGuest) {
            return Result.failure(IllegalArgumentException("Register an account to set a password"))
        }
        if (hashPassword(currentPassword, user.salt) != user.passwordHash) {
            return Result.failure(IllegalArgumentException("Current password is incorrect"))
        }
        if (newPassword.length < 4) {
            return Result.failure(IllegalArgumentException("New password must be at least 4 characters"))
        }
        val newSalt = generateSalt()
        val newHash = hashPassword(newPassword, newSalt)
        userDao.updatePassword(userId, newHash, newSalt)
        return Result.success(Unit)
    }

    suspend fun setLanguage(language: AppLanguage) = prefsRepo.setLanguage(language)
    suspend fun setDarkMode(enabled: Boolean) = prefsRepo.setDarkMode(enabled)
    suspend fun setNotificationsEnabled(enabled: Boolean) = prefsRepo.setNotificationsEnabled(enabled)
    suspend fun setOfflineModeEnabled(enabled: Boolean) = prefsRepo.setOfflineModeEnabled(enabled)
    suspend fun setGeminiApiKey(apiKey: String) = prefsRepo.setGeminiApiKey(apiKey)
    suspend fun logout() = prefsRepo.logout()

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashPassword(password: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
