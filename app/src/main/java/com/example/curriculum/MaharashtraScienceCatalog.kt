package com.example.curriculum

object MaharashtraScienceCatalog {

    val boards: List<BoardDefinition> = listOf(
        BoardDefinition(
            id = "maharashtra_msbshse",
            name = "Maharashtra State Board (MSBSHSE)",
            shortName = "Maharashtra Board",
            country = "India",
            supportedGrades = listOf(9, 10, 11, 12),
            supportedLanguages = listOf("English", "Marathi (Planned)", "Hindi (Planned)"),
            isActiveInMvp = true
        ),
        BoardDefinition(
            id = "cbse_ncert",
            name = "CBSE (NCERT Science)",
            shortName = "CBSE",
            country = "India",
            supportedGrades = listOf(9, 10, 11, 12),
            supportedLanguages = listOf("English", "Hindi (Planned)"),
            isActiveInMvp = false
        ),
        BoardDefinition(
            id = "icse_cisce",
            name = "ICSE / ISC (CISCE)",
            shortName = "ICSE",
            country = "India",
            supportedGrades = listOf(9, 10, 11, 12),
            supportedLanguages = listOf("English"),
            isActiveInMvp = false
        ),
        BoardDefinition(
            id = "cambridge_igcse",
            name = "Cambridge IGCSE / AS-A Level",
            shortName = "Cambridge",
            country = "International",
            supportedGrades = listOf(9, 10, 11, 12),
            supportedLanguages = listOf("English"),
            isActiveInMvp = false
        )
    )

    val subjects: List<SubjectDefinition> = listOf(
        SubjectDefinition("all_science", "All Science", "ALL", "Core"),
        SubjectDefinition("physics", "Physics", "PHY", "Mechanics & Fields"),
        SubjectDefinition("chemistry", "Chemistry", "CHM", "Matter & Reactions"),
        SubjectDefinition("biology", "Biology", "BIO", "Life & Genetics")
    )

    val topics: List<TopicDefinition> = listOf(
        // ==================== GRADE 9 ====================
        TopicDefinition(
            id = "mh_9_phy_laws_motion",
            boardId = "maharashtra_msbshse",
            grade = 9,
            subjectId = "physics",
            subjectName = "Physics",
            chapterNumber = 1,
            title = "Laws of Motion & Inertia",
            summary = "Distance vs displacement, uniform acceleration, and Newton's three laws of motion.",
            prerequisites = listOf("Speed vs Velocity", "Balanced & Unbalanced Forces"),
            estimatedMinutes = 20,
            diagnosticQuestions = listOf(
                DiagnosticQuestion(
                    id = "d_9_motion_1",
                    prompt = "You walk 40 m East to a shop and 40 m West back home. What is your total displacement?",
                    options = listOf("80 m", "40 m", "0 m", "Cannot be determined"),
                    correctIndex = 2,
                    prerequisiteConcept = "Distance vs Displacement",
                    misconceptionOnWrong = "Confuses total path length (distance = 80 m) with shortest straight-line change in position (displacement = 0 m).",
                    explanation = "Displacement depends only on initial and final positions. Since you return to the start, net displacement is 0 m."
                ),
                DiagnosticQuestion(
                    id = "d_9_motion_2",
                    prompt = "When a BEST bus suddenly brakes, passengers lurch forward. Which property explains this?",
                    options = listOf("Centripetal force", "Inertia of motion", "Gravitational pull", "Air resistance"),
                    correctIndex = 1,
                    prerequisiteConcept = "Newton's First Law (Inertia)",
                    misconceptionOnWrong = "Assumes an invisible forward push acts during braking rather than the body's tendency to keep moving.",
                    explanation = "Your feet stop with the bus floor due to friction, while your upper body tends to stay in forward motion due to inertia."
                )
            ),
            lesson = AdaptiveLessonContent(
                learningObjective = "Distinguish scalar distance from vector displacement and apply Newton's Laws to everyday motion.",
                prerequisiteRecap = "Velocity includes direction; acceleration is the rate at which velocity changes every second.",
                realWorldAnalogy = "Imagine a local train in Mumbai braking at Dadar: your shoes stop with the train floor, but your torso tries to keep cruising forward at 50 km/h—that stubbornness to maintain motion is inertia.",
                coreSteps = listOf(
                    "1. Distance is the actual path covered (scalar, always positive). Displacement is the shortest directed vector from start to finish.",
                    "2. Acceleration a = (v - u) / t measures how rapidly velocity changes in m/s².",
                    "3. Newton's 1st Law: Objects resist changes in state unless an unbalanced external force acts.",
                    "4. Newton's 2nd Law: Rate of change of momentum is proportional to applied force, giving F = m × a.",
                    "5. Newton's 3rd Law: Every action force has an equal and opposite reaction acting on two different bodies."
                ),
                simplerBreakdown = listOf(
                    "Think of Distance as your step counter, and Displacement as a straight Google Maps arrow from Start to End.",
                    "Heavy objects (like a loaded truck) have more mass, so they have more inertia and need a bigger force F = m × a to stop.",
                    "Action and reaction never cancel each other because they push on DIFFERENT objects (your foot pushes the ground; the ground pushes your foot)."
                ),
                deepDiveExtension = "For Maharashtra Board numericals, always convert km/h to m/s by multiplying by 5/18 before applying v = u + at or s = ut + ½at².",
                keyFormulaOrRule = "F = m × a   |   v = u + at   |   s = ut + ½at²   |   v² = u² + 2as",
                understandingCheckPrompt = "A cricket ball of mass 0.2 kg accelerates at 10 m/s². What net force acted on it?",
                understandingCheckOptions = listOf("2 N", "20 N", "50 N", "0.02 N"),
                understandingCheckCorrectIndex = 0,
                understandingCheckFeedback = "Using F = m × a = 0.2 kg × 10 m/s² = 2 N. Always keep mass in kg!"
            ),
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "p_9_m_1",
                    topicId = "mh_9_phy_laws_motion",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.FOUNDATION,
                    conceptTag = "Kinematic Equations",
                    prompt = "A scooter starts from rest and reaches 18 m/s in 6 seconds with uniform acceleration. What is its acceleration?",
                    options = listOf("3 m/s²", "108 m/s²", "12 m/s²", "0.33 m/s²"),
                    correctIndex = 0,
                    modelAnswer = "3 m/s²",
                    explanation = "Here u = 0, v = 18 m/s, t = 6 s. Using a = (v - u)/t = (18 - 0)/6 = 3 m/s².",
                    commonMisconception = "Multiplying velocity by time instead of dividing change in velocity by time."
                ),
                PracticeQuestion(
                    id = "p_9_m_2",
                    topicId = "mh_9_phy_laws_motion",
                    type = QuestionType.SHORT_ANSWER,
                    difficulty = DifficultyTier.STANDARD,
                    conceptTag = "Action-Reaction Pairs",
                    prompt = "If action and reaction forces are equal and opposite, why don't they cancel each other out?",
                    expectedKeywords = listOf("different", "two", "bodies", "objects"),
                    modelAnswer = "Action and reaction forces act on two different bodies, never on the same object, so they cannot cancel each other.",
                    explanation = "Forces only cancel when they act on the SAME body. In Newton's 3rd Law, Force A-on-B and Force B-on-A act on separate objects.",
                    commonMisconception = "Thinking equal and opposite forces always produce zero net force."
                ),
                PracticeQuestion(
                    id = "p_9_m_3",
                    topicId = "mh_9_phy_laws_motion",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.CHALLENGE,
                    conceptTag = "Momentum & Force",
                    prompt = "Why does a fielder pull his hands backward while catching a fast cricket ball?",
                    options = listOf(
                        "To decrease the ball's mass",
                        "To increase the time of impact and reduce force",
                        "To increase acceleration of the ball",
                        "To eliminate gravity on the ball"
                    ),
                    correctIndex = 1,
                    modelAnswer = "To increase the time of impact and reduce force",
                    explanation = "Since F = Δp / Δt, increasing the stopping time Δt reduces the impulsive force F on the fielder's palms.",
                    commonMisconception = "Believing pulling hands back reduces the total change in momentum rather than spreading it over more time."
                )
            )
        ),
        TopicDefinition(
            id = "mh_9_chm_measurement_matter",
            boardId = "maharashtra_msbshse",
            grade = 9,
            subjectId = "chemistry",
            subjectName = "Chemistry",
            chapterNumber = 4,
            title = "Measurement of Matter & Mole Concept",
            summary = "Laws of chemical combination, atomic mass, molecular mass, and Avogadro's mole.",
            prerequisites = listOf("Atoms and Molecules", "Chemical Symbols"),
            estimatedMinutes = 22,
            diagnosticQuestions = listOf(
                DiagnosticQuestion(
                    id = "d_9_mole_1",
                    prompt = "In a closed flask, 12 g of carbon reacts completely with 32 g of oxygen to form CO₂. What is the mass of CO₂ formed?",
                    options = listOf("20 g", "44 g", "32 g", "12 g"),
                    correctIndex = 1,
                    prerequisiteConcept = "Law of Conservation of Matter",
                    misconceptionOnWrong = "Thinks gas products lose weight during reaction instead of conserving total mass.",
                    explanation = "By Law of Conservation of Matter, total reactant mass (12 + 32 = 44 g) equals total product mass (44 g)."
                ),
                DiagnosticQuestion(
                    id = "d_9_mole_2",
                    prompt = "What is the molecular mass of water (H₂O) if H = 1 u and O = 16 u?",
                    options = listOf("17 u", "18 u", "34 u", "16 u"),
                    correctIndex = 1,
                    prerequisiteConcept = "Molecular Mass Calculation",
                    misconceptionOnWrong = "Forgets the subscript 2 on Hydrogen (1 + 16 = 17 instead of 2×1 + 16 = 18).",
                    explanation = "H₂O has 2 Hydrogen atoms and 1 Oxygen atom: (2 × 1) + (1 × 16) = 18 u."
                )
            ),
            lesson = AdaptiveLessonContent(
                learningObjective = "Calculate molecular masses and convert between mass in grams and number of moles.",
                prerequisiteRecap = "Each element has a characteristic atomic mass in unified atomic mass units (u).",
                realWorldAnalogy = "A 'dozen' always means 12 items whether it's 12 bananas or 12 cricket balls—similarly, 1 'mole' always means 6.022 × 10²³ particles, whether atoms or molecules.",
                coreSteps = listOf(
                    "1. Molecular mass = sum of atomic masses of all atoms in one molecule (e.g., CO₂ = 12 + 2×16 = 44 u).",
                    "2. One mole of any substance contains Avogadro's number: Nₐ = 6.022 × 10²³ particles.",
                    "3. Molar mass (in grams) has the exact same numerical value as molecular mass (in u).",
                    "4. Number of moles (n) = Given Mass (m) / Molar Mass (M)."
                ),
                simplerBreakdown = listOf(
                    "Step A: Add up the atom weights in the formula (remember to multiply by small subscripts like the 2 in H₂O).",
                    "Step B: Put 'grams' next to that total—that's the weight of 1 mole!",
                    "Step C: Divide the weight you have by the weight of 1 mole to get 'n'."
                ),
                deepDiveExtension = "Valency determines how atoms combine using the cross-multiplication method (e.g., Al³⁺ and SO₄²⁻ form Al₂(SO₄)₃).",
                keyFormulaOrRule = "n = m / M   |   1 mole = 6.022 × 10²³ molecules",
                understandingCheckPrompt = "How many moles are present in 88 g of CO₂ (Molar mass = 44 g/mol)?",
                understandingCheckOptions = listOf("0.5 mol", "2 mol", "4 mol", "44 mol"),
                understandingCheckCorrectIndex = 1,
                understandingCheckFeedback = "n = m / M = 88 / 44 = 2 moles of CO₂."
            ),
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "p_9_c_1",
                    topicId = "mh_9_chm_measurement_matter",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.FOUNDATION,
                    conceptTag = "Mole Calculation",
                    prompt = "How many molecules are in 1 mole of Nitrogen gas (N₂)?",
                    options = listOf("28", "6.022 × 10²³", "14 × 10²³", "3.011 × 10²³"),
                    correctIndex = 1,
                    modelAnswer = "6.022 × 10²³",
                    explanation = "1 mole of ANY molecule contains Avogadro's number of molecules: 6.022 × 10²³.",
                    commonMisconception = "Confusing molar mass (28 g) with particle count (6.022 × 10²³)."
                ),
                PracticeQuestion(
                    id = "p_9_c_2",
                    topicId = "mh_9_chm_measurement_matter",
                    type = QuestionType.SHORT_ANSWER,
                    difficulty = DifficultyTier.STANDARD,
                    conceptTag = "Valency & Formula Writing",
                    prompt = "Write the chemical formula of Magnesium Chloride given valency of Mg is 2 and Cl is 1, and explain why.",
                    expectedKeywords = listOf("mgcl2", "valency", "cross", "two"),
                    modelAnswer = "MgCl2, because crossing valencies gives 1 Mg atom combining with 2 Cl atoms to balance charge.",
                    explanation = "Mg has valency 2 and Cl has valency 1. Cross-multiplying valencies yields Mg₁Cl₂ = MgCl₂.",
                    commonMisconception = "Writing Mg2Cl by attaching valency to the wrong element."
                )
            )
        ),

        // ==================== GRADE 10 ====================
        TopicDefinition(
            id = "mh_10_sci_gravitation",
            boardId = "maharashtra_msbshse",
            grade = 10,
            subjectId = "physics",
            subjectName = "Physics",
            chapterNumber = 1,
            title = "Gravitation & Escape Velocity",
            summary = "Kepler's laws, Newton's Universal Law of Gravitation, variation of g, mass vs weight, and free fall.",
            prerequisites = listOf("Force & Acceleration", "Circular Motion"),
            estimatedMinutes = 25,
            diagnosticQuestions = listOf(
                DiagnosticQuestion(
                    id = "d_10_grav_1",
                    prompt = "An astronaut of mass 60 kg travels from Earth to the Moon (where g is 1/6th of Earth). What happens to her MASS?",
                    options = listOf("Drops to 10 kg", "Becomes 0 kg", "Remains 60 kg", "Increases to 360 kg"),
                    correctIndex = 2,
                    prerequisiteConcept = "Mass vs Weight",
                    misconceptionOnWrong = "Confuses mass (amount of matter, constant everywhere) with weight (gravitational force W = mg).",
                    explanation = "Mass is invariant (60 kg everywhere). Only weight W = m × g reduces to 1/6th on the Moon!"
                ),
                DiagnosticQuestion(
                    id = "d_10_grav_2",
                    prompt = "If the distance between two planets is doubled, how does the gravitational force between them change?",
                    options = listOf("Becomes double", "Becomes half", "Becomes 1/4th", "Remains same"),
                    correctIndex = 2,
                    prerequisiteConcept = "Inverse Square Law",
                    misconceptionOnWrong = "Assumes force decreases linearly (1/2) instead of inversely with the SQUARE of distance (1/2² = 1/4).",
                    explanation = "Since F ∝ 1/d², doubling d makes d² four times larger, so F becomes 1/4th."
                )
            ),
            lesson = AdaptiveLessonContent(
                learningObjective = "Apply Newton's Universal Law of Gravitation, distinguish mass from weight, and explain how g varies with altitude and depth.",
                prerequisiteRecap = "Any object moving in a circle needs an inward centripetal force toward the center.",
                realWorldAnalogy = "Think of gravity like Wi-Fi signal strength spreading outward from a router: step twice as far away and the signal spreads over 4 times the area, dropping to 1/4th strength!",
                coreSteps = listOf(
                    "1. Universal Law: F = G(m₁m₂)/d², where G = 6.67 × 10⁻¹¹ N·m²/kg² is universal everywhere.",
                    "2. Acceleration due to gravity on Earth's surface: g = GM / R² ≈ 9.8 m/s².",
                    "3. Notice g does NOT depend on the falling object's mass—in vacuum, a feather and stone fall together!",
                    "4. Variation of g: g is highest at the poles (smaller R), lower at the equator, and decreases both with height above Earth and depth inside Earth.",
                    "5. Escape velocity v_esc = √(2GM/R) ≈ 11.2 km/s is the minimum speed to break free of Earth's gravity."
                ),
                simplerBreakdown = listOf(
                    "Big G is constant everywhere in the universe. Small g changes depending on which planet you stand on!",
                    "Mass (kg) = how much stuff is inside you (never changes). Weight (Newton) = Earth's pull on you = m × g.",
                    "Closer to Earth's center (at the poles) = stronger g. Further away (mountain top or equator) = weaker g."
                ),
                deepDiveExtension = "In Maharashtra SSC numericals for free fall, initial velocity u = 0 and a = +g when falling down; when thrown upward, final velocity at highest point v = 0 and a = -g.",
                keyFormulaOrRule = "F = G m₁m₂ / d²   |   g = GM / R²   |   W = m × g   |   v_esc = √(2gR)",
                understandingCheckPrompt = "A stone is dropped freely from a roof (u = 0, g = 10 m/s²). How fast is it moving after 3 seconds?",
                understandingCheckOptions = listOf("10 m/s", "20 m/s", "30 m/s", "45 m/s"),
                understandingCheckCorrectIndex = 2,
                understandingCheckFeedback = "Using v = u + gt = 0 + 10 × 3 = 30 m/s."
            ),
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "p_10_g_1",
                    topicId = "mh_10_sci_gravitation",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.FOUNDATION,
                    conceptTag = "Mass vs Weight",
                    prompt = "What is the weight on Earth (g = 9.8 m/s²) of an object whose mass is 10 kg?",
                    options = listOf("10 N", "9.8 N", "98 N", "980 N"),
                    correctIndex = 2,
                    modelAnswer = "98 N",
                    explanation = "Weight W = m × g = 10 kg × 9.8 m/s² = 98 N.",
                    commonMisconception = "Reporting mass in kg as weight or forgetting to multiply by g."
                ),
                PracticeQuestion(
                    id = "p_10_g_2",
                    topicId = "mh_10_sci_gravitation",
                    type = QuestionType.SHORT_ANSWER,
                    difficulty = DifficultyTier.STANDARD,
                    conceptTag = "Variation of g",
                    prompt = "Why is the value of acceleration due to gravity 'g' slightly greater at the poles than at the equator?",
                    expectedKeywords = listOf("radius", "smaller", "poles", "equator", "inverse"),
                    modelAnswer = "Earth bulges at the equator and flattens at the poles, so the polar radius is smaller. Since g = GM/R², smaller R gives larger g.",
                    explanation = "Earth is an oblate spheroid. Because g is inversely proportional to R², a smaller polar radius results in higher g at the poles.",
                    commonMisconception = "Thinking temperature or ice at the poles increases gravity."
                ),
                PracticeQuestion(
                    id = "p_10_g_3",
                    topicId = "mh_10_sci_gravitation",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.CHALLENGE,
                    conceptTag = "Free Fall & Mass Independence",
                    prompt = "A 5 kg iron sphere and a 1 kg wooden sphere are dropped simultaneously from 20 m in a vacuum tube. Which hits the ground first?",
                    options = listOf(
                        "5 kg iron sphere",
                        "1 kg wooden sphere",
                        "Both hit at the exact same time",
                        "Depends on their volume"
                    ),
                    correctIndex = 2,
                    modelAnswer = "Both hit at the exact same time",
                    explanation = "Since g = GM/R² is independent of the falling object's mass and there is no air resistance in vacuum, both accelerate identically.",
                    commonMisconception = "Aristotelian misconception that heavier objects always fall faster."
                )
            )
        ),
        TopicDefinition(
            id = "mh_10_chm_chemical_reactions",
            boardId = "maharashtra_msbshse",
            grade = 10,
            subjectId = "chemistry",
            subjectName = "Chemistry",
            chapterNumber = 3,
            title = "Chemical Reactions, Balancing & Redox",
            summary = "Types of chemical reactions, exothermic vs endothermic processes, oxidation, reduction, and corrosion.",
            prerequisites = listOf("Valency & Formulas", "Conservation of Mass"),
            estimatedMinutes = 22,
            diagnosticQuestions = listOf(
                DiagnosticQuestion(
                    id = "d_10_rxn_1",
                    prompt = "When balancing Fe + H₂O → Fe₃O₄ + H₂, why may we change coefficients in front of formulas, never subscripts?",
                    options = listOf(
                        "Subscripts make equations longer",
                        "Changing subscripts changes the chemical substance itself",
                        "Coefficients are optional",
                        "Subscripts only apply to solids"
                    ),
                    correctIndex = 1,
                    prerequisiteConcept = "Balancing Chemical Equations",
                    misconceptionOnWrong = "Alters subscripts (e.g., writing H₂O₂ instead of 2H₂O), which changes water into hydrogen peroxide!",
                    explanation = "Subscripts define the molecule's identity. Coefficients only adjust how many molecules participate."
                ),
                DiagnosticQuestion(
                    id = "d_10_rxn_2",
                    prompt = "In CuO + H₂ → Cu + H₂O, what happens to CuO?",
                    options = listOf("It is oxidized", "It is reduced", "It acts as a catalyst", "Nothing changes"),
                    correctIndex = 1,
                    prerequisiteConcept = "Oxidation & Reduction",
                    misconceptionOnWrong = "Confuses loss of oxygen (reduction) with gain of oxygen (oxidation).",
                    explanation = "CuO loses oxygen to become Cu, so CuO undergoes reduction (while H₂ gains oxygen and is oxidized)."
                )
            ),
            lesson = AdaptiveLessonContent(
                learningObjective = "Classify reactions (combination, decomposition, displacement, double displacement) and identify oxidation/reduction pairs.",
                prerequisiteRecap = "Every balanced equation has equal numbers of each type of atom on both sides.",
                realWorldAnalogy = "Think of Redox like passing a baton in a relay race: one runner hands off oxygen (or electrons) and gets Reduced, while the receiver gains it and gets Oxidized—both always happen together!",
                coreSteps = listOf(
                    "1. Combination: A + B → AB (e.g., CaO + H₂O → Ca(OH)₂ + Heat — exothermic).",
                    "2. Decomposition: AB → A + B via heat, electricity, or light.",
                    "3. Displacement: More reactive element displaces less reactive one (Fe + CuSO₄ → FeSO₄ + Cu).",
                    "4. Double Displacement: Exchange of ions forming a precipitate (AgNO₃ + NaCl → AgCl↓ + NaNO₃).",
                    "5. Redox: Oxidation = gain of O₂ / loss of H₂ / loss of e⁻; Reduction = loss of O₂ / gain of H₂ / gain of e⁻."
                ),
                simplerBreakdown = listOf(
                    "OIL RIG helps you remember electrons: Oxidation Is Loss, Reduction Is Gain.",
                    "Exothermic = Heat EXits (feels warm). Endothermic = Heat ENters (needs heat).",
                    "Rancidity and rusting are slow unwanted oxidations we prevent with antioxidants, painting, or galvanizing."
                ),
                deepDiveExtension = "Notice that the substance that gets oxidized acts as the REDUCING AGENT, and the substance that gets reduced acts as the OXIDIZING AGENT.",
                keyFormulaOrRule = "OIL RIG: Oxidation Is Loss (e⁻), Reduction Is Gain (e⁻)",
                understandingCheckPrompt = "When iron nails are dipped in blue CuSO₄ solution, the solution turns pale green. Which reaction occurred?",
                understandingCheckOptions = listOf("Combination", "Displacement", "Decomposition", "Neutralization"),
                understandingCheckCorrectIndex = 1,
                understandingCheckFeedback = "Correct! More reactive Iron displaces Copper from CuSO₄, forming pale green FeSO₄."
            ),
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "p_10_r_1",
                    topicId = "mh_10_chm_chemical_reactions",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.FOUNDATION,
                    conceptTag = "Redox Identification",
                    prompt = "In 2Mg + O₂ → 2MgO, Magnesium is:",
                    options = listOf("Reduced", "Oxidized", "Decomposed", "Neutralized"),
                    correctIndex = 1,
                    modelAnswer = "Oxidized",
                    explanation = "Magnesium combines with oxygen (and loses 2 electrons per atom), so Mg is oxidized to MgO.",
                    commonMisconception = "Thinking Mg is reduced because it combines with something."
                ),
                PracticeQuestion(
                    id = "p_10_r_2",
                    topicId = "mh_10_chm_chemical_reactions",
                    type = QuestionType.SHORT_ANSWER,
                    difficulty = DifficultyTier.STANDARD,
                    conceptTag = "Rancidity Prevention",
                    prompt = "Why are potato chip packets flushed with Nitrogen gas before sealing?",
                    expectedKeywords = listOf("oxidation", "rancid", "inert", "oxygen"),
                    modelAnswer = "Nitrogen is an unreactive gas that displaces oxygen, preventing oxidation of oils/fats and keeping chips from turning rancid.",
                    explanation = "Fats and oils oxidize in air (rancidity), spoiling taste and smell. Inert N₂ blocks oxygen contact.",
                    commonMisconception = "Thinking nitrogen is added only to make the bag look puffy or absorb moisture."
                )
            )
        ),
        TopicDefinition(
            id = "mh_10_bio_heredity",
            boardId = "maharashtra_msbshse",
            grade = 10,
            subjectId = "biology",
            subjectName = "Biology",
            chapterNumber = 1,
            title = "Heredity, Transcription & Evolution",
            summary = "Central dogma (DNA → mRNA → Protein), triplet codons, mutations, and evidence of evolution.",
            prerequisites = listOf("Cell Nucleus & Chromosomes", "Mitosis & Meiosis"),
            estimatedMinutes = 20,
            diagnosticQuestions = listOf(
                DiagnosticQuestion(
                    id = "d_10_bio_1",
                    prompt = "Which molecule carries genetic instructions from DNA inside the nucleus out to the ribosomes in the cytoplasm?",
                    options = listOf("tRNA", "mRNA", "rRNA", "Lipid"),
                    correctIndex = 1,
                    prerequisiteConcept = "Role of mRNA",
                    misconceptionOnWrong = "Confuses mRNA (the messenger copy) with tRNA (which fetches amino acids at the ribosome).",
                    explanation = "mRNA (messenger RNA) is synthesized by transcription inside the nucleus and carries the code to ribosomes."
                )
            ),
            lesson = AdaptiveLessonContent(
                learningObjective = "Trace protein synthesis through Transcription, Translation, and Translocation, and link mutations to evolution.",
                prerequisiteRecap = "DNA resides inside the nucleus and contains A, T, G, C nucleotide bases.",
                realWorldAnalogy = "Think of DNA as a master recipe book locked inside a library (nucleus). You can't take the original book out, so you photocopy one recipe onto a slip (mRNA = Transcription) and bring it to the kitchen (ribosome) where chefs (tRNA) assemble ingredients (amino acids = Translation).",
                coreSteps = listOf(
                    "1. Transcription: RNA polymerase makes a complementary mRNA strand from DNA (Uracil replaces Thymine).",
                    "2. Triplet Codon: Every 3 bases on mRNA code for 1 specific amino acid.",
                    "3. Translation: tRNA matches its anticodon to the mRNA codon inside the ribosome, linking amino acids.",
                    "4. Translocation: The ribosome shifts along mRNA by one triplet codon at a time.",
                    "5. Mutation: Sudden change in nucleotide sequence can alter traits and drive evolution."
                ),
                simplerBreakdown = listOf(
                    "DNA → mRNA (Transcription, happens in Nucleus).",
                    "mRNA → Protein (Translation, happens at Ribosome).",
                    "tRNA = 'Transfer' truck bringing amino acid bricks; mRNA = 'Messenger' blueprint."
                ),
                deepDiveExtension = "Remember Dr. Har Gobind Khorana's Nobel-winning work discovering triplet codons for all 20 amino acids!",
                keyFormulaOrRule = "DNA  —(Transcription)→  mRNA  —(Translation)→  Polypeptide/Protein",
                understandingCheckPrompt = "If a DNA template segment is A-T-G, what will the transcribed mRNA codon be?",
                understandingCheckOptions = listOf("T-A-C", "U-A-C", "A-U-G", "G-C-A"),
                understandingCheckCorrectIndex = 1,
                understandingCheckFeedback = "In RNA, A pairs with U, T pairs with A, and G pairs with C → U-A-C!"
            ),
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "p_10_b_1",
                    topicId = "mh_10_bio_heredity",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.FOUNDATION,
                    conceptTag = "Base Pairing in RNA",
                    prompt = "Which nitrogenous base is present in RNA instead of Thymine?",
                    options = listOf("Adenine", "Guanine", "Uracil", "Cytosine"),
                    correctIndex = 2,
                    modelAnswer = "Uracil",
                    explanation = "RNA contains A, U, G, C—Uracil replaces Thymine.",
                    commonMisconception = "Leaving Thymine inside mRNA sequences."
                ),
                PracticeQuestion(
                    id = "p_10_b_2",
                    topicId = "mh_10_bio_heredity",
                    type = QuestionType.SHORT_ANSWER,
                    difficulty = DifficultyTier.STANDARD,
                    conceptTag = "Vestigial Organs",
                    prompt = "Give two examples of vestigial organs in humans and explain what they tell us about evolution.",
                    expectedKeywords = listOf("appendix", "wisdom", "tail", "ancestors", "evolution"),
                    modelAnswer = "Appendix and tailbone (coccyx) / wisdom teeth. They are degenerated organs that were functional in ancestors, proving evolutionary descent.",
                    explanation = "Vestigial organs like the appendix and coccyx show shared ancestry with organisms where these structures were fully functional.",
                    commonMisconception = "Thinking vestigial organs appeared randomly with no ancestral function."
                )
            )
        ),

        // ==================== GRADE 11 ====================
        TopicDefinition(
            id = "mh_11_phy_motion_plane",
            boardId = "maharashtra_msbshse",
            grade = 11,
            subjectId = "physics",
            subjectName = "Physics",
            chapterNumber = 3,
            title = "Projectile & Motion in a Plane",
            summary = "2D vector resolution, independence of horizontal and vertical motion, range, and maximum height.",
            prerequisites = listOf("Trigonometric Components", "1D Kinematics"),
            estimatedMinutes = 25,
            diagnosticQuestions = listOf(
                DiagnosticQuestion(
                    id = "d_11_proj_1",
                    prompt = "At the very top of a projectile's parabolic path (ignoring air resistance), what is true?",
                    options = listOf(
                        "Both velocity and acceleration are zero",
                        "Vertical velocity is zero, horizontal velocity is u cos θ, and g still acts downward",
                        "Acceleration reverses direction",
                        "Horizontal velocity becomes zero"
                    ),
                    correctIndex = 1,
                    prerequisiteConcept = "Independence of X and Y Motion",
                    misconceptionOnWrong = "Assumes total velocity or gravity becomes zero at the peak of flight.",
                    explanation = "Only vertical velocity v_y = 0 at the peak! Horizontal speed u cos θ stays constant and gravity g = 9.8 m/s² still pulls down."
                )
            ),
            lesson = AdaptiveLessonContent(
                learningObjective = "Analyze 2D projectile trajectories by splitting motion into independent horizontal and vertical components.",
                prerequisiteRecap = "A vector u at angle θ splits into horizontal u_x = u cos θ and vertical u_y = u sin θ.",
                realWorldAnalogy = "Imagine a drone flying steadily forward while dropping a relief parcel: sideways the parcel glides at the drone's constant speed, while vertically it falls faster and faster under gravity—those two motions don't interfere!",
                coreSteps = listOf(
                    "1. Horizontal motion has zero acceleration (a_x = 0): x = (u cos θ) × t.",
                    "2. Vertical motion has constant downward acceleration (a_y = -g): v_y = u sin θ - gt.",
                    "3. Time of flight: T = (2 u sin θ) / g.",
                    "4. Maximum height: H = (u² sin² θ) / (2g).",
                    "5. Horizontal Range: R = (u² sin 2θ) / g, maximum at θ = 45°."
                ),
                simplerBreakdown = listOf(
                    "Never mix x and y values in the same equation! Solve vertical time first, then multiply by horizontal speed.",
                    "Sideways speed never slows down (ignoring air). Only up/down speed changes due to g.",
                    "45° gives maximum distance on flat ground because sin(2×45°) = sin 90° = 1."
                ),
                deepDiveExtension = "Notice that complementary angles θ and (90° - θ) launched at the same speed achieve the exact same horizontal range R!",
                keyFormulaOrRule = "T = 2u sinθ / g   |   H = u² sin²θ / 2g   |   R = u² sin(2θ) / g",
                understandingCheckPrompt = "Two javelins are thrown with equal speed at 30° and 60°. Which achieves a greater horizontal range on flat ground?",
                understandingCheckOptions = listOf("30°", "60°", "Both cover the exact same range", "Cannot tell without mass"),
                understandingCheckCorrectIndex = 2,
                understandingCheckFeedback = "30° + 60° = 90° (complementary angles), and sin(60°) = sin(120°), so their ranges are equal!"
            ),
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "p_11_p_1",
                    topicId = "mh_11_phy_motion_plane",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.STANDARD,
                    conceptTag = "Maximum Range Angle",
                    prompt = "For a given launch speed, at what angle should a football be kicked to achieve maximum horizontal range on level ground?",
                    options = listOf("30°", "45°", "60°", "90°"),
                    correctIndex = 1,
                    modelAnswer = "45°",
                    explanation = "Range R = u² sin(2θ)/g is maximum when sin(2θ) = 1, i.e., 2θ = 90° → θ = 45°.",
                    commonMisconception = "Choosing 60° or 90° thinking higher flight always travels farther."
                ),
                PracticeQuestion(
                    id = "p_11_p_2",
                    topicId = "mh_11_phy_motion_plane",
                    type = QuestionType.SHORT_ANSWER,
                    difficulty = DifficultyTier.CHALLENGE,
                    conceptTag = "Peak Velocity Vector",
                    prompt = "A ball is projected at 20 m/s at 60° above horizontal. What is its speed at the highest point?",
                    expectedKeywords = listOf("10", "cos", "horizontal"),
                    modelAnswer = "10 m/s, because at the highest point vertical velocity is 0 and speed equals u cos 60° = 20 × 0.5 = 10 m/s.",
                    explanation = "At maximum height, v_y = 0, leaving only v_x = u cos 60° = 20 × 0.5 = 10 m/s.",
                    commonMisconception = "Saying speed is 0 m/s at the highest point."
                )
            )
        ),
        TopicDefinition(
            id = "mh_11_chm_bonding",
            boardId = "maharashtra_msbshse",
            grade = 11,
            subjectId = "chemistry",
            subjectName = "Chemistry",
            chapterNumber = 5,
            title = "Chemical Bonding & VSEPR Shapes",
            summary = "Ionic vs covalent bonds, Lewis structures, octet exceptions, hybridization, and VSEPR molecular geometry.",
            prerequisites = listOf("Electronic Configuration", "Valence Electrons"),
            estimatedMinutes = 24,
            diagnosticQuestions = listOf(
                DiagnosticQuestion(
                    id = "d_11_bond_1",
                    prompt = "Why is the H₂O molecule bent (~104.5°) instead of linear (180°) like CO₂?",
                    options = listOf(
                        "Hydrogen atoms attract each other",
                        "Two lone pairs on Oxygen repel the bonding pairs downward",
                        "Oxygen has double bonds with Hydrogen",
                        "Water is always liquid"
                    ),
                    correctIndex = 1,
                    prerequisiteConcept = "Lone Pair Repulsion",
                    misconceptionOnWrong = "Forgets unshared lone pairs on the central atom occupy space and bend the molecule.",
                    explanation = "Oxygen in H₂O has 2 bond pairs and 2 lone pairs. Lone pair–lone pair repulsion compresses the H-O-H angle to 104.5°."
                )
            ),
            lesson = AdaptiveLessonContent(
                learningObjective = "Predict molecular geometry using VSEPR theory and distinguish sigma (σ) vs pi (π) covalent bonds.",
                prerequisiteRecap = "Atoms bond to reach lower potential energy and stable valence configurations.",
                realWorldAnalogy = "Imagine tying 4 balloons at a knot—they naturally push apart into a 3D tetrahedron (109.5°). Invisible 'lone pair' balloons are even bulkier, squeezing the visible bond balloons closer together!",
                coreSteps = listOf(
                    "1. VSEPR Repulsion Order: Lone Pair–Lone Pair > Lone Pair–Bond Pair > Bond Pair–Bond Pair.",
                    "2. Linear (2 bp, 0 lp) = 180° (BeCl₂, CO₂); Trigonal Planar (3 bp) = 120° (BF₃); Tetrahedral (4 bp) = 109.5° (CH₄).",
                    "3. Lone pairs distort tetrahedral: NH₃ (1 lp) → Trigonal Pyramidal (107°); H₂O (2 lp) → Bent (104.5°).",
                    "4. Sigma (σ) bond forms by head-on axial overlap; Pi (π) bond forms by sideways lateral overlap."
                ),
                simplerBreakdown = listOf(
                    "Count total electron pairs around the center atom = (Bonding atoms + Lone pairs).",
                    "Every single bond is 1 sigma (σ). A double bond = 1σ + 1π. A triple bond = 1σ + 2π.",
                    "More lone pairs = tighter squished bond angle!"
                ),
                deepDiveExtension = "In HSC Chemistry, sp³ = 4 hybrid orbitals (109.5°), sp² = 3 (120°), sp = 2 (180°).",
                keyFormulaOrRule = "LP-LP > LP-BP > BP-BP repulsion   |   Double bond = 1σ + 1π",
                understandingCheckPrompt = "How many sigma (σ) and pi (π) bonds are in an ethyne molecule (H–C≡C–H)?",
                understandingCheckOptions = listOf("3σ and 2π", "2σ and 3π", "5σ and 0π", "1σ and 2π"),
                understandingCheckCorrectIndex = 0,
                understandingCheckFeedback = "There are 2 C–H single bonds (2σ) + 1 C≡C triple bond (1σ + 2π) = 3σ and 2π!"
            ),
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "p_11_b_1",
                    topicId = "mh_11_chm_bonding",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.STANDARD,
                    conceptTag = "VSEPR Geometry",
                    prompt = "What is the shape and approximate bond angle of Ammonia (NH₃)?",
                    options = listOf(
                        "Trigonal planar, 120°",
                        "Trigonal pyramidal, 107°",
                        "Tetrahedral, 109.5°",
                        "Bent, 104.5°"
                    ),
                    correctIndex = 1,
                    modelAnswer = "Trigonal pyramidal, 107°",
                    explanation = "Nitrogen has 3 bond pairs and 1 lone pair; LP-BP repulsion compresses 109.5° down to ~107°.",
                    commonMisconception = "Confusing NH₃ (3 bonds + 1 lone pair) with flat BF₃ (3 bonds + 0 lone pairs)."
                )
            )
        ),

        // ==================== GRADE 12 ====================
        TopicDefinition(
            id = "mh_12_phy_emi",
            boardId = "maharashtra_msbshse",
            grade = 12,
            subjectId = "physics",
            subjectName = "Physics",
            chapterNumber = 12,
            title = "Electromagnetic Induction & Lenz's Law",
            summary = "Magnetic flux, Faraday's laws, Lenz's law & energy conservation, eddy currents, and self-inductance.",
            prerequisites = listOf("Magnetic Field & Area Vector", "Conservation of Energy"),
            estimatedMinutes = 26,
            diagnosticQuestions = listOf(
                DiagnosticQuestion(
                    id = "d_12_emi_1",
                    prompt = "A strong bar magnet sits completely motionless inside a closed copper coil. What induced current flows in the coil?",
                    options = listOf(
                        "Maximum steady current",
                        "Zero current, because magnetic flux is not changing",
                        "Alternating current",
                        "Current proportional to magnet length"
                    ),
                    correctIndex = 1,
                    prerequisiteConcept = "Condition for Induced EMF",
                    misconceptionOnWrong = "Believes a strong magnetic field alone induces current, even without relative motion or changing flux.",
                    explanation = "Faraday's Law states e = -dΦ/dt. If flux Φ is constant (no motion/change), dΦ/dt = 0, so zero EMF is induced!"
                ),
                DiagnosticQuestion(
                    id = "d_12_emi_2",
                    prompt = "Which fundamental physics law directly underlies Lenz's Law?",
                    options = listOf("Conservation of Mass", "Conservation of Energy", "Boyle's Law", "Ohm's Law"),
                    correctIndex = 1,
                    prerequisiteConcept = "Physical Meaning of Lenz's Law",
                    misconceptionOnWrong = "Treats the minus sign in e = -dΦ/dt as arbitrary rather than energy conservation.",
                    explanation = "Induced current opposes the motion creating it, so mechanical work must be done against magnetic opposition—converting mechanical energy into electrical energy."
                )
            ),
            lesson = AdaptiveLessonContent(
                learningObjective = "Calculate induced EMF using Faraday's Law and predict induced current direction via Lenz's Law.",
                prerequisiteRecap = "Magnetic flux Φ = B · A · cos θ counts magnetic field lines passing perpendicularly through an area A.",
                realWorldAnalogy = "Think of Lenz's Law like a stubborn spring door: if you try to push a magnet's North pole into a coil, the coil creates its own North pole to push back! Your push against that repulsion is what pays the energy bill for the electricity produced.",
                coreSteps = listOf(
                    "1. Magnetic Flux: Φ = B A cos θ (unit: Weber, Wb).",
                    "2. Faraday's 1st Law: Whenever magnetic flux linked with a circuit changes, an EMF is induced.",
                    "3. Faraday's 2nd Law: Magnitude |e| = N |dΦ / dt|.",
                    "4. Lenz's Law: The minus sign in e = -N dΦ/dt means induced current always opposes the change in flux that caused it.",
                    "5. Motional EMF in a rod of length l moving at v perpendicular to B: e = B l v."
                ),
                simplerBreakdown = listOf(
                    "No CHANGE in flux = No EMF. Static magnets don't generate power!",
                    "Magnet moves IN → coil tries to repel it. Magnet pulls OUT → coil tries to pull it back.",
                    "Faster motion (smaller Δt) = bigger voltage!"
                ),
                deepDiveExtension = "For HSC Board derivations, remember Self-Inductance L = Φ/I and back EMF e = -L(dI/dt), storing energy U = ½ L I² in the inductor's magnetic field.",
                keyFormulaOrRule = "Φ = B A cosθ   |   e = -N (dΦ / dt)   |   e_motional = B l v",
                understandingCheckPrompt = "Flux through a 100-turn coil drops from 0.05 Wb to 0.01 Wb in 0.2 s. What is the magnitude of induced EMF?",
                understandingCheckOptions = listOf("2 V", "20 V", "0.2 V", "200 V"),
                understandingCheckCorrectIndex = 1,
                understandingCheckFeedback = "|e| = N × ΔΦ / Δt = 100 × (0.05 - 0.01) / 0.2 = 100 × 0.04 / 0.2 = 20 V!"
            ),
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "p_12_emi_1",
                    topicId = "mh_12_phy_emi",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.FOUNDATION,
                    conceptTag = "Faraday Numerical",
                    prompt = "A single-loop coil experiences a flux change of 0.6 Wb in 0.3 seconds. What is the induced EMF?",
                    options = listOf("0.18 V", "2 V", "0.5 V", "1.8 V"),
                    correctIndex = 1,
                    modelAnswer = "2 V",
                    explanation = "|e| = ΔΦ / Δt = 0.6 / 0.3 = 2 V.",
                    commonMisconception = "Multiplying ΔΦ and Δt instead of dividing."
                ),
                PracticeQuestion(
                    id = "p_12_emi_2",
                    topicId = "mh_12_phy_emi",
                    type = QuestionType.SHORT_ANSWER,
                    difficulty = DifficultyTier.CHALLENGE,
                    conceptTag = "Lenz's Law & Energy Conservation",
                    prompt = "Explain why a magnet falling through a thick vertical copper pipe slows down compared to falling in open air.",
                    expectedKeywords = listOf("eddy", "lenz", "oppose", "flux", "changing"),
                    modelAnswer = "As the magnet falls, changing flux induces eddy currents in the copper pipe. By Lenz's law, these currents produce an upward magnetic force opposing the fall.",
                    explanation = "The moving magnet induces swirling eddy currents in the conducting copper walls, whose magnetic field opposes the magnet's downward motion (dissipating energy as heat).",
                    commonMisconception = "Thinking copper is magnetic (ferromagnetic) like iron."
                )
            )
        ),
        TopicDefinition(
            id = "mh_12_chm_thermodynamics",
            boardId = "maharashtra_msbshse",
            grade = 12,
            subjectId = "chemistry",
            subjectName = "Chemistry",
            chapterNumber = 4,
            title = "Chemical Thermodynamics & Spontaneity",
            summary = "System & surroundings, First Law, PV work sign convention, Enthalpy, Entropy, and Gibbs Free Energy.",
            prerequisites = listOf("Heat & Work", "Molar Enthalpy"),
            estimatedMinutes = 25,
            diagnosticQuestions = listOf(
                DiagnosticQuestion(
                    id = "d_12_thermo_1",
                    prompt = "In IUPAC chemistry convention, when a gas expands and pushes a piston outward (work done BY the system), what is the sign of W?",
                    options = listOf("Positive (+)", "Negative (-)", "Zero", "Infinite"),
                    correctIndex = 1,
                    prerequisiteConcept = "IUPAC Sign Convention for Work",
                    misconceptionOnWrong = "Applies Physics convention (expansion = +W) instead of Chemistry IUPAC convention (energy leaving system = -W).",
                    explanation = "In Chemistry (IUPAC), any energy leaving the system (expansion work done BY the system) decreases internal energy, so W = -P_ext ΔV is negative."
                )
            ),
            lesson = AdaptiveLessonContent(
                learningObjective = "Apply First Law of Thermodynamics with correct sign conventions and predict reaction spontaneity using ΔG = ΔH - TΔS.",
                prerequisiteRecap = "Internal energy U is a state function (depends only on initial and final states), while heat q and work w are path functions.",
                realWorldAnalogy = "Treat the System like your bank account: money deposited IN (heat absorbed +q, work done ON system +w) is positive (+); money spent OUT (heat released -q, expansion work done BY system -w) is negative (-).",
                coreSteps = listOf(
                    "1. First Law: ΔU = q + W, where W = -P_ext ΔV (in Chemistry).",
                    "2. Enthalpy: H = U + PV; at constant pressure, ΔH = q_p and ΔH = ΔU + Δn_g RT.",
                    "3. Entropy (ΔS): Measure of molecular disorder (Gas > Liquid > Solid).",
                    "4. Gibbs Free Energy: ΔG = ΔH - TΔS.",
                    "5. Spontaneity Rule: ΔG < 0 (spontaneous), ΔG = 0 (equilibrium), ΔG > 0 (non-spontaneous)."
                ),
                simplerBreakdown = listOf(
                    "Bank Rule: Anything entering the system = +; anything leaving = -.",
                    "Spontaneous means 'happens on its own without continuous outside push' → ΔG MUST be negative (< 0).",
                    "If ΔH is negative (exothermic) AND ΔS is positive (more disorder), ΔG is ALWAYS negative at all temperatures!"
                ),
                deepDiveExtension = "For HSC numericals involving ΔH = ΔU + Δn_g RT, remember Δn_g counts ONLY gaseous moles: (moles of gaseous products) - (moles of gaseous reactants).",
                keyFormulaOrRule = "ΔU = q + W   |   W = -P_ext ΔV   |   ΔG = ΔH - TΔS",
                understandingCheckPrompt = "For a reaction with ΔH = +25 kJ and ΔS = +100 J/K, at what temperature does it become spontaneous (ΔG < 0)?",
                understandingCheckOptions = listOf("Below 250 K", "Above 250 K", "Never spontaneous", "Always spontaneous"),
                understandingCheckCorrectIndex = 1,
                understandingCheckFeedback = "Convert ΔS to 0.1 kJ/K! T_eq = ΔH / ΔS = 25 / 0.1 = 250 K. Since ΔH > 0 and ΔS > 0, TΔS beats ΔH above 250 K!"
            ),
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "p_12_th_1",
                    topicId = "mh_12_chm_thermodynamics",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.STANDARD,
                    conceptTag = "Gibbs Spontaneity",
                    prompt = "Which condition guarantees a process is spontaneous at ALL temperatures?",
                    options = listOf(
                        "ΔH > 0 and ΔS < 0",
                        "ΔH < 0 and ΔS > 0",
                        "ΔH > 0 and ΔS > 0",
                        "ΔH < 0 and ΔS < 0"
                    ),
                    correctIndex = 1,
                    modelAnswer = "ΔH < 0 and ΔS > 0",
                    explanation = "In ΔG = ΔH - TΔS, when ΔH is negative and ΔS is positive, both terms make ΔG negative regardless of T.",
                    commonMisconception = "Forgetting to check the minus sign in -TΔS."
                ),
                PracticeQuestion(
                    id = "p_12_th_2",
                    topicId = "mh_12_chm_thermodynamics",
                    type = QuestionType.SHORT_ANSWER,
                    difficulty = DifficultyTier.CHALLENGE,
                    conceptTag = "Unit Consistency in Gibbs",
                    prompt = "Why do students often get wrong answers when plugging ΔH (in kJ) and ΔS (in J/K) directly into ΔG = ΔH - TΔS?",
                    expectedKeywords = listOf("units", "kj", "joules", "1000", "convert"),
                    modelAnswer = "ΔH is usually given in kJ while ΔS is in J/K; forgetting to divide ΔS by 1000 to convert to kJ/K causes a 1000x unit mismatch error.",
                    explanation = "Always convert ΔS from J/K to kJ/K (divide by 1000) or ΔH from kJ to J before subtracting.",
                    commonMisconception = "Subtracting Joules directly from Kilojoules."
                )
            )
        ),
        TopicDefinition(
            id = "mh_12_bio_inheritance",
            boardId = "maharashtra_msbshse",
            grade = 12,
            subjectId = "biology",
            subjectName = "Biology",
            chapterNumber = 4,
            title = "Molecular Basis of Inheritance & Lac Operon",
            summary = "DNA replication, semi-conservative model, genetic code degeneracy, and Lac Operon gene regulation.",
            prerequisites = listOf("DNA Double Helix", "Transcription & Translation"),
            estimatedMinutes = 24,
            diagnosticQuestions = listOf(
                DiagnosticQuestion(
                    id = "d_12_dna_1",
                    prompt = "Why is DNA replication called 'semi-conservative'?",
                    options = listOf(
                        "Only half of the chromosome copies",
                        "Each new DNA molecule keeps one original parent strand and builds one new strand",
                        "Replication stops halfway",
                        "RNA replaces one strand permanently"
                    ),
                    correctIndex = 1,
                    prerequisiteConcept = "Meselson-Stahl Semi-Conservative Replication",
                    misconceptionOnWrong = "Thinks only half the genes get copied rather than each daughter helix conserving one old strand.",
                    explanation = "Meselson & Stahl proved each daughter DNA double helix contains 1 parental strand + 1 newly synthesized strand."
                )
            ),
            lesson = AdaptiveLessonContent(
                learningObjective = "Explain leading vs lagging strand synthesis in DNA replication and how the Lac Operon switches genes ON/OFF.",
                prerequisiteRecap = "DNA polymerase can only add nucleotides in the 5' → 3' direction.",
                realWorldAnalogy = "Imagine paving a two-lane highway where the paving machine can ONLY drive Eastbound (5' → 3'). On the Eastbound lane it paves one smooth continuous strip (Leading strand); on the Westbound lane it must hop ahead and pave short backward patches (Okazaki fragments on Lagging strand)!",
                coreSteps = listOf(
                    "1. Helicase unzips hydrogen bonds at the replication fork; DNA Polymerase III adds bases 5' → 3'.",
                    "2. Leading strand synthesizes continuously; Lagging strand forms short Okazaki fragments joined by DNA Ligase.",
                    "3. Genetic Code is triplet, universal, non-overlapping, and degenerate (multiple codons for one amino acid).",
                    "4. Lac Operon: Without lactose, Repressor binds Operator (genes OFF). With lactose (inducer), repressor is inactivated → RNA polymerase transcribes lacZ, lacY, lacA (genes ON)."
                ),
                simplerBreakdown = listOf(
                    "Helicase = Zipper opener. DNA Polymerase = Builder (only works 5'→3'). Ligase = Glue sealing Okazaki gaps.",
                    "Lactose acts like a key unlocking the Repressor lock off the DNA track so bacteria only make lactose enzymes when lactose is actually present!"
                ),
                deepDiveExtension = "Remember AUG is the dual start codon (coding for Methionine), while UAA, UAG, and UGA are Stop (nonsense) codons.",
                keyFormulaOrRule = "Synthesis: 5' → 3'   |   Start: AUG   |   Stop: UAA, UAG, UGA",
                understandingCheckPrompt = "Which enzyme seals the gaps between Okazaki fragments on the lagging strand?",
                understandingCheckOptions = listOf("Helicase", "DNA Ligase", "Primase", "Topoisomerase"),
                understandingCheckCorrectIndex = 1,
                understandingCheckFeedback = "DNA Ligase acts as the molecular glue joining Okazaki fragments into a continuous strand."
            ),
            practiceQuestions = listOf(
                PracticeQuestion(
                    id = "p_12_i_1",
                    topicId = "mh_12_bio_inheritance",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyTier.FOUNDATION,
                    conceptTag = "DNA Replication Enzymes",
                    prompt = "In which direction does DNA Polymerase always synthesize a new DNA strand?",
                    options = listOf("3' → 5'", "5' → 3'", "Both directions equally", "Randomly"),
                    correctIndex = 1,
                    modelAnswer = "5' → 3'",
                    explanation = "DNA Polymerase can only add dNTPs to a free 3'-OH group, so synthesis is strictly 5' → 3'.",
                    commonMisconception = "Confusing the template reading direction (3'→5') with the new strand synthesis direction (5'→3')."
                )
            )
        )
    )

    fun topicsFor(grade: Int, subjectId: String, boardId: String = "maharashtra_msbshse"): List<TopicDefinition> {
        val boardTopics = topics.filter { it.boardId == boardId || boardId == "maharashtra_msbshse" }
        val byGrade = boardTopics.filter { it.grade == grade }
        return if (subjectId == "all_science") {
            byGrade
        } else {
            val filtered = byGrade.filter { it.subjectId == subjectId }
            filtered.ifEmpty { byGrade }
        }
    }

    fun topicById(topicId: String): TopicDefinition {
        return topics.firstOrNull { it.id == topicId } ?: topics.first()
    }
}
