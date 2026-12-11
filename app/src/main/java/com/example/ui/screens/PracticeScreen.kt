package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.curriculum.DifficultyTier
import com.example.curriculum.QuestionType
import com.example.ui.components.AiModeStatusBadge
import com.example.ui.components.CogniTopBar
import com.example.ui.components.GlassNavyCard
import com.example.ui.theme.AmberRevision
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.MainAppUiState
import com.example.ui.viewmodel.PracticeEngineUiState

@Composable
fun PracticeQuizScreen(
    uiState: MainAppUiState,
    practiceState: PracticeEngineUiState,
    onBack: (() -> Unit)?,
    onStartSession: (typeFilter: String, difficulty: DifficultyTier?) -> Unit,
    onSelectOption: (Int) -> Unit,
    onUpdateShortAnswer: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onGenerateExtraAiQuestion: (DifficultyTier) -> Unit,
    onOpenMistakes: () -> Unit
) {
    val topic = uiState.activeTopic
    var typeFilter by remember(topic.id) { mutableStateOf("ALL") }
    var diffFilter by remember(topic.id) { mutableStateOf<DifficultyTier?>(null) }

    LaunchedEffect(topic.id) {
        if (practiceState.questions.isEmpty() || practiceState.questions.first().topicId != topic.id) {
            onStartSession("ALL", null)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CogniTopBar(
            title = "Practice Engine",
            subtitle = "${topic.title} • Adaptive Questions",
            onBack = onBack,
            actions = {
                AiModeStatusBadge(status = uiState.aiStatus, modifier = Modifier.padding(end = 12.dp))
            }
        )

        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Mode & Difficulty Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL" to "Mixed", "MCQ" to "MCQ", "SHORT_ANSWER" to "Short Answer").forEach { (key, label) ->
                    FilterChip(
                        selected = typeFilter == key,
                        onClick = {
                            typeFilter = key
                            onStartSession(key, diffFilter)
                        },
                        label = { Text(label) }
                    )
                }
                DifficultyTier.entries.forEach { tier ->
                    FilterChip(
                        selected = diffFilter == tier,
                        onClick = {
                            diffFilter = if (diffFilter == tier) null else tier
                            onStartSession(typeFilter, diffFilter)
                        },
                        label = { Text(tier.label) }
                    )
                }
            }

            if (practiceState.sessionCompleted) {
                val total = practiceState.questions.size.coerceAtLeast(1)
                val pct = (practiceState.sessionCorrectCount * 100) / total
                GlassNavyCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ElectricBlueBright.copy(alpha = 0.6f)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Practice Set Complete", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "Score: ${practiceState.sessionCorrectCount} / $total ($pct%)",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (pct >= 70) EmeraldMastery else AmberRevision
                        )
                        Text(
                            text = "All mistakes were saved to Mistake Memory and your Smart Revision schedule was updated.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { onGenerateExtraAiQuestion(DifficultyTier.CHALLENGE) },
                            enabled = !practiceState.isGeneratingExtra,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VioletAccent, contentColor = Color.White)
                        ) {
                            if (practiceState.isGeneratingExtra) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generating Challenge Question...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate Extra Challenge Question")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onStartSession(typeFilter, diffFilter) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Retry Set")
                            }
                            OutlinedButton(
                                onClick = onOpenMistakes,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mistakes")
                            }
                        }
                    }
                }
            } else {
                val question = practiceState.questions.getOrNull(practiceState.currentIndex)
                if (question != null) {
                    LinearProgressIndicator(
                        progress = { (practiceState.currentIndex + 1).toFloat() / practiceState.questions.size.coerceAtLeast(1) },
                        modifier = Modifier.fillMaxWidth(),
                        color = VioletAccent
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Q${practiceState.currentIndex + 1}/${practiceState.questions.size} • ${question.difficulty.label.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricBlueBright
                        )
                        Text(
                            text = question.conceptTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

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

                            if (question.type == QuestionType.MCQ && question.options.isNotEmpty()) {
                                question.options.forEachIndexed { idx, opt ->
                                    val selected = practiceState.selectedOptionIndex == idx
                                    val isCorrect = idx == question.correctIndex
                                    val border = when {
                                        practiceState.answerSubmitted && isCorrect -> EmeraldMastery
                                        practiceState.answerSubmitted && selected && !isCorrect -> CoralError
                                        selected -> ElectricBlueBright
                                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    }
                                    Surface(
                                        onClick = { onSelectOption(idx) },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, border),
                                        color = if (selected) ElectricBlue.copy(alpha = 0.16f)
                                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("practice_opt_$idx")
                                    ) {
                                        Text(
                                            text = "${'A' + idx}. $opt",
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            } else {
                                OutlinedTextField(
                                    value = practiceState.shortAnswerText,
                                    onValueChange = onUpdateShortAnswer,
                                    label = { Text("Explain your answer in 1–2 sentences") },
                                    minLines = 3,
                                    enabled = !practiceState.answerSubmitted,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("practice_short_answer_input")
                                )
                            }
                        }
                    }

                    if (practiceState.answerSubmitted) {
                        val isRight = practiceState.lastAnswerCorrect
                        GlassNavyCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (isRight) EmeraldMastery else CoralError
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isRight) Icons.Default.CheckCircle else Icons.Default.Close,
                                        contentDescription = null,
                                        tint = if (isRight) EmeraldMastery else CoralError
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isRight) "Correct!" else "Needs Correction — Saved to Mistake Memory",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isRight) EmeraldMastery else CoralError
                                    )
                                }
                                val eval = practiceState.lastEvaluation
                                if (eval != null) {
                                    Text(
                                        text = "Score: ${eval.scorePercent}% ${if (eval.isDemoEvaluation) "(Demo Rubric)" else "(Gemini Eval)"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricBlueBright
                                    )
                                    Text(eval.feedback, style = MaterialTheme.typography.bodyMedium)
                                } else {
                                    Text(question.explanation, style = MaterialTheme.typography.bodyMedium)
                                }
                                if (!isRight) {
                                    Text(
                                        text = "Model Answer: ${question.modelAnswer}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (!practiceState.answerSubmitted) onSubmitAnswer() else onNextQuestion()
                        },
                        enabled = if (!practiceState.answerSubmitted) {
                            !practiceState.isEvaluating && (
                                (question.type == QuestionType.MCQ && practiceState.selectedOptionIndex != null) ||
                                    (question.type == QuestionType.SHORT_ANSWER && practiceState.shortAnswerText.isNotBlank())
                                )
                        } else true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("practice_submit_next_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White)
                    ) {
                        if (practiceState.isEvaluating) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Evaluating Reasoning...")
                        } else {
                            Text(
                                if (!practiceState.answerSubmitted) "Submit Answer"
                                else if (practiceState.currentIndex + 1 < practiceState.questions.size) "Next Question"
                                else "Finish Practice Set"
                            )
                        }
                    }
                }
            }
        }
    }
}
