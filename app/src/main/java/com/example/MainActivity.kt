package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppLanguage
import com.example.data.QuizMode
import com.example.ui.AppViewModel
import com.example.ui.components.NavRoutes
import com.example.ui.components.SindhBottomNavBar
import com.example.ui.screens.AdminContentManagerDialog
import com.example.ui.screens.AdminPinDialog
import com.example.ui.screens.AiMcqGeneratorDialog
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LecturesScreen
import com.example.ui.screens.McqPracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TopicsScreen
import com.example.ui.theme.SindhTestTayariTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel()
            SindhTestTayariApp(viewModel = viewModel)
        }
    }
}

@Composable
fun SindhTestTayariApp(viewModel: AppViewModel) {
    val context = LocalContext.current
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val studySummary by viewModel.studySummary.collectAsStateWithLifecycle()
    val allAttempts by viewModel.allAttempts.collectAsStateWithLifecycle()
    val bookmarkedQuestions by viewModel.bookmarkedQuestions.collectAsStateWithLifecycle()
    val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
    val allLectures by viewModel.allLectures.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val authFeedback by viewModel.authFeedback.collectAsStateWithLifecycle()
    val aiTutorState by viewModel.aiTutorState.collectAsStateWithLifecycle()
    val aiExplanationState by viewModel.aiExplanationState.collectAsStateWithLifecycle()
    val aiGeneratorState by viewModel.aiGeneratorState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    var showAiGeneratorDialog by remember { mutableStateOf(false) }
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var showAdminManagerDialog by remember { mutableStateOf(false) }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    val questionCountsBySubject = allQuestions.groupingBy { it.subjectId }.eachCount()

    SindhTestTayariTheme(
        darkTheme = preferences.darkMode,
        isSindhi = preferences.language == AppLanguage.SINDHI
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: NavRoutes.SPLASH

        val showBottomBar = currentRoute in setOf(
            NavRoutes.HOME,
            NavRoutes.TOPICS,
            NavRoutes.PROFILE,
            NavRoutes.SETTINGS
        )

        val navigateTopLevel: (String) -> Unit = { target ->
            if (currentRoute != target) {
                navController.navigate(target) {
                    popUpTo(NavRoutes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (showBottomBar) {
                    SindhBottomNavBar(
                        currentRoute = currentRoute,
                        language = preferences.language,
                        onNavigate = navigateTopLevel
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.SPLASH
                ) {
                    composable(NavRoutes.SPLASH) {
                        SplashScreen(
                            language = preferences.language,
                            onTimeout = {
                                val target = if (preferences.isLoggedIn) NavRoutes.HOME else NavRoutes.AUTH
                                navController.navigate(target) {
                                    popUpTo(NavRoutes.SPLASH) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(NavRoutes.AUTH) {
                        AuthScreen(
                            language = preferences.language,
                            feedback = authFeedback,
                            onLogin = { id, pass ->
                                viewModel.login(id, pass) {
                                    navController.navigate(NavRoutes.HOME) {
                                        popUpTo(NavRoutes.AUTH) { inclusive = true }
                                    }
                                }
                            },
                            onRegister = { name, id, pass ->
                                viewModel.register(name, id, pass) {
                                    navController.navigate(NavRoutes.HOME) {
                                        popUpTo(NavRoutes.AUTH) { inclusive = true }
                                    }
                                }
                            },
                            onGuestLogin = {
                                viewModel.loginAsGuest {
                                    navController.navigate(NavRoutes.HOME) {
                                        popUpTo(NavRoutes.AUTH) { inclusive = true }
                                    }
                                }
                            },
                            onToggleLanguage = {
                                val next = if (preferences.language == AppLanguage.SINDHI) {
                                    AppLanguage.ENGLISH
                                } else {
                                    AppLanguage.SINDHI
                                }
                                viewModel.setLanguage(next)
                            },
                            onClearError = { viewModel.clearAuthError() }
                        )
                    }

                    composable(NavRoutes.HOME) {
                        HomeScreen(
                            language = preferences.language,
                            studySummary = studySummary,
                            bookmarkedCount = bookmarkedQuestions.size,
                            lecturesCount = allLectures.size,
                            onOpenMcqs = { navigateTopLevel(NavRoutes.TOPICS) },
                            onOpenMockTest = {
                                viewModel.startModeQuiz(QuizMode.MOCK_TEST) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenPastPapers = {
                                viewModel.startModeQuiz(QuizMode.PAST_PAPERS) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenProgress = { navigateTopLevel(NavRoutes.PROFILE) },
                            onOpenLectures = { navController.navigate(NavRoutes.LECTURES) },
                            onOpenCategory = { category ->
                                viewModel.startCategoryQuiz(category) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenAiTutor = { navController.navigate(NavRoutes.AI_TUTOR) },
                            onOpenAiGenerator = {
                                viewModel.clearAiGeneratorError()
                                showAiGeneratorDialog = true
                            },
                            onOpenSettings = { navigateTopLevel(NavRoutes.SETTINGS) },
                            onToggleLanguage = {
                                val next = if (preferences.language == AppLanguage.SINDHI) {
                                    AppLanguage.ENGLISH
                                } else {
                                    AppLanguage.SINDHI
                                }
                                viewModel.setLanguage(next)
                            }
                        )
                    }

                    composable(NavRoutes.LECTURES) {
                        LecturesScreen(
                            language = preferences.language,
                            lectures = allLectures,
                            onBack = { navController.popBackStack() },
                            onToggleWatched = { id, watched ->
                                viewModel.toggleLectureWatched(id, watched)
                            }
                        )
                    }

                    composable(NavRoutes.TOPICS) {
                        TopicsScreen(
                            language = preferences.language,
                            questionCountsBySubject = questionCountsBySubject,
                            onBack = { navigateTopLevel(NavRoutes.HOME) },
                            onSelectSubject = { subject ->
                                viewModel.startSubjectQuiz(subject) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onStartMockTest = {
                                viewModel.startModeQuiz(QuizMode.MOCK_TEST) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenAiGenerator = {
                                viewModel.clearAiGeneratorError()
                                showAiGeneratorDialog = true
                            },
                            onOpenAiTutor = { navController.navigate(NavRoutes.AI_TUTOR) }
                        )
                    }

                    composable(NavRoutes.AI_TUTOR) {
                        AiTutorScreen(
                            language = preferences.language,
                            hasApiKey = preferences.geminiApiKey.isNotBlank(),
                            state = aiTutorState,
                            onBack = { navController.popBackStack() },
                            onSendMessage = { viewModel.sendTutorMessage(it) },
                            onClearChat = { viewModel.clearTutorChat() },
                            onOpenSettings = { navigateTopLevel(NavRoutes.SETTINGS) }
                        )
                    }

                    composable(NavRoutes.PRACTICE) {
                        LaunchedEffect(quizState.isFinished) {
                            if (quizState.isFinished &&
                                quizState.resultAttempt != null &&
                                navController.currentDestination?.route == NavRoutes.PRACTICE
                            ) {
                                navController.navigate(NavRoutes.RESULTS) {
                                    popUpTo(NavRoutes.PRACTICE) { inclusive = true }
                                }
                            }
                        }
                        McqPracticeScreen(
                            language = preferences.language,
                            darkTheme = preferences.darkMode,
                            quizState = quizState,
                            aiExplanationState = aiExplanationState,
                            onSelectOption = { idx -> viewModel.selectOption(idx) },
                            onNextQuestion = { viewModel.nextQuestion {} },
                            onToggleBookmark = { viewModel.toggleBookmarkCurrent() },
                            onExplainWithAi = { question, selectedIdx ->
                                viewModel.explainQuestionWithAi(question, selectedIdx)
                            },
                            onOpenSettings = {
                                viewModel.stopQuizTimer()
                                navigateTopLevel(NavRoutes.SETTINGS)
                            },
                            onExitConfirmed = {
                                viewModel.stopQuizTimer()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(NavRoutes.RESULTS) {
                        ResultsScreen(
                            language = preferences.language,
                            attempt = quizState.resultAttempt,
                            onTryAgain = {
                                viewModel.retryLastQuiz {
                                    navController.navigate(NavRoutes.PRACTICE) {
                                        popUpTo(NavRoutes.RESULTS) { inclusive = true }
                                    }
                                }
                            },
                            onOpenHistory = {
                                navController.navigate(NavRoutes.HISTORY) {
                                    popUpTo(NavRoutes.RESULTS) { inclusive = true }
                                }
                            },
                            onBackHome = {
                                navController.navigate(NavRoutes.HOME) {
                                    popUpTo(NavRoutes.HOME) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(NavRoutes.PROFILE) {
                        ProfileScreen(
                            language = preferences.language,
                            user = currentUser,
                            summary = studySummary,
                            bookmarkedCount = bookmarkedQuestions.size,
                            onOpenHistory = { navController.navigate(NavRoutes.HISTORY) },
                            onOpenBookmarks = { navController.navigate(NavRoutes.BOOKMARKS) },
                            onOpenSettings = { navigateTopLevel(NavRoutes.SETTINGS) }
                        )
                    }

                    composable(NavRoutes.BOOKMARKS) {
                        BookmarksScreen(
                            language = preferences.language,
                            bookmarkedQuestions = bookmarkedQuestions,
                            onBack = { navController.popBackStack() },
                            onRemoveBookmark = { q -> viewModel.toggleBookmarkById(q.id, q.isBookmarked) },
                            onPracticeBookmarks = {
                                viewModel.startModeQuiz(QuizMode.BOOKMARKS) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            }
                        )
                    }

                    composable(NavRoutes.HISTORY) {
                        HistoryScreen(
                            language = preferences.language,
                            attempts = allAttempts,
                            onBack = { navController.popBackStack() },
                            onClearHistory = { viewModel.clearHistory() }
                        )
                    }

                    composable(NavRoutes.SETTINGS) {
                        SettingsScreen(
                            preferences = preferences,
                            releaseInfo = viewModel.releaseInfo,
                            mcqsCount = allQuestions.size,
                            lecturesCount = allLectures.size,
                            pastPapersCount = viewModel.pastPapers.size,
                            onBack = { navigateTopLevel(NavRoutes.HOME) },
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onNotificationsToggle = { viewModel.setNotificationsEnabled(it) },
                            onDarkModeToggle = { viewModel.setDarkMode(it) },
                            onOfflineModeToggle = { viewModel.setOfflineModeEnabled(it) },
                            onSaveApiKey = { viewModel.saveGeminiApiKey(it) },
                            onOpenAdmin = { showAdminPinDialog = true },
                            onChangePassword = { curr, newP, cb ->
                                viewModel.changePassword(curr, newP) { ok, msg ->
                                    cb(ok, msg)
                                    viewModel.showToast(msg)
                                }
                            },
                            onLogout = {
                                viewModel.logout {
                                    navController.navigate(NavRoutes.AUTH) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }
                }
            }

            if (showAiGeneratorDialog) {
                AiMcqGeneratorDialog(
                    language = preferences.language,
                    hasApiKey = preferences.geminiApiKey.isNotBlank(),
                    state = aiGeneratorState,
                    onDismiss = { showAiGeneratorDialog = false },
                    onGenerate = { subject, difficulty, count ->
                        viewModel.generateAiMcqQuiz(subject, difficulty, count) {
                            showAiGeneratorDialog = false
                            navController.navigate(NavRoutes.PRACTICE)
                        }
                    },
                    onOpenSettings = {
                        showAiGeneratorDialog = false
                        navigateTopLevel(NavRoutes.SETTINGS)
                    }
                )
            }

            if (showAdminPinDialog) {
                AdminPinDialog(
                    language = preferences.language,
                    onDismiss = { showAdminPinDialog = false },
                    onUnlocked = {
                        showAdminPinDialog = false
                        showAdminManagerDialog = true
                    }
                )
            }

            if (showAdminManagerDialog) {
                AdminContentManagerDialog(
                    language = preferences.language,
                    onDismiss = { showAdminManagerDialog = false },
                    onAddLecture = { subj, title, teacher, duration, url, desc, cb ->
                        viewModel.addAdminLecture(subj, title, teacher, duration, url, desc, cb)
                    },
                    onAddMcq = { subj, q, a, b, c, d, idx, exp, cb ->
                        viewModel.addAdminMcq(subj, q, a, b, c, d, idx, exp, cb)
                    },
                    onExportLecturesJson = { cb -> viewModel.exportLecturesJson(cb) },
                    onExportQuestionsJson = { cb -> viewModel.exportQuestionsJson(cb) },
                    onPreviewLectures = {
                        showAdminManagerDialog = false
                        navController.navigate(NavRoutes.LECTURES)
                    },
                    onShowToast = { viewModel.showToast(it) }
                )
            }
        }
    }
}
