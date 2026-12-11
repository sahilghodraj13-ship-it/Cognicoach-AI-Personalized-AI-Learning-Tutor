package com.example

import com.example.ai.CoachContext
import com.example.ai.IntelligentDemoCoachProvider
import com.example.curriculum.LanguageCatalog
import com.example.curriculum.MaharashtraScienceCatalog
import com.example.data.local.DiagnosedLevel
import com.example.data.local.LearningCycleStage
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun curriculum_covers_maharashtra_board_grades_9_to_12_science() {
        for (grade in 9..12) {
            val topics = MaharashtraScienceCatalog.topicsFor(grade, "all_science")
            assertTrue("Expected topics for Grade $grade", topics.isNotEmpty())
            topics.forEach { topic ->
                assertTrue(topic.diagnosticQuestions.isNotEmpty())
                assertTrue(topic.practiceQuestions.isNotEmpty())
            }
        }
    }

    @Test
    fun language_catalog_includes_regional_and_international_options() {
        val codes = LanguageCatalog.options.map { it.code }
        assertTrue(codes.contains("mr-IN"))
        assertTrue(codes.contains("hi-IN"))
        assertTrue(codes.contains("ta-IN"))
        assertTrue(codes.contains("es-ES"))
        assertTrue(codes.contains("ja-JP"))
    }

    @Test
    fun demo_coach_adapts_when_student_asks_for_simpler_explanation_and_shows_visual() = runTest {
        val demo = IntelligentDemoCoachProvider()
        val topic = MaharashtraScienceCatalog.topicById("mh_10_sci_gravitation")
        val reply = demo.generateTutorReply(
            userMessage = "I am confused, explain simpler with a visual diagram please",
            context = CoachContext(
                studentName = "Aarav",
                grade = 10,
                boardName = "Maharashtra Board",
                languageCode = "mr-IN",
                languageName = "Marathi (मराठी)",
                regionName = "Maharashtra, India",
                topic = topic,
                diagnosedLevel = DiagnosedLevel.NEEDS_FOUNDATION,
                currentStage = LearningCycleStage.EXPLAIN,
                recentMistakes = emptyList(),
                history = emptyList()
            )
        )
        assertEquals(LearningCycleStage.ADAPT, reply.nextStage)
        assertTrue(reply.isDemoResponse)
        assertTrue(reply.showVisualDiagram)
        assertTrue(reply.content.contains("नमस्कार"))
        assertTrue(reply.content.contains("Step 1"))
    }

    @Test
    fun demo_short_answer_evaluator_never_marks_wrong_answer_correct() = runTest {
        val demo = IntelligentDemoCoachProvider()
        val topic = MaharashtraScienceCatalog.topicById("mh_10_sci_gravitation")
        val shortQ = topic.practiceQuestions.first { it.expectedKeywords.isNotEmpty() }
        val eval = demo.evaluateShortAnswer(shortQ, "Because of ocean waves", 10)
        assertFalse(eval.isCorrect)
        assertTrue(eval.isDemoEvaluation)
    }
}
