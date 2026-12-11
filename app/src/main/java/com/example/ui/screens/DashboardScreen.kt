package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.curriculum.TopicDefinition
import com.example.ui.components.AiModeStatusBadge
import com.example.ui.components.GlassNavyCard
import com.example.ui.components.MasteryProgressBar
import com.example.ui.components.MetricStatTile
import com.example.ui.components.WeeklyLearningBarChart
import com.example.ui.theme.AmberRevision
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.MainAppUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    uiState: MainAppUiState,
    onOpenCurriculumSelect: () -> Unit,
    onOpenDiagnosis: (String) -> Unit,
    onOpenTutor: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenPractice: (String) -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenRevision: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val profile = uiState.profile
    val firstName = profile?.fullName?.split(" ")?.firstOrNull() ?: "Student"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_science_banner),
                        contentDescription = "Science dashboard header",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        NavyMidnight.copy(alpha = 0.92f),
                                        NavyMidnight.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AiModeStatusBadge(status = uiState.aiStatus)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onOpenAnalytics,
                                    modifier = Modifier.testTag("dashboard_analytics_button")
                                ) {
                                    Icon(
                                        Icons.Default.Analytics,
                                        contentDescription = "Progress Analytics",
                                        tint = Color.White
                                    )
                                }
                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier.testTag("dashboard_settings_button")
                                ) {
                                    Icon(
                                        Icons.Default.Settings,
                                        contentDescription = "Settings and Plan",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Welcome back, $firstName",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = onOpenCurriculumSelect,
                                color = ElectricBlue.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.5f)),
                                modifier = Modifier.testTag("dashboard_switch_curriculum")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Tune,
                                        contentDescription = null,
                                        tint = ElectricBlueBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Std ${profile?.grade ?: 10} • ${profile?.boardName ?: "Maharashtra Board"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                            Surface(
                                onClick = onOpenSettings,
                                color = if (uiState.isPremium) VioletAccent.copy(alpha = 0.35f)
                                else Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = if (uiState.isPremium) "PRO PLAN" else "${uiState.remainingFreeAiTurns}/8 AI turns left",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4 Core Learning Metrics
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricStatTile(
                        label = "Learning Sessions",
                        value = uiState.totalSessionsCount.toString(),
                        icon = Icons.Default.Psychology,
                        accentColor = ElectricBlueBright,
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatTile(
                        label = "Topics Studied",
                        value = uiState.topicsStudiedCount.toString(),
                        icon = Icons.Default.MenuBook,
                        accentColor = VioletAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricStatTile(
                        label = "Mastered Concepts",
                        value = uiState.masteredCount.toString(),
                        icon = Icons.Default.CheckCircle,
                        accentColor = EmeraldMastery,
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatTile(
                        label = "Practice Accuracy",
                        value = if (uiState.attempts.isEmpty()) "—" else "${uiState.practiceAccuracyPercent}%",
                        icon = Icons.Default.Bolt,
                        accentColor = AmberRevision,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Smart Revision & Mistake Memory Quick Banners
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassNavyCard(
                        onClick = onOpenRevision,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_revision_card"),
                        borderColor = AmberRevision.copy(alpha = 0.45f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Replay, contentDescription = null, tint = AmberRevision, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Revision Due", style = MaterialTheme.typography.titleSmall)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (uiState.dueRevisionCount == 0) "All caught up!"
                                else "${uiState.dueRevisionCount} topic(s) ready",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    GlassNavyCard(
                        onClick = onOpenMistakes,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_mistakes_card"),
                        borderColor = CoralError.copy(alpha = 0.45f)
                    ) {
                        val openMistakes = uiState.mistakes.count { !it.resolved }
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = CoralError, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mistake Memory", style = MaterialTheme.typography.titleSmall)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (openMistakes == 0) "No active blind spots"
                                else "$openMistakes concept gap(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Concepts Needing Improvement (if any)
            if (uiState.needsImprovementList.isNotEmpty()) {
                item {
                    GlassNavyCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = AmberRevision.copy(alpha = 0.4f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Concepts Needing Improvement",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            uiState.needsImprovementList.take(3).forEach { prog ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prog.topicTitle, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${prog.subjectName} • ${prog.masteryScore}% mastery",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = { onOpenLesson(prog.topicId) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("Adapt Lesson")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Weekly Learning Progress Chart
            item {
                GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Weekly Learning Progress",
                                style = MaterialTheme.typography.titleMedium
                            )
                            AssistChip(
                                onClick = onOpenAnalytics,
                                label = { Text("Analytics") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Analytics,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        WeeklyLearningBarChart(data = uiState.weeklyActivityCounts)
                    }
                }
            }

            // Syllabus Topics Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Std ${profile?.grade ?: 10} Science Chapters",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Cycle: Diagnose → Master",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlueBright
                    )
                }
            }

            items(uiState.availableTopics, key = { it.id }) { topic ->
                val progress = uiState.progressList.firstOrNull { it.topicId == topic.id }
                TopicActionCard(
                    topic = topic,
                    masteryScore = progress?.masteryScore ?: 0,
                    diagnosedLabel = progress?.diagnosedLevel?.replace("_", " ") ?: "NOT DIAGNOSED",
                    onDiagnose = { onOpenDiagnosis(topic.id) },
                    onTutor = { onOpenTutor(topic.id) },
                    onLesson = { onOpenLesson(topic.id) },
                    onPractice = { onOpenPractice(topic.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopicActionCard(
    topic: TopicDefinition,
    masteryScore: Int,
    diagnosedLabel: String,
    onDiagnose: () -> Unit,
    onTutor: () -> Unit,
    onLesson: () -> Unit,
    onPractice: () -> Unit
) {
    GlassNavyCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("topic_card_${topic.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CH ${topic.chapterNumber} • ${topic.subjectName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlueBright
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    color = VioletAccent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "$masteryScore%",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueBright,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = topic.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            MasteryProgressBar(score = masteryScore)

            Text(
                text = "Status: $diagnosedLabel • ~${topic.estimatedMinutes} min",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onDiagnose,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.TrackChanges, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Diagnose")
                }
                Button(
                    onClick = onTutor,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("AI Tutor")
                }
                OutlinedButton(
                    onClick = onLesson,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Lesson")
                }
                OutlinedButton(
                    onClick = onPractice,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Practice")
                }
            }
        }
    }
}
