package com.medstudy.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray

private val subjects = listOf("Anatomy", "Physiology", "Biochemistry", "Pathology", "Pharmacology", "Microbiology")

private data class Question(val question: String, val options: List<String>, val answer: Int, val explanation: String)
private val questions = listOf(
    Question("Which cell is the structural and functional unit of the nervous system?", listOf("Neuron", "Astrocyte", "Microglia", "Ependymal cell"), 0, "The neuron receives and transmits nerve impulses."),
    Question("The natural pacemaker of the heart is:", listOf("AV node", "SA node", "Bundle of His", "Purkinje fibres"), 1, "The sinoatrial node normally initiates the cardiac impulse."),
    Question("The functional unit of the kidney is:", listOf("Alveolus", "Nephron", "Lobule", "Glomerulus only"), 1, "A nephron includes the renal corpuscle and renal tubule."),
    Question("Which vitamin is required for gamma-carboxylation of clotting factors?", listOf("Vitamin A", "Vitamin C", "Vitamin D", "Vitamin K"), 3, "Vitamin K supports activation of factors II, VII, IX and X."),
    Question("The major site of protein synthesis is:", listOf("Ribosome", "Lysosome", "Golgi body", "Peroxisome"), 0, "Ribosomes translate mRNA into polypeptides."),
    Question("Which enzyme converts glucose to glucose-6-phosphate in most tissues?", listOf("Amylase", "Hexokinase", "Lipase", "Pepsin"), 1, "Hexokinase catalyses the first step of glycolysis in most tissues."),
    Question("Which part of the brain coordinates voluntary movement?", listOf("Cerebellum", "Hypothalamus", "Medulla", "Thalamus"), 0, "The cerebellum coordinates movement, balance and posture."),
    Question("The principal extracellular cation is:", listOf("Potassium", "Sodium", "Magnesium", "Calcium"), 1, "Sodium is the major cation in extracellular fluid."),
    Question("Which immunoglobulin crosses the placenta?", listOf("IgA", "IgM", "IgG", "IgE"), 2, "IgG is transported across the placenta and provides passive immunity."),
    Question("The usual site of fertilisation is:", listOf("Uterine cavity", "Ampulla of uterine tube", "Cervix", "Ovary"), 1, "Fertilisation most commonly occurs in the ampulla.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MedStudyApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedStudyApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("medstudy_v3", 0) }
    var page by remember { mutableStateOf("Home") }
    var selectedSubject by remember { mutableStateOf("Anatomy") }
    var completed by remember { mutableStateOf(prefs.getStringSet("completed", emptySet())?.toSet() ?: emptySet()) }
    var answered by remember { mutableStateOf(prefs.getStringSet("answered", emptySet())?.toSet() ?: emptySet()) }
    var chosen by remember { mutableStateOf(-1) }
    var questionIndex by remember { mutableIntStateOf(0) }
    var pdfUri by remember { mutableStateOf(prefs.getString("pdf_uri", "") ?: "") }
    var aiPrompt by remember { mutableStateOf("") }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            pdfUri = uri.toString()
            prefs.edit().putString("pdf_uri", pdfUri).apply()
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF176B5B),
            secondary = androidx.compose.ui.graphics.Color(0xFF4D8277),
            background = androidx.compose.ui.graphics.Color(0xFFF5F7F6),
            surface = androidx.compose.ui.graphics.Color.White
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Column {
                        Text("MedStudy", fontWeight = FontWeight.Bold)
                        Text("MBBS learning companion · Version 3", style = MaterialTheme.typography.labelSmall)
                    } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
            },
            bottomBar = {
                NavigationBar {
                    listOf("Home", "Subjects", "Quiz", "Tasks", "AI Tutor").forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item; chosen = -1 },
                            icon = { Text(when(item) { "Home" -> "⌂"; "Subjects" -> "▤"; "Quiz" -> "✓"; "Tasks" -> "☷"; else -> "✦" }) },
                            label = { Text(item) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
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
                        onPickPdf = { pdfPicker.launch(arrayOf("application/pdf")) },
                        onOpenPdf = {
                            if (pdfUri.isNotBlank()) {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(Uri.parse(pdfUri), "application/pdf")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                            }
                        }
                    )
                    "Quiz" -> QuizScreen(
                        index = questionIndex,
                        chosen = chosen,
                        answered = answered,
                        onChoose = { chosen = it },
                        onNext = {
                            val updated = answered.toMutableSet()
                            updated.add(questionIndex.toString())
                            answered = updated
                            prefs.edit().putStringSet("answered", updated).apply()
                            questionIndex = (questionIndex + 1) % questions.size
                            chosen = -1
                        },
                        onReset = { questionIndex = 0; chosen = -1 }
                    )
                    "Tasks" -> TasksScreen(
                        completed = completed,
                        onToggle = { task ->
                            val updated = completed.toMutableSet()
                            if (updated.contains(task)) updated.remove(task) else updated.add(task)
                            completed = updated
                            prefs.edit().putStringSet("completed", updated).apply()
                        }
                    )
                    else -> AiScreen(prompt = aiPrompt, onPrompt = { aiPrompt = it })
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(completedCount: Int, quizCount: Int, onNavigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(Modifier.padding(20.dp)) {
                Text("Welcome to MedStudy", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Your MBBS study space. Learn, revise and practise every day.", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Tasks done", "$completedCount", Modifier.weight(1f))
            StatCard("Quiz attempts", "$quizCount / 10", Modifier.weight(1f))
        }
        Text("Continue learning", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        listOf(
            Triple("Subjects", "Open subject notes and your PDF reference", "Subjects"),
            Triple("Quiz", "Practise 10 offline sample MCQs", "Quiz"),
            Triple("Tasks", "Track your daily study checklist", "Tasks"),
            Triple("AI Tutor", "Ask a question (internet service not connected yet)", "AI Tutor")
        ).forEach { item ->
            Card(Modifier.fillMaxWidth().clickable { onNavigate(item.third) }) {
                Column(Modifier.padding(16.dp)) {
                    Text(item.first, fontWeight = FontWeight.Bold)
                    Text(item.second, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text("Version 3 works offline for notes, sample MCQs and checklist. AI answers require a future secure online connection.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) { Column(Modifier.padding(16.dp)) {
        Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(title, style = MaterialTheme.typography.bodySmall)
    } }
}

@Composable
private fun SubjectsScreen(
    selected: String,
    onSelect: (String) -> Unit,
    pdfUri: String,
    onPickPdf: () -> Unit,
    onOpenPdf: () -> Unit
) {
    val notes = mapOf(
        "Anatomy" to "Anatomy is the study of the structure of the human body. Begin with anatomical position, planes, terms of relation, bones, joints, muscles, vessels and nerves. Use diagrams and correlate structure with clinical cases.",
        "Physiology" to "Physiology explains normal body functions. Core areas include cell physiology, blood, nerve-muscle physiology, cardiovascular, respiratory, renal, gastrointestinal, endocrine and reproductive physiology.",
        "Biochemistry" to "Biochemistry studies the chemical basis of life. Revise biomolecules, enzymes, vitamins, carbohydrate metabolism, lipid metabolism, amino-acid metabolism, molecular biology and clinical biochemistry.",
        "Pathology" to "Pathology studies disease mechanisms and their effects. Start with cell injury, inflammation, repair, haemodynamic disorders, neoplasia, genetic disorders and systemic pathology.",
        "Pharmacology" to "Pharmacology covers drugs and their actions. Study pharmacokinetics, pharmacodynamics, autonomic drugs, cardiovascular drugs, antimicrobials, adverse drug reactions and rational prescribing.",
        "Microbiology" to "Microbiology studies microorganisms and infection. Revise bacteriology, virology, mycology, parasitology, immunology, sterilisation, disinfection and laboratory diagnosis."
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("MBBS subjects", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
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
                Text(selected, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(notes[selected] ?: "")
                Spacer(Modifier.height(8.dp))
                Text("Suggested approach", fontWeight = FontWeight.SemiBold)
                Text("Read the topic, draw a labelled diagram, make a short revision note and solve related MCQs.")
            }
        }
        Text("Your PDF library", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Button(onClick = onPickPdf, modifier = Modifier.fillMaxWidth()) { Text("Choose a PDF from phone") }
        if (pdfUri.isNotBlank()) {
            OutlinedButton(onClick = onOpenPdf, modifier = Modifier.fillMaxWidth()) { Text("Open saved PDF") }
            Text("The selected PDF reference is saved on this device. A PDF reader app is needed to view it.", style = MaterialTheme.typography.bodySmall)
        } else {
            Text("No PDF selected yet.", style = MaterialTheme.typography.bodySmall)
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
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Offline MCQ practice", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Question ${index + 1} of ${questions.size} · ${answered.size} attempted")
        LinearProgressIndicator(progress = { answered.size / questions.size.toFloat() }, modifier = Modifier.fillMaxWidth())
        Card {
            Column(Modifier.padding(16.dp)) {
                Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                q.options.forEachIndexed { i, option ->
                    val label = "${'A' + i}. $option"
                    Row(Modifier.fillMaxWidth().clickable { if (chosen == -1) onChoose(i) }.padding(vertical = 8.dp)) {
                        RadioButton(selected = chosen == i, onClick = { if (chosen == -1) onChoose(i) })
                        Text(label, Modifier.padding(top = 11.dp))
                    }
                }
                if (chosen != -1) {
                    Divider()
                    Text(if (chosen == q.answer) "Correct!" else "Not quite. Correct answer: ${'A' + q.answer}. ${q.options[q.answer]}", fontWeight = FontWeight.Bold)
                    Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Button(onClick = onNext, enabled = chosen != -1, modifier = Modifier.fillMaxWidth()) { Text("Save answer & next") }
        OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) { Text("Back to question 1") }
        Text("These are 10 starter questions for app testing, not a complete university question bank.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TasksScreen(completed: Set<String>, onToggle: (String) -> Unit) {
    val tasks = listOf("Revise one Anatomy topic", "Read one Physiology topic", "Practise Biochemistry pathways", "Solve 10 MCQs", "Revise yesterday's notes", "Study for 30 focused minutes")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Daily study checklist", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("${completed.size} of ${tasks.size} completed")
        LinearProgressIndicator(progress = { completed.size / tasks.size.toFloat() }, modifier = Modifier.fillMaxWidth())
        tasks.forEach { task ->
            Card(Modifier.fillMaxWidth().clickable { onToggle(task) }) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Checkbox(checked = completed.contains(task), onCheckedChange = { onToggle(task) })
                    Text(task, Modifier.padding(top = 10.dp))
                }
            }
        }
        Text("Checklist progress is saved locally on this phone.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AiScreen(prompt: String, onPrompt: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("AI Tutor", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Card {
            Column(Modifier.padding(16.dp)) {
                Text("AI connection not configured", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("This screen is ready for a future AI service. It does not send your question anywhere or generate live AI answers yet.")
            }
        }
        OutlinedTextField(
            value = prompt,
            onValueChange = onPrompt,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Write your MBBS question") },
            minLines = 4,
            placeholder = { Text("Example: Explain the cardiac cycle.") }
        )
        Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("AI answer (coming later)") }
        Text("For safety, a real AI integration should use a secure backend rather than placing a secret API key inside the APK.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ProfileScreen(
    completedCount: Int,
    quizCount: Int,
    darkMode: Boolean,
    onThemeChange: () -> Unit,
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
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                Text("👨‍⚕️", style = MaterialTheme.typography.displayMedium)

                Spacer(Modifier.height(10.dp))

                Text(
                    "Medical Student",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "MBBS · MedStudy V5",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
            }
        }

        Text(
            "MY LEARNING STATISTICS",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(
                "Tasks completed",
                "$completedCount",
                Modifier.weight(1f)
            )
            StatCard(
                "Quiz attempts",
                "$quizCount",
                Modifier.weight(1f)
            )
        }

        Card {
            Column(Modifier.padding(16.dp)) {
                Text("Appearance", fontWeight = FontWeight.Bold)

                Spacer(Modifier.height(10.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(if (darkMode) "Dark mode" else "Light mode")
                    Switch(
                        checked = darkMode,
                        onCheckedChange = { onThemeChange() }
                    )
                }
            }
        }

        Text(
            "QUICK ACCESS",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        listOf(
            "Subjects",
            "Videos",
            "Quiz",
            "Tasks",
            "AI Tutor"
        ).forEach { item ->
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
