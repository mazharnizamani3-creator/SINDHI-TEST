package com.example.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

data class AiChatMessage(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

enum class QuizDifficulty(val labelSd: String, val labelEn: String, val promptLabel: String) {
    EASY("آسان", "Easy", "Easy (basic factual recall)"),
    MEDIUM("وچولي", "Medium", "Medium (standard STS/SPSC/IBA Sukkur level)"),
    HARD("ڏکيو", "Hard", "Hard (analytical & competitive exam level)");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) labelSd else labelEn
}

sealed class GeminiException(message: String) : Exception(message) {
    class MissingApiKey(message: String) : GeminiException(message)
    class NetworkError(message: String) : GeminiException(message)
    class InvalidKeyOrRequest(val code: Int, message: String) : GeminiException(message)
    class TransientServerError(val code: Int, message: String) : GeminiException(message)
    class ParseError(message: String) : GeminiException(message)
}

class GeminiApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    companion object {
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L
    }

    suspend fun askTutor(
        apiKey: String,
        history: List<AiChatMessage>,
        userMessage: String,
        language: AppLanguage
    ): String {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            throw GeminiException.MissingApiKey(missingKeyMessage(language))
        }

        val systemInstruction = """
            You are "AI استاد" (AI Ustad), a warm, knowledgeable exam preparation tutor for Sindh Test Tayari (STS, SPSC, Sindh Police, PST/JEST Teaching, IBA Sukkur, and other Pakistan government exams).
            Always reply in the exact language the student used (Sindhi, Urdu, or English). If unsure, prefer easy, clear Sindhi.
            Format answers clearly with short headings, bullet points, bold key facts, and 1 practical exam tip at the end. Keep explanations concise, accurate, and easy to memorize.
        """.trimIndent()

        val contents = JSONArray()
        history.filterNot { it.isError }.takeLast(8).forEach { msg ->
            contents.put(
                JSONObject().apply {
                    put("role", if (msg.isUser) "user" else "model")
                    put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                }
            )
        }
        contents.put(
            JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
            }
        )

        return callWithFallback(
            apiKey = cleanKey,
            language = language,
            systemInstruction = systemInstruction,
            contents = contents,
            responseSchema = null,
            maxOutputTokens = 2048
        )
    }

    suspend fun explainQuestion(
        apiKey: String,
        question: QuestionEntity,
        selectedOptionIndex: Int?,
        language: AppLanguage
    ): String {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            throw GeminiException.MissingApiKey(missingKeyMessage(language))
        }

        val options = question.options(language)
        val correctText = options.getOrElse(question.correctIndex) { "" }
        val userChoiceText = selectedOptionIndex?.let { options.getOrElse(it) { "" } } ?: "Not selected yet"
        val letters = listOf("A", "B", "C", "D")
        val optionsBlock = options.mapIndexed { idx, opt -> "${letters[idx]}. $opt" }.joinToString("\n")

        val prompt = """
            Explain this Sindh competitive exam MCQ clearly in easy, simple Sindhi (سنڌي).
            Question: ${question.questionText(language)}
            Options:
            $optionsBlock
            Correct Option: ${letters.getOrElse(question.correctIndex) { "A" }}. $correctText
            Student's Selection: $userChoiceText

            Structure your reply concisely with these 3 short sections using bullet points:
            1) صحيح جواب ڇو درست آهي؟ (Why the correct option is right)
            2) ٻيا آپشن ڇو غلط آهن؟ (Brief reason why each of the other 3 options is wrong)
            3) ياد رکڻ جو آسان طريقو (1 short, catchy memory trick in easy Sindhi)
        """.trimIndent()

        val contents = JSONArray().put(
            JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            }
        )

        return callWithFallback(
            apiKey = cleanKey,
            language = language,
            systemInstruction = "You are a helpful Sindhi exam mentor for STS, SPSC, Sindh Police, Teaching, and IBA Sukkur exams. Write naturally in accurate Sindhi script.",
            contents = contents,
            responseSchema = null,
            maxOutputTokens = 2048
        )
    }

    suspend fun generateMcqs(
        apiKey: String,
        subject: SubjectId,
        difficulty: QuizDifficulty,
        count: Int,
        language: AppLanguage
    ): List<QuestionEntity> {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            throw GeminiException.MissingApiKey(missingKeyMessage(language))
        }

        val clampedCount = count.coerceIn(3, 10)
        val prompt = """
            Generate exactly $clampedCount authentic, factually verified multiple-choice questions (MCQs) for Pakistan / Sindh competitive exams (STS, SPSC, Sindh Police, PST/JEST Teaching, IBA Sukkur).
            Subject: ${subject.titleEn} (${subject.subtitleEn})
            Difficulty: ${difficulty.promptLabel}
            Provide each question, all 4 options, and the explanation in BOTH accurate Sindhi (سنڌي script) AND crisp English.
            Ensure correctIndex is strictly between 0 and 3 matching the single unambiguously correct answer.
            Do NOT repeat cliché questions; keep them exam-relevant and distinct.
        """.trimIndent()

        val questionItemSchema = JSONObject().apply {
            put("type", "OBJECT")
            put("properties", JSONObject().apply {
                put("questionSd", JSONObject().put("type", "STRING"))
                put("questionEn", JSONObject().put("type", "STRING"))
                put("optionsSd", JSONObject().apply {
                    put("type", "ARRAY")
                    put("items", JSONObject().put("type", "STRING"))
                })
                put("optionsEn", JSONObject().apply {
                    put("type", "ARRAY")
                    put("items", JSONObject().put("type", "STRING"))
                })
                put("correctIndex", JSONObject().put("type", "INTEGER"))
                put("explanationSd", JSONObject().put("type", "STRING"))
                put("explanationEn", JSONObject().put("type", "STRING"))
            })
            put(
                "required",
                JSONArray(
                    listOf(
                        "questionSd",
                        "questionEn",
                        "optionsSd",
                        "optionsEn",
                        "correctIndex",
                        "explanationSd",
                        "explanationEn"
                    )
                )
            )
        }

        val rootSchema = JSONObject().apply {
            put("type", "OBJECT")
            put("properties", JSONObject().apply {
                put("questions", JSONObject().apply {
                    put("type", "ARRAY")
                    put("items", questionItemSchema)
                })
            })
            put("required", JSONArray().put("questions"))
        }

        val contents = JSONArray().put(
            JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            }
        )

        val rawJson = callWithFallback(
            apiKey = cleanKey,
            language = language,
            systemInstruction = "You are a strict bilingual (Sindhi + English) exam question author for Sindh Testing Service (STS) and SPSC. Always output strictly valid JSON conforming to the schema.",
            contents = contents,
            responseSchema = rootSchema,
            maxOutputTokens = 6144
        )

        return parseGeneratedQuestions(rawJson, subject, language)
    }

    private fun parseGeneratedQuestions(
        rawJson: String,
        subject: SubjectId,
        language: AppLanguage
    ): List<QuestionEntity> {
        try {
            val cleaned = rawJson
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val root = JSONObject(cleaned)
            val arr = root.optJSONArray("questions")
                ?: throw GeminiException.ParseError(parseErrorMessage(language))

            val baseId = (System.currentTimeMillis() % 1_000_000).toInt() + 10_000
            val results = mutableListOf<QuestionEntity>()

            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val optsSd = item.optJSONArray("optionsSd") ?: continue
                val optsEn = item.optJSONArray("optionsEn") ?: continue
                if (optsSd.length() < 4 || optsEn.length() < 4) continue

                val correctIdx = item.optInt("correctIndex", 0).coerceIn(0, 3)
                results.add(
                    QuestionEntity(
                        id = baseId + i,
                        subjectId = subject.name,
                        categoryId = ExamCategoryId.STS.name,
                        questionSd = item.optString("questionSd").ifBlank { item.optString("questionEn") },
                        questionEn = item.optString("questionEn").ifBlank { item.optString("questionSd") },
                        optionASd = optsSd.optString(0),
                        optionBSd = optsSd.optString(1),
                        optionCSd = optsSd.optString(2),
                        optionDSd = optsSd.optString(3),
                        optionAEn = optsEn.optString(0),
                        optionBEn = optsEn.optString(1),
                        optionCEn = optsEn.optString(2),
                        optionDEn = optsEn.optString(3),
                        correctIndex = correctIdx,
                        explanationSd = item.optString("explanationSd").ifBlank { item.optString("explanationEn") },
                        explanationEn = item.optString("explanationEn").ifBlank { item.optString("explanationSd") },
                        isPastPaper = false,
                        pastPaperYear = null,
                        isBookmarked = false
                    )
                )
            }

            if (results.isEmpty()) {
                throw GeminiException.ParseError(parseErrorMessage(language))
            }
            return results
        } catch (e: GeminiException) {
            throw e
        } catch (e: Exception) {
            throw GeminiException.ParseError(parseErrorMessage(language))
        }
    }

    private suspend fun callWithFallback(
        apiKey: String,
        language: AppLanguage,
        systemInstruction: String,
        contents: JSONArray,
        responseSchema: JSONObject?,
        maxOutputTokens: Int
    ): String {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                executeGenerateContent(
                    model = PRIMARY_MODEL,
                    thinkingLevel = "LOW",
                    apiKey = apiKey,
                    language = language,
                    systemInstruction = systemInstruction,
                    contents = contents,
                    responseSchema = responseSchema,
                    maxOutputTokens = maxOutputTokens
                )
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
        } catch (e: CancellationException) {
            throw e
        } catch (e: GeminiException.TransientServerError) {
            // Fall through to lighter fast model on 429/503/504
        } catch (e: GeminiException) {
            throw e
        }

        return try {
            withTimeout(FALLBACK_TIMEOUT_MS) {
                executeGenerateContent(
                    model = FALLBACK_MODEL,
                    thinkingLevel = "MINIMAL",
                    apiKey = apiKey,
                    language = language,
                    systemInstruction = systemInstruction,
                    contents = contents,
                    responseSchema = responseSchema,
                    maxOutputTokens = maxOutputTokens
                )
            }
        } catch (e: TimeoutCancellationException) {
            throw GeminiException.NetworkError(timeoutMessage(language))
        }
    }

    private suspend fun executeGenerateContent(
        model: String,
        thinkingLevel: String,
        apiKey: String,
        language: AppLanguage,
        systemInstruction: String,
        contents: JSONArray,
        responseSchema: JSONObject?,
        maxOutputTokens: Int
    ): String = withContext(Dispatchers.IO) {
        val generationConfig = JSONObject().apply {
            put("maxOutputTokens", maxOutputTokens)
            put("temperature", if (responseSchema != null) 0.5 else 0.7)
            put("thinkingConfig", JSONObject().put("thinkingLevel", thinkingLevel))
            if (responseSchema != null) {
                put("responseMimeType", "application/json")
                put("responseSchema", responseSchema)
            }
        }

        val payload = JSONObject().apply {
            put(
                "system_instruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            )
            put("contents", contents)
            put("generationConfig", generationConfig)
        }

        val request = Request.Builder()
            .url("$BASE_URL/$model:generateContent")
            .header("x-goog-api-key", apiKey)
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val serverMsg = extractErrorMessage(bodyString)
                    when (response.code) {
                        400, 401, 403 -> throw GeminiException.InvalidKeyOrRequest(
                            response.code,
                            invalidKeyMessage(language, serverMsg)
                        )
                        429, 500, 502, 503, 504 -> throw GeminiException.TransientServerError(
                            response.code,
                            busyServerMessage(language, response.code)
                        )
                        else -> throw GeminiException.InvalidKeyOrRequest(
                            response.code,
                            serverMsg.ifBlank { "HTTP ${response.code}" }
                        )
                    }
                }

                val root = JSONObject(bodyString)
                val candidates = root.optJSONArray("candidates")
                val first = candidates?.optJSONObject(0)
                val parts = first?.optJSONObject("content")?.optJSONArray("parts")
                val textBuilder = StringBuilder()
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        val part = parts.optJSONObject(i) ?: continue
                        if (!part.optBoolean("thought", false)) {
                            val t = part.optString("text", "")
                            if (t.isNotEmpty()) textBuilder.append(t)
                        }
                    }
                }
                val result = textBuilder.toString().trim()
                if (result.isBlank()) {
                    throw GeminiException.ParseError(parseErrorMessage(language))
                }
                result
            }
        } catch (e: GeminiException) {
            throw e
        } catch (e: UnknownHostException) {
            throw GeminiException.NetworkError(offlineMessage(language))
        } catch (e: SocketTimeoutException) {
            throw GeminiException.TransientServerError(504, timeoutMessage(language))
        } catch (e: IOException) {
            throw GeminiException.NetworkError(offlineMessage(language))
        }
    }

    private fun extractErrorMessage(body: String): String {
        return try {
            JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    private fun missingKeyMessage(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) {
            "پهريان سيٽنگز (Settings) ۾ پنهنجي Gemini API Key داخل ڪريو."
        } else {
            "Please add your Gemini API Key inside Settings first."
        }

    private fun invalidKeyMessage(lang: AppLanguage, detail: String): String {
        val base = if (lang == AppLanguage.SINDHI) {
            "API Key غلط آهي يا رسائي رد ٿي وئي. مهرباني ڪري سيٽنگز ۾ چيڪ ڪريو."
        } else {
            "Invalid API key or request rejected. Please verify your key in Settings."
        }
        return if (detail.isNotBlank()) "$base\n($detail)" else base
    }

    private fun busyServerMessage(lang: AppLanguage, code: Int): String =
        if (lang == AppLanguage.SINDHI) {
            "AI سرور هن وقت مصروف آهي (ڪوڊ $code). ٿوري دير کانپوءِ ٻيهر ڪوشش ڪريو."
        } else {
            "Gemini server is busy or rate-limited (HTTP $code). Please try again shortly."
        }

    private fun offlineMessage(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) {
            "انٽرنيٽ ڪنيڪشن نه آهي. مهرباني ڪري نيٽ چيڪ ڪري ٻيهر ڪوشش ڪريو."
        } else {
            "No internet connection. Please check your network and try again."
        }

    private fun timeoutMessage(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) {
            "AI جواب ۾ گهڻو وقت لڳو. مهرباني ڪري ٻيهر ڪوشش ڪريو."
        } else {
            "The AI request timed out. Please try again."
        }

    private fun parseErrorMessage(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) {
            "AI جو جواب سمجهي نه سگهيو. مهرباني ڪري ٻيهر ڪوشش ڪريو."
        } else {
            "Could not parse the AI response. Please try again."
        }
}
