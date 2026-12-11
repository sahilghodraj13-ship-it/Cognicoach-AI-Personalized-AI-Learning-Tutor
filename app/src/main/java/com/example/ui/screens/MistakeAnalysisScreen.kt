package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MistakeRecordEntity
import com.example.ui.components.CogniTopBar
import com.example.ui.components.EmptyCoachPlaceholder
import com.example.ui.components.GlassNavyCard
import com.example.ui.theme.AmberRevision
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMastery
import com.example.ui.viewmodel.MainAppUiState

@Composable
fun MistakeAnalysisScreen(
    uiState: MainAppUiState,
    onBack: (() -> Unit)?,
    onPracticeTopic: (String) -> Unit,
    onAskTutorAboutTopic: (String) -> Unit,
    onToggleResolved: (id: Long, resolved: Boolean) -> Unit
) {
    val activeMistakes = uiState.mistakes.filter { !it.resolved }
    val resolvedMistakes = uiState.mistakes.filter { it.resolved }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CogniTopBar(
            title = "Mistake Memory",
            subtitle = "${activeMistakes.size} recurring gap(s) • ${resolvedMistakes.size} resolved",
            onBack = onBack
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.mistakes.isEmpty()) {
                    item {
                        EmptyCoachPlaceholder(
                            icon = Icons.Default.CheckCircle,
                            title = "No Mistake Patterns Recorded Yet",
                            subtitle = "Complete a Learning Diagnosis or Practice Quiz. Any recurring misconceptions will appear here with targeted remediation."
                        )
                    }
                } else {
                    if (activeMistakes.isNotEmpty()) {
                        item {
                            Text(
                                text = "Active Misconception Patterns",
                                style = MaterialTheme.typography.titleMedium,
                                color = CoralError
                            )
                        }
                        items(activeMistakes, key = { it.id }) { mistake ->
                            MistakeDetailCard(
                                mistake = mistake,
                                onPractice = { onPracticeTopic(mistake.topicId) },
                                onAskTutor = { onAskTutorAboutTopic(mistake.topicId) },
                                onToggleResolved = { onToggleResolved(mistake.id, true) }
                            )
                        }
                    }

                    if (resolvedMistakes.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Overcome & Resolved",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldMastery
                            )
                        }
                        items(resolvedMistakes, key = { it.id }) { mistake ->
                            MistakeDetailCard(
                                mistake = mistake,
                                onPractice = { onPracticeTopic(mistake.topicId) },
                                onAskTutor = { onAskTutorAboutTopic(mistake.topicId) },
                                onToggleResolved = { onToggleResolved(mistake.id, false) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MistakeDetailCard(
    mistake: MistakeRecordEntity,
    onPractice: () -> Unit,
    onAskTutor: () -> Unit,
    onToggleResolved: () -> Unit
) {
    GlassNavyCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mistake_card_${mistake.id}"),
        borderColor = if (mistake.resolved) EmeraldMastery.copy(alpha = 0.4f)
        else CoralError.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${mistake.subjectName.uppercase()} • ${mistake.topicTitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlueBright
                    )
                    Text(
                        text = mistake.conceptTag,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    color = if (mistake.resolved) EmeraldMastery.copy(alpha = 0.16f)
                    else AmberRevision.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = if (mistake.resolved) "RESOLVED" else "SEEN ${mistake.occurrenceCount}×",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (mistake.resolved) EmeraldMastery else AmberRevision,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Question: ${mistake.questionPrompt}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = CoralError.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Pattern / Why it slipped: ${mistake.misconceptionReason}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Text(
                text = "Correct Anchor: ${mistake.correctAnswer}",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldMastery
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPractice,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Drill")
                }
                OutlinedButton(
                    onClick = onAskTutor,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Coach")
                }
                OutlinedButton(
                    onClick = onToggleResolved,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        if (mistake.resolved) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (mistake.resolved) "Reopen" else "Fixed")
                }
            }
        }
    }
}
