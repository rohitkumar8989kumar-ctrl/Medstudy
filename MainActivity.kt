package com.medstudy.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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

private val subjects = listOf("Anatomy", "Physiology", "Biochemistry", "Pathology", "Pharmacology", "Microbiology", "Forensic Medicine", "Community Medicine", "ENT", "Ophthalmology", "General Medicine", "General Surgery", "Obstetrics & Gynaecology", "Paediatrics", "Psychiatry", "Dermatology", "Anaesthesiology", "Radiology", "Orthopaedics")

private data class VideoResource(val year: String, val subject: String, val category: String, val title: String, val source: String, val url: String)
private val videoResources = listOf(
    VideoResource("First Year", "Anatomy", "Theory & practical", "IPGMER Anatomy lectures", "IPGMER", "https://ipgmer.gov.in/lecture_video"),
    VideoResource("First Year", "Anatomy", "Practical", "Anatomy dissection and applied anatomy", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+anatomy+dissection+practical+demonstration"),
    VideoResource("First Year", "Physiology", "Theory & practical", "Turning Brain physiology video library", "Turning Brain", "https://www.turningbrain.in/video_library"),
    VideoResource("First Year", "Physiology", "Practical", "Physiology practical demonstrations: hematology, CVS and respiratory", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+physiology+practical+demonstration+hematology+CVS"),
    VideoResource("First Year", "Biochemistry", "Theory & practical", "IPGMER Biochemistry lectures", "IPGMER", "https://ipgmer.gov.in/lecture_video"),
    VideoResource("First Year", "Biochemistry", "Practical", "Clinical biochemistry practical demonstrations", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+biochemistry+practical+demonstration"),
    VideoResource("Second Year", "Pathology", "Theory & practical", "NPTEL Pathology lecture collection", "NPTEL listing", "https://www.digimat.in/nptel/courses/medical/pathology/PA11.html"),
    VideoResource("Second Year", "Pathology", "Practical", "Histopathology slides and hematology practicals", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+pathology+practical+histopathology+slides+demonstration"),
    VideoResource("Second Year", "Pharmacology", "Theory & practical", "IPGMER Pharmacology lectures", "IPGMER", "https://ipgmer.gov.in/lecture_video"),
    VideoResource("Second Year", "Pharmacology", "Practical", "Prescription writing and drug dosage practicals", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+pharmacology+practical+prescription+writing+demonstration"),
    VideoResource("Second Year", "Microbiology", "Theory & practical", "NPTEL Microbiology lecture collection", "NPTEL listing", "https://www.digimat.in/nptel/courses/medical/microbiology/MB11.html"),
    VideoResource("Second Year", "Microbiology", "Practical", "Gram staining, culture and sterilisation practicals", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+microbiology+practical+Gram+staining+culture+demonstration"),
    VideoResource("Third Year Part I", "Community Medicine", "Theory & practical", "IPGMER Community Medicine lectures", "IPGMER", "https://ipgmer.gov.in/lecture_video"),
    VideoResource("Third Year Part I", "Forensic Medicine", "Theory & practical", "Forensic medicine demonstrations", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+forensic+medicine+practical+demonstration"),
    VideoResource("Third Year Part II", "ENT", "Clinical practical", "ENT examination and clinical skills", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+ENT+clinical+examination+practical"),
    VideoResource("Third Year Part II", "Ophthalmology", "Clinical practical", "Ophthalmology examination and instruments", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+ophthalmology+clinical+practical+demonstration"),
    VideoResource("Final Year", "General Medicine", "Clinical practical", "Medicine clinical examination and case demonstrations", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+medicine+clinical+examination+long+case+short+case"),
    VideoResource("Final Year", "General Surgery", "Clinical practical", "Surgery clinical examination and procedures", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+general+surgery+clinical+examination+practical"),
    VideoResource("Final Year", "Obstetrics & Gynaecology", "Clinical practical", "Obstetrics and gynaecology clinical skills", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+obstetrics+gynaecology+clinical+skills+practical"),
    VideoResource("Final Year", "Paediatrics", "Clinical practical", "Paediatric examination and neonatal skills", "YouTube search", "https://www.youtube.com/results?search_query=MBBS+paediatrics+clinical+examination+neonatal+practical"),
    VideoResource("All Years", "All subjects", "University lectures", "UPUMS Digital Lectures", "UPUMS", "https://www.upums.ac.in/digitalLectures"),
    VideoResource("All Years", "Multiple subjects", "Video repository", "Sri Balaji Vidyapeeth LMS video repository", "SBVU", "https://sbvu.ac.in/cdreams/videorepository/lmsvideo/")
)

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
    var videoYear by remember { mutableStateOf("All Years") }
    var videoSubject by remember { mutableStateOf("All subjects") }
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
                        Text("MBBS learning companion · Version 5", style = MaterialTheme.typography.labelSmall)
                    } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
            },
            bottomBar = {
                NavigationBar {
                    listOf("Home", "Subjects", "Videos", "Quiz", "Tasks", "AI Tutor").forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item; chosen = -1 },
                            icon = { Text(when(item) { "Home" -> "⌂"; "Subjects" -> "▤"; "Videos" -> "▶"; "Quiz" -> "✓"; "Tasks" -> "☷"; else -> "✦" }) },
                            label = { Text(item) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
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
                    "Videos" -> VideosScreen(
                        year = videoYear,
                        subject = videoSubject,
                        onYear = { videoYear = it },
                        onSubject = { videoSubject = it },
                        onOpen = { url ->
                            try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) {}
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
                    "Profile" -> ProfileScreen(
                        completedCount = completed.size,
                        quizCount = answered.size,
                        selectedPdf = pdfUri.isNotBlank(),
                        onBack = { page = "Home" }
                    )
                    "AI Tutor" -> AiScreen(prompt = aiPrompt, onPrompt = { aiPrompt = it })
                    else -> HomeScreen(completed.size, answered.size) { page = it }
                    }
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
            Triple("Free lectures & practical videos", "Browse free subject-wise lectures and demonstrations", "Videos"),
            Triple("Quiz", "Practise 10 offline sample MCQs", "Quiz"),
            Triple("Tasks", "Track your daily study checklist", "Tasks"),
            Triple("AI Tutor", "Ask a question (secure AI connection not configured yet)", "AI Tutor"),
            Triple("My profile", "View your study activity and saved progress", "Profile")
        ).forEach { item ->
            Card(Modifier.fillMaxWidth().clickable { onNavigate(item.third) }) {
                Column(Modifier.padding(16.dp)) {
                    Text(item.first, fontWeight = FontWeight.Bold)
                    Text(item.second, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text("MedStudy V5 · Your MBBS learning companion. Notes, sample MCQs and checklist work offline. Video streaming needs internet; live AI is not connected yet.", style = MaterialTheme.typography.bodySmall)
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
private fun VideosScreen(year: String, subject: String, onYear: (String) -> Unit, onSubject: (String) -> Unit, onOpen: (String) -> Unit) {
    val years = listOf("All Years", "First Year", "Second Year", "Third Year Part I", "Third Year Part II", "Final Year")
    val subjectsForFilter = listOf("All subjects") + subjects
    val filtered = videoResources.filter { (year == "All Years" || it.year == year || it.year == "All Years") && (subject == "All subjects" || it.subject == subject || it.subject == "Multiple subjects") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Free lectures & video library", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Choose a year and subject. Videos open on their original websites or YouTube; internet is required for streaming.", style = MaterialTheme.typography.bodySmall)
        Text("Professional year", fontWeight = FontWeight.SemiBold)
        years.chunked(2).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { row.forEach { item -> FilterChip(selected = year == item, onClick = { onYear(item) }, label = { Text(item) }) } } }
        Text("Subject", fontWeight = FontWeight.SemiBold)
        Column { subjectsForFilter.chunked(2).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { row.forEach { item -> FilterChip(selected = subject == item, onClick = { onSubject(item) }, label = { Text(item) }) } } } }
        Text("Available resources", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        filtered.forEach { resource ->
            Card(Modifier.fillMaxWidth().clickable { onOpen(resource.url) }) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(resource.title, fontWeight = FontWeight.Bold)
                    Text("${resource.year} · ${resource.subject}", style = MaterialTheme.typography.bodySmall)
                    Text("${resource.category} · ${resource.source}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Tap to open ↗", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Text("Resource availability and language vary by provider. YouTube search entries help find demonstrations; check the instructor and content before relying on them. Some specialist subjects have fewer verified open-access resources.", style = MaterialTheme.typography.bodySmall)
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
private fun ProfileScreen(completedCount: Int, quizCount: Int, selectedPdf: Boolean, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("My study profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("MedStudy learner", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("MBBS · Version 5", color = MaterialTheme.colorScheme.onPrimary)
                Text("Keep learning consistently, one topic at a time.", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Tasks completed", completedCount.toString(), Modifier.weight(1f))
            StatCard("Quiz questions attempted", quizCount.toString(), Modifier.weight(1f))
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Device library", fontWeight = FontWeight.Bold)
                Text(if (selectedPdf) "A PDF reference is saved on this device." else "No PDF reference selected yet.")
                Text("Your task and quiz progress is stored locally on this phone.", style = MaterialTheme.typography.bodySmall)
            }
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back to home") }
    }
}
