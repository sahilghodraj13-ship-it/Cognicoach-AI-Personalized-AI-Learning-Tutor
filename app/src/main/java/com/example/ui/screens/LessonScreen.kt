package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.data.local.DiagnosedLevel
import com.example.ui.components.CogniTopBar
import com.example.ui.components.GlassNavyCard
import com.example.ui.components.ScienceConceptVisualCard
import com.example.ui.theme.AmberRevision
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.MainAppUiState

private enum class LessonDepthMode(val label: String) {
    SIMPLER("Simpler Analogy"),
    STANDARD("Standard"),
    DEEP_DIVE("Board Deep Dive")
}

@Composable
fun InteractiveLessonScreen(
    uiState: MainAppUiState,
    onBack: () -> Unit,
    onLessonCompleted: (checkPassed: Boolean) -> Unit,
    onOpenPractice: () -> Unit,
    onOpenTutor: () -> Unit
) {
    val topic = uiState.activeTopic
    val lesson = topic.lesson
    val progress = uiState.progressList.firstOrNull { it.topicId == topic.id }
    val diagnosed = progress?.let {
        runCatching { DiagnosedLevel.valueOf(it.diagnosedLevel) }.getOrNull()
    } ?: DiagnosedLevel.UNASSESSED

    val initialMode = remember(topic.id, diagnosed) {
        when (diagnosed) {
            DiagnosedLevel.NEEDS_FOUNDATION -> LessonDepthMode.SIMPLER
            DiagnosedLevel.PROFICIENT, DiagnosedLevel.MASTERED -> LessonDepthMode.DEEP_DIVE
            else -> LessonDepthMode.STANDARD
        }
    }
    var depthMode by remember(topic.id) { mutableStateOf(initialMode) }
    var selectedCheckOption by remember(topic.id) { mutableStateOf<Int?>(null) }
    var checkSubmitted by remember(topic.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CogniTopBar(
            title = topic.title,
            subtitle = "Std ${topic.grade} ${topic.subjectName} • Adaptive Lesson",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Adaptive Depth Toggle
            GlassNavyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = VioletAccent.copy(alpha = 0.45f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Adaptive Explanation Mode (Auto-selected: ${initialMode.label})",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueBright
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LessonDepthMode.entries.forEach { mode ->
                            FilterChip(
                                selected = depthMode == mode,
                                onClick = { depthMode = mode },
                                label = { Text(mode.label, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Learning Objective & Prerequisite Recap
            GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Learning Objective", style = MaterialTheme.typography.labelSmall, color = ElectricBlueBright)
                    Text(lesson.learningObjective, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Prerequisite Recap: ${lesson.prerequisiteRecap}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Visual Concept Diagram
            ScienceConceptVisualCard(
                topicId = topic.id,
                topicTitle = topic.title
            )

            // Real-World Analogy Card
            GlassNavyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = AmberRevision.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = AmberRevision)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Real-World Analogy", style = MaterialTheme.typography.titleSmall, color = AmberRevision)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(lesson.realWorldAnalogy, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Adaptive Content Body
            GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = when (depthMode) {
                            LessonDepthMode.SIMPLER -> "Simplified Step-by-Step Intuition"
                            LessonDepthMode.STANDARD -> "Core Concept Breakdown"
                            LessonDepthMode.DEEP_DIVE -> "Core Steps + Exam Board Depth"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )

                    val steps = if (depthMode == LessonDepthMode.SIMPLER) {
                        lesson.simplerBreakdown
                    } else {
                        lesson.coreSteps
                    }
                    steps.forEach { step ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (depthMode == LessonDepthMode.DEEP_DIVE) {
                        Surface(
                            color = VioletAccent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, VioletAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Board Exam Strategy: ${lesson.deepDiveExtension}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Formula / Anchor Rule
            GlassNavyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ElectricBlueBright.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Functions, contentDescription = null, tint = ElectricBlueBright)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Key Formula / Rule", style = MaterialTheme.typography.labelSmall, color = ElectricBlueBright)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lesson.keyFormulaOrRule,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // Understanding Check before moving forward
            GlassNavyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = EmeraldMastery.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Check Understanding Before Advancing",
                        style = MaterialTheme.typography.titleSmall,
                        color = EmeraldMastery
                    )
                    Text(lesson.understandingCheckPrompt, style = MaterialTheme.typography.bodyMedium)

                    lesson.understandingCheckOptions.forEachIndexed { idx, opt ->
                        val selected = selectedCheckOption == idx
                        val isRight = idx == lesson.understandingCheckCorrectIndex
                        val border = when {
                            checkSubmitted && isRight -> EmeraldMastery
                            checkSubmitted && selected && !isRight -> CoralError
                            selected -> ElectricBlueBright
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        }
                        Surface(
                            onClick = { if (!checkSubmitted) selectedCheckOption = idx },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, border),
                            color = if (selected) ElectricBlue.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_check_opt_$idx")
                        ) {
                            Text(
                                text = "${'A' + idx}. $opt",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (!checkSubmitted) {
                        Button(
                            onClick = {
                                checkSubmitted = true
                                val passed = selectedCheckOption == lesson.understandingCheckCorrectIndex
                                onLessonCompleted(passed)
                            },
                            enabled = selectedCheckOption != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("lesson_verify_button")
                        ) {
                            Text("Verify & Complete Lesson")
                        }
                    } else {
                        val passed = selectedCheckOption == lesson.understandingCheckCorrectIndex
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (passed) EmeraldMastery else AmberRevision,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (passed) "Concept Verified!" else "Review Explanation & Try Simpler Mode",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (passed) EmeraldMastery else AmberRevision
                            )
                        }
                        Text(lesson.understandingCheckFeedback, style = MaterialTheme.typography.bodySmall)
                        if (!passed && depthMode != LessonDepthMode.SIMPLER) {
                            OutlinedButton(onClick = { depthMode = LessonDepthMode.SIMPLER }) {
                                Text("Switch to Simpler Analogy Mode")
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenTutor,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ask Coach")
                }
                Button(
                    onClick = onOpenPractice,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("lesson_to_practice_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White)
                ) {
                    Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Practice Quiz")
                }
            }
        }
    }
}
