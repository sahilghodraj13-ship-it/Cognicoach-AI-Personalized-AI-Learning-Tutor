package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.curriculum.LanguageCatalog
import com.example.curriculum.MaharashtraScienceCatalog
import com.example.ui.components.CogniTopBar
import com.example.ui.components.GlassNavyCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.VioletAccent

private data class OnboardingSlide(
    val title: String,
    val body: String,
    val badge: String,
    val icon: ImageVector
)

@Composable
fun WelcomeOnboardingScreen(
    onGetStarted: () -> Unit
) {
    val slides = remember {
        listOf(
            OnboardingSlide(
                title = "Diagnose Before Teaching",
                body = "Short prerequisite checks uncover hidden gaps and misconceptions before lessons even start.",
                badge = "STEP 1 • DIAGNOSE",
                icon = Icons.Default.TrackChanges
            ),
            OnboardingSlide(
                title = "Socratic AI Coach + Voice",
                body = "Ask questions via text or voice. Your coach explains step-by-step with real-world analogies and never fakes answers.",
                badge = "STEP 2 • ADAPT",
                icon = Icons.Default.Psychology
            ),
            OnboardingSlide(
                title = "Mistake Memory & Revision",
                body = "Recurring errors are remembered and scheduled with spaced repetition so tough Science concepts stick.",
                badge = "STEP 3 • RETAIN",
                icon = Icons.Default.AutoAwesome
            )
        )
    }
    val pagerState = rememberPagerState(pageCount = { slides.size })
    var consentAccepted by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Hero Artwork Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_onboarding_hero),
                        contentDescription = "CogniCoach scientific learning network artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        NavyMidnight.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Surface(
                            color = ElectricBlue.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "MAHARASHTRA BOARD • GRADES 9–12 SCIENCE",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlueBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "CogniCoach",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White
                        )
                        Text(
                            text = "Your Personal AI Learning Coach",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val slide = slides[page]
                    GlassNavyCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = VioletAccent.copy(alpha = 0.4f)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(ElectricBlue, VioletAccent)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = slide.icon,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = slide.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricBlueBright
                                    )
                                    Text(
                                        text = slide.title,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = slide.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Page indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(slides.size) { index ->
                        val selected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(7.dp)
                                .width(if (selected) 24.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) ElectricBlueBright
                                    else MaterialTheme.colorScheme.outline
                                )
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(top = 18.dp)) {
                GlassNavyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { consentAccepted = !consentAccepted },
                    borderColor = if (consentAccepted) EmeraldMastery.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.outline
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = consentAccepted,
                            onCheckedChange = { consentAccepted = it },
                            modifier = Modifier.testTag("privacy_consent_checkbox")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = EmeraldMastery,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Student Privacy & Local Storage Consent",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Text(
                                text = "My learning profile, mistakes, and chat history stay private on this device and can be deleted anytime in Settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onGetStarted,
                    enabled = consentAccepted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("welcome_get_started_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Set Up My Learning Profile",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentProfileSetupScreen(
    initialName: String,
    initialHandle: String,
    initialGoalMinutes: Int,
    initialLanguageCode: String,
    initialLanguageName: String,
    initialRegionName: String,
    onBack: () -> Unit,
    onContinue: (
        name: String,
        handle: String,
        goalMinutes: Int,
        languageCode: String,
        languageName: String,
        regionName: String
    ) -> Unit
) {
    var fullName by rememberSaveable { mutableStateOf(initialName) }
    var handle by rememberSaveable { mutableStateOf(initialHandle) }
    var goalMinutes by rememberSaveable { mutableIntStateOf(initialGoalMinutes.coerceIn(15, 90)) }
    var selectedLangCode by rememberSaveable { mutableStateOf(initialLanguageCode.ifBlank { "en-IN" }) }
    var selectedLangName by rememberSaveable { mutableStateOf(initialLanguageName.ifBlank { "English (India)" }) }
    var regionName by rememberSaveable { mutableStateOf(initialRegionName.ifBlank { "Maharashtra, India" }) }
    var useCustomLanguage by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CogniTopBar(
            title = "Student Profile",
            subtitle = "Step 1 of 2 • Personalize your coach",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Who is learning today?",
                        style = MaterialTheme.typography.titleLarge
                    )
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Student Name") },
                        placeholder = { Text("e.g., Aarav Kulkarni") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )
                    OutlinedTextField(
                        value = handle,
                        onValueChange = { handle = it },
                        label = { Text("Student ID or Email (Local Account)") },
                        placeholder = { Text("e.g., aarav.mh10@study.in") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_handle_input")
                    )
                }
            }

            GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Focus Goal",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "$goalMinutes min / day",
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricBlueBright
                        )
                    }
                    Slider(
                        value = goalMinutes.toFloat(),
                        onValueChange = { goalMinutes = it.toInt() },
                        valueRange = 15f..90f,
                        steps = 4
                    )
                    Text(
                        text = "Short 20–30 minute sessions with spaced revision build stronger exam recall than cramming.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            GlassNavyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ElectricBlueBright.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = ElectricBlueBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Coach Language & Region / Nationality",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Speak & hear explanations in your preferred state or national language",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LanguageCatalog.options.forEach { option ->
                            val selected = !useCustomLanguage && selectedLangCode.equals(option.code, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    useCustomLanguage = false
                                    selectedLangCode = option.code
                                    selectedLangName = option.name
                                    regionName = option.regionLabel
                                },
                                label = { Text(option.name, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("lang_chip_${option.code}")
                            )
                        }
                        FilterChip(
                            selected = useCustomLanguage,
                            onClick = { useCustomLanguage = true },
                            label = { Text("Other Language...", style = MaterialTheme.typography.bodySmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VioletAccent,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    if (useCustomLanguage) {
                        OutlinedTextField(
                            value = selectedLangName,
                            onValueChange = { selectedLangName = it },
                            label = { Text("Preferred Language") },
                            placeholder = { Text("e.g., Odia, Assamese, Korean, Swahili") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = selectedLangCode,
                            onValueChange = { selectedLangCode = it },
                            label = { Text("Language Code (optional, e.g. or-IN, ko-KR)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = regionName,
                        onValueChange = { regionName = it },
                        label = { Text("State, Region or Nationality") },
                        placeholder = { Text("e.g., Maharashtra, India / Kenya / USA") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_region_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onContinue(
                        fullName.ifBlank { "Student" },
                        handle.ifBlank { "student@cognicoach.local" },
                        goalMinutes,
                        selectedLangCode.ifBlank { "en-IN" },
                        selectedLangName.ifBlank { "English (India)" },
                        regionName.ifBlank { "India" }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("profile_continue_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricBlue,
                    contentColor = Color.White
                )
            ) {
                Text("Select Grade, Board & Subject", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurriculumSelectionScreen(
    initialGrade: Int,
    initialBoardId: String,
    initialSubjectId: String,
    isOnboardingStep: Boolean,
    onBack: () -> Unit,
    onConfirmSelection: (grade: Int, boardId: String, subjectId: String) -> Unit
) {
    var selectedBoardId by rememberSaveable { mutableStateOf(initialBoardId.ifBlank { "maharashtra_msbshse" }) }
    var selectedGrade by rememberSaveable { mutableIntStateOf(initialGrade.coerceIn(9, 12)) }
    var selectedSubjectId by rememberSaveable { mutableStateOf(initialSubjectId.ifBlank { "all_science" }) }

    val matchingTopics = remember(selectedGrade, selectedSubjectId, selectedBoardId) {
        MaharashtraScienceCatalog.topicsFor(selectedGrade, selectedSubjectId, selectedBoardId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CogniTopBar(
            title = "Curriculum & Subject",
            subtitle = if (isOnboardingStep) "Step 2 of 2 • Choose your syllabus" else "Switch grade, board, or subject",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Board Selection (Modular extensible design)
            GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Education Board", style = MaterialTheme.typography.titleMedium)
                    MaharashtraScienceCatalog.boards.forEach { board ->
                        val selected = selectedBoardId == board.id
                        Surface(
                            onClick = { if (board.isActiveInMvp) selectedBoardId = board.id },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ElectricBlue.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                1.dp,
                                if (selected) ElectricBlueBright else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = board.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (board.isActiveInMvp) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (board.isActiveInMvp) "${board.country} • Active Science Syllabus"
                                        else "${board.country} • Architecture Ready (Coming Soon)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected board",
                                        tint = ElectricBlueBright
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Grade Selection (9 - 12)
            GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Grade / Standard", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(9, 10, 11, 12).forEach { grade ->
                            val isSelected = selectedGrade == grade
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedGrade = grade },
                                label = {
                                    Text(
                                        text = "Std $grade",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("grade_chip_$grade")
                            )
                        }
                    }
                }
            }

            // Science Subject Selection
            GlassNavyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Science Focus", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MaharashtraScienceCatalog.subjects.forEach { subj ->
                            val isSelected = selectedSubjectId == subj.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedSubjectId = subj.id },
                                label = { Text(subj.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VioletAccent,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("subject_chip_${subj.id}")
                            )
                        }
                    }
                }
            }

            // Preview matching syllabus modules
            GlassNavyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ElectricBlueBright.copy(alpha = 0.35f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.School, contentDescription = null, tint = ElectricBlueBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Included Chapters (${matchingTopics.size})",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    matchingTopics.forEach { topic ->
                        Text(
                            text = "• Ch ${topic.chapterNumber} (${topic.subjectName}): ${topic.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Button(
                onClick = { onConfirmSelection(selectedGrade, selectedBoardId, selectedSubjectId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("curriculum_confirm_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricBlue,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (isOnboardingStep) "Launch My Learning Dashboard" else "Save Curriculum Changes",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
