package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.ui.theme.AmberRevision
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.MainAppUiState
import kotlinx.coroutines.launch

@Composable
fun LearningDiagnosisScreen(
    uiState: MainAppUiState,
    onBack: () -> Unit,
    onSaveDiagnostic: suspend (correct: Int, total: Int, misconceptions: List<Pair<String, String>>) -> DiagnosedLevel,
    onGoToAdaptiveLesson: () -> Unit,
    onGoToTutor: () -> Unit
) {
    val topic = uiState.activeTopic
    val questions = topic.diagnosticQuestions
    val scope = rememberCoroutineScope()

    var currentIndex by remember(topic.id) { mutableIntStateOf(0) }
    var selectedOption by remember(topic.id) { mutableStateOf<Int?>(null) }
    var submittedCurrent by remember(topic.id) { mutableStateOf(false) }
    var correctCount by remember(topic.id) { mutableIntStateOf(0) }
    val misconceptionsFound = remember(topic.id) { mutableStateListOf<Pair<String, String>>() }
    var resultLevel by remember(topic.id) { mutableStateOf<DiagnosedLevel?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CogniTopBar(
            title = "Learning Diagnosis",
            subtitle = "${topic.title} • Prerequisite Check",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (resultLevel != null) {
                val level = resultLevel!!
                GlassNavyCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ElectricBlueBright.copy(alpha = 0.6f)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TrackChanges, contentDescription = null, tint = ElectricBlueBright)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Personalized Learning Profile", style = MaterialTheme.typography.titleLarge)
                        }

                        Surface(
                            color = when (level) {
                                DiagnosedLevel.PROFICIENT, DiagnosedLevel.MASTERED -> EmeraldMastery.copy(alpha = 0.16f)
                                DiagnosedLevel.DEVELOPING -> ElectricBlue.copy(alpha = 0.18f)
                                else -> AmberRevision.copy(alpha = 0.18f)
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Readiness: ${level.label} ($correctCount/${questions.size} diagnostic checks passed)",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        if (misconceptionsFound.isEmpty()) {
                            Text(
                                text = "Strong prerequisite foundations! You are ready for the Standard or Deep-Dive lesson and challenge practice.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text("Detected Knowledge Gaps & Misconceptions:", style = MaterialTheme.typography.titleSmall)
                            misconceptionsFound.forEach { (concept, reason) ->
                                Surface(
                                    color = CoralError.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(concept, style = MaterialTheme.typography.labelLarge, color = CoralError)
                                        Text(reason, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            Text(
                                text = "Coach Recommendation: Your Interactive Lesson has automatically adapted to 'Simpler Analogy Mode' to patch these gaps first.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricBlueBright
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = onGoToAdaptiveLesson,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("diagnosis_go_lesson_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Adapted Lesson")
                        }

                        OutlinedButton(
                            onClick = onGoToTutor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Discuss Gaps with AI Tutor")
                        }
                    }
                }
            } else {
                val question = questions[currentIndex]

                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / questions.size },
                    modifier = Modifier.fillMaxWidth(),
                    color = ElectricBlueBright
                )

                Text(
                    text = "DIAGNOSTIC ${currentIndex + 1} OF ${questions.size} • Testing: ${question.prerequisiteConcept}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricBlueBright
                )

                GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        question.options.forEachIndexed { idx, opt ->
                            val isSelected = selectedOption == idx
                            val isCorrect = idx == question.correctIndex
                            val borderColor = when {
                                submittedCurrent && isCorrect -> EmeraldMastery
                                submittedCurrent && isSelected && !isCorrect -> CoralError
                                isSelected -> ElectricBlueBright
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            }
                            val bgColor = when {
                                submittedCurrent && isCorrect -> EmeraldMastery.copy(alpha = 0.14f)
                                submittedCurrent && isSelected && !isCorrect -> CoralError.copy(alpha = 0.14f)
                                isSelected -> ElectricBlue.copy(alpha = 0.16f)
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            }

                            Surface(
                                onClick = { if (!submittedCurrent) selectedOption = idx },
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("diag_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${'A' + idx}.",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ElectricBlueBright
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = opt, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                if (submittedCurrent) {
                    val isRight = selectedOption == question.correctIndex
                    GlassNavyCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (isRight) EmeraldMastery else AmberRevision
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isRight) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = if (isRight) EmeraldMastery else AmberRevision,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isRight) "Prerequisite Verified" else "Misconception Detected",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isRight) EmeraldMastery else AmberRevision
                                )
                            }
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (!isRight) {
                                Text(
                                    text = "Common Trap: ${question.misconceptionOnWrong}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (!submittedCurrent) {
                            val chosen = selectedOption ?: return@Button
                            val isRight = chosen == question.correctIndex
                            if (isRight) {
                                correctCount++
                            } else {
                                misconceptionsFound.add(question.prerequisiteConcept to question.misconceptionOnWrong)
                            }
                            submittedCurrent = true
                        } else {
                            if (currentIndex + 1 < questions.size) {
                                currentIndex++
                                selectedOption = null
                                submittedCurrent = false
                            } else {
                                scope.launch {
                                    resultLevel = onSaveDiagnostic(
                                        correctCount,
                                        questions.size,
                                        misconceptionsFound.toList()
                                    )
                                }
                            }
                        }
                    },
                    enabled = selectedOption != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("diag_submit_next_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = VioletAccent, contentColor = Color.White)
                ) {
                    Text(
                        text = when {
                            !submittedCurrent -> "Check Diagnosis Answer"
                            currentIndex + 1 < questions.size -> "Next Diagnostic Question"
                            else -> "Generate Learning Profile"
                        }
                    )
                }
            }
        }
    }
}
