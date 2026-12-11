package com.example.ai

import android.util.Base64
import com.example.curriculum.DifficultyTier
import com.example.curriculum.PracticeQuestion
import com.example.curriculum.QuestionType
import com.example.curriculum.TopicDefinition
import com.example.data.local.LearningCycleStage
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiInlineData(
    @Json(name = "mimeType") val mimeType: String,
    @Json(name = "data") val data: String
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String? = null,
    @Json(name = "inlineData") val inlineData: GeminiInlineData? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "role") val role: String = "user",
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @Json(name = "temperature") val temperature: Double = 0.6,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int = 700
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig = GeminiGenerationConfig()
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(@Json(name = "content") val content: GeminiContent?)

@JsonClass(generateAdapter = true)
data class GeminiResponse(@Json(name = "candidates") val candidates: List<GeminiCandidate>?)

interface GeminiApiService {
    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body body: GeminiRequest
    ): GeminiResponse
}

class GeminiRestAiProvider(
    private val apiKeyProvider: () -> String
) : AiCoachProvider {

    override val providerName: String = "Gemini 2.5 Flash"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    private val service: GeminiApiService = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(GeminiApiService::class.java)

    override suspend fun generateTutorReply(
        userMessage: String,
        context: CoachContext
    ): TutorReply {
        val key = apiKeyProvider()
        val systemPrompt = buildString {
            appendLine("You are CogniCoach, an expert Grade ${context.grade} ${context.topic.subjectName} learning coach for ${context.boardName}.")
            appendLine("Topic: ${context.topic.title}. Objective: ${context.topic.lesson.learningObjective}")
            appendLine("Student: ${context.studentName}, Region/Nationality: ${context.regionName}, Preferred Language: ${context.languageName} (${context.languageCode}).")
            appendLine("Diagnosed Level: ${context.diagnosedLevel.label}, Current Learning Cycle Stage: ${context.currentStage.label}.")
            if (context.recentMistakes.isNotEmpty()) {
                appendLine("Known recurring misconceptions to address gently: ${context.recentMistakes.joinToString("; ")}")
            }
            appendLine("PEDAGOGICAL & LANGUAGE RULES:")
            appendLine("1. Respond in ${context.languageName} (${context.languageCode}) using natural phrasing suitable for ${context.regionName}, keeping key scientific formulas clear.")
            appendLine("2. Follow DIAGNOSE -> EXPLAIN -> PRACTICE -> EVALUATE -> ADAPT -> REVISE.")
            appendLine("3. Never pretend an incorrect answer is right. Correct gently and explain WHY.")
            appendLine("4. Never just hand over final homework answers when a Socratic hint helps the student reason.")
            appendLine("5. Use clear, step-by-step explanations and relatable real-world examples from ${context.regionName}.")
            appendLine("6. Keep response concise (under 150 words) and end with ONE check-for-understanding question or next step.")
            appendLine("7. Include optional tags on separate final lines if helpful:")
            appendLine("STAGE: [DIAGNOSE|EXPLAIN|PRACTICE|EVALUATE|ADAPT|REVISE]")
            appendLine("ANALOGY: <1-sentence real-world analogy>")
            appendLine("NEXT_STEP: <short 5-8 word action prompt>")
            appendLine("VISUAL: YES (include if a concept diagram helps explain this)")
        }

        val contents = context.history.takeLast(8).map { msg ->
            GeminiContent(
                role = if (msg.role == "USER") "user" else "model",
                parts = listOf(GeminiPart(msg.content))
            )
        } + GeminiContent(role = "user", parts = listOf(GeminiPart(userMessage)))

        val response = service.generateContent(
            apiKey = key,
            body = GeminiRequest(
                contents = contents,
                systemInstruction = GeminiContent(role = "user", parts = listOf(GeminiPart(systemPrompt)))
            )
        )
        val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()
            ?: error("Empty Gemini response")

        return parseTaggedTutorReply(rawText, context.currentStage)
    }

    suspend fun transcribeWavAudio(wavBytes: ByteArray, languageHint: String = "English"): String {
        val key = apiKeyProvider()
        val encoded = Base64.encodeToString(wavBytes, Base64.NO_WRAP)
        val response = service.generateContent(
            apiKey = key,
            body = GeminiRequest(
                contents = listOf(
                    GeminiContent(
                        role = "user",
                        parts = listOf(
                            GeminiPart(text = "Transcribe the student's spoken science question accurately in its spoken language (expected: $languageHint) as plain text only. If there is only silence or noise, reply with SILENCE."),
                            GeminiPart(inlineData = GeminiInlineData(mimeType = "audio/wav", data = encoded))
                        )
                    )
                )
            )
        )
        return response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim().orEmpty()
    }

    override suspend fun evaluateShortAnswer(
        question: PracticeQuestion,
        studentAnswer: String,
        grade: Int
    ): ShortAnswerEvaluation {
        val key = apiKeyProvider()
        val prompt = """
            Evaluate a Grade $grade Science student's short answer.
            Question: ${question.prompt}
            Expected Model Answer: ${question.modelAnswer}
            Student Answer: "$studentAnswer"
            Common Misconception: ${question.commonMisconception}
            
            Respond strictly in 4 lines:
            CORRECT: true or false
            SCORE: integer 0-100
            FEEDBACK: 2 concise sentences explaining accuracy without pretending wrong is right.
            MISCONCEPTION: short phrase or NONE
        """.trimIndent()

        val response = service.generateContent(
            apiKey = key,
            body = GeminiRequest(contents = listOf(GeminiContent(parts = listOf(GeminiPart(prompt)))))
        )
        val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
        val isCorrect = text.lineSequence().firstOrNull { it.startsWith("CORRECT:", true) }
            ?.substringAfter(":")?.trim()?.equals("true", ignoreCase = true) ?: false
        val score = text.lineSequence().firstOrNull { it.startsWith("SCORE:", true) }
            ?.substringAfter(":")?.trim()?.toIntOrNull()?.coerceIn(0, 100) ?: if (isCorrect) 90 else 30
        val feedback = text.lineSequence().firstOrNull { it.startsWith("FEEDBACK:", true) }
            ?.substringAfter(":")?.trim().orEmpty().ifBlank { question.explanation }
        val misc = text.lineSequence().firstOrNull { it.startsWith("MISCONCEPTION:", true) }
            ?.substringAfter(":")?.trim()?.takeIf { !it.equals("NONE", true) && it.isNotBlank() }

        return ShortAnswerEvaluation(
            isCorrect = isCorrect,
            scorePercent = score,
            feedback = feedback,
            misconceptionNote = misc,
            isDemoEvaluation = false
        )
    }

    override suspend fun generateExtraPracticeQuestion(
        topic: TopicDefinition,
        difficulty: DifficultyTier,
        weakConcepts: List<String>
    ): PracticeQuestion {
        val key = apiKeyProvider()
        val prompt = """
            Generate ONE ${difficulty.label} level Science MCQ for Grade ${topic.grade} (${topic.subjectName}), topic "${topic.title}".
            Focus weak concepts if any: ${weakConcepts.joinToString(", ").ifBlank { topic.title }}.
            Return strictly 8 lines:
            PROMPT: <question text>
            A: <option 1>
            B: <option 2>
            C: <option 3>
            D: <option 4>
            ANSWER_INDEX: <0|1|2|3>
            CONCEPT: <2-4 word tag>
            EXPLANATION: <1-2 sentences>
        """.trimIndent()

        val response = service.generateContent(
            apiKey = key,
            body = GeminiRequest(contents = listOf(GeminiContent(parts = listOf(GeminiPart(prompt)))))
        )
        val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
        val lines = text.lines()
        fun field(prefix: String): String =
            lines.firstOrNull { it.startsWith(prefix, true) }?.substringAfter(":")?.trim().orEmpty()

        val qPrompt = field("PROMPT:")
        val options = listOf(field("A:"), field("B:"), field("C:"), field("D:")).filter { it.isNotBlank() }
        val idx = field("ANSWER_INDEX:").toIntOrNull()?.coerceIn(0, (options.size - 1).coerceAtLeast(0)) ?: 0
        val concept = field("CONCEPT:").ifBlank { topic.title }
        val explanation = field("EXPLANATION:").ifBlank { topic.lesson.keyFormulaOrRule }

        if (qPrompt.isBlank() || options.size < 4) {
            error("Malformed AI question output")
        }

        return PracticeQuestion(
            id = "ai_${System.currentTimeMillis()}",
            topicId = topic.id,
            type = QuestionType.MCQ,
            difficulty = difficulty,
            conceptTag = concept,
            prompt = qPrompt,
            options = options,
            correctIndex = idx,
            modelAnswer = options[idx],
            explanation = explanation,
            commonMisconception = "Needs closer attention to $concept"
        )
    }

    private fun parseTaggedTutorReply(raw: String, fallbackStage: LearningCycleStage): TutorReply {
        val lines = raw.lines()
        var stage = fallbackStage
        var analogy = ""
        var nextStep = ""
        var showVisual = false
        val bodyLines = mutableListOf<String>()

        for (line in lines) {
            when {
                line.startsWith("STAGE:", true) -> {
                    val token = line.substringAfter(":").trim().uppercase()
                    stage = LearningCycleStage.entries.firstOrNull { it.name == token } ?: fallbackStage
                }
                line.startsWith("ANALOGY:", true) -> analogy = line.substringAfter(":").trim()
                line.startsWith("NEXT_STEP:", true) -> nextStep = line.substringAfter(":").trim()
                line.startsWith("VISUAL:", true) -> showVisual = line.substringAfter(":").trim().equals("YES", true)
                else -> bodyLines.add(line)
            }
        }

        return TutorReply(
            content = bodyLines.joinToString("\n").trim(),
            nextStage = stage,
            analogyHighlight = analogy,
            nextStepHint = nextStep,
            showVisualDiagram = showVisual,
            isDemoResponse = false
        )
    }
}
