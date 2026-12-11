package com.example.curriculum

enum class QuestionType {
    MCQ,
    SHORT_ANSWER
}

enum class DifficultyTier(val label: String) {
    FOUNDATION("Foundation"),
    STANDARD("Standard"),
    CHALLENGE("Challenge")
}

data class BoardDefinition(
    val id: String,
    val name: String,
    val shortName: String,
    val country: String,
    val supportedGrades: List<Int>,
    val supportedLanguages: List<String>,
    val isActiveInMvp: Boolean
)

data class SubjectDefinition(
    val id: String,
    val name: String,
    val shortCode: String,
    val accentTag: String
)

data class DiagnosticQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val prerequisiteConcept: String,
    val misconceptionOnWrong: String,
    val explanation: String
)

data class AdaptiveLessonContent(
    val learningObjective: String,
    val prerequisiteRecap: String,
    val realWorldAnalogy: String,
    val coreSteps: List<String>,
    val simplerBreakdown: List<String>,
    val deepDiveExtension: String,
    val keyFormulaOrRule: String,
    val understandingCheckPrompt: String,
    val understandingCheckOptions: List<String>,
    val understandingCheckCorrectIndex: Int,
    val understandingCheckFeedback: String
)

data class PracticeQuestion(
    val id: String,
    val topicId: String,
    val type: QuestionType,
    val difficulty: DifficultyTier,
    val conceptTag: String,
    val prompt: String,
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val expectedKeywords: List<String> = emptyList(),
    val modelAnswer: String,
    val explanation: String,
    val commonMisconception: String
)

data class TopicDefinition(
    val id: String,
    val boardId: String,
    val grade: Int,
    val subjectId: String,
    val subjectName: String,
    val chapterNumber: Int,
    val title: String,
    val summary: String,
    val prerequisites: List<String>,
    val estimatedMinutes: Int,
    val diagnosticQuestions: List<DiagnosticQuestion>,
    val lesson: AdaptiveLessonContent,
    val practiceQuestions: List<PracticeQuestion>
)
