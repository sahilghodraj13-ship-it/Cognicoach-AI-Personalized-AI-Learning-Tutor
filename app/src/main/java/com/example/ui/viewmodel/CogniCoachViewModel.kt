package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiModeStatus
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
import com.example.data.repository.LearningRepository
import com.example.voice.VoiceCoachManager
import com.example.voice.VoiceUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class MainAppUiState(
    val isLoading: Boolean = true,
    val preferences: AppPreferences = AppPreferences(),
    val profile: StudentProfileEntity? = null,
    val customApiKey: String = "",
    val aiStatus: AiModeStatus = AiModeStatus(false, "Demo Mode • Local Coach Engine"),
    val activeTopic: TopicDefinition = MaharashtraScienceCatalog.topics.first(),
    val availableTopics: List<TopicDefinition> = MaharashtraScienceCatalog.topics,
    val progressList: List<TopicProgressEntity> = emptyList(),
    val sessions: List<TutorSessionEntity> = emptyList(),
    val mistakes: List<MistakeRecordEntity> = emptyList(),
    val revisions: List<RevisionItemEntity> = emptyList(),
    val attempts: List<PracticeAttemptEntity> = emptyList(),
    val weeklyActivityCounts: List<Pair<String, Int>> = emptyList()
) {
    val totalSessionsCount: Int
        get() = sessions.size + progressList.sumOf { it.lessonsCompleted }

    val topicsStudiedCount: Int
        get() = progressList.size

    val masteredCount: Int
        get() = progressList.count { it.masteryScore >= 80 }

    val needsImprovementList: List<TopicProgressEntity>
        get() = progressList.filter { it.masteryScore < 65 }.sortedBy { it.masteryScore }

    val practiceAccuracyPercent: Int
        get() = if (attempts.isEmpty()) 0 else {
            ((attempts.count { it.isCorrect }.toFloat() / attempts.size) * 100).toInt()
        }

    val dueRevisionCount: Int
        get() {
            val now = System.currentTimeMillis()
            return revisions.count { it.nextReviewAt <= now }
        }

    val isPremium: Boolean
        get() = profile?.planTier == PlanTier.PREMIUM.name

    val remainingFreeAiTurns: Int
        get() {
            if (isPremium) return 999
            val today = System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)
            val used = if (profile?.lastResetEpochDay == today) profile.dailyAiTurnsUsed else 0
            return (8 - used).coerceAtLeast(0)
        }
}

data class TutorChatUiState(
    val session: TutorSessionEntity? = null,
    val isSending: Boolean = false,
    val errorMessage: String? = null,
    val showQuotaModal: Boolean = false
)

data class PracticeEngineUiState(
    val questions: List<PracticeQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val shortAnswerText: String = "",
    val isEvaluating: Boolean = false,
    val lastEvaluation: ShortAnswerEvaluation? = null,
    val answerSubmitted: Boolean = false,
    val lastAnswerCorrect: Boolean = false,
    val sessionCorrectCount: Int = 0,
    val sessionCompleted: Boolean = false,
    val isGeneratingExtra: Boolean = false
)

class CogniCoachViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val prefs = PreferencesManager(application)
    private val repository = LearningRepository(db, prefs)
    val voiceManager = VoiceCoachManager(application)

    private val _tutorState = MutableStateFlow(TutorChatUiState())
    val tutorState: StateFlow<TutorChatUiState> = _tutorState.asStateFlow()

    private val _practiceState = MutableStateFlow(PracticeEngineUiState())
    val practiceState: StateFlow<PracticeEngineUiState> = _practiceState.asStateFlow()

    val voiceState: StateFlow<VoiceUiState> = voiceManager.state

    private val activeSessionId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val tutorMessages: StateFlow<List<TutorMessageEntity>> = activeSessionId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appUiState: StateFlow<MainAppUiState> = combine(
        repository.preferencesFlow,
        repository.profileFlow,
        repository.customApiKeyFlow,
        repository.progressListFlow,
        repository.sessionsFlow,
        repository.mistakesFlow,
        repository.revisionsFlow,
        repository.attemptsFlow
    ) { values ->
        val appPrefs = values[0] as AppPreferences
        val profile = values[1] as StudentProfileEntity?
        val customKey = values[2] as String
        @Suppress("UNCHECKED_CAST")
        val progress = values[3] as List<TopicProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val sessions = values[4] as List<TutorSessionEntity>
        @Suppress("UNCHECKED_CAST")
        val mistakes = values[5] as List<MistakeRecordEntity>
        @Suppress("UNCHECKED_CAST")
        val revisions = values[6] as List<RevisionItemEntity>
        @Suppress("UNCHECKED_CAST")
        val attempts = values[7] as List<PracticeAttemptEntity>

        repository.updateCachedCustomKey(customKey)
        if (profile != null) {
            voiceManager.setLanguageTag(profile.languageCode)
        }
        val activeTopic = MaharashtraScienceCatalog.topicById(appPrefs.selectedTopicId)
        val available = if (profile != null) {
            MaharashtraScienceCatalog.topicsFor(profile.grade, profile.preferredSubjectId, profile.boardId)
        } else {
            MaharashtraScienceCatalog.topics
        }

        MainAppUiState(
            isLoading = false,
            preferences = appPrefs,
            profile = profile,
            customApiKey = customKey,
            aiStatus = repository.getAiModeStatus(),
            activeTopic = activeTopic,
            availableTopics = available,
            progressList = progress,
            sessions = sessions,
            mistakes = mistakes,
            revisions = revisions,
            attempts = attempts,
            weeklyActivityCounts = computeWeeklyActivity(attempts, sessions)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainAppUiState(isLoading = true)
    )

    private fun computeWeeklyActivity(
        attempts: List<PracticeAttemptEntity>,
        sessions: List<TutorSessionEntity>
    ): List<Pair<String, Int>> {
        val dayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val result = mutableListOf<Pair<String, Int>>()
        val cal = Calendar.getInstance()
        for (offset in 6 downTo 0) {
            val target = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val year = target.get(Calendar.YEAR)
            val dayOfYear = target.get(Calendar.DAY_OF_YEAR)
            val label = dayLabels[target.get(Calendar.DAY_OF_WEEK) - 1]

            val attemptCount = attempts.count {
                val c = Calendar.getInstance().apply { timeInMillis = it.timestamp }
                c.get(Calendar.YEAR) == year && c.get(Calendar.DAY_OF_YEAR) == dayOfYear
            }
            val sessionCount = sessions.count {
                val c = Calendar.getInstance().apply { timeInMillis = it.updatedAt }
                c.get(Calendar.YEAR) == year && c.get(Calendar.DAY_OF_YEAR) == dayOfYear
            }
            result.add(label to (attemptCount + sessionCount))
        }
        return result
    }

    // ==================== ONBOARDING & PROFILE ====================

    fun completeProfileAndCurriculumSetup(
        fullName: String,
        handle: String,
        grade: Int,
        boardId: String,
        subjectId: String,
        languageCode: String,
        languageName: String,
        regionName: String,
        dailyGoalMinutes: Int,
        privacyAccepted: Boolean
    ) {
        viewModelScope.launch {
            voiceManager.setLanguageTag(languageCode)
            repository.saveStudentProfile(
                fullName = fullName,
                studentHandle = handle,
                grade = grade,
                boardId = boardId,
                preferredSubjectId = subjectId,
                languageCode = languageCode,
                languageName = languageName,
                regionName = regionName,
                dailyGoalMinutes = dailyGoalMinutes,
                privacyAccepted = privacyAccepted,
                markOnboardingDone = true
            )
        }
    }

    fun updateLanguage(languageCode: String, languageName: String, regionName: String) {
        voiceManager.setLanguageTag(languageCode)
        viewModelScope.launch {
            repository.updateStudentLanguage(languageCode, languageName, regionName)
        }
    }

    fun updateCurriculumSelection(grade: Int, boardId: String, subjectId: String) {
        viewModelScope.launch {
            repository.updateGradeBoardSubject(grade, boardId, subjectId)
        }
    }

    fun selectTopic(topicId: String) {
        viewModelScope.launch {
            repository.setSelectedTopic(topicId)
        }
    }

    // ==================== AI TUTOR + VOICE ====================

    fun openTutorForTopic(topicId: String) {
        viewModelScope.launch {
            repository.setSelectedTopic(topicId)
            val topic = MaharashtraScienceCatalog.topicById(topicId)
            val session = repository.ensureTutorSession(topic)
            activeSessionId.value = session.sessionId
            _tutorState.update { it.copy(session = session, errorMessage = null) }
        }
    }

    fun sendTutorMessage(text: String) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        val topic = appUiState.value.activeTopic

        voiceManager.clearError()

        viewModelScope.launch {
            val currentSession = _tutorState.value.session
            val session = if (currentSession != null && currentSession.topicId == topic.id) {
                currentSession
            } else {
                repository.ensureTutorSession(topic).also {
                    activeSessionId.value = it.sessionId
                }
            }
            _tutorState.update { it.copy(session = session, isSending = true, errorMessage = null) }

            val result = repository.sendTutorMessage(session, topic, cleaned)
            result.onSuccess { coachMsg ->
                val updatedSession = session.copy(
                    currentStage = coachMsg.cycleStage,
                    turnCount = session.turnCount + 1,
                    updatedAt = System.currentTimeMillis()
                )
                _tutorState.update { it.copy(session = updatedSession, isSending = false, errorMessage = null) }
                if (appUiState.value.preferences.autoSpeakCoachResponses) {
                    voiceManager.speak(coachMsg.id, coachMsg.content, isAutoTriggered = true)
                }
            }.onFailure { err ->
                if (err.message == "FREE_QUOTA_REACHED") {
                    _tutorState.update { it.copy(isSending = false, showQuotaModal = true) }
                } else {
                    _tutorState.update {
                        it.copy(
                            isSending = false,
                            errorMessage = err.message ?: "Could not reach tutor. Please retry."
                        )
                    }
                }
            }
        }
    }

    fun dismissQuotaModal() {
        _tutorState.update { it.copy(showQuotaModal = false) }
    }

    fun clearTutorError() {
        _tutorState.update { it.copy(errorMessage = null) }
    }

    fun startVoiceQuestion(
        onPartialTranscript: ((String) -> Unit)? = null,
        onTranscriptReady: (String) -> Unit
    ) {
        voiceManager.startListening(
            onPartialResult = onPartialTranscript,
            onFinalResult = { spokenText -> onTranscriptReady(spokenText) }
        )
    }

    fun stopVoiceListening() = voiceManager.stopListening()
    fun speakCoachMessage(messageId: Long, text: String) = voiceManager.speak(messageId, text, isAutoTriggered = false)
    fun stopCoachSpeaking() = voiceManager.stopSpeaking()
    fun testVoiceSpeaker() = voiceManager.testVoiceOutput()
    fun clearVoiceError() = voiceManager.clearError()

    fun startDirectAudioRecording() {
        clearTutorError()
        voiceManager.clearError()
        voiceManager.startDirectAudioRecording()
    }

    fun stopDirectAudioRecordingAndSend(
        voiceTypingOnly: Boolean = false,
        onVoiceTyped: ((String) -> Unit)? = null
    ) {
        val (wavBytes, hasAudio) = voiceManager.stopDirectAudioRecording()
        if (!hasAudio) {
            _tutorState.update {
                it.copy(
                    errorMessage = "0% microphone audio reached Android during recording. Ensure your browser/device mic is unmuted and granted, or type your question below."
                )
            }
            return
        }
        val langHint = appUiState.value.profile?.languageName ?: "English"
        viewModelScope.launch {
            _tutorState.update { it.copy(isSending = true, errorMessage = null) }
            val result = repository.transcribeAudio(wavBytes, langHint)
            result.onSuccess { transcript ->
                _tutorState.update { it.copy(isSending = false) }
                if (transcript.equals("SILENCE", ignoreCase = true) || transcript.isBlank()) {
                    _tutorState.update {
                        it.copy(errorMessage = "Only silence was detected in the recording. Please speak closer to your mic.")
                    }
                } else if (voiceTypingOnly && onVoiceTyped != null) {
                    onVoiceTyped(transcript)
                } else {
                    sendTutorMessage(transcript)
                }
            }.onFailure { err ->
                val msg = if (err.message == "NO_GEMINI_KEY") {
                    "Microphone audio was captured, but system Speech-to-Text isn't working and Demo Mode cannot transcribe raw audio. Add GEMINI_API_KEY in Settings/Secrets for audio transcription."
                } else {
                    "Audio captured, but transcription failed (${err.message}). Please try again or type below."
                }
                _tutorState.update { it.copy(isSending = false, errorMessage = msg) }
            }
        }
    }

    // ==================== DIAGNOSIS & ADAPTIVE LESSON ====================

    suspend fun submitDiagnostic(
        topic: TopicDefinition,
        correctCount: Int,
        totalCount: Int,
        misconceptions: List<Pair<String, String>>
    ): DiagnosedLevel {
        return repository.saveDiagnosticResult(topic, correctCount, totalCount, misconceptions)
    }

    fun completeLesson(topic: TopicDefinition, checkPassed: Boolean) {
        viewModelScope.launch {
            repository.markLessonCompleted(topic, checkPassed)
        }
    }

    // ==================== PRACTICE ENGINE ====================

    fun startPracticeSession(
        topic: TopicDefinition,
        filterType: String = "ALL",
        filterDifficulty: DifficultyTier? = null
    ) {
        val filtered = topic.practiceQuestions.filter { q ->
            val typeMatch = filterType == "ALL" || q.type.name == filterType
            val diffMatch = filterDifficulty == null || q.difficulty == filterDifficulty
            typeMatch && diffMatch
        }.ifEmpty { topic.practiceQuestions }

        _practiceState.value = PracticeEngineUiState(
            questions = filtered,
            currentIndex = 0
        )
    }

    fun selectMcqOption(index: Int) {
        if (_practiceState.value.answerSubmitted) return
        _practiceState.update { it.copy(selectedOptionIndex = index) }
    }

    fun updateShortAnswerText(text: String) {
        if (_practiceState.value.answerSubmitted) return
        _practiceState.update { it.copy(shortAnswerText = text) }
    }

    fun submitPracticeAnswer(topic: TopicDefinition) {
        val state = _practiceState.value
        val question = state.questions.getOrNull(state.currentIndex) ?: return
        if (state.answerSubmitted) return

        viewModelScope.launch {
            if (question.options.isNotEmpty() && state.selectedOptionIndex != null) {
                val chosen = state.selectedOptionIndex
                val isCorrect = chosen == question.correctIndex
                val studentAns = question.options.getOrNull(chosen).orEmpty()
                repository.recordPracticeResult(
                    topic = topic,
                    question = question,
                    studentAnswer = studentAns,
                    isCorrect = isCorrect,
                    scorePercent = if (isCorrect) 100 else 0
                )
                _practiceState.update {
                    it.copy(
                        answerSubmitted = true,
                        lastAnswerCorrect = isCorrect,
                        sessionCorrectCount = it.sessionCorrectCount + if (isCorrect) 1 else 0
                    )
                }
            } else if (question.options.isEmpty()) {
                val answer = state.shortAnswerText.trim()
                if (answer.isBlank()) return@launch
                _practiceState.update { it.copy(isEvaluating = true) }
                val grade = appUiState.value.profile?.grade ?: topic.grade
                val eval = repository.evaluatePracticeShortAnswer(question, answer, grade)
                repository.recordPracticeResult(
                    topic = topic,
                    question = question,
                    studentAnswer = answer,
                    isCorrect = eval.isCorrect,
                    scorePercent = eval.scorePercent,
                    misconceptionOverride = eval.misconceptionNote
                )
                _practiceState.update {
                    it.copy(
                        isEvaluating = false,
                        answerSubmitted = true,
                        lastAnswerCorrect = eval.isCorrect,
                        lastEvaluation = eval,
                        sessionCorrectCount = it.sessionCorrectCount + if (eval.isCorrect) 1 else 0
                    )
                }
            }
        }
    }

    fun nextPracticeQuestion() {
        _practiceState.update { state ->
            if (state.currentIndex + 1 >= state.questions.size) {
                state.copy(sessionCompleted = true)
            } else {
                state.copy(
                    currentIndex = state.currentIndex + 1,
                    selectedOptionIndex = null,
                    shortAnswerText = "",
                    answerSubmitted = false,
                    lastAnswerCorrect = false,
                    lastEvaluation = null
                )
            }
        }
    }

    fun appendAiPracticeQuestion(topic: TopicDefinition, difficulty: DifficultyTier) {
        viewModelScope.launch {
            _practiceState.update { it.copy(isGeneratingExtra = true) }
            val extra = repository.generateExtraQuestion(topic, difficulty)
            _practiceState.update { state ->
                state.copy(
                    questions = state.questions + extra,
                    currentIndex = state.questions.size,
                    selectedOptionIndex = null,
                    shortAnswerText = "",
                    answerSubmitted = false,
                    lastAnswerCorrect = false,
                    lastEvaluation = null,
                    sessionCompleted = false,
                    isGeneratingExtra = false
                )
            }
        }
    }

    // ==================== MISTAKE MEMORY & REVISION ====================

    fun toggleMistakeResolved(id: Long, resolved: Boolean) {
        viewModelScope.launch {
            repository.resolveMistake(id, resolved)
        }
    }

    fun submitRevisionConfidence(topicId: String, quality: Int) {
        viewModelScope.launch {
            repository.completeRevisionReview(topicId, quality)
        }
    }

    // ==================== SETTINGS, PLAN & PRIVACY ====================

    fun setPlanTier(tier: PlanTier) {
        viewModelScope.launch { repository.setPlanTier(tier) }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(enabled) }
    }

    fun toggleAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoSpeak(enabled) }
    }

    fun saveCustomApiKey(key: String) {
        viewModelScope.launch { repository.saveCustomApiKey(key) }
    }

    fun deleteAllDataAndReset(onResetComplete: () -> Unit) {
        viewModelScope.launch {
            voiceManager.stopSpeaking()
            voiceManager.stopListening()
            repository.deleteAllUserData()
            activeSessionId.value = null
            _tutorState.value = TutorChatUiState()
            onResetComplete()
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.destroy()
    }
}
