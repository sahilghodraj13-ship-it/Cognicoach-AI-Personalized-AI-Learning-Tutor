package com.example.ai

import com.example.curriculum.DifficultyTier
import com.example.curriculum.PracticeQuestion
import com.example.curriculum.QuestionType
import com.example.curriculum.TopicDefinition
import com.example.data.local.DiagnosedLevel
import com.example.data.local.LearningCycleStage

/**
 * Clearly labelled Demo Mode local pedagogical engine used when no Gemini API key is configured
 * or when offline. Follows DIAGNOSE -> EXPLAIN -> PRACTICE -> EVALUATE -> ADAPT -> REVISE
 * without pretending incorrect answers are right.
 */
class IntelligentDemoCoachProvider : AiCoachProvider {

    override val providerName: String = "Demo Pedagogical Engine"

    private fun localizedPrefix(context: CoachContext, isSimpler: Boolean = false): String {
        val lang = context.languageCode.lowercase()
        return when {
            lang.startsWith("mr") -> if (isSimpler) {
                "नमस्कार ${context.studentName}! चला ${context.topic.title} अगदी सोप्या भाषेत आणि आकृतीसह समजून घेऊया (${context.regionName}):"
            } else {
                "नमस्कार ${context.studentName}! ${context.topic.title} बद्दल छान प्रश्न विचारलास:"
            }
            lang.startsWith("hi") -> if (isSimpler) {
                "नमस्ते ${context.studentName}! आइए ${context.topic.title} को आसान उदाहरण और चित्र के साथ समझते हैं (${context.regionName}):"
            } else {
                "नमस्ते ${context.studentName}! ${context.topic.title} पर बहुत अच्छा सवाल है:"
            }
            lang.startsWith("gu") -> "નમસ્તે ${context.studentName}! ચાલો ${context.topic.title} સરળ રીતે સમજીએ:"
            lang.startsWith("ta") -> "வணக்கம் ${context.studentName}! ${context.topic.title} பற்றி எளிமையாகப் பார்ப்போம்:"
            lang.startsWith("te") -> "నమస్కారం ${context.studentName}! ${context.topic.title} సులభంగా అర్థం చేసుకుందాం:"
            lang.startsWith("kn") -> "ನಮಸ್ಕಾರ ${context.studentName}! ${context.topic.title} ಅನ್ನು ಸುಲಭವಾಗಿ ಕಲಿಯೋಣ:"
            lang.startsWith("bn") -> "নমস্কার ${context.studentName}! চলো ${context.topic.title} সহজভাবে বুঝি:"
            lang.startsWith("es") -> "¡Hola ${context.studentName}! Veamos ${context.topic.title} paso a paso con un ejemplo visual:"
            lang.startsWith("fr") -> "Bonjour ${context.studentName} ! Découvrons ${context.topic.title} étape par étape avec un schéma :"
            lang.startsWith("de") -> "Hallo ${context.studentName}! Lass uns ${context.topic.title} Schritt für Schritt anschauen:"
            lang.startsWith("ar") -> "مرحباً ${context.studentName}! لنفهم ${context.topic.title} خطوة بخطوة:"
            lang.startsWith("ja") -> "こんにちは、${context.studentName}さん！${context.topic.title}を図とステップで分かりやすく確認しましょう："
            else -> if (isSimpler) {
                "Let's slow down and make ${context.topic.title} crystal clear with a visual breakdown:"
            } else {
                "Great question on ${context.topic.title} (Grade ${context.grade} ${context.topic.subjectName}):"
            }
        }
    }

    private fun localizedCheckPrompt(context: CoachContext, prompt: String): String {
        val lang = context.languageCode.lowercase()
        return when {
            lang.startsWith("mr") -> "तुमची समज तपासूया: $prompt"
            lang.startsWith("hi") -> "अपनी समझ जांचें: $prompt"
            lang.startsWith("es") -> "Comprueba tu comprensión: $prompt"
            lang.startsWith("fr") -> "Vérifions ta compréhension : $prompt"
            else -> "Check your understanding: $prompt"
        }
    }

    override suspend fun generateTutorReply(
        userMessage: String,
        context: CoachContext
    ): TutorReply {
        val q = userMessage.lowercase().trim()
        val topic = context.topic
        val lesson = topic.lesson
        val wantsVisual = q.contains("visual") || q.contains("diagram") || q.contains("picture") ||
            q.contains("draw") || q.contains("show") || q.contains("image") || q.contains("chart")

        // 1. Check if student asks for simpler explanation or admits confusion or asks for visual
        if (q.contains("simpler") || q.contains("confused") || q.contains("don't understand") ||
            q.contains("dont understand") || q.contains("hard") || q.contains("stuck") || wantsVisual
        ) {
            return TutorReply(
                content = buildString {
                    appendLine(localizedPrefix(context, isSimpler = true))
                    appendLine()
                    lesson.simplerBreakdown.forEachIndexed { idx, step ->
                        appendLine("• Step ${idx + 1}: $step")
                    }
                    appendLine()
                    append(localizedCheckPrompt(context, lesson.understandingCheckPrompt))
                },
                nextStage = LearningCycleStage.ADAPT,
                analogyHighlight = lesson.realWorldAnalogy,
                nextStepHint = "Study the visual diagram & reply",
                showVisualDiagram = true,
                isDemoResponse = true
            )
        }

        // 2. Check if student asks for a real-world analogy
        if (q.contains("analogy") || q.contains("example") || q.contains("real life") || q.contains("real-world")) {
            return TutorReply(
                content = buildString {
                    appendLine("${localizedPrefix(context)} Real-world picture for ${context.regionName}:")
                    appendLine()
                    appendLine(lesson.realWorldAnalogy)
                    appendLine()
                    append("Anchor rule: ${lesson.keyFormulaOrRule}. How would you explain this in your own words (${context.languageName})?")
                },
                nextStage = LearningCycleStage.EXPLAIN,
                analogyHighlight = lesson.realWorldAnalogy,
                nextStepHint = "Summarize the idea in 1 sentence",
                showVisualDiagram = true,
                isDemoResponse = true
            )
        }

        // 3. Check if student asks for a quiz or practice check
        if (q.contains("quiz") || q.contains("practice") || q.contains("test me") || q.contains("question")) {
            val sampleQ = topic.practiceQuestions.firstOrNull()
            return if (sampleQ != null) {
                TutorReply(
                    content = buildString {
                        appendLine("Let's test your understanding of ${sampleQ.conceptTag} (${sampleQ.difficulty.label}):")
                        appendLine()
                        appendLine(sampleQ.prompt)
                        if (sampleQ.options.isNotEmpty()) {
                            sampleQ.options.forEachIndexed { i, opt ->
                                appendLine("${'A' + i}) $opt")
                            }
                        }
                        appendLine()
                        append("Tell me your answer AND one line of reasoning—I won't just hand out the answer!")
                    },
                    nextStage = LearningCycleStage.PRACTICE,
                    nextStepHint = "Speak or type option + reasoning",
                    showVisualDiagram = false,
                    isDemoResponse = true
                )
            } else {
                TutorReply(
                    content = localizedCheckPrompt(context, lesson.understandingCheckPrompt),
                    nextStage = LearningCycleStage.PRACTICE,
                    isDemoResponse = true
                )
            }
        }

        // 4. Evaluate if the student responded with an option letter (A/B/C/D)
        val checkCorrectOption = lesson.understandingCheckOptions.getOrNull(lesson.understandingCheckCorrectIndex).orEmpty()
        val firstPractice = topic.practiceQuestions.firstOrNull()
        if (q in listOf("a", "b", "c", "d") || q.startsWith("option ")) {
            val letter = q.removePrefix("option ").trim().firstOrNull()
            val chosenIdx = letter?.minus('a') ?: -1
            if (firstPractice != null && chosenIdx in firstPractice.options.indices) {
                val isRight = chosenIdx == firstPractice.correctIndex
                return if (isRight) {
                    TutorReply(
                        content = "Spot on! ${firstPractice.explanation}\n\nReady to lock this into long-term memory? Try a harder challenge in the Practice tab or ask 'Show visual diagram'.",
                        nextStage = LearningCycleStage.REVISE,
                        nextStepHint = "Proceed to Practice Engine or Revision",
                        showVisualDiagram = true,
                        isDemoResponse = true
                    )
                } else {
                    TutorReply(
                        content = "Not quite—let's diagnose why! You chose \"${firstPractice.options[chosenIdx]}\".\n\nWatch out for this common trap: ${firstPractice.commonMisconception}\n\nLook at the visual diagram below and try again.",
                        nextStage = LearningCycleStage.EVALUATE,
                        detectedMisconception = firstPractice.commonMisconception,
                        nextStepHint = "Re-try or tap 'Explain simpler'",
                        showVisualDiagram = true,
                        isDemoResponse = true
                    )
                }
            }
        }

        // 5. Evaluate if student attempted a direct answer
        val expectedTokens = (checkCorrectOption.lowercase().split(" ") +
            topic.title.lowercase().split(" "))
            .filter { it.length > 2 }
        val looksLikeAttempt = q.length < 45 && (q.any { it.isDigit() } || expectedTokens.any { q.contains(it) })
        if (context.currentStage == LearningCycleStage.EVALUATE || context.currentStage == LearningCycleStage.PRACTICE) {
            if (checkCorrectOption.isNotBlank() && q.contains(checkCorrectOption.lowercase().take(4))) {
                return TutorReply(
                    content = "Exactly right! ${lesson.understandingCheckFeedback}\n\nYou've demonstrated strong grasp of this step. Let's move to the Practice Engine or Smart Revision.",
                    nextStage = LearningCycleStage.REVISE,
                    nextStepHint = "Move to Practice or Revision",
                    isDemoResponse = true
                )
            } else if (looksLikeAttempt && !q.contains("why") && !q.contains("what") && !q.contains("how")) {
                return TutorReply(
                    content = "Good effort, though let's check carefully—I never want to tell you an incomplete answer is correct.\n\nRe-check the core rule: ${lesson.keyFormulaOrRule}\n\nStep-by-step clue: ${lesson.simplerBreakdown.firstOrNull() ?: lesson.coreSteps.first()}\n\nWhat do you get when you apply that?",
                    nextStage = LearningCycleStage.ADAPT,
                    detectedMisconception = "Needs guided verification on ${topic.title}",
                    nextStepHint = "Retry with the formula hint",
                    showVisualDiagram = true,
                    isDemoResponse = true
                )
            }
        }

        // 6. Standard structured coaching explanation + visual diagram
        val stage = when (context.diagnosedLevel) {
            DiagnosedLevel.UNASSESSED, DiagnosedLevel.NEEDS_FOUNDATION -> LearningCycleStage.DIAGNOSE
            DiagnosedLevel.DEVELOPING -> LearningCycleStage.EXPLAIN
            else -> LearningCycleStage.EVALUATE
        }

        val misconceptionReminder = if (context.recentMistakes.isNotEmpty()) {
            "\n\nNote from your Mistake Memory: keep an eye on '${context.recentMistakes.first()}'."
        } else ""

        val nonEnglishDemoNote = if (!context.languageCode.startsWith("en", ignoreCase = true)) {
            "\n(Language: ${context.languageName} • Add GEMINI_API_KEY in Settings for full native fluency across every sentence.)"
        } else ""

        return TutorReply(
            content = buildString {
                appendLine(localizedPrefix(context))
                appendLine()
                appendLine("1. Core Idea: ${lesson.learningObjective}")
                appendLine("2. Step-by-Step: ${lesson.coreSteps.take(2).joinToString(" ")}")
                appendLine("3. Formula / Rule: ${lesson.keyFormulaOrRule}")
                append(misconceptionReminder)
                append(nonEnglishDemoNote)
                appendLine()
                appendLine()
                append(localizedCheckPrompt(context, lesson.understandingCheckPrompt))
            },
            nextStage = stage,
            analogyHighlight = lesson.realWorldAnalogy,
            nextStepHint = "Answer via voice or text",
            showVisualDiagram = true,
            isDemoResponse = true
        )
    }

    override suspend fun evaluateShortAnswer(
        question: PracticeQuestion,
        studentAnswer: String,
        grade: Int
    ): ShortAnswerEvaluation {
        val cleaned = studentAnswer.lowercase().trim()
        if (cleaned.length < 4) {
            return ShortAnswerEvaluation(
                isCorrect = false,
                scorePercent = 0,
                feedback = "Your response is too brief to demonstrate understanding. Explain the 'why' using the concept (${question.conceptTag}).",
                misconceptionNote = "Incomplete reasoning",
                isDemoEvaluation = true
            )
        }

        val keywords = question.expectedKeywords
        val matched = keywords.count { cleaned.contains(it.lowercase()) }
        val ratio = if (keywords.isEmpty()) 0f else matched.toFloat() / keywords.size

        return when {
            ratio >= 0.5f -> ShortAnswerEvaluation(
                isCorrect = true,
                scorePercent = (75 + (ratio * 25)).toInt().coerceAtMost(100),
                feedback = "Well reasoned! You captured key scientific points (${question.conceptTag}). Model insight: ${question.explanation}",
                misconceptionNote = null,
                isDemoEvaluation = true
            )
            matched >= 1 -> ShortAnswerEvaluation(
                isCorrect = false,
                scorePercent = 45,
                feedback = "Partially on track, but key reasoning is missing—we shouldn't mark it full yet. Watch out for: ${question.commonMisconception}. Correct explanation: ${question.explanation}",
                misconceptionNote = question.commonMisconception,
                isDemoEvaluation = true
            )
            else -> ShortAnswerEvaluation(
                isCorrect = false,
                scorePercent = 15,
                feedback = "That doesn't match the scientific principle here. Common pitfall: ${question.commonMisconception}. Correct model answer: ${question.modelAnswer}",
                misconceptionNote = question.commonMisconception,
                isDemoEvaluation = true
            )
        }
    }

    override suspend fun generateExtraPracticeQuestion(
        topic: TopicDefinition,
        difficulty: DifficultyTier,
        weakConcepts: List<String>
    ): PracticeQuestion {
        val matching = topic.practiceQuestions.filter { it.difficulty == difficulty }
        return matching.randomOrNull() ?: topic.practiceQuestions.random()
    }
}
