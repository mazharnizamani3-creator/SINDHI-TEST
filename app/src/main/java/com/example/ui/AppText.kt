package com.example.ui

import com.example.data.AppLanguage

object AppText {
    fun appName(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "سنڌ ٽيسٽ تياري" else "Sindh Test Tayari"

    fun tagline(lang: AppLanguage) = "Learn • Practice • Succeed"

    fun authTagline(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "تياري اڄ، ڪاميابي سڀاڻي" else "Prepare today, succeed tomorrow"

    fun poweredBy(lang: AppLanguage) = "Powered by Sindh Education"

    fun login(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "لاگ ان" else "Login"
    fun register(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "رجسٽر" else "Register"
    fun fullNameHint(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "مڪمل نالو داخل ڪريو" else "Enter full name"
    fun phoneOrEmailHint(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "موبائل نمبر يا اي ميل داخل ڪريو" else "Enter phone or email"
    fun passwordHint(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "پاسورڊ داخل ڪريو" else "Enter password"
    fun loginButton(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "لاگ ان ڪريو" else "Sign In"
    fun registerButton(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "اڪائونٽ ٺاهيو" else "Create Account"
    fun orText(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "يا" else "OR"
    fun guestButton(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "مهمان طور جاري رکو" else "Continue as Guest"
    fun forgotPassword(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "پاسورڊ وساري ڇڏيو؟" else "Forgot Password?"

    // Home
    fun heroTitle(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "محنت ڪريو...\nڪاميابي حاصل ڪريو" else "Work Hard...\nAchieve Success"
    fun mcqsTitle(lang: AppLanguage) = "MCQs"
    fun mcqsSubtitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "مشقي سوال" else "Practice Qs"
    fun mockTestsTitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "Mock Tests" else "Mock Tests"
    fun mockTestsSubtitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "مڪمل امتحان" else "Full Timed Exam"
    fun pastPapersTitle(lang: AppLanguage) = "Past Papers"
    fun pastPapersSubtitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "گذريل پيپرز" else "2021–2024 Solved"
    fun myProgressTitle(lang: AppLanguage) = "My Progress"
    fun myProgressSubtitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "منهنجو نتيجو" else "Scores & Stats"
    fun studyPackTitle(lang: AppLanguage) = "Study Tips & Guide"
    fun studyPackSubtitle(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "وڌيڪ تياري لاءِ اهم رهنمائي" else "Offline exam strategy & syllabus"
    fun examCategories(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "امتحان جون ڪيٽيگوريون" else "Exam Categories"

    // Bottom Navigation
    fun navHome(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "هوم" else "Home"
    fun navPractice(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "مشق" else "Practice"
    fun navResults(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "نتيجا" else "Results"
    fun navSettings(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "سيٽنگز" else "Settings"

    // Topics
    fun topicsTitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "موضوعات" else "Subjects"
    fun boostPrep(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "تياري کي بهتر بڻايو" else "Start Full Mock Test"

    // MCQ Practice
    fun mcqsPracticeTitle(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "MCQs Practice" else "MCQs Practice"
    fun nextQuestion(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "اڳيون سوال" else "Next"
    fun finishQuiz(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "نتيجو ڏسو" else "Finish Test"
    fun bookmark(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "علامت لڳايو" else "Bookmark"
    fun bookmarked(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "محفوظ ٿيل" else "Saved"

    // Results
    fun fullResult(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "مڪمل نتيجو" else "Test Result"
    fun totalLabel(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "سوال" else "Total"
    fun correctLabel(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "صحيح جواب" else "Correct"
    fun wrongLabel(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "غلط جواب" else "Wrong"
    fun tryAgain(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "ٻيهر ڪوشش ڪريو" else "Try Again"
    fun saveResult(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "نتيجو محفوظ ڪريو" else "Saved to History"
    fun goHome(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "هوم تي واپس" else "Back to Home"

    fun resultBannerMessage(lang: AppLanguage, pct: Int): String = when {
        pct >= 80 -> if (lang == AppLanguage.SINDHI) "تمام سٺو! بهترين ڪيو آهي." else "Excellent! Outstanding performance."
        pct >= 50 -> if (lang == AppLanguage.SINDHI) "سٺي ڪوشش! وڌيڪ مشق ڪريو." else "Good job! Keep practicing to improve."
        else -> if (lang == AppLanguage.SINDHI) "همت نه هاريو! ٻيهر تياري ڪريو." else "Keep going! Review the explanations."
    }

    // Profile
    fun myProfile(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "منهنجو پروفائيل" else "My Profile"
    fun guestMember(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "مهمان شاگرد" else "Guest Learner"
    fun activeLearner(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "تيل تيار شاگرد" else "Verified Learner"
    fun completedTests(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "مڪمل ٽيسٽ" else "Tests Done"
    fun studyTime(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "مطالعي وقت" else "Study Time"
    fun avgScore(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "اوسط نمبر" else "Avg Score"
    fun myResultsMenu(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "منهنجا نتيجا" else "My Results"
    fun favoriteQuestionsMenu(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "پسنديده سوال" else "Saved Questions"
    fun historyMenu(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "تاريخ" else "Attempt History"
    fun settingsMenu(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "سيٽنگز" else "Settings"
    fun contactUsMenu(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "اسان سان رابطو" else "Contact & Support"

    // Settings
    fun settingsTitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "سيٽنگز" else "Settings"
    fun chooseLanguage(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "زبان چونڊيو" else "Language"
    fun notifications(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "اطلاعات" else "Notifications"
    fun darkMode(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "ڊارڪ موڊ" else "Dark Mode"
    fun offlineMode(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "آف لائين موڊ" else "Offline Mode"
    fun changePassword(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "پاسورڊ تبديل ڪريو" else "Change Password"
    fun helpSupport(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "مدد ۽ سپورٽ" else "Help & Support"
    fun aboutApp(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "App بابت" else "About App"
    fun logout(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "لاگ آئوٽ" else "Log Out"

    // AI Features
    fun aiTutorTitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "AI استاد" else "AI Tutor"
    fun aiTutorSubtitle(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "سنڌي، اردو يا انگلش ۾ ڪو به سوال پڇو" else "Ask STS, SPSC, Science, GK or Sindhi questions"
    fun aiInputHint(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "پنهنجو سوال هتي لکو..." else "Ask any exam question..."
    fun aiThinking(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "AI استاد سوچي رهيو آهي..." else "AI Tutor is thinking..."
    fun explainWithAi(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "AI کان وڌيڪ سمجھو" else "Explain with AI"
    fun explainingWithAi(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "AI سمجهائي رهيو آهي..." else "Generating explanation..."
    fun aiGeneratorTitle(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "AI نوان سوال ٺاهيو" else "AI MCQ Generator"
    fun aiGeneratorSubtitle(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "لامحدود تازا MCQs" else "Fresh Gemini-powered MCQs"
    fun generateMcqsButton(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "سوال ٺاهيو ۽ شروع ڪريو" else "Generate & Start Quiz"
    fun generatingMcqs(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "تازا سوال تيار ٿي رهيا آهن..." else "Generating fresh MCQs..."
    fun difficultyLabel(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "سطح چونڊيو" else "Difficulty"
    fun questionCountLabel(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "سوالن جو تعداد" else "Number of Questions"
    fun aiApiKeyTitle(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "AI API Key" else "AI API Key"
    fun aiApiKeyHint(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "پنهنجي Gemini API Key داخل ڪريو" else "Paste your Gemini API key"
    fun aiApiKeyHelper(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) {
            "مفت Gemini API Key گوگل AI Studio مان حاصل ڪريو (aistudio.google.com). هي key صرف توهان جي ڊوائس تي محفوظ رهي ٿي."
        } else {
            "Get a free Gemini API key from Google AI Studio (aistudio.google.com). Saved locally on your device only."
        }
    fun aiKeyMissingBanner(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) {
            "AI فيچرز هلائڻ لاءِ سيٽنگز ۾ Gemini API Key داخل ڪريو."
        } else {
            "Add your Gemini API key in Settings to unlock AI features."
        }
    fun openSettingsAction(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) "سيٽنگز کوليو" else "Open Settings"
    fun saveKey(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "محفوظ ڪريو" else "Save"
    fun clearKey(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "صاف ڪريو" else "Clear"
    fun clearChat(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "چيٽ صاف ڪريو" else "Clear Chat"

    // Lectures
    fun lecturesTitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "ليڪچرز" else "Lectures"
    fun lecturesSubtitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "وڊيو ڪورسز" else "Video Courses"
    fun allSubjectsFilter(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "سڀ" else "All"
    fun markAsWatched(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "ڏٺو ويو" else "Watched"
    fun watchNow(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "وڊيو هلايو" else "Watch Lecture"
    fun openInYouTube(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "YouTube تي کوليو" else "Open in YouTube"

    // Admin & Version Updates
    fun adminMenuTitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "Admin / نئون مواد شامل ڪريو" else "Admin / Add Content"
    fun adminPinTitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "Admin PIN داخل ڪريو" else "Enter Admin PIN"
    fun versionCardTitle(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "App ورجن ۽ اپڊيٽس" else "App Version & Updates"
    fun checkUpdatesButton(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) "اپڊيٽس چيڪ ڪريو / نوان فيچرز" else "Check for Updates / What's New"
}
