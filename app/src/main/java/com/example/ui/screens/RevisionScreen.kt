package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.curriculum.MaharashtraScienceCatalog
import com.example.data.local.RevisionItemEntity
import com.example.ui.components.CogniTopBar
import com.example.ui.components.EmptyCoachPlaceholder
import com.example.ui.components.GlassNavyCard
import com.example.ui.theme.AmberRevision
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.MainAppUiState
import java.util.concurrent.TimeUnit

@Composable
fun RevisionCentreScreen(
    uiState: MainAppUiState,
    onBack: (() -> Unit)?,
    onSubmitConfidence: (topicId: String, quality: Int) -> Unit,
    onOpenPractice: (String) -> Unit
) {
    val now = System.currentTimeMillis()
    val dueItems = uiState.revisions.filter { it.nextReviewAt <= now }
    val upcomingItems = uiState.revisions.filter { it.nextReviewAt > now }

    var activeFlashTopicId by remember { mutableStateOf<String?>(null) }
    var revealAnswer by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CogniTopBar(
            title = "Smart Revision Centre",
            subtitle = "Spaced repetition • ${dueItems.size} due now",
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
                // Active 3-Minute Flash Revision Session
                val flashId = activeFlashTopicId
                if (flashId != null) {
                    item {
                        val topic = MaharashtraScienceCatalog.topicById(flashId)
                        GlassNavyCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = VioletAccent
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "ACTIVE FLASH REVISION • ${topic.subjectName.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlueBright
                                )
                                Text(topic.title, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "Recall Prompt: ${topic.lesson.understandingCheckPrompt}",
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                if (!revealAnswer) {
                                    Button(
                                        onClick = { revealAnswer = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("revision_reveal_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = VioletAccent, contentColor = Color.White)
                                    ) {
                                        Icon(Icons.Default.Visibility, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Reveal Core Rule & Answer")
                                    }
                                } else {
                                    Surface(
                                        color = ElectricBlue.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Anchor Rule: ${topic.lesson.keyFormulaOrRule}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = ElectricBlueBright
                                            )
                                            Text(
                                                text = topic.lesson.understandingCheckFeedback,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                    Text(
                                        text = "How well did you recall this?",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                onSubmitConfidence(flashId, 1)
                                                activeFlashTopicId = null
                                                revealAnswer = false
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Forgot (1d)", color = CoralError)
                                        }
                                        Button(
                                            onClick = {
                                                onSubmitConfidence(flashId, 3)
                                                activeFlashTopicId = null
                                                revealAnswer = false
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White)
                                        ) {
                                            Text("Good (3d)")
                                        }
                                        Button(
                                            onClick = {
                                                onSubmitConfidence(flashId, 5)
                                                activeFlashTopicId = null
                                                revealAnswer = false
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMastery, contentColor = Color.White)
                                        ) {
                                            Text("Easy (7d+)")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.revisions.isEmpty()) {
                    item {
                        EmptyCoachPlaceholder(
                            icon = Icons.Default.Replay,
                            title = "Your Revision Queue is Ready",
                            subtitle = "Complete a Learning Diagnosis, Lesson, or Practice Quiz. Weak concepts are automatically prioritized with spaced repetition."
                        )
                    }
                } else {
                    if (dueItems.isNotEmpty()) {
                        item {
                            Text(
                                text = "Due for Revision Now (${dueItems.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = AmberRevision
                            )
                        }
                        items(dueItems, key = { it.topicId }) { item ->
                            RevisionScheduleCard(
                                item = item,
                                isDue = true,
                                onStartFlash = {
                                    activeFlashTopicId = item.topicId
                                    revealAnswer = false
                                },
                                onPractice = { onOpenPractice(item.topicId) }
                            )
                        }
                    }

                    if (upcomingItems.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Upcoming Spaced Schedule",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        items(upcomingItems, key = { it.topicId }) { item ->
                            RevisionScheduleCard(
                                item = item,
                                isDue = false,
                                onStartFlash = {
                                    activeFlashTopicId = item.topicId
                                    revealAnswer = false
                                },
                                onPractice = { onOpenPractice(item.topicId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RevisionScheduleCard(
    item: RevisionItemEntity,
    isDue: Boolean,
    onStartFlash: () -> Unit,
    onPractice: () -> Unit
) {
    val daysUntil = TimeUnit.MILLISECONDS.toDays((item.nextReviewAt - System.currentTimeMillis()).coerceAtLeast(0L))
    GlassNavyCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("revision_card_${item.topicId}"),
        borderColor = if (isDue) AmberRevision.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.subjectName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlueBright
                    )
                    Text(
                        text = item.topicTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    color = if (isDue) AmberRevision.copy(alpha = 0.18f) else EmeraldMastery.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = if (isDue) AmberRevision else EmeraldMastery,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isDue) "DUE NOW • P${item.priorityScore}" else "IN ${daysUntil.coerceAtLeast(1)}D",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDue) AmberRevision else EmeraldMastery
                        )
                    }
                }
            }

            Text(
                text = "Interval: ${item.intervalDays} day(s) • Successful recalls: ${item.repetitionCount}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onStartFlash,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("3-Min Flash Recall")
                }
                OutlinedButton(
                    onClick = onPractice,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Practice Quiz")
                }
            }
        }
    }
}
