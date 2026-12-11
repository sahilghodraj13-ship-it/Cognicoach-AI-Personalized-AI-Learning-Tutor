package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PlanTier {
    FREE,
    PREMIUM
}

enum class LearningCycleStage(val label: String, val stepNumber: Int) {
    DIAGNOSE("Diagnose", 1),
    EXPLAIN("Explain", 2),
    PRACTICE("Practice", 3),
    EVALUATE("Evaluate", 4),
    ADAPT("Adapt", 5),
    REVISE("Revise", 6)
}

enum class DiagnosedLevel(val label: String) {
    UNASSESSED("Not Diagnosed"),
    NEEDS_FOUNDATION("Needs Foundation"),
    DEVELOPING("Developing"),
    PROFICIENT("Proficient"),
    MASTERED("Mastered")
}

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val studentHandle: String,
    val grade: Int,
    val boardId: String,
    val boardName: String,
    val preferredSubjectId: String,
    val languageCode: String = "en-IN",
    val languageName: String = "English (India)",
    val regionName: String = "India",
    val dailyGoalMinutes: Int = 25,
    val planTier: String = PlanTier.FREE.name,
    val dailyAiTurnsUsed: Int = 0,
    val lastResetEpochDay: Long = 0L,
    val privacyConsentAccepted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "topic_progress")
data class TopicProgressEntity(
    @PrimaryKey val topicId: String,
    val subjectId: String,
    val subjectName: String,
    val topicTitle: String,
    val grade: Int,
    val masteryScore: Int, // 0..100
    val diagnosedLevel: String = DiagnosedLevel.UNASSESSED.name,
    val lessonsCompleted: Int = 0,
    val practiceAttempts: Int = 0,
    val practiceCorrect: Int = 0,
    val lastStudiedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tutor_sessions")
data class TutorSessionEntity(
    @PrimaryKey val sessionId: String,
    val topicId: String,
    val subjectName: String,
    val topicTitle: String,
    val objective: String,
    val currentStage: String = LearningCycleStage.DIAGNOSE.name,
    val turnCount: Int = 0,
    val startedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tutor_messages")
data class TutorMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val role: String, // "USER" or "COACH"
    val content: String,
    val cycleStage: String,
    val analogyHighlight: String = "",
    val nextStepHint: String = "",
    val showVisualDiagram: Boolean = false,
    val isDemoResponse: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "mistake_records")
data class MistakeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topicId: String,
    val subjectId: String,
    val subjectName: String,
    val topicTitle: String,
    val conceptTag: String,
    val questionPrompt: String,
    val studentAnswer: String,
    val correctAnswer: String,
    val misconceptionReason: String,
    val occurrenceCount: Int = 1,
    val resolved: Boolean = false,
    val lastSeenAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "revision_items")
data class RevisionItemEntity(
    @PrimaryKey val topicId: String,
    val topicTitle: String,
    val subjectName: String,
    val priorityScore: Int, // 0..100, higher means more urgent
    val intervalDays: Int = 1,
    val repetitionCount: Int = 0,
    val easeFactor: Float = 2.5f,
    val nextReviewAt: Long = System.currentTimeMillis(),
    val lastReviewedAt: Long = 0L
)

@Entity(tableName = "practice_attempts")
data class PracticeAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topicId: String,
    val subjectId: String,
    val questionType: String, // "MCQ" or "SHORT_ANSWER"
    val difficulty: String, // "FOUNDATION", "STANDARD", "CHALLENGE"
    val isCorrect: Boolean,
    val scorePercent: Int,
    val timestamp: Long = System.currentTimeMillis()
)
