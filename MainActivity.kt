
package com.medstudy.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val green = Color(0xFF087F5B)
private val lightGreen = Color(0xFFE5F5EF)

private val subjects = listOf(
    "Anatomy", "Physiology", "Biochemistry",
    "Pathology", "Pharmacology", "Microbiology"
)

private data class Question(
    val question: String,
    val options: List<String>,
    val answer: Int,
    val explanation: String
)

private data class Feature(
    val icon: String,
    val title: String,
    val description: String,
    val destination: String
)

private val questions = listOf(
    Question("Which cell is the structural and functional unit of the nervous system?",
        listOf("Neuron", "Astrocyte", "Microglia", "Ependymal cell"), 0,
        "The neuron receives and transmits nerve impulses."),
    Question("The natural pacemaker of the heart is:",
        listOf("AV node", "SA node", "Bundle of His", "Purkinje fibres"), 1,
        "The sinoatrial node normally initiates the cardiac impulse."),
    Question("The functional unit of the kidney is:",
        listOf("Alveolus", "Nephron", "Lobule", "Glomerulus only"), 1,
        "A nephron includes the renal corpuscle and renal tubule."),
    Question("Which vitamin is required for gamma-carboxylation of clotting factors?",
        listOf("Vitamin A", "Vitamin C", "Vitamin D", "Vitamin K"), 3,
        "Vitamin K supports activation of factors II, VII, IX and X."),
    Question("The major site of protein synthesis is:",
        listOf("Ribosome", "Lysosome", "Golgi body", "Peroxisome"), 0,
        "Ribosomes translate mRNA into polypeptides."),
    Question("Which enzyme converts glucose to glucose-6-phosphate in most tissues?",
        listOf("Amylase", "Hexokinase", "Lipase", "Pepsin"), 1,
        "Hexokinase catalyses the first step of glycolysis in most tissues."),
    Question("Which part of the brain coordinates voluntary movement?",
        listOf("Cerebellum", "Hypothalamus", "Medulla", "Thalamus"), 0,
        "The cerebellum coordinates movement, balance and posture."),
    Question("The principal extracellular cation is:",
        listOf("Potassium", "Sodium", "Magnesium", "Calcium"), 1,
        "Sodium is the major cation in extracellular fluid."),
    Question("Which immunoglobulin crosses the placenta?",
        listOf("IgA", "IgM", "IgG", "IgE"), 2,
        "IgG is transported across the placenta and provides passive immunity."),
    Question("The usual site of fertilisation is:",
        listOf("Uterine cavity", "Ampulla of uterine tube", "Cervix", "Ovary"), 1,
        "Fertilisation most commonly occurs in the ampulla.")
)

private val subjectNotes = mapOf(
    "Anatomy" to "Anatomy is the study of the structure of the human body. Begin with anatomical position, planes, terms of relation, bones, joints, muscles, vessels and nerves. Use diagrams and correlate structure with clinical cases.",
    "Physiology" to "Physiology explains normal body functions. Core areas include cell physiology, blood, nerve-muscle physiology, cardiovascular, respiratory, renal, gastrointestinal, endocrine and reproductive physiology.",
    "Biochemistry" to "Biochemistry studies the chemical basis of life. Revise biomolecules, enzymes, vitamins, carbohydrate metabolism, lipid metabolism, amino-acid metabolism, molecular biology and clinical biochemistry.",
    "Pathology" to "Pathology studies disease mechanisms and their effects. Start with cell injury, inflammation, repair, haemodynamic disorders, neoplasia, genetic disorders and systemic pathology.",
    "Pharmacology" to "Pharmacology covers drugs and their actions. Study pharmacokinetics, pharmacodynamics, autonomic drugs, cardiovascular drugs, antimicrobials, adverse drug reactions and rational prescribing.",
    "Microbiology" to "Microbiology studies microorganisms and infection. Revise bacteriology, virology, mycology, parasitology, immunology, sterilisation, disinfection and laboratory diagnosis."
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MedStudyApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedStudyApp() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("medstudy_v5", 0)
    }

    var page by remember { mutableStateOf("Home") }
    var selectedSubject by remember { mutableStateOf("Anatomy") }

    var completed by remember {
        mutableStateOf(
            prefs.getStringSet("completed", emptySet())?.toSet() ?: emptySet()
        )
    }

    var answered by remember {
        mutableStateOf(
            prefs.getStringSet("answered", emptySet())?.toSet() ?: emptySet()
        )
    }

    var chosen by remember { mutableIntStateOf(-1) }
    var questionIndex by remember { mutableIntStateOf(0) }

    var pdfUri by remember {
        mutableStateOf(prefs.getString("pdf_uri", "") ?: "")
    }

    var aiPrompt by remember { mutableStateOf("") }

    var darkMode by remember {
        mutableStateOf(prefs.getBoolean("dark_mode", false))
    }

    val pdfPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }

            pdfUri = uri.toString()
            prefs.edit().putString("pdf_uri", pdfUri).apply()
        }
    }

    val colors = if (darkMode) {
        darkColorScheme(
            primary = Color(0xFF65D6A8),
            secondary = Color(0xFF8BD9BD),
            background = Color(0xFF101A17),
            surface = Color(0xFF1B2924),
            onPrimary = Color(0xFF003828)
        )
    } else {
        lightColorScheme(
            primary = green,
            secondary = Color(0xFF368C70),
            background = Color(0xFFF3F8F5),
            surface = Color.White,
            onPrimary = Color.White
        )
    }

    MaterialTheme(colorScheme = colors) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,

                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    "MedStudy",
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "MBBS LEARNING PLATFORM · V5",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        },
                        actions = {
                            TextButton(
                                onClick = {
                                    darkMode = !darkMode
                                    prefs.edit()
                                        .putBoolean("dark_mode", darkMode)
                                        .apply()
                                }
                            ) {
                                Text(if (darkMode) "☀" else "☾")
                            }

                            TextButton(onClick = { page = "Profile" }) {
                                Text("👤")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                },

                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        val destinations = listOf(
                            "Home", "Subjects", "Videos",
                            "Quiz", "Tasks", "AI Tutor"
                        )

                        destinations.forEach { item ->
                            NavigationBarItem(
                                selected = page == item,
                                onClick = {
                                    page = item
                                    chosen = -1
                                },
                                icon = {
                                    Text(
                                        when (item) {
                                            "Home" -> "⌂"
                                            "Subjects" -> "▤"
                                            "Videos" -> "▶"
                                            "Quiz" -> "✓"
                                            "Tasks" -> "☷"
                                            else -> "✦"
                                        }
                                    )
                                },
                                label = {
                                    Text(item, style = MaterialTheme.typography.labelSmall)
                                }
                            )
                        }
                    }
                }
            ) { padding ->

                Box(
                    Modifier
                        .padding(padding)
                        .fillMaxSize()
                ) {
                    when (page) {
                        "Home" -> HomeScreen(
                            completedCount = completed.size,
                            quizCount = answered.size,
                            onNavigate = { page = it }
                        )

                        "Subjects" -> SubjectsScreen(
                            selected = selectedSubject,
                            onSelect = { selectedSubject = it },
                            pdfUri = pdfUri,
                            onPickPdf = {
                                pdfPicker.launch(arrayOf("application/pdf"))
                            },
                            onOpenPdf = {
                                if (pdfUri.isNotBlank()) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(
                                                Uri.parse(pdfUri),
                                                "application/pdf"
                                            )
                                            addFlags(
                                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                                            )
                                        }
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                    }
                                }
                            }
                        )

                        "Videos" -> VideosScreen()

                        "Quiz" -> QuizScreen(
                            index = questionIndex,
                            chosen = chosen,
                            answered = answered,
                            onChoose = { chosen = it },
                            onNext = {
                                val updated = answered.toMutableSet()
                                updated.add(questionIndex.toString())
                                answered = updated
                                prefs.edit()
                                    .putStringSet("answered", updated)
                                    .apply()

                                questionIndex =
                                    (questionIndex + 1) % questions.size
                                chosen = -1
                            },
                            onReset = {
                                questionIndex = 0
                                chosen = -1
                            }
                        )

                        "Tasks" -> TasksScreen(
                            completed = completed,
                            onToggle = { task ->
                                val updated = completed.toMutableSet()

                                if (updated.contains(task)) {
                                    updated.remove(task)
                                } else {
                                    updated.add(task)
                                }

                                completed = updated
                                prefs.edit()
                                    .putStringSet("completed", updated)
                                    .apply()
                            }
                        )

                        "AI Tutor" -> AiScreen(
                            prompt = aiPrompt,
                            onPrompt = { aiPrompt = it }
                        )

                        "Profile" -> ProfileScreen(
                            completedCount = completed.size,
                            quizCount = answered.size,
                            darkMode = darkMode,
                            onThemeChange = {
                                darkMode = it
                                prefs.edit()
                                    .putBoolean("dark_mode", it)
                                    .apply()
                            },
                            onNavigate = { page = it }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    completedCount: Int,
    quizCount: Int,
    onNavigate: (String) -> Unit
) {
    val features = listOf(
        Feature("📚", "MBBS Subjects", "Study your medical subjects", "Subjects"),
        Feature("🎬", "Video Lectures", "Free theory and practical searches", "Videos"),
        Feature("📝", "MCQ Practice", "Test your medical knowledge", "Quiz"),
        Feature("✅", "Study Planner", "Manage your daily learning goals", "Tasks"),
        Feature("✦", "AI Tutor", "Get help with medical questions", "AI Tutor")
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(Modifier.padding(22.dp)) {
                Text("WELCOME TO MEDSTUDY",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Your medical journey starts here.",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Learn smarter. Revise better. Become a better doctor.",
                    color = MaterialTheme.colorScheme.onPrimary
                )

                Spacer(Modifier.height(14.dp))

                OutlinedButton(
                    onClick = { onNavigate("Subjects") },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Start learning →")
                }
            }
        }

        Text(
            "YOUR LEARNING OVERVIEW",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Tasks done", "$completedCount", Modifier.weight(1f))
            StatCard("Quiz attempts", "$quizCount / 10", Modifier.weight(1f))
        }

        Text(
            "CONTINUE LEARNING",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        features.forEach { feature ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(feature.destination) }
                    .animateContentSize(),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(feature.icon, style = MaterialTheme.typography.headlineMedium)

                    Column(Modifier.weight(1f)) {
                        Text(feature.title, fontWeight = FontWeight.Bold)
                        Text(
                            feature.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text("→", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Text(
            "Offline study tools are available on this device. Internet is required for online resources.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.animateContentSize(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(title, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SubjectsScreen(
    selected: String,
    onSelect: (String) -> Unit,
    pdfUri: String,
    onPickPdf: () -> Unit,
    onOpenPdf: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "MBBS Subjects",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        subjects.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowItems.forEach { subject ->
                    FilterChip(
                        selected = selected == subject,
                        onClick = { onSelect(subject) },
                        label = { Text(subject) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        Card {
            Column(Modifier.padding(16.dp)) {
                Text(
                    selected,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(10.dp))
                Text(subjectNotes[selected] ?: "")

                Spacer(Modifier.height(12.dp))
                Text("Suggested approach", fontWeight = FontWeight.Bold)
                Text(
                    "Read the topic, draw a labelled diagram, make a revision note and solve related MCQs."
                )
            }
        }

        Text(
            "YOUR PDF LIBRARY",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Button(
            onClick = onPickPdf,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("＋ Choose a PDF from phone")
        }

        if (pdfUri.isNotBlank()) {
            OutlinedButton(
                onClick = onOpenPdf,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open saved PDF")
            }
            Text(
                "Your selected PDF reference is saved on this device.",
                style = MaterialTheme.typography.bodySmall
            )
        } else {
            Text("No PDF selected yet.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun VideosScreen() {
    val context = LocalContext.current

    val videoTopics = listOf(
        "Anatomy theory lectures" to "MBBS Anatomy complete lecture",
        "Anatomy practicals" to "MBBS Anatomy practical demonstration",
        "Physiology theory lectures" to "MBBS Physiology complete lecture",
        "Physiology practicals" to "MBBS Physiology practical experiments",
        "Biochemistry lectures" to "MBBS Biochemistry lectures",
        "Biochemistry practicals" to "MBBS Biochemistry practical",
        "Pathology lectures" to "MBBS Pathology lectures",
        "Pathology practicals" to "MBBS Pathology practical slides",
        "Pharmacology lectures" to "MBBS Pharmacology lectures",
        "Pharmacology practicals" to "MBBS Pharmacology practical",
        "Microbiology lectures" to "MBBS Microbiology lectures",
        "Microbiology practicals" to "MBBS Microbiology practical"
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Video Learning Centre",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Find free lectures and practical demonstrations online. Availability and access depend on the video provider."
        )

        videoTopics.forEach { (title, query) ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val url = "https://www.youtube.com/results?search_query=" +
                            Uri.encode(query)

                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        )
                    }
                    .animateContentSize()
            ) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("▶", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(14.dp))
                    Text(title, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    Text("↗", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun QuizScreen(
    index: Int,
    chosen: Int,
    answered: Set<String>,
    onChoose: (Int) -> Unit,
    onNext: () -> Unit,
    onReset: () -> Unit
) {
    val q = questions[index]

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Offline MCQ Practice",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text("Question ${index + 1} of ${questions.size} · ${answered.size} attempted")

        LinearProgressIndicator(
            progress = { answered.size.coerceAtMost(questions.size) / questions.size.toFloat() },
            modifier = Modifier.fillMaxWidth()
        )

        Card {
            Column(Modifier.padding(16.dp)) {
                Text(
                    q.question,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(10.dp))

                q.options.forEachIndexed { i, option ->
                    val label = "${'A' + i}. $option"

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (chosen == -1) onChoose(i)
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = chosen == i,
                            onClick = {
                                if (chosen == -1) onChoose(i)
                            }
                        )
                        Text(label)
                    }
                }

                AnimatedVisibility(visible = chosen != -1) {
                    Column {
                        Divider()
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (chosen == q.answer) "Correct!" else
                                "Correct answer: ${'A' + q.answer}. ${q.options[q.answer]}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Button(
            onClick = onNext,
            enabled = chosen != -1,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save answer & next")
        }

        OutlinedButton(
            onClick = onReset,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to question 1")
        }

        Text(
            "These are 10 starter questions, not a complete university question bank.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun TasksScreen(
    completed: Set<String>,
    onToggle: (String) -> Unit
) {
    val tasks = listOf(
        "Revise one Anatomy topic",
        "Read one Physiology topic",
        "Practise Biochemistry pathways",
        "Solve 10 MCQs",
        "Revise yesterday's notes",
        "Study for 30 focused minutes"
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Daily Study Planner",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text("${completed.size.coerceAtMost(tasks.size)} of ${tasks.size} completed")

        LinearProgressIndicator(
            progress = {
                completed.count { it in tasks } / tasks.size.toFloat()
            },
            modifier = Modifier.fillMaxWidth()
        )

        tasks.forEach { task ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(task) }
                    .animateContentSize()
            ) {
                Row(
                    Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = completed.contains(task),
                        onCheckedChange = { onToggle(task) }
                    )
                    Text(task, Modifier.padding(start = 8.dp))
                }
            }
        }

        Text(
            "Checklist progress is saved locally on this phone.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun AiScreen(
    prompt: String,
    onPrompt: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "MedStudy AI Tutor",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "✦ Your medical study assistant",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Ask questions about Anatomy, Physiology, Biochemistry and other MBBS subjects.",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        OutlinedTextField(
            value = prompt,
            onValueChange = onPrompt,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Your MBBS question") },
            minLines = 4,
            placeholder = {
                Text("Example: Explain the cardiac cycle.")
            }
        )

        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("AI answer – connection coming soon")
        }

        Text(
            "The AI service is not connected yet. A secure backend is needed for real AI answers. Never put a secret API key directly in the APK.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ProfileScreen(
    completedCount: Int,
    quizCount: Int,
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onNavigate: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("👨‍⚕️", style = MaterialTheme.typography.displayMedium)

                Text(
                    "Medical Student",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "MBBS · MedStudy V5",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Text(
            "MY LEARNING STATISTICS",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Tasks completed", "$completedCount", Modifier.weight(1f))
            StatCard("Quiz attempts", "$quizCount", Modifier.weight(1f))
        }

        Card {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Appearance", fontWeight = FontWeight.Bold)
                    Text(
                        if (darkMode) "Dark mode" else "Light mode",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Switch(
                    checked = darkMode,
                    onCheckedChange = onThemeChange
                )
            }
        }

        Text(
            "QUICK ACCESS",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        listOf("Subjects", "Videos", "Quiz", "Tasks", "AI Tutor").forEach { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(item) }
            ) {
                Row(
                    Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item, fontWeight = FontWeight.SemiBold)
                    Text("→", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Text(
            "MedStudy V5 · MBBS Learning Platform",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
