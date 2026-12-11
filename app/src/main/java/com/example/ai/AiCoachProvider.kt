package com.example.ai

import com.example.curriculum.DifficultyTier
import com.example.curriculum.PracticeQuestion
import com.example.curriculum.TopicDefinition

interface AiCoachProvider {
    val providerName: String

    suspend fun generateTutorReply(
        userMessage: String,
        context: CoachContext
    ): TutorReply

    suspend fun evaluateShortAnswer(
        question: PracticeQuestion,
        studentAnswer: String,
        grade: Int
    ): ShortAnswerEvaluation

    suspend fun generateExtraPracticeQuestion(
        topic: TopicDefinition,
        difficulty: DifficultyTier,
        weakConcepts: List<String>
    ): PracticeQuestion
}
