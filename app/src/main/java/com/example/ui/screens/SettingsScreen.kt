package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.curriculum.LanguageCatalog
import com.example.data.local.PlanTier
import com.example.ui.components.AiModeStatusBadge
import com.example.ui.components.CogniTopBar
import com.example.ui.components.GlassNavyCard
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.MainAppUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsAndSubscriptionScreen(
    uiState: MainAppUiState,
    onBack: () -> Unit,
    onEditCurriculum: () -> Unit,
    onUpdateLanguage: (code: String, name: String, region: String) -> Unit,
    onSelectPlanTier: (PlanTier) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onSaveCustomApiKey: (String) -> Unit,
    onDeleteAllData: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showKeyDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var apiKeyDraft by remember(uiState.customApiKey) { mutableStateOf(uiState.customApiKey) }
    var langCodeDraft by remember(uiState.profile?.languageCode) {
        mutableStateOf(uiState.profile?.languageCode ?: "en-IN")
    }
    var langNameDraft by remember(uiState.profile?.languageName) {
        mutableStateOf(uiState.profile?.languageName ?: "English (India)")
    }
    var regionDraft by remember(uiState.profile?.regionName) {
        mutableStateOf(uiState.profile?.regionName ?: "India")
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
                        text = "Choose any regional Indian or international language for AI Tutor explanations, voice input, and audio output.",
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
                        label = { Text("Language Name") },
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
                    onUpdateLanguage(
                        langCodeDraft.ifBlank { "en-IN" },
                        langNameDraft.ifBlank { "English (India)" },
                        regionDraft.ifBlank { "India" }
                    )
                    showLanguageDialog = false
                }) {
                    Text("Apply Language")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete All Student Data?") },
            text = {
                Text("This permanently erases your local profile, tutor chat history, mistake memory, practice attempts, and spaced repetition schedule from this device.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralError, contentColor = Color.White)
                ) {
                    Text("Delete Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showKeyDialog) {
        AlertDialog(
            onDismissRequest = { showKeyDialog = false },
            title = { Text("Optional Gemini API Key") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Configure GEMINI_API_KEY in AI Studio Secrets before building, or paste a personal Gemini API key here for local testing. Leave empty to stay in Demo Mode.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = { apiKeyDraft = it },
                        label = { Text("Gemini API Key") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveCustomApiKey(apiKeyDraft)
                    showKeyDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showKeyDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CogniTopBar(
            title = "Settings & Plan",
            subtitle = "Account, AI engine, and privacy controls",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Student Account & Curriculum Card
            GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = uiState.profile?.fullName ?: "Student",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiState.profile?.studentHandle ?: "Local Student Account",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = ElectricBlue.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "Std ${uiState.profile?.grade ?: 10}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricBlueBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onEditCurriculum,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.School, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Change Grade, Board, or Science Subject")
                    }

                    OutlinedButton(
                        onClick = { showLanguageDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_change_language_button")
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Language: ${uiState.profile?.languageName ?: "English"} (${uiState.profile?.regionName ?: "India"})"
                        )
                    }
                }
            }

            // Freemium Subscription Architecture (No Real Billing)
            GlassNavyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = VioletAccent.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = VioletAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Freemium Plan Architecture (Prototype)", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "No real payment processing is active in this MVP. Toggle tiers to test quota & analytics gating.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val isFree = !uiState.isPremium
                        Surface(
                            onClick = { onSelectPlanTier(PlanTier.FREE) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isFree) ElectricBlue.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (isFree) ElectricBlueBright else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("plan_free_card")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("FREE", style = MaterialTheme.typography.titleSmall, color = ElectricBlueBright)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("• 8 AI Coach turns/day\n• Core Diagnostics\n• Basic Practice & Progress", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Surface(
                            onClick = { onSelectPlanTier(PlanTier.PREMIUM) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (!isFree) VioletAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (!isFree) VioletAccent else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("plan_premium_card")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("PREMIUM", style = MaterialTheme.typography.titleSmall, color = EmeraldMastery)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("• Unlimited AI Coach\n• Exam Readiness Insights\n• Custom Revision Plans", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // AI Engine & Demo Mode Status
            GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("AI Coach Engine", style = MaterialTheme.typography.titleMedium)
                    AiModeStatusBadge(status = uiState.aiStatus)
                    Text(
                        text = if (uiState.aiStatus.isLiveGeminiActive)
                            "Connected to Gemini 2.5 Flash via replaceable AiCoachProvider."
                        else
                            "Running transparent Demo Mode (local pedagogical engine) because no GEMINI_API_KEY secret is configured.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { showKeyDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Configure Optional Gemini API Key")
                    }
                }
            }

            // Preferences
            GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Learning Preferences", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dark Navy Interface", style = MaterialTheme.typography.titleSmall)
                            Text("Low-glare midnight theme", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = uiState.preferences.darkThemeEnabled,
                            onCheckedChange = onToggleDarkTheme
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Read Coach Responses", style = MaterialTheme.typography.titleSmall)
                            Text("Speak AI Tutor replies aloud with Text-to-Speech", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = uiState.preferences.autoSpeakCoachResponses,
                            onCheckedChange = onToggleAutoSpeak
                        )
                    }
                }
            }

            // Privacy & Data Deletion
            GlassNavyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CoralError.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Privacy & Data Control", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Student consent accepted: ${if (uiState.profile?.privacyConsentAccepted == true) "Yes" else "Pending"}. All learning history is stored locally on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralError, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_delete_data_button")
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Delete All My Learning Data")
                    }
                }
            }
        }
    }
}
