package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatMessage
import com.example.data.AppDatabase
import com.example.data.AppLanguage
import com.example.data.ExamCategoryId
import com.example.data.GeminiApiClient
import com.example.data.LectureEntity
import com.example.data.LocalUserEntity
import com.example.data.PastPaperMeta
import com.example.data.PreferencesRepository
import com.example.data.QuestionEntity
import com.example.data.QuizDifficulty
import com.example.data.QuizMode
import com.example.data.QuizSessionConfig
import com.example.data.SindhTestRepository
import com.example.data.StudySummary
import com.example.data.SubjectId
import com.example.data.TestAttemptEntity
import com.example.data.UserPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveQuizState(
    val config: QuizSessionConfig? = null,
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(), // questionId -> optionIndex
    val remainingSeconds: Int = 1200,
    val totalDurationSeconds: Int = 1200,
    val isLoading: Boolean = false,
    val isFinished: Boolean = false,
    val resultAttempt: TestAttemptEntity? = null,
    val resultSaved: Boolean = false
) {
    val currentQuestion: QuestionEntity?
        get() = questions.getOrNull(currentIndex)
}

data class AuthFeedback(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class AiTutorUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val isSending: Boolean = false,
    val errorMessage: String? = null
)

data class AiExplanationUiState(
    val explanations: Map<Int, String> = emptyMap(),
    val loadingQuestionId: Int? = null,
    val errors: Map<Int, String> = emptyMap()
)

data class AiGeneratorUiState(
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SindhTestRepository(
        context = application.applicationContext,
        database = AppDatabase.getDatabase(application),
        prefsRepo = PreferencesRepository(application)
    )
    private val geminiClient = GeminiApiClient()

    val pastPapers: List<PastPaperMeta> = repository.pastPapers
    val releaseInfo = repository.releaseInfo

    val preferences: StateFlow<UserPreferences> = repository.userPreferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences()
    )

    val allAttempts: StateFlow<List<TestAttemptEntity>> = repository.allAttempts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val bookmarkedQuestions: StateFlow<List<QuestionEntity>> = repository.bookmarkedQuestions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allQuestions: StateFlow<List<QuestionEntity>> = repository.allQuestions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allLectures: StateFlow<List<LectureEntity>> = repository.allLectures.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val studySummary: StateFlow<StudySummary> = repository.studySummary.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudySummary()
    )

    @Suppress("OPT_IN_USAGE")
    val currentUser: StateFlow<LocalUserEntity?> = preferences
        .flatMapLatest { prefs ->
            val id = prefs.loggedInUserId
            if (id != null && prefs.isLoggedIn) repository.observeUser(id) else flowOf(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _quizState = MutableStateFlow(ActiveQuizState())
    val quizState: StateFlow<ActiveQuizState> = _quizState.asStateFlow()

    private val _authFeedback = MutableStateFlow(AuthFeedback())
    val authFeedback: StateFlow<AuthFeedback> = _authFeedback.asStateFlow()

    private val _aiTutorState = MutableStateFlow(AiTutorUiState())
    val aiTutorState: StateFlow<AiTutorUiState> = _aiTutorState.asStateFlow()

    private val _aiExplanationState = MutableStateFlow(AiExplanationUiState())
    val aiExplanationState: StateFlow<AiExplanationUiState> = _aiExplanationState.asStateFlow()

    private val _aiGeneratorState = MutableStateFlow(AiGeneratorUiState())
    val aiGeneratorState: StateFlow<AiGeneratorUiState> = _aiGeneratorState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearAuthError() {
        _authFeedback.update { it.copy(errorMessage = null) }
    }

    fun login(identifier: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authFeedback.value = AuthFeedback(isLoading = true)
            val result = repository.loginLocalUser(identifier, password)
            result.fold(
                onSuccess = {
                    _authFeedback.value = AuthFeedback()
                    onSuccess()
                },
                onFailure = { err ->
                    _authFeedback.value = AuthFeedback(errorMessage = err.message ?: "Login failed")
                }
            )
        }
    }

    fun register(name: String, identifier: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authFeedback.value = AuthFeedback(isLoading = true)
            val result = repository.registerLocalUser(name, identifier, password)
            result.fold(
                onSuccess = {
                    _authFeedback.value = AuthFeedback()
                    onSuccess()
                },
                onFailure = { err ->
                    _authFeedback.value = AuthFeedback(errorMessage = err.message ?: "Registration failed")
                }
            )
        }
    }

    fun loginAsGuest(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authFeedback.value = AuthFeedback(isLoading = true)
            repository.continueAsGuest()
            _authFeedback.value = AuthFeedback()
            onSuccess()
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            timerJob?.cancel()
            repository.logout()
            onDone()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    fun setOfflineModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setOfflineModeEnabled(enabled)
            if (enabled) {
                repository.ensureSeeded()
                val lang = preferences.value.language
                _toastMessage.value = if (lang == AppLanguage.SINDHI) {
                    "سمورا 48 سوال آف لائين محفوظ آهن"
                } else {
                    "All 48 exam questions synced for offline use"
                }
            }
        }
    }

    fun saveGeminiApiKey(apiKey: String) {
        viewModelScope.launch {
            repository.setGeminiApiKey(apiKey.trim())
            val lang = preferences.value.language
            _toastMessage.value = if (apiKey.trim().isEmpty()) {
                if (lang == AppLanguage.SINDHI) "API Key صاف ڪئي وئي" else "API Key cleared"
            } else {
                if (lang == AppLanguage.SINDHI) "Gemini API Key محفوظ ٿي وئي" else "Gemini API Key saved locally"
            }
            _aiGeneratorState.update { it.copy(errorMessage = null) }
            _aiTutorState.update { it.copy(errorMessage = null) }
        }
    }

    fun sendTutorMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _aiTutorState.value.isSending) return

        val userMsg = AiChatMessage(isUser = true, text = text)
        val historySnapshot = _aiTutorState.value.messages
        _aiTutorState.update {
            it.copy(
                messages = it.messages + userMsg,
                isSending = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val prefs = preferences.value
            try {
                val reply = geminiClient.askTutor(
                    apiKey = prefs.geminiApiKey,
                    history = historySnapshot,
                    userMessage = text,
                    language = prefs.language
                )
                val botMsg = AiChatMessage(isUser = false, text = reply)
                _aiTutorState.update {
                    it.copy(
                        messages = it.messages + botMsg,
                        isSending = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.message ?: "Unable to get response"
                _aiTutorState.update {
                    it.copy(
                        messages = it.messages + AiChatMessage(isUser = false, text = msg, isError = true),
                        isSending = false,
                        errorMessage = msg
                    )
                }
            }
        }
    }

    fun clearTutorChat() {
        _aiTutorState.value = AiTutorUiState()
    }

    fun explainQuestionWithAi(question: QuestionEntity, selectedIndex: Int?) {
        if (_aiExplanationState.value.loadingQuestionId == question.id) return
        _aiExplanationState.update {
            it.copy(
                loadingQuestionId = question.id,
                errors = it.errors - question.id
            )
        }

        viewModelScope.launch {
            val prefs = preferences.value
            try {
                val explanation = geminiClient.explainQuestion(
                    apiKey = prefs.geminiApiKey,
                    question = question,
                    selectedOptionIndex = selectedIndex,
                    language = prefs.language
                )
                _aiExplanationState.update {
                    it.copy(
                        explanations = it.explanations + (question.id to explanation),
                        loadingQuestionId = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val err = e.message ?: "Failed to load AI explanation"
                _aiExplanationState.update {
                    it.copy(
                        loadingQuestionId = null,
                        errors = it.errors + (question.id to err)
                    )
                }
            }
        }
    }

    fun clearAiGeneratorError() {
        _aiGeneratorState.update { it.copy(errorMessage = null) }
    }

    fun generateAiMcqQuiz(
        subject: SubjectId,
        difficulty: QuizDifficulty,
        count: Int,
        onReady: () -> Unit
    ) {
        if (_aiGeneratorState.value.isGenerating) return
        _aiGeneratorState.value = AiGeneratorUiState(isGenerating = true)

        viewModelScope.launch {
            val prefs = preferences.value
            try {
                val generated = geminiClient.generateMcqs(
                    apiKey = prefs.geminiApiKey,
                    subject = subject,
                    difficulty = difficulty,
                    count = count,
                    language = prefs.language
                )
                timerJob?.cancel()
                val duration = (generated.size * 50).coerceIn(300, 1800)
                val config = QuizSessionConfig(
                    titleSd = "AI ${subject.titleSd} (${difficulty.labelSd})",
                    titleEn = "AI ${subject.titleEn} (${difficulty.labelEn})",
                    mode = QuizMode.AI_GENERATED,
                    subjectId = subject,
                    durationSeconds = duration
                )
                _quizState.value = ActiveQuizState(
                    config = config,
                    questions = generated,
                    currentIndex = 0,
                    selectedAnswers = emptyMap(),
                    remainingSeconds = duration,
                    totalDurationSeconds = duration,
                    isLoading = false
                )
                _aiGeneratorState.value = AiGeneratorUiState(isGenerating = false)
                startTimer()
                onReady()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiGeneratorState.value = AiGeneratorUiState(
                    isGenerating = false,
                    errorMessage = e.message ?: "Failed to generate MCQs"
                )
            }
        }
    }

    fun toggleLectureWatched(lectureId: Int, watched: Boolean) {
        viewModelScope.launch {
            repository.toggleLectureWatched(lectureId, watched)
        }
    }

    fun addAdminLecture(
        subject: SubjectId,
        title: String,
        teacherName: String,
        duration: String,
        youtubeUrl: String,
        description: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.addAdminLecture(subject, title, teacherName, duration, youtubeUrl, description)
            res.fold(
                onSuccess = {
                    val msg = if (preferences.value.language == AppLanguage.SINDHI) {
                        "نئون ليڪچر محفوظ ٿي ويو"
                    } else {
                        "Lecture added successfully"
                    }
                    _toastMessage.value = msg
                    onResult(true, msg)
                },
                onFailure = { onResult(false, it.message ?: "Unable to add lecture") }
            )
        }
    }

    fun addAdminMcq(
        subject: SubjectId,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanation: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.addAdminMcq(
                subject, questionText, optionA, optionB, optionC, optionD, correctIndex, explanation
            )
            res.fold(
                onSuccess = {
                    val msg = if (preferences.value.language == AppLanguage.SINDHI) {
                        "نئون MCQ محفوظ ٿي ويو"
                    } else {
                        "MCQ added successfully"
                    }
                    _toastMessage.value = msg
                    onResult(true, msg)
                },
                onFailure = { onResult(false, it.message ?: "Unable to add MCQ") }
            )
        }
    }

    fun exportLecturesJson(onReady: (String) -> Unit) {
        viewModelScope.launch { onReady(repository.exportLecturesJson()) }
    }

    fun exportQuestionsJson(onReady: (String) -> Unit) {
        viewModelScope.launch { onReady(repository.exportQuestionsJson()) }
    }

    fun changePassword(current: String, newPassword: String, onResult: (Boolean, String) -> Unit) {
        val userId = currentUser.value?.id
        if (userId == null) {
            onResult(false, "Please sign in first")
            return
        }
        viewModelScope.launch {
            val result = repository.changePassword(userId, current, newPassword)
            result.fold(
                onSuccess = { onResult(true, "Password updated successfully") },
                onFailure = { onResult(false, it.message ?: "Unable to update password") }
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                "نتيجن جي تاريخ صاف ڪئي وئي"
            } else {
                "Attempt history cleared"
            }
        }
    }

    fun startSubjectQuiz(subject: SubjectId, onReady: () -> Unit) {
        startQuiz(
            QuizSessionConfig(
                titleSd = subject.titleSd,
                titleEn = subject.titleEn,
                mode = QuizMode.MCQS_PRACTICE,
                subjectId = subject,
                durationSeconds = 600
            ),
            onReady = onReady
        )
    }

    fun startCategoryQuiz(category: ExamCategoryId, onReady: () -> Unit) {
        startQuiz(
            QuizSessionConfig(
                titleSd = category.titleSd,
                titleEn = category.titleEn,
                mode = QuizMode.MOCK_TEST,
                categoryId = category,
                durationSeconds = 900
            ),
            onReady = onReady
        )
    }

    fun startModeQuiz(mode: QuizMode, onReady: () -> Unit) {
        val config = when (mode) {
            QuizMode.MCQS_PRACTICE -> QuizSessionConfig(
                titleSd = "MCQs مشق",
                titleEn = "MCQs Practice",
                mode = mode,
                durationSeconds = 1200
            )
            QuizMode.MOCK_TEST -> QuizSessionConfig(
                titleSd = "مڪمل Mock Test",
                titleEn = "Full Mock Test",
                mode = mode,
                durationSeconds = 1200
            )
            QuizMode.PAST_PAPERS -> QuizSessionConfig(
                titleSd = "گذريل پيپرز",
                titleEn = "Past Papers",
                mode = mode,
                durationSeconds = 1200
            )
            QuizMode.BOOKMARKS -> QuizSessionConfig(
                titleSd = "پسنديده سوال",
                titleEn = "Saved Questions",
                mode = mode,
                durationSeconds = 900
            )
            QuizMode.AI_GENERATED -> QuizSessionConfig(
                titleSd = "AI نوان سوال",
                titleEn = "AI Generated Quiz",
                mode = mode,
                durationSeconds = 900
            )
        }
        startQuiz(config, onReady = onReady)
    }

    fun retryLastQuiz(onReady: () -> Unit) {
        val current = _quizState.value
        val cfg = current.config ?: return
        if (cfg.mode == QuizMode.AI_GENERATED && current.questions.isNotEmpty()) {
            timerJob?.cancel()
            val duration = (current.questions.size * 50).coerceIn(300, 1800)
            _quizState.value = ActiveQuizState(
                config = cfg,
                questions = current.questions,
                currentIndex = 0,
                selectedAnswers = emptyMap(),
                remainingSeconds = duration,
                totalDurationSeconds = duration,
                isLoading = false,
                isFinished = false,
                resultAttempt = null,
                resultSaved = false
            )
            startTimer()
            onReady()
        } else {
            startQuiz(cfg, onReady = onReady)
        }
    }

    private fun startQuiz(config: QuizSessionConfig, onReady: () -> Unit) {
        timerJob?.cancel()
        viewModelScope.launch {
            _quizState.value = ActiveQuizState(config = config, isLoading = true)
            val loaded = repository.loadQuestions(config)
            if (loaded.isEmpty()) {
                _quizState.value = ActiveQuizState(isLoading = false)
                _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                    "هن سيڪشن ۾ اڃا سوال موجود نه آهن"
                } else {
                    "No questions saved in this section yet"
                }
                return@launch
            }
            val duration = (loaded.size * 45).coerceIn(300, 1800)
            _quizState.value = ActiveQuizState(
                config = config,
                questions = loaded,
                currentIndex = 0,
                selectedAnswers = emptyMap(),
                remainingSeconds = duration,
                totalDurationSeconds = duration,
                isLoading = false
            )
            startTimer()
            onReady()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = _quizState.value
                if (current.isFinished || current.questions.isEmpty()) break
                if (current.remainingSeconds <= 1) {
                    finishQuiz()
                    break
                } else {
                    _quizState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
                }
            }
        }
    }

    fun selectOption(optionIndex: Int) {
        val current = _quizState.value
        val question = current.currentQuestion ?: return
        if (current.selectedAnswers.containsKey(question.id)) return // lock choice for instant feedback
        _quizState.update {
            it.copy(selectedAnswers = it.selectedAnswers + (question.id to optionIndex))
        }
    }

    fun nextQuestion(onFinished: () -> Unit) {
        val current = _quizState.value
        if (current.currentIndex < current.questions.lastIndex) {
            _quizState.update { it.copy(currentIndex = it.currentIndex + 1) }
        } else {
            finishQuiz()
            onFinished()
        }
    }

    fun previousQuestion() {
        _quizState.update {
            if (it.currentIndex > 0) it.copy(currentIndex = it.currentIndex - 1) else it
        }
    }

    fun toggleBookmarkCurrent() {
        val current = _quizState.value
        val question = current.currentQuestion ?: return
        val newValue = !question.isBookmarked
        viewModelScope.launch {
            repository.toggleBookmark(question.id, newValue)
            _quizState.update { state ->
                state.copy(
                    questions = state.questions.map { q ->
                        if (q.id == question.id) q.copy(isBookmarked = newValue) else q
                    }
                )
            }
        }
    }

    fun toggleBookmarkById(questionId: Int, currentBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(questionId, !currentBookmarked)
        }
    }

    fun finishQuiz() {
        timerJob?.cancel()
        val state = _quizState.value
        if (state.questions.isEmpty() || state.isFinished) return
        val cfg = state.config ?: return
        val total = state.questions.size
        val correct = state.questions.count { q -> state.selectedAnswers[q.id] == q.correctIndex }
        val wrong = total - correct
        val percentage = if (total > 0) (correct * 100) / total else 0
        val elapsed = (state.totalDurationSeconds - state.remainingSeconds).coerceAtLeast(10)

        val attempt = TestAttemptEntity(
            titleSd = cfg.titleSd,
            titleEn = cfg.titleEn,
            subjectId = cfg.subjectId?.name,
            categoryId = cfg.categoryId?.name,
            mode = cfg.mode.name,
            totalQuestions = total,
            correctCount = correct,
            wrongCount = wrong,
            percentage = percentage,
            durationSeconds = elapsed
        )

        _quizState.update {
            it.copy(
                isFinished = true,
                resultAttempt = attempt,
                resultSaved = true
            )
        }

        viewModelScope.launch {
            repository.saveAttempt(attempt)
        }
    }

    fun stopQuizTimer() {
        timerJob?.cancel()
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
