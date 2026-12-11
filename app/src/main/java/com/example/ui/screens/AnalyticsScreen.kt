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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.CogniTopBar
import com.example.ui.components.EmptyCoachPlaceholder
import com.example.ui.components.GlassNavyCard
import com.example.ui.components.MasteryProgressBar
import com.example.ui.components.MasteryRingGauge
import com.example.ui.components.WeeklyLearningBarChart
import com.example.ui.components.masteryColorFor
import com.example.ui.theme.AmberRevision
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.MainAppUiState

@Composable
fun ProgressAnalyticsScreen(
    uiState: MainAppUiState,
    onBack: () -> Unit,
    onOpenUpgradeSettings: () -> Unit
) {
    val avgMastery = if (uiState.progressList.isEmpty()) 0
    else uiState.progressList.map { it.masteryScore }.average().toInt()

    val subjectGroups = uiState.progressList.groupBy { it.subjectName }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CogniTopBar(
            title = "Progress Analytics",
            subtitle = "Mastery trends & subject breakdown",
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MasteryRingGauge(
                                percent = avgMastery,
                                label = "AVG MASTERY",
                                accentColor = ElectricBlueBright
                            )
                            MasteryRingGauge(
                                percent = uiState.practiceAccuracyPercent,
                                label = "ACCURACY",
                                accentColor = EmeraldMastery
                            )
                        }
                    }
                }

                item {
                    GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("7-Day Learning Velocity", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(10.dp))
                            WeeklyLearningBarChart(data = uiState.weeklyActivityCounts)
                        }
                    }
                }

                if (subjectGroups.isEmpty()) {
                    item {
                        EmptyCoachPlaceholder(
                            icon = Icons.Default.Analytics,
                            title = "No Subject Data Yet",
                            subtitle = "Start a topic Diagnosis, Lesson, or Practice Quiz to track your Physics, Chemistry, and Biology growth."
                        )
                    }
                } else {
                    item {
                        Text("Subject Mastery Breakdown", style = MaterialTheme.typography.titleMedium)
                    }
                    items(subjectGroups.entries.toList(), key = { it.key }) { (subject, items) ->
                        val avg = items.map { it.masteryScore }.average().toInt()
                        GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("$avg%", style = MaterialTheme.typography.labelLarge, color = masteryColorFor(avg))
                                }
                                MasteryProgressBar(score = avg)
                                items.forEach { topicProg ->
                                    Text(
                                        text = "• ${topicProg.topicTitle}: ${topicProg.masteryScore}% (${topicProg.diagnosedLevel.replace("_", " ")})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Freemium Advanced Analytics Preview
                item {
                    GlassNavyCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = VioletAccent.copy(alpha = 0.55f)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!uiState.isPremium) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = AmberRevision)
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = if (uiState.isPremium) "Pro Mastery Insights (Active)"
                                    else "Pro Analytics & Exam Readiness Forecast",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            if (uiState.isPremium) {
                                val resolvedCount = uiState.mistakes.count { it.resolved }
                                Text(
                                    text = "• Misconception Resolution Rate: ${if (uiState.mistakes.isEmpty()) 100 else (resolvedCount * 100 / uiState.mistakes.size)}%\n• Recommended Focus: ${uiState.needsImprovementList.firstOrNull()?.topicTitle ?: "Keep advancing with Challenge Practice!"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            } else {
                                Text(
                                    text = "Unlock board-exam readiness prediction, misconception velocity tracking, and custom weekly study plans in Pro Preview.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = onOpenUpgradeSettings,
                                    colors = ButtonDefaults.buttonColors(containerColor = VioletAccent, contentColor = Color.White)
                                ) {
                                    Text("Preview Pro Plan")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
