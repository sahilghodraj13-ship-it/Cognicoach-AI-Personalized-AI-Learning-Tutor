package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.curriculum.MaharashtraScienceCatalog
import com.example.ui.screens.CurriculumSelectionScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InteractiveLessonScreen
import com.example.ui.screens.LearningDiagnosisScreen
import com.example.ui.screens.MistakeAnalysisScreen
import com.example.ui.screens.PracticeQuizScreen
import com.example.ui.screens.ProgressAnalyticsScreen
import com.example.ui.screens.RevisionCentreScreen
import com.example.ui.screens.SettingsAndSubscriptionScreen
import com.example.ui.screens.StudentProfileSetupScreen
import com.example.ui.screens.TutorChatScreen
import com.example.ui.screens.WelcomeOnboardingScreen
import com.example.ui.viewmodel.CogniCoachViewModel
import com.example.ui.viewmodel.MainAppUiState
import com.example.ui.viewmodel.PracticeEngineUiState
import com.example.ui.viewmodel.TutorChatUiState
import com.example.data.local.TutorMessageEntity
import com.example.voice.VoiceUiState

object Routes {
    const val WELCOME = "welcome"
    const val PROFILE_SETUP = "profile_setup"
    const val CURRICULUM_SELECT = "curriculum_select"
    const val DASHBOARD = "dashboard"
    const val TUTOR = "tutor"
    const val DIAGNOSIS = "diagnosis"
    const val LESSON = "lesson"
    const val PRACTICE = "practice"
    const val MISTAKES = "mistakes"
    const val REVISION = "revision"
    const val ANALYTICS = "analytics"
    const val SETTINGS = "settings"
}

private data class TopLevelNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val topLevelItems = listOf(
    TopLevelNavItem(Routes.DASHBOARD, "Home", Icons.Default.Home),
    TopLevelNavItem(Routes.TUTOR, "AI Tutor", Icons.Default.AutoAwesome),
    TopLevelNavItem(Routes.PRACTICE, "Practice", Icons.Default.Quiz),
    TopLevelNavItem(Routes.MISTAKES, "Mistakes", Icons.Default.ErrorOutline),
    TopLevelNavItem(Routes.REVISION, "Revision", Icons.Default.Replay)
)

@Composable
fun CogniCoachNavHost(
    viewModel: CogniCoachViewModel,
    uiState: MainAppUiState,
    tutorState: TutorChatUiState,
    tutorMessages: List<TutorMessageEntity>,
    practiceState: PracticeEngineUiState,
    voiceState: VoiceUiState
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Temporary onboarding state before saving profile to Room
    var draftName by rememberSaveable { mutableStateOf("") }
    var draftHandle by rememberSaveable { mutableStateOf("") }
    var draftGoalMinutes by rememberSaveable { mutableIntStateOf(25) }
    var draftLanguageCode by rememberSaveable { mutableStateOf("en-IN") }
    var draftLanguageName by rememberSaveable { mutableStateOf("English (India)") }
    var draftRegionName by rememberSaveable { mutableStateOf("Maharashtra, India") }

    val startDestination = if (uiState.preferences.onboardingCompleted && uiState.profile != null) {
        Routes.DASHBOARD
    } else {
        Routes.WELCOME
    }

    val showTopLevelNav = currentRoute in topLevelItems.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        topLevelItems.forEach { item ->
                            NavigationBarItem(
                                selected = currentRoute == item.route,
                                onClick = {
                                    if (item.route == Routes.TUTOR) {
                                        viewModel.openTutorForTopic(uiState.activeTopic.id)
                                    }
                                    navController.navigate(item.route) {
                                        popUpTo(Routes.DASHBOARD) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useNavRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        topLevelItems.forEach { item ->
                            NavigationRailItem(
                                selected = currentRoute == item.route,
                                onClick = {
                                    if (item.route == Routes.TUTOR) {
                                        viewModel.openTutorForTopic(uiState.activeTopic.id)
                                    }
                                    navController.navigate(item.route) {
                                        popUpTo(Routes.DASHBOARD) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    modifier = Modifier.weight(1f)
                ) {
                    // 1. Welcome & Onboarding
                    composable(Routes.WELCOME) {
                        WelcomeOnboardingScreen(
                            onGetStarted = { navController.navigate(Routes.PROFILE_SETUP) }
                        )
                    }

                    // 2. Student Profile Setup
                    composable(Routes.PROFILE_SETUP) {
                        StudentProfileSetupScreen(
                            initialName = draftName,
                            initialHandle = draftHandle,
                            initialGoalMinutes = draftGoalMinutes,
                            initialLanguageCode = draftLanguageCode,
                            initialLanguageName = draftLanguageName,
                            initialRegionName = draftRegionName,
                            onBack = { navController.popBackStack() },
                            onContinue = { name, handle, goal, langCode, langName, regionName ->
                                draftName = name
                                draftHandle = handle
                                draftGoalMinutes = goal
                                draftLanguageCode = langCode
                                draftLanguageName = langName
                                draftRegionName = regionName
                                navController.navigate(Routes.CURRICULUM_SELECT)
                            }
                        )
                    }

                    // 3. Grade, Board & Subject Selection
                    composable(Routes.CURRICULUM_SELECT) {
                        val isOnboarding = !uiState.preferences.onboardingCompleted
                        CurriculumSelectionScreen(
                            initialGrade = uiState.profile?.grade ?: 10,
                            initialBoardId = uiState.profile?.boardId ?: "maharashtra_msbshse",
                            initialSubjectId = uiState.profile?.preferredSubjectId ?: "all_science",
                            isOnboardingStep = isOnboarding,
                            onBack = { navController.popBackStack() },
                            onConfirmSelection = { grade, boardId, subjectId ->
                                if (isOnboarding) {
                                    viewModel.completeProfileAndCurriculumSetup(
                                        fullName = draftName.ifBlank { "Student" },
                                        handle = draftHandle.ifBlank { "student@cognicoach.local" },
                                        grade = grade,
                                        boardId = boardId,
                                        subjectId = subjectId,
                                        languageCode = draftLanguageCode,
                                        languageName = draftLanguageName,
                                        regionName = draftRegionName,
                                        dailyGoalMinutes = draftGoalMinutes,
                                        privacyAccepted = true
                                    )
                                    navController.navigate(Routes.DASHBOARD) {
                                        popUpTo(Routes.WELCOME) { inclusive = true }
                                    }
                                } else {
                                    viewModel.updateCurriculumSelection(grade, boardId, subjectId)
                                    navController.popBackStack()
                                }
                            }
                        )
                    }

                    // 4. Home Dashboard
                    composable(Routes.DASHBOARD) {
                        DashboardScreen(
                            uiState = uiState,
                            onOpenCurriculumSelect = { navController.navigate(Routes.CURRICULUM_SELECT) },
                            onOpenDiagnosis = { topicId ->
                                viewModel.selectTopic(topicId)
                                navController.navigate(Routes.DIAGNOSIS)
                            },
                            onOpenTutor = { topicId ->
                                viewModel.openTutorForTopic(topicId)
                                navController.navigate(Routes.TUTOR)
                            },
                            onOpenLesson = { topicId ->
                                viewModel.selectTopic(topicId)
                                navController.navigate(Routes.LESSON)
                            },
                            onOpenPractice = { topicId ->
                                viewModel.selectTopic(topicId)
                                viewModel.startPracticeSession(MaharashtraScienceCatalog.topicById(topicId))
                                navController.navigate(Routes.PRACTICE)
                            },
                            onOpenMistakes = { navController.navigate(Routes.MISTAKES) },
                            onOpenRevision = { navController.navigate(Routes.REVISION) },
                            onOpenAnalytics = { navController.navigate(Routes.ANALYTICS) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                        )
                    }

                    // 5. AI Tutor Chat (with Voice STT & TTS)
                    composable(Routes.TUTOR) {
                        TutorChatScreen(
                            uiState = uiState,
                            tutorState = tutorState,
                            messages = tutorMessages,
                            voiceState = voiceState,
                            onBack = { navController.navigate(Routes.DASHBOARD) },
                            onSwitchTopic = { viewModel.openTutorForTopic(it) },
                            onSelectLanguage = { code, name, region ->
                                viewModel.updateLanguage(code, name, region)
                            },
                            onSendMessage = { viewModel.sendTutorMessage(it) },
                            onToggleAutoSpeak = { viewModel.toggleAutoSpeak(it) },
                            onStartVoiceInput = { onPartial, onResult ->
                                viewModel.startVoiceQuestion(onPartial, onResult)
                            },
                            onStopVoiceInput = { viewModel.stopVoiceListening() },
                            onSpeakMessage = { id, text -> viewModel.speakCoachMessage(id, text) },
                            onStopSpeaking = { viewModel.stopCoachSpeaking() },
                            onTestVoiceSpeaker = { viewModel.testVoiceSpeaker() },
                            onStartDirectRecording = { viewModel.startDirectAudioRecording() },
                            onStopDirectRecording = { voiceTypingOnly, onVoiceTyped ->
                                viewModel.stopDirectAudioRecordingAndSend(voiceTypingOnly, onVoiceTyped)
                            },
                            onBuildVoiceIntent = { viewModel.voiceManager.buildRecognizerIntent() },
                            onClearErrors = {
                                viewModel.clearVoiceError()
                                viewModel.clearTutorError()
                            },
                            onDismissQuotaModal = { viewModel.dismissQuotaModal() },
                            onOpenSettingsForUpgrade = { navController.navigate(Routes.SETTINGS) }
                        )
                    }

                    // 6. Learning Diagnosis
                    composable(Routes.DIAGNOSIS) {
                        LearningDiagnosisScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSaveDiagnostic = { correct, total, misconceptions ->
                                viewModel.submitDiagnostic(uiState.activeTopic, correct, total, misconceptions)
                            },
                            onGoToAdaptiveLesson = {
                                navController.navigate(Routes.LESSON) {
                                    popUpTo(Routes.DIAGNOSIS) { inclusive = true }
                                }
                            },
                            onGoToTutor = {
                                viewModel.openTutorForTopic(uiState.activeTopic.id)
                                navController.navigate(Routes.TUTOR)
                            }
                        )
                    }

                    // 7. Interactive Lesson Screen
                    composable(Routes.LESSON) {
                        InteractiveLessonScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onLessonCompleted = { passed -> viewModel.completeLesson(uiState.activeTopic, passed) },
                            onOpenPractice = {
                                viewModel.startPracticeSession(uiState.activeTopic)
                                navController.navigate(Routes.PRACTICE)
                            },
                            onOpenTutor = {
                                viewModel.openTutorForTopic(uiState.activeTopic.id)
                                navController.navigate(Routes.TUTOR)
                            }
                        )
                    }

                    // 8. Practice & Quiz Screen
                    composable(Routes.PRACTICE) {
                        PracticeQuizScreen(
                            uiState = uiState,
                            practiceState = practiceState,
                            onBack = null,
                            onStartSession = { type, diff ->
                                viewModel.startPracticeSession(uiState.activeTopic, type, diff)
                            },
                            onSelectOption = { viewModel.selectMcqOption(it) },
                            onUpdateShortAnswer = { viewModel.updateShortAnswerText(it) },
                            onSubmitAnswer = { viewModel.submitPracticeAnswer(uiState.activeTopic) },
                            onNextQuestion = { viewModel.nextPracticeQuestion() },
                            onGenerateExtraAiQuestion = { tier ->
                                viewModel.appendAiPracticeQuestion(uiState.activeTopic, tier)
                            },
                            onOpenMistakes = { navController.navigate(Routes.MISTAKES) }
                        )
                    }

                    // 9. Mistake Analysis
                    composable(Routes.MISTAKES) {
                        MistakeAnalysisScreen(
                            uiState = uiState,
                            onBack = null,
                            onPracticeTopic = { topicId ->
                                viewModel.selectTopic(topicId)
                                viewModel.startPracticeSession(MaharashtraScienceCatalog.topicById(topicId))
                                navController.navigate(Routes.PRACTICE)
                            },
                            onAskTutorAboutTopic = { topicId ->
                                viewModel.openTutorForTopic(topicId)
                                navController.navigate(Routes.TUTOR)
                            },
                            onToggleResolved = { id, resolved -> viewModel.toggleMistakeResolved(id, resolved) }
                        )
                    }

                    // 10. Revision Centre
                    composable(Routes.REVISION) {
                        RevisionCentreScreen(
                            uiState = uiState,
                            onBack = null,
                            onSubmitConfidence = { topicId, quality ->
                                viewModel.submitRevisionConfidence(topicId, quality)
                            },
                            onOpenPractice = { topicId ->
                                viewModel.selectTopic(topicId)
                                viewModel.startPracticeSession(MaharashtraScienceCatalog.topicById(topicId))
                                navController.navigate(Routes.PRACTICE)
                            }
                        )
                    }

                    // 11. Progress Analytics
                    composable(Routes.ANALYTICS) {
                        ProgressAnalyticsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onOpenUpgradeSettings = { navController.navigate(Routes.SETTINGS) }
                        )
                    }

                    // 12. Settings & Subscription
                    composable(Routes.SETTINGS) {
                        SettingsAndSubscriptionScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onEditCurriculum = { navController.navigate(Routes.CURRICULUM_SELECT) },
                            onUpdateLanguage = { code, name, region ->
                                viewModel.updateLanguage(code, name, region)
                            },
                            onSelectPlanTier = { viewModel.setPlanTier(it) },
                            onToggleDarkTheme = { viewModel.toggleDarkTheme(it) },
                            onToggleAutoSpeak = { viewModel.toggleAutoSpeak(it) },
                            onSaveCustomApiKey = { viewModel.saveCustomApiKey(it) },
                            onDeleteAllData = {
                                viewModel.deleteAllDataAndReset {
                                    navController.navigate(Routes.WELCOME) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
