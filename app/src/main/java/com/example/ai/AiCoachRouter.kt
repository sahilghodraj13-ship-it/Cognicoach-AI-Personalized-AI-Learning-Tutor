package com.example.ai

import com.example.BuildConfig
import com.example.curriculum.DifficultyTier
import com.example.curriculum.PracticeQuestion
import com.example.curriculum.TopicDefinition

class AiCoachRouter(
    private val userKeyProvider: () -> String
) {
    private val demoProvider = IntelligentDemoCoachProvider()

    private fun resolveApiKey(): String {
        val customKey = userKeyProvider().trim()
        if (customKey.isNotBlank() && customKey != PLACEHOLDER_KEY) {
            return customKey
        }
        val buildKey = BuildConfig.GEMINI_API_KEY.trim()
        return if (buildKey.isNotBlank() && buildKey != PLACEHOLDER_KEY) buildKey else ""
    }

    private val geminiProvider = GeminiRestAiProvider(apiKeyProvider = ::resolveApiKey)

    fun currentStatus(): AiModeStatus {
        val hasLiveKey = resolveApiKey().isNotBlank()
        return if (hasLiveKey) {
            AiModeStatus(isLiveGeminiActive = true, providerLabel = "Live Gemini 2.5 Flash")
        } else {
            AiModeStatus(isLiveGeminiActive = false, providerLabel = "Demo Mode • Local Coach Engine")
        }
    }

    suspend fun generateTutorReply(userMessage: String, context: CoachContext): TutorReply {
        val key = resolveApiKey()
        if (key.isBlank()) {
            return demoProvider.generateTutorReply(userMessage, context)
        }
        return runCatching {
            geminiProvider.generateTutorReply(userMessage, context)
        }.getOrElse {
            val fallback = demoProvider.generateTutorReply(userMessage, context)
            fallback.copy(
                nextStepHint = "Offline/API fallback active • ${fallback.nextStepHint}",
                isDemoResponse = true
            )
        }
    }

    suspend fun evaluateShortAnswer(
        question: PracticeQuestion,
        studentAnswer: String,
        grade: Int
    ): ShortAnswerEvaluation {
        val key = resolveApiKey()
        if (key.isBlank()) {
            return demoProvider.evaluateShortAnswer(question, studentAnswer, grade)
        }
        return runCatching {
            geminiProvider.evaluateShortAnswer(question, studentAnswer, grade)
        }.getOrElse {
            demoProvider.evaluateShortAnswer(question, studentAnswer, grade)
        }
    }

    suspend fun generateExtraPracticeQuestion(
        topic: TopicDefinition,
        difficulty: DifficultyTier,
        weakConcepts: List<String>
    ): PracticeQuestion {
        val key = resolveApiKey()
        if (key.isBlank()) {
            return demoProvider.generateExtraPracticeQuestion(topic, difficulty, weakConcepts)
        }
        return runCatching {
            geminiProvider.generateExtraPracticeQuestion(topic, difficulty, weakConcepts)
        }.getOrElse {
            demoProvider.generateExtraPracticeQuestion(topic, difficulty, weakConcepts)
        }
    }

    suspend fun transcribeSpokenWavAudio(wavBytes: ByteArray, languageHint: String = "English"): Result<String> {
        val key = resolveApiKey()
        if (key.isBlank()) {
            return Result.failure(IllegalStateException("NO_GEMINI_KEY"))
        }
        return runCatching {
            val text = geminiProvider.transcribeWavAudio(wavBytes, languageHint)
            if (text.isBlank() || text.equals("SILENCE", ignoreCase = true)) {
                error("SILENCE")
            }
            text
        }
    }

    companion object {
        private const val PLACEHOLDER_KEY = "MY_GEMINI_API_KEY"
    }
}
