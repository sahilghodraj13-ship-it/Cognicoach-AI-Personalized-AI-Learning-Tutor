package com.example.ai

import com.example.curriculum.DifficultyTier
import com.example.curriculum.PracticeQuestion
import com.example.curriculum.TopicDefinition
import com.example.data.local.DiagnosedLevel
import com.example.data.local.LearningCycleStage
import com.example.data.local.TutorMessageEntity

data class AiModeStatus(
    val isLiveGeminiActive: Boolean,
    val providerLabel: String
)

data class TutorReply(
    val content: String,
    val nextStage: LearningCycleStage,
    val analogyHighlight: String = "",
    val nextStepHint: String = "",
    val detectedMisconception: String? = null,
    val showVisualDiagram: Boolean = false,
    val isDemoResponse: Boolean
)

data class ShortAnswerEvaluation(
    val isCorrect: Boolean,
    val scorePercent: Int,
    val feedback: String,
    val misconceptionNote: String?,
    val isDemoEvaluation: Boolean
)

data class CoachContext(
    val studentName: String,
    val grade: Int,
    val boardName: String,
    val languageCode: String = "en-IN",
    val languageName: String = "English (India)",
    val regionName: String = "India",
    val topic: TopicDefinition,
    val diagnosedLevel: DiagnosedLevel,
    val currentStage: LearningCycleStage,
    val recentMistakes: List<String>,
    val history: List<TutorMessageEntity>
)
