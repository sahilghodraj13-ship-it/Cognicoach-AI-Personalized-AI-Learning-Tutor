package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.curriculum.LanguageCatalog
import com.example.data.local.LearningCycleStage
import com.example.data.local.TutorMessageEntity
import com.example.ui.components.AiModeStatusBadge
import com.example.ui.components.CogniTopBar
import com.example.ui.components.GlassNavyCard
import com.example.ui.components.LearningCycleStepper
import com.example.ui.components.ScienceConceptVisualCard
import com.example.ui.theme.AmberRevision
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.MainAppUiState
import com.example.ui.viewmodel.TutorChatUiState
import com.example.voice.VoiceUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TutorChatScreen(
    uiState: MainAppUiState,
    tutorState: TutorChatUiState,
    messages: List<TutorMessageEntity>,
    voiceState: VoiceUiState,
    onBack: (() -> Unit)?,
    onSwitchTopic: (String) -> Unit,
    onSelectLanguage: (code: String, name: String, region: String) -> Unit,
    onSendMessage: (String) -> Unit,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onStartVoiceInput: (onPartial: (String) -> Unit, onResult: (String) -> Unit) -> Unit,
    onStopVoiceInput: () -> Unit,
    onSpeakMessage: (Long, String) -> Unit,
    onStopSpeaking: () -> Unit,
    onTestVoiceSpeaker: () -> Unit,
    onStartDirectRecording: () -> Unit,
    onStopDirectRecording: (voiceTypingOnly: Boolean, onVoiceTyped: (String) -> Unit) -> Unit,
    onBuildVoiceIntent: () -> Intent,
    onClearErrors: () -> Unit,
    onDismissQuotaModal: () -> Unit,
    onOpenSettingsForUpgrade: () -> Unit
) {
    val context = LocalContext.current
    var inputText by rememberSaveable { mutableStateOf("") }
    var textBeforeDictation by remember { mutableStateOf("") }
    var autoSendVoice by rememberSaveable { mutableStateOf(true) }
    var showTopicMenu by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var permissionDeniedBanner by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    var langCodeDraft by remember(uiState.profile?.languageCode) {
        mutableStateOf(uiState.profile?.languageCode ?: "en-IN")
    }
    var langNameDraft by remember(uiState.profile?.languageName) {
        mutableStateOf(uiState.profile?.languageName ?: "English (India)")
    }
    var regionDraft by remember(uiState.profile?.regionName) {
        mutableStateOf(uiState.profile?.regionName ?: "India")
    }

    val currentStage = runCatching {
        LearningCycleStage.valueOf(tutorState.session?.currentStage ?: LearningCycleStage.DIAGNOSE.name)
    }.getOrDefault(LearningCycleStage.DIAGNOSE)

    LaunchedEffect(uiState.activeTopic.id) {
        if (tutorState.session?.topicId != uiState.activeTopic.id) {
            onSwitchTopic(uiState.activeTopic.id)
        }
    }

    val appendDictatedText: (String) -> Unit = { spoken ->
        val base = textBeforeDictation.trim()
        inputText = if (base.isBlank()) spoken else "$base $spoken"
    }

    val launchMicDictation: () -> Unit = {
        textBeforeDictation = if (autoSendVoice) "" else inputText
        onStartVoiceInput(
            { partial ->
                if (!autoSendVoice) {
                    val base = textBeforeDictation.trim()
                    inputText = if (base.isBlank()) partial else "$base $partial"
                } else {
                    inputText = partial
                }
            },
            { finalSpoken ->
                if (autoSendVoice) {
                    inputText = ""
                    onSendMessage(finalSpoken)
                } else {
                    appendDictatedText(finalSpoken)
                }
            }
        )
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotBlank()) {
                onClearErrors()
                if (autoSendVoice) {
                    onSendMessage(spoken)
                    inputText = ""
                } else {
                    textBeforeDictation = inputText
                    appendDictatedText(spoken)
                }
            }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedBanner = false
            onClearErrors()
            launchMicDictation()
        } else {
            permissionDeniedBanner = true
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Coach Language & Region") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Pick any regional Indian state language or international nationality language. Both voice input, tutor explanations, and voice output adapt.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LanguageCatalog.options.forEach { opt ->
                            FilterChip(
                                selected = langCodeDraft.equals(opt.code, ignoreCase = true),
                                onClick = {
                                    langCodeDraft = opt.code
                                    langNameDraft = opt.name
                                    regionDraft = opt.regionLabel
                                },
                                label = { Text(opt.name, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = langNameDraft,
                        onValueChange = { langNameDraft = it },
                        label = { Text("Custom Language") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = regionDraft,
                        onValueChange = { regionDraft = it },
                        label = { Text("State, Region or Nationality") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSelectLanguage(
                        langCodeDraft.ifBlank { "en-IN" },
                        langNameDraft.ifBlank { "English (India)" },
                        regionDraft.ifBlank { "India" }
                    )
                    showLanguageDialog = false
                }) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (tutorState.showQuotaModal) {
        AlertDialog(
            onDismissRequest = onDismissQuotaModal,
            title = { Text("Daily Free AI Limit Reached") },
            text = {
                Text("Free tier includes 8 guided AI Tutor turns per day. Switch to Premium Preview in Settings for higher limits and personalized mastery plans (no real billing in MVP).")
            },
            confirmButton = {
                Button(onClick = {
                    onDismissQuotaModal()
                    onOpenSettingsForUpgrade()
                }) {
                    Text("View Plans")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissQuotaModal) {
                    Text("Close")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CogniTopBar(
            title = "AI Learning Coach",
            subtitle = uiState.activeTopic.title,
            onBack = onBack,
            actions = {
                // Language & Region Picker
                IconButton(
                    onClick = { showLanguageDialog = true },
                    modifier = Modifier.testTag("tutor_language_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Change coach language",
                        tint = ElectricBlueBright
                    )
                }

                // Auto-read TTS toggle
                IconButton(
                    onClick = {
                        val next = !uiState.preferences.autoSpeakCoachResponses
                        onToggleAutoSpeak(next)
                        if (!next) onStopSpeaking()
                    },
                    modifier = Modifier.testTag("tutor_auto_speak_toggle")
                ) {
                    Icon(
                        imageVector = if (uiState.preferences.autoSpeakCoachResponses)
                            Icons.AutoMirrored.Filled.VolumeUp
                        else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = if (uiState.preferences.autoSpeakCoachResponses)
                            "Auto-read responses enabled"
                        else "Auto-read responses disabled",
                        tint = if (uiState.preferences.autoSpeakCoachResponses) ElectricBlueBright
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box {
                    IconButton(
                        onClick = { showTopicMenu = true },
                        modifier = Modifier.testTag("tutor_topic_switcher")
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = "Switch topic")
                    }
                    DropdownMenu(
                        expanded = showTopicMenu,
                        onDismissRequest = { showTopicMenu = false }
                    ) {
                        uiState.availableTopics.forEach { topic ->
                            DropdownMenuItem(
                                text = { Text("Std ${topic.grade} • ${topic.title}") },
                                onClick = {
                                    showTopicMenu = false
                                    onSwitchTopic(topic.id)
                                }
                            )
                        }
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            // Status + Learning Cycle Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AiModeStatusBadge(status = uiState.aiStatus)
                    Text(
                        text = if (uiState.isPremium) "Unlimited Turns"
                        else "${uiState.remainingFreeAiTurns} free turns left today",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${uiState.profile?.languageName ?: "English"} • ${voiceState.ttsStatusText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (voiceState.isTtsReady) EmeraldMastery else AmberRevision,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { showLanguageDialog = true },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Language", style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(
                        onClick = {
                            if (voiceState.isSpeaking) onStopSpeaking() else onTestVoiceSpeaker()
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("tutor_test_speaker_button")
                    ) {
                        Text(
                            text = if (voiceState.isSpeaking) "Stop Audio" else "Test Speaker",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                LearningCycleStepper(currentStage = currentStage)
            }

            // Messages Feed
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    TutorMessageBubble(
                        message = msg,
                        topicId = uiState.activeTopic.id,
                        topicTitle = uiState.activeTopic.title,
                        isCurrentlySpeaking = voiceState.isSpeaking && voiceState.activeSpeakingMessageId == msg.id,
                        onToggleSpeak = {
                            if (voiceState.isSpeaking && voiceState.activeSpeakingMessageId == msg.id) {
                                onStopSpeaking()
                            } else {
                                onSpeakMessage(msg.id, msg.content)
                            }
                        }
                    )
                }
                if (tutorState.isSending) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = ElectricBlueBright
                            )
                            Text(
                                text = "Coach is evaluating your reasoning...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Voice Listening / Direct Recording / Error Feedback Banners
            AnimatedVisibility(visible = voiceState.isListening || voiceState.isDirectRecording) {
                Surface(
                    color = ElectricBlue.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ElectricBlueBright),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = ElectricBlueBright
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        voiceState.isDirectRecording ->
                                            if (voiceState.audioDetected) "Recording voice... Tap Stop & Send"
                                            else "Recording... waiting for mic audio"
                                        voiceState.partialTranscript.isNotBlank() -> voiceState.partialTranscript
                                        voiceState.audioDetected -> "Hearing audio... keep speaking"
                                        else -> "Listening... waiting for mic audio"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            TextButton(onClick = {
                                if (voiceState.isDirectRecording) {
                                    onStopDirectRecording(!autoSendVoice) { typed ->
                                        textBeforeDictation = inputText
                                        appendDictatedText(typed)
                                    }
                                } else {
                                    onStopVoiceInput()
                                }
                            }) {
                                Text(if (voiceState.isDirectRecording) "Stop & Send" else "Stop")
                            }
                        }
                        LinearProgressIndicator(
                            progress = { voiceState.rmsLevel.coerceIn(0.15f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = permissionDeniedBanner || voiceState.errorMessage != null || tutorState.errorMessage != null) {
                val msg = when {
                    permissionDeniedBanner -> "Microphone permission was denied. Enable it in App Settings to use voice input, or type your question below."
                    voiceState.errorMessage != null -> voiceState.errorMessage
                    else -> tutorState.errorMessage.orEmpty()
                }
                Surface(
                    color = CoralError.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (voiceState.shouldOfferSystemVoiceFallback) {
                                TextButton(onClick = {
                                    permissionDeniedBanner = false
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        onStartDirectRecording()
                                    } else {
                                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }) {
                                    Text("Record Audio")
                                }
                                val voiceIntent = onBuildVoiceIntent()
                                val canLaunchSystemVoice = voiceIntent.resolveActivity(context.packageManager) != null
                                if (canLaunchSystemVoice) {
                                    TextButton(onClick = {
                                        permissionDeniedBanner = false
                                        onClearErrors()
                                        runCatching { systemSpeechLauncher.launch(voiceIntent) }
                                    }) {
                                        Text("Voice Dialog")
                                    }
                                }
                            }
                            TextButton(onClick = {
                                permissionDeniedBanner = false
                                onClearErrors()
                            }) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }

            // Quick Pedagogical Prompts + Voice Typing & Visual Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !autoSendVoice,
                    onClick = { autoSendVoice = !autoSendVoice },
                    leadingIcon = {
                        Icon(
                            Icons.Default.RecordVoiceOver,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (autoSendVoice) "Voice: Auto-Send" else "Voice Typing: Into Box",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VioletAccent,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("tutor_voice_typing_toggle")
                )
                AssistChip(
                    onClick = {
                        if (voiceState.isDirectRecording) {
                            onStopDirectRecording(!autoSendVoice) { typed ->
                                textBeforeDictation = inputText
                                appendDictatedText(typed)
                            }
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                permissionDeniedBanner = false
                                onStartDirectRecording()
                            } else {
                                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    label = {
                        Text(
                            text = if (voiceState.isDirectRecording) "Stop Recording" else "Record Audio",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                )
                listOf(
                    "Show visual diagram",
                    "Explain simpler",
                    "Give real-world analogy",
                    "Quiz me"
                ).forEach { prompt ->
                    AssistChip(
                        onClick = { onSendMessage(prompt) },
                        label = { Text(prompt, style = MaterialTheme.typography.bodySmall) }
                    )
                }
            }

            // Input + Voice Microphone + Send Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledIconButton(
                    onClick = {
                        when {
                            voiceState.isDirectRecording -> onStopDirectRecording(!autoSendVoice) { typed ->
                                textBeforeDictation = inputText
                                appendDictatedText(typed)
                            }
                            voiceState.isListening -> onStopVoiceInput()
                            else -> {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    permissionDeniedBanner = false
                                    onClearErrors()
                                    launchMicDictation()
                                } else {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        }
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (voiceState.isListening || voiceState.isDirectRecording) CoralError else VioletAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tutor_voice_mic_button")
                ) {
                    Icon(
                        imageVector = if (voiceState.isListening || voiceState.isDirectRecording) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (voiceState.isListening || voiceState.isDirectRecording) "Stop voice input" else "Speak question"
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = {
                        inputText = it
                        if (voiceState.errorMessage != null || tutorState.errorMessage != null) {
                            onClearErrors()
                        }
                    },
                    placeholder = { Text("Ask or answer your coach...") },
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank() && !tutorState.isSending) {
                                onClearErrors()
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        }
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tutor_message_input")
                )

                FilledIconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onClearErrors()
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank() && !tutorState.isSending,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = ElectricBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tutor_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
                }
            }
        }
    }
}

@Composable
private fun TutorMessageBubble(
    message: TutorMessageEntity,
    topicId: String,
    topicTitle: String,
    isCurrentlySpeaking: Boolean,
    onToggleSpeak: () -> Unit
) {
    val isUser = message.role == "USER"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            Image(
                painter = painterResource(id = R.drawable.img_coach_avatar),
                contentDescription = "CogniCoach avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(top = 4.dp, end = 8.dp)
                    .size(34.dp)
                    .clip(CircleShape)
            )
        }

        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            if (isUser) {
                Surface(
                    color = ElectricBlue,
                    shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
                ) {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            } else {
                GlassNavyCard(
                    borderColor = if (isCurrentlySpeaking) ElectricBlueBright
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = message.cycleStage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlueBright,
                                    fontWeight = FontWeight.Bold
                                )
                                if (message.isDemoResponse) {
                                    Text(
                                        text = "• DEMO ENGINE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberRevision
                                    )
                                }
                            }

                            IconButton(
                                onClick = onToggleSpeak,
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("tts_play_button_${message.id}")
                            ) {
                                Icon(
                                    imageVector = if (isCurrentlySpeaking) Icons.Default.Stop
                                    else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (isCurrentlySpeaking) "Stop audio" else "Read aloud",
                                    tint = if (isCurrentlySpeaking) EmeraldMastery else ElectricBlueBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = message.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (message.showVisualDiagram) {
                            ScienceConceptVisualCard(
                                topicId = topicId,
                                topicTitle = topicTitle
                            )
                        }

                        if (message.analogyHighlight.isNotBlank()) {
                            Surface(
                                color = VioletAccent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, VioletAccent.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = AmberRevision,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Real-World Analogy: ${message.analogyHighlight}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
