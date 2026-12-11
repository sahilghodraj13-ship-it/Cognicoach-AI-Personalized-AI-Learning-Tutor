package com.example.data.repository

import com.example.ai.AiCoachRouter
import com.example.ai.AiModeStatus
import com.example.ai.CoachContext
import com.example.ai.ShortAnswerEvaluation
import com.example.curriculum.DifficultyTier
import com.example.curriculum.MaharashtraScienceCatalog
import com.example.curriculum.PracticeQuestion
import com.example.curriculum.TopicDefinition
import com.example.data.local.AppDatabase
import com.example.data.local.AppPreferences
import com.example.data.local.DiagnosedLevel
import com.example.data.local.LearningCycleStage
import com.example.data.local.MistakeRecordEntity
import com.example.data.local.PlanTier
import com.example.data.local.PracticeAttemptEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.RevisionItemEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.TopicProgressEntity
import com.example.data.local.TutorMessageEntity
import com.example.data.local.TutorSessionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.concurrent.TimeUnit

class LearningRepository(
    private val db: AppDatabase,
    private val prefs: PreferencesManager
) {
    private val profileDao = db.studentProfileDao()
    private val progressDao = db.topicProgressDao()
    private val tutorDao = db.tutorDao()
    private val mistakeDao = db.mistakeDao()
    private val revisionDao = db.revisionDao()
    private val attemptDao = db.practiceAttemptDao()

    @Volatile
    private var cachedCustomKey: String = ""

    val aiRouter = AiCoachRouter(userKeyProvider = { cachedCustomKey })

    val preferencesFlow: Flow<AppPreferences> = prefs.preferencesFlow
    val customApiKeyFlow: Flow<String> = prefs.customApiKeyFlow
    val profileFlow: Flow<StudentProfileEntity?> = profileDao.observeProfile()
    val progressListFlow: Flow<List<TopicProgressEntity>> = progressDao.observeAllProgress()
    val sessionsFlow: Flow<List<TutorSessionEntity>> = tutorDao.observeSessions()
    val mistakesFlow: Flow<List<MistakeRecordEntity>> = mistakeDao.observeAllMistakes()
    val revisionsFlow: Flow<List<RevisionItemEntity>> = revisionDao.observeAllRevisions()
    val attemptsFlow: Flow<List<PracticeAttemptEntity>> = attemptDao.observeAllAttempts()

    fun updateCachedCustomKey(key: String) {
        cachedCustomKey = key
    }

    fun getAiModeStatus(): AiModeStatus = aiRouter.currentStatus()

    suspend fun transcribeAudio(wavBytes: ByteArray, languageHint: String = "English"): Result<String> =
        aiRouter.transcribeSpokenWavAudio(wavBytes, languageHint)

    suspend fun saveCustomApiKey(key: String) {
        cachedCustomKey = key.trim()
        prefs.setCustomApiKey(key)
    }

    suspend fun setDarkTheme(enabled: Boolean) = prefs.setDarkThemeEnabled(enabled)
    suspend fun setAutoSpeak(enabled: Boolean) = prefs.setAutoSpeakCoach(enabled)
    suspend fun setSelectedTopic(topicId: String) = prefs.setSelectedTopicId(topicId)

    suspend fun saveStudentProfile(
        fullName: String,
        studentHandle: String,
        grade: Int,
        boardId: String,
        preferredSubjectId: String,
        languageCode: String = "en-IN",
        languageName: String = "English (India)",
        regionName: String = "India",
        dailyGoalMinutes: Int,
        privacyAccepted: Boolean,
        markOnboardingDone: Boolean
    ) {
        val board = MaharashtraScienceCatalog.boards.firstOrNull { it.id == boardId }
            ?: MaharashtraScienceCatalog.boards.first()
        val existing = profileDao.getProfileOnce()
        val currentDay = System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)

        val profile = StudentProfileEntity(
            id = 1,
            fullName = fullName.trim().ifBlank { "Student" },
            studentHandle = studentHandle.trim().ifBlank { "learner@cognicoach.edu" },
            grade = grade.coerceIn(9, 12),
            boardId = board.id,
            boardName = board.shortName,
            preferredSubjectId = preferredSubjectId,
            languageCode = languageCode.trim().ifBlank { "en-IN" },
            languageName = languageName.trim().ifBlank { "English (India)" },
            regionName = regionName.trim().ifBlank { "India" },
            dailyGoalMinutes = dailyGoalMinutes.coerceIn(10, 120),
            planTier = existing?.planTier ?: PlanTier.FREE.name,
            dailyAiTurnsUsed = existing?.dailyAiTurnsUsed ?: 0,
            lastResetEpochDay = existing?.lastResetEpochDay ?: currentDay,
            privacyConsentAccepted = privacyAccepted
        )
        profileDao.upsertProfile(profile)

        val defaultTopic = MaharashtraScienceCatalog.topicsFor(profile.grade, profile.preferredSubjectId).firstOrNull()
            ?: MaharashtraScienceCatalog.topics.first()
        prefs.setSelectedTopicId(defaultTopic.id)

        if (markOnboardingDone) {
            prefs.setOnboardingCompleted(true)
        }
    }

    suspend fun updateStudentLanguage(
        languageCode: String,
        languageName: String,
        regionName: String
    ) {
        val existing = profileDao.getProfileOnce() ?: return
        profileDao.upsertProfile(
            existing.copy(
                languageCode = languageCode.trim().ifBlank { "en-IN" },
                languageName = languageName.trim().ifBlank { "English (India)" },
                regionName = regionName.trim().ifBlank { "India" }
            )
        )
    }

    suspend fun updateGradeBoardSubject(grade: Int, boardId: String, subjectId: String) {
        val existing = profileDao.getProfileOnce() ?: return
        saveStudentProfile(
            fullName = existing.fullName,
            studentHandle = existing.studentHandle,
            grade = grade,
            boardId = boardId,
            preferredSubjectId = subjectId,
            languageCode = existing.languageCode,
            languageName = existing.languageName,
            regionName = existing.regionName,
            dailyGoalMinutes = existing.dailyGoalMinutes,
            privacyAccepted = existing.privacyConsentAccepted,
            markOnboardingDone = false
        )
    }

    suspend fun setPlanTier(tier: PlanTier) {
        val existing = profileDao.getProfileOnce() ?: return
        profileDao.upsertProfile(existing.copy(planTier = tier.name))
    }

    suspend fun ensureTutorSession(topic: TopicDefinition): TutorSessionEntity {
        val existing = tutorDao.getLatestSessionForTopic(topic.id)
        if (existing != null) return existing

        val sessionId = "sess_${topic.id}_${System.currentTimeMillis()}"
        val session = TutorSessionEntity(
            sessionId = sessionId,
            topicId = topic.id,
            subjectName = topic.subjectName,
            topicTitle = topic.title,
            objective = topic.lesson.learningObjective,
            currentStage = LearningCycleStage.DIAGNOSE.name,
            turnCount = 0
        )
        tutorDao.upsertSession(session)

        val profile = profileDao.getProfileOnce()
        val firstName = profile?.fullName?.split(" ")?.firstOrNull() ?: "there"
        val langLabel = profile?.languageName ?: "English (India)"
        val status = aiRouter.currentStatus()
        tutorDao.insertMessage(
            TutorMessageEntity(
                sessionId = sessionId,
                role = "COACH",
                content = "Hi $firstName! Welcome to ${topic.title} (Grade ${topic.grade} ${topic.subjectName}). Coach language: $langLabel.\n\nOur objective: ${topic.lesson.learningObjective}\n\nBefore I lecture, check the visual concept card below and tell me: ${topic.lesson.prerequisiteRecap} What part feels trickiest?",
                cycleStage = LearningCycleStage.DIAGNOSE.name,
                analogyHighlight = topic.lesson.realWorldAnalogy,
                nextStepHint = "Speak or type in $langLabel",
                showVisualDiagram = true,
                isDemoResponse = !status.isLiveGeminiActive
            )
        )
        return session
    }

    fun observeMessages(sessionId: String): Flow<List<TutorMessageEntity>> =
        tutorDao.observeMessages(sessionId)

    suspend fun sendTutorMessage(
        session: TutorSessionEntity,
        topic: TopicDefinition,
        userText: String
    ): Result<TutorMessageEntity> {
        return try {
            val profile = profileDao.getProfileOnce()
            val currentDay = System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)
            val turnsUsedToday = if (profile != null && profile.lastResetEpochDay == currentDay) {
                profile.dailyAiTurnsUsed
            } else 0
            val isFree = (profile?.planTier ?: PlanTier.FREE.name) == PlanTier.FREE.name
            val freeLimit = 8
            if (isFree && turnsUsedToday >= freeLimit) {
                return Result.failure(IllegalStateException("FREE_QUOTA_REACHED"))
            }

            tutorDao.insertMessage(
                TutorMessageEntity(
                    sessionId = session.sessionId,
                    role = "USER",
                    content = userText,
                    cycleStage = session.currentStage
                )
            )

            val progress = progressDao.getProgress(topic.id)
            val diagnosedLevel = progress?.let {
                runCatching { DiagnosedLevel.valueOf(it.diagnosedLevel) }.getOrNull()
            } ?: DiagnosedLevel.UNASSESSED

            val recentMistakes = mistakeDao.observeAllMistakes().first()
                .filter { it.topicId == topic.id && !it.resolved }
                .map { it.misconceptionReason }

            val history = tutorDao.getMessagesOnce(session.sessionId)
            val currentStage = runCatching { LearningCycleStage.valueOf(session.currentStage) }
                .getOrDefault(LearningCycleStage.DIAGNOSE)

            val reply = aiRouter.generateTutorReply(
                userMessage = userText,
                context = CoachContext(
                    studentName = profile?.fullName ?: "Student",
                    grade = profile?.grade ?: topic.grade,
                    boardName = profile?.boardName ?: "Maharashtra Board",
                    languageCode = profile?.languageCode ?: "en-IN",
                    languageName = profile?.languageName ?: "English (India)",
                    regionName = profile?.regionName ?: "India",
                    topic = topic,
                    diagnosedLevel = diagnosedLevel,
                    currentStage = currentStage,
                    recentMistakes = recentMistakes,
                    history = history
                )
            )

            val newCoachEntity = TutorMessageEntity(
                sessionId = session.sessionId,
                role = "COACH",
                content = reply.content,
                cycleStage = reply.nextStage.name,
                analogyHighlight = reply.analogyHighlight,
                nextStepHint = reply.nextStepHint,
                showVisualDiagram = reply.showVisualDiagram,
                isDemoResponse = reply.isDemoResponse
            )
            val insertedId = tutorDao.insertMessage(newCoachEntity)

            tutorDao.upsertSession(
                session.copy(
                    currentStage = reply.nextStage.name,
                    turnCount = session.turnCount + 1,
                    updatedAt = System.currentTimeMillis()
                )
            )

            if (profile != null) {
                profileDao.upsertProfile(
                    profile.copy(
                        dailyAiTurnsUsed = turnsUsedToday + 1,
                        lastResetEpochDay = currentDay
                    )
                )
            }

            if (!reply.detectedMisconception.isNullOrBlank()) {
                recordMistake(
                    topic = topic,
                    conceptTag = "Guided Check",
                    questionPrompt = "AI Tutor dialogue on ${topic.title}",
                    studentAnswer = userText,
                    correctAnswer = topic.lesson.keyFormulaOrRule,
                    misconceptionReason = reply.detectedMisconception
                )
            }

            ensureProgressEntry(topic, masteryDelta = 3)
            Result.success(newCoachEntity.copy(id = insertedId))
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun saveDiagnosticResult(
        topic: TopicDefinition,
        correctCount: Int,
        totalCount: Int,
        detectedMisconceptions: List<Pair<String, String>>
    ): DiagnosedLevel {
        val ratio = if (totalCount == 0) 0f else correctCount.toFloat() / totalCount
        val level = when {
            ratio >= 0.85f -> DiagnosedLevel.PROFICIENT
            ratio >= 0.5f -> DiagnosedLevel.DEVELOPING
            else -> DiagnosedLevel.NEEDS_FOUNDATION
        }
        val initialMastery = (ratio * 75).toInt().coerceIn(20, 80)
        val existing = progressDao.getProgress(topic.id)

        progressDao.upsertProgress(
            TopicProgressEntity(
                topicId = topic.id,
                subjectId = topic.subjectId,
                subjectName = topic.subjectName,
                topicTitle = topic.title,
                grade = topic.grade,
                masteryScore = maxOf(existing?.masteryScore ?: 0, initialMastery),
                diagnosedLevel = level.name,
                lessonsCompleted = existing?.lessonsCompleted ?: 0,
                practiceAttempts = existing?.practiceAttempts ?: 0,
                practiceCorrect = existing?.practiceCorrect ?: 0,
                lastStudiedAt = System.currentTimeMillis()
            )
        )

        detectedMisconceptions.forEach { (concept, reason) ->
            recordMistake(
                topic = topic,
                conceptTag = concept,
                questionPrompt = "Diagnostic check: $concept",
                studentAnswer = "Incorrect diagnostic option",
                correctAnswer = "Prerequisite review needed",
                misconceptionReason = reason
            )
        }

        scheduleRevision(topic, accuracyPercent = (ratio * 100).toInt())
        return level
    }

    suspend fun markLessonCompleted(topic: TopicDefinition, checkPassed: Boolean) {
        val existing = progressDao.getProgress(topic.id)
        val bonus = if (checkPassed) 18 else 8
        val newScore = ((existing?.masteryScore ?: 25) + bonus).coerceAtMost(100)
        val newLevel = when {
            newScore >= 85 -> DiagnosedLevel.MASTERED.name
            newScore >= 65 -> DiagnosedLevel.PROFICIENT.name
            else -> existing?.diagnosedLevel ?: DiagnosedLevel.DEVELOPING.name
        }
        progressDao.upsertProgress(
            TopicProgressEntity(
                topicId = topic.id,
                subjectId = topic.subjectId,
                subjectName = topic.subjectName,
                topicTitle = topic.title,
                grade = topic.grade,
                masteryScore = newScore,
                diagnosedLevel = newLevel,
                lessonsCompleted = (existing?.lessonsCompleted ?: 0) + 1,
                practiceAttempts = existing?.practiceAttempts ?: 0,
                practiceCorrect = existing?.practiceCorrect ?: 0,
                lastStudiedAt = System.currentTimeMillis()
            )
        )
        scheduleRevision(topic, accuracyPercent = newScore)
    }

    suspend fun evaluatePracticeShortAnswer(
        question: PracticeQuestion,
        studentAnswer: String,
        grade: Int
    ): ShortAnswerEvaluation {
        return aiRouter.evaluateShortAnswer(question, studentAnswer, grade)
    }

    suspend fun generateExtraQuestion(
        topic: TopicDefinition,
        difficulty: DifficultyTier
    ): PracticeQuestion {
        val weakConcepts = mistakeDao.observeAllMistakes().first()
            .filter { it.topicId == topic.id && !it.resolved }
            .map { it.conceptTag }
        return aiRouter.generateExtraPracticeQuestion(topic, difficulty, weakConcepts)
    }

    suspend fun recordPracticeResult(
        topic: TopicDefinition,
        question: PracticeQuestion,
        studentAnswer: String,
        isCorrect: Boolean,
        scorePercent: Int,
        misconceptionOverride: String? = null
    ) {
        attemptDao.insertAttempt(
            PracticeAttemptEntity(
                topicId = topic.id,
                subjectId = topic.subjectId,
                questionType = question.type.name,
                difficulty = question.difficulty.name,
                isCorrect = isCorrect,
                scorePercent = scorePercent
            )
        )

        val existing = progressDao.getProgress(topic.id)
        val attempts = (existing?.practiceAttempts ?: 0) + 1
        val correct = (existing?.practiceCorrect ?: 0) + if (isCorrect) 1 else 0
        val delta = if (isCorrect) 10 else -4
        val newMastery = ((existing?.masteryScore ?: 35) + delta).coerceIn(10, 100)
        val level = when {
            newMastery >= 85 && correct >= 2 -> DiagnosedLevel.MASTERED.name
            newMastery >= 65 -> DiagnosedLevel.PROFICIENT.name
            newMastery >= 40 -> DiagnosedLevel.DEVELOPING.name
            else -> DiagnosedLevel.NEEDS_FOUNDATION.name
        }

        progressDao.upsertProgress(
            TopicProgressEntity(
                topicId = topic.id,
                subjectId = topic.subjectId,
                subjectName = topic.subjectName,
                topicTitle = topic.title,
                grade = topic.grade,
                masteryScore = newMastery,
                diagnosedLevel = level,
                lessonsCompleted = existing?.lessonsCompleted ?: 0,
                practiceAttempts = attempts,
                practiceCorrect = correct,
                lastStudiedAt = System.currentTimeMillis()
            )
        )

        if (!isCorrect) {
            recordMistake(
                topic = topic,
                conceptTag = question.conceptTag,
                questionPrompt = question.prompt,
                studentAnswer = studentAnswer,
                correctAnswer = question.modelAnswer,
                misconceptionReason = misconceptionOverride ?: question.commonMisconception
            )
        }

        scheduleRevision(topic, accuracyPercent = scorePercent)
    }

    suspend fun resolveMistake(id: Long, resolved: Boolean) {
        mistakeDao.setResolved(id, resolved)
    }

    suspend fun completeRevisionReview(topicId: String, confidenceQuality: Int) {
        // confidenceQuality: 1 (Hard/Forgot), 3 (Good), 5 (Mastered)
        val existing = revisionDao.getRevisionItem(topicId) ?: return
        val now = System.currentTimeMillis()
        val (newReps, newInterval, newEase) = when {
            confidenceQuality < 3 -> Triple(0, 1, (existing.easeFactor - 0.2f).coerceAtLeast(1.3f))
            existing.repetitionCount == 0 -> Triple(1, 1, existing.easeFactor)
            existing.repetitionCount == 1 -> Triple(2, 3, existing.easeFactor)
            else -> {
                val interval = (existing.intervalDays * existing.easeFactor).toInt().coerceIn(2, 30)
                val ease = (existing.easeFactor + if (confidenceQuality >= 5) 0.1f else 0f).coerceAtMost(2.8f)
                Triple(existing.repetitionCount + 1, interval, ease)
            }
        }
        val nextReview = now + TimeUnit.DAYS.toMillis(newInterval.toLong())
        val newPriority = when {
            confidenceQuality < 3 -> 95
            confidenceQuality == 3 -> 50
            else -> 20
        }
        revisionDao.upsertRevision(
            existing.copy(
                priorityScore = newPriority,
                intervalDays = newInterval,
                repetitionCount = newReps,
                easeFactor = newEase,
                nextReviewAt = nextReview,
                lastReviewedAt = now
            )
        )
        val topic = MaharashtraScienceCatalog.topicById(topicId)
        ensureProgressEntry(topic, masteryDelta = if (confidenceQuality >= 3) 5 else 0)
    }

    private suspend fun ensureProgressEntry(topic: TopicDefinition, masteryDelta: Int) {
        val existing = progressDao.getProgress(topic.id)
        val score = ((existing?.masteryScore ?: 25) + masteryDelta).coerceIn(10, 100)
        progressDao.upsertProgress(
            TopicProgressEntity(
                topicId = topic.id,
                subjectId = topic.subjectId,
                subjectName = topic.subjectName,
                topicTitle = topic.title,
                grade = topic.grade,
                masteryScore = score,
                diagnosedLevel = existing?.diagnosedLevel ?: DiagnosedLevel.DEVELOPING.name,
                lessonsCompleted = existing?.lessonsCompleted ?: 0,
                practiceAttempts = existing?.practiceAttempts ?: 0,
                practiceCorrect = existing?.practiceCorrect ?: 0,
                lastStudiedAt = System.currentTimeMillis()
            )
        )
    }

    private suspend fun recordMistake(
        topic: TopicDefinition,
        conceptTag: String,
        questionPrompt: String,
        studentAnswer: String,
        correctAnswer: String,
        misconceptionReason: String
    ) {
        val existing = mistakeDao.findByTopicAndConcept(topic.id, conceptTag)
        val updated = if (existing != null) {
            existing.copy(
                questionPrompt = questionPrompt,
                studentAnswer = studentAnswer,
                correctAnswer = correctAnswer,
                misconceptionReason = misconceptionReason,
                occurrenceCount = existing.occurrenceCount + 1,
                resolved = false,
                lastSeenAt = System.currentTimeMillis()
            )
        } else {
            MistakeRecordEntity(
                topicId = topic.id,
                subjectId = topic.subjectId,
                subjectName = topic.subjectName,
                topicTitle = topic.title,
                conceptTag = conceptTag,
                questionPrompt = questionPrompt,
                studentAnswer = studentAnswer,
                correctAnswer = correctAnswer,
                misconceptionReason = misconceptionReason
            )
        }
        mistakeDao.upsertMistake(updated)
    }

    private suspend fun scheduleRevision(topic: TopicDefinition, accuracyPercent: Int) {
        val existing = revisionDao.getRevisionItem(topic.id)
        val now = System.currentTimeMillis()
        val priority = (100 - accuracyPercent).coerceIn(20, 98)
        val interval = if (accuracyPercent < 60) 0 else 1
        val nextReview = now + TimeUnit.DAYS.toMillis(interval.toLong())

        revisionDao.upsertRevision(
            RevisionItemEntity(
                topicId = topic.id,
                topicTitle = topic.title,
                subjectName = topic.subjectName,
                priorityScore = priority,
                intervalDays = existing?.intervalDays ?: 1,
                repetitionCount = existing?.repetitionCount ?: 0,
                easeFactor = existing?.easeFactor ?: 2.5f,
                nextReviewAt = if (accuracyPercent < 65) now else (existing?.nextReviewAt ?: nextReview),
                lastReviewedAt = existing?.lastReviewedAt ?: 0L
            )
        )
    }

    suspend fun deleteAllUserData() {
        tutorDao.clearMessages()
        tutorDao.clearSessions()
        mistakeDao.clearAll()
        revisionDao.clearAll()
        attemptDao.clearAll()
        progressDao.clearAll()
        profileDao.clearAll()
        prefs.clearAllPreferences()
    }
}
