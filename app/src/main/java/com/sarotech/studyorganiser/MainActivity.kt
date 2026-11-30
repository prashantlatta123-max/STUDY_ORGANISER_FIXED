package com.sarotech.studyorganiser

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sarotech.studyorganiser.data.DailyCheck
import com.sarotech.studyorganiser.data.DailyFeedback
import com.sarotech.studyorganiser.data.StudyDb
import com.sarotech.studyorganiser.data.StudyDocument
import com.sarotech.studyorganiser.reminders.StudyAlarm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

private val chemTopics = listOf(
    "Atomic Structure — quantum numbers, electronic configuration",
    "Periodic Classification and Periodicity",
    "p-Block Elements — trends and compounds",
    "Transition Elements — oxidation states and spectra",
    "Coordination Compounds — Werner theory, nomenclature, isomerism",
    "Lanthanides and Actinides — properties and applications",
    "Solid State — unit cells, packing and defects",
    "Surface Chemistry — adsorption, catalysis and colloids",
    "Solutions — concentration and solubility",
    "Colligative Properties — numericals and Van't Hoff factor",
    "Thermodynamics — laws, work, heat and spontaneity",
    "Gibbs Energy, Equilibrium and Applications",
    "Alkanes, Alkenes and Alkynes — preparation and reactions",
    "Haloalkanes — preparation and reaction mechanisms",
    "Alcohols, Phenols and Ethers",
    "Aldehydes and Ketones",
    "Carboxylic Acids and Derivatives",
    "Nitroarenes, Aminoarenes and Diazonium Salts",
    "Biomolecules — carbohydrates, proteins, enzymes and vitamins",
    "Chemical Bonding — VB, MO and VSEPR theories",
    "Schrodinger Equation and One-electron Systems",
    "Crystal Field Theory — weak/strong field and 10 Dq",
    "Jahn-Teller Effect and Coordination Chemistry Applications",
    "Lanthanide/Actinide Contraction and Separation",
    "Chemical Dynamics — rate laws and reaction order",
    "Electrochemistry — cells, Nernst equation and EMF",
    "Organic Reaction Mechanisms — SN1, SN2, SNi, E1 and E2",
    "Pericyclic Reactions — electrocyclic and cycloaddition",
    "Organometallic Compounds and Metal Carbonyls",
    "Molecular Orbital Theory — polyatomic molecules",
    "Advanced Thermodynamics — Maxwell relations and fugacity",
    "Spectroscopy — IR, UV, NMR, Raman, ESR and Mass",
    "Photochemistry, Polymerization Kinetics and Catalysis",
    "Environmental Chemistry and Green Chemistry",
    "Pedagogy — teaching models, communication and cooperative learning",
    "ICT — e-learning, virtual classroom and digital assessment"
)

private val gkTopics = listOf(
    "Indian National Movement: 1857 Revolt and early nationalism",
    "Nationalism 1858–1919 and revolutionary activities",
    "Mass Nationalism 1919–1942 and Quit India Movement",
    "Freedom and Partition; major national leaders",
    "Social and Religious Renaissance in 19th–20th century",
    "Ancient Rajasthan: Kalibangan, Ahar, Ganeshwar and Bairath",
    "Rajasthan history: Gurjar Pratihars and Chauhans",
    "Mewar, Ranthambore, Jalore and Rajasthan–Mughal relations",
    "Maharana Pratap, Rana Sanga and other regional rulers",
    "Rajasthan freedom movement, Prajamandal and tribal movements",
    "Integration of Rajasthan",
    "Rajasthan Lok Devta, saints, fairs and festivals",
    "Rajasthan architecture, painting schools, folk music and dance",
    "Rajasthan geography: location, physiography and drainage",
    "Rajasthan climate, soils, vegetation and wildlife",
    "Rajasthan agriculture, livestock, minerals and energy",
    "Rajasthan industries, transport, tourism and trade",
    "Indian Polity: Constitution, Preamble and salient features",
    "President, Vice-President, Prime Minister and Council of Ministers",
    "Parliament, Supreme Court and Election Commission",
    "Panchayati Raj, Municipalities and constitutional bodies",
    "Current Affairs: Rajasthan and India",
    "International current affairs, awards, books and sports",
    "General Science: atoms, reactions and carbon compounds",
    "Physics and Biology in everyday life",
    "Environment, biodiversity and sustainable development",
    "Mental Ability: analogy, series and coding-decoding",
    "Reasoning: blood relations and logical Venn diagrams",
    "Mathematics: number system, exponents and polynomials",
    "Statistics: data, graphs, mean, median and mode",
    "Mensuration: surface area and volume",
    "Hindi Language Ability: grammar, vocabulary and sentence correction",
    "English Language Ability: grammar, vocabulary and comprehension",
    "Educational Psychology: adolescent development and learning",
    "Educational Management, NEP 2020 and RTE Act 2009",
    "Rajasthan educational institutions, initiatives and schemes"
)

private val chemDayTopics = chemTopics.flatMap { topic ->
    listOf(
        "$topic — Concept and core theory",
        "$topic — Detailed subtopics, examples and applications",
        "$topic — MCQ, PYQ and problem practice"
    )
}

private val gkDayTopics = gkTopics.flatMap { topic ->
    listOf(
        "$topic — Concept and complete notes",
        "$topic — Facts, chronology and short revision notes",
        "$topic — MCQ, PYQ and recall practice"
    )
}

class MainActivity : ComponentActivity() {
    private var feedbackTrigger by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        if (intent?.getBooleanExtra("open_feedback", false) == true) {
            feedbackTrigger++
        }
        setContent {
            StudyOrganiserApp(feedbackTrigger = feedbackTrigger)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("open_feedback", false)) {
            feedbackTrigger++
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyOrganiserApp(feedbackTrigger: Int) {
    val context = LocalContext.current
    val db = remember { StudyDb.get(context) }
    val dao = remember { db.studyDao() }
    val docDao = remember { db.documentDao() }
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("study_schedule", Context.MODE_PRIVATE) }

    var startDate by remember { mutableStateOf(prefs.getString("startDate", "") ?: "") }
    var remindersActive by remember { mutableStateOf(prefs.getBoolean("started", false)) }
    var dateText by remember { mutableStateOf(LocalDate.now().toString()) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showFeedback by remember { mutableStateOf(false) }
    var feedbackNotes by remember { mutableStateOf("") }
    var chemMcq by remember { mutableStateOf("0") }
    var gkMcq by remember { mutableStateOf("0") }
    var studyMinutes by remember { mutableStateOf("0") }
    var confidence by remember { mutableIntStateOf(3) }
    var morningTime by remember {
        mutableStateOf(
            String.format(
                Locale.US,
                "%02d:%02d",
                prefs.getInt("morningHour", 8),
                prefs.getInt("morningMinute", 0)
            )
        )
    }
    var statusMessage by remember { mutableStateOf("") }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        statusMessage = if (granted) {
            "Notification permission granted."
        } else {
            "Notification permission denied. You can enable it anytime in Android App Settings."
        }
    }

    val date = runCatching { LocalDate.parse(dateText) }.getOrDefault(LocalDate.now())
    val checks by dao.checks(date.toString()).collectAsStateWithLifecycle(emptyList())
    val docs by docDao.all().collectAsStateWithLifecycle(emptyList())
    val feedback by dao.feedback(date.toString()).collectAsStateWithLifecycle(null)
    val allFeedback by dao.allFeedback().collectAsStateWithLifecycle(emptyList())
    val totalChecks by dao.totalCount().collectAsStateWithLifecycle(0)
    val doneChecks by dao.completedCount().collectAsStateWithLifecycle(0)

    LaunchedEffect(feedbackTrigger) {
        if (feedbackTrigger > 0) {
            dateText = LocalDate.now().toString()
            selectedTab = 0
            showFeedback = true
        }
    }

    LaunchedEffect(Unit) {
        StudyAlarm.ensureChannel(context)
        withContext(Dispatchers.IO) {
            copyBundledFiles(context)
        }
        if (prefs.getBoolean("started", false)) {
            StudyAlarm.scheduleAll(context)
        }
    }

    LaunchedEffect(date, startDate) {
        if (startDate.isNotBlank()) {
            val start = runCatching { LocalDate.parse(startDate) }.getOrNull()
            if (start != null && !date.isBefore(start)) {
                val tasks = makeDailyTasks(date)
                dao.seedChecks(
                    tasks.mapIndexed { i, title ->
                        DailyCheck(
                            studyDate = date.toString(),
                            taskKey = "task_$i",
                            title = title
                        )
                    }
                )
            }
        }
    }

    LaunchedEffect(date, feedback) {
        val currentFeedback = feedback
        if (currentFeedback != null) {
            chemMcq = currentFeedback.chemistryMcq.toString()
            gkMcq = currentFeedback.gkMcq.toString()
            studyMinutes = currentFeedback.studyMinutes.toString()
            confidence = currentFeedback.confidence.coerceIn(1, 5)
            feedbackNotes = currentFeedback.notes
        } else {
            chemMcq = "0"
            gkMcq = "0"
            studyMinutes = "0"
            confidence = 3
            feedbackNotes = ""
        }
    }

    val dark = darkColorScheme(
        primary = Color(0xFFFFD54F),
        secondary = Color(0xFFB0BEC5),
        background = Color(0xFF050505),
        surface = Color(0xFF151515),
        onSurface = Color(0xFFF5F5F5)
    )

    MaterialTheme(colorScheme = dark) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("STUDY ORGANISER", fontWeight = FontWeight.Bold)
                            Text("by SAROTECH", style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    actions = {
                        IconButton(onClick = { selectedTab = 4 }) {
                            Icon(Icons.Default.Settings, "Settings")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    val labels = listOf("Today", "Plan", "Library", "Reports", "Settings")
                    val icons = listOf(
                        Icons.Default.Home,
                        Icons.Default.CalendarMonth,
                        Icons.Default.Folder,
                        Icons.Default.BarChart,
                        Icons.Default.Settings
                    )
                    labels.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(icons[index], label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> TodayScreen(
                    date = dateText,
                    setDate = { dateText = it },
                    startDate = startDate,
                    checks = checks,
                    onCheck = { item, checked ->
                        scope.launch {
                            dao.updateCheck(
                                item.copy(
                                    completed = checked,
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        }
                    },
                    onFeedback = { showFeedback = true },
                    modifier = Modifier.padding(padding)
                )

                1 -> PlanScreen(
                    startDate = startDate,
                    remindersActive = remindersActive,
                    onStart = { newDate ->
                        val cleaned = newDate.trim()
                        runCatching { LocalDate.parse(cleaned) }.onSuccess {
                            startDate = cleaned
                            remindersActive = true
                            prefs.edit()
                                .putString("startDate", cleaned)
                                .putBoolean("started", true)
                                .apply()
                            StudyAlarm.scheduleAll(context)
                            statusMessage = "Study plan started from $cleaned. Morning and 9:00 PM reminders are active."
                        }.onFailure {
                            statusMessage = "Please enter date in YYYY-MM-DD format (e.g., ${LocalDate.now()})."
                        }
                    },
                    onPauseReminders = {
                        remindersActive = false
                        prefs.edit().putBoolean("started", false).apply()
                        StudyAlarm.cancelAll(context)
                        statusMessage = "Daily reminders paused. Press Start / Update Plan anytime to resume."
                    },
                    selectedDate = dateText,
                    setSelectedDate = { dateText = it },
                    modifier = Modifier.padding(padding)
                )

                2 -> LibraryScreen(
                    docs = docs,
                    onImport = { uri ->
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                runCatching {
                                    val name = queryDisplayName(context, uri)
                                    val dir = File(context.filesDir, "user_pdfs").apply { mkdirs() }
                                    val safeName = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
                                    val target = File(dir, "${System.currentTimeMillis()}_$safeName")
                                    val stream = context.contentResolver.openInputStream(uri)
                                        ?: error("Cannot read selected file")
                                    stream.use { input ->
                                        target.outputStream().use { output -> input.copyTo(output) }
                                    }
                                    docDao.add(
                                        StudyDocument(
                                            title = name,
                                            localPath = target.absolutePath,
                                            category = "My Uploads"
                                        )
                                    )
                                }
                            }
                            statusMessage = result.fold(
                                onSuccess = { "PDF imported successfully." },
                                onFailure = { "Import failed: ${it.message}" }
                            )
                        }
                    },
                    onOpen = { doc -> openDocument(context, doc) },
                    onDelete = { doc ->
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                if (!doc.isBundled) {
                                    File(doc.localPath).delete()
                                }
                                docDao.delete(doc)
                            }
                        }
                    },
                    modifier = Modifier.padding(padding)
                )

                3 -> ReportsScreen(
                    total = totalChecks,
                    done = doneChecks,
                    reports = allFeedback,
                    modifier = Modifier.padding(padding)
                )

                else -> SettingsScreen(
                    morning = morningTime,
                    setMorning = { morningTime = it },
                    remindersActive = remindersActive,
                    onSave = {
                        val parts = morningTime.trim().split(":")
                        val h = parts.getOrNull(0)?.toIntOrNull()
                        val m = parts.getOrNull(1)?.toIntOrNull()
                        if (parts.size != 2 || h == null || m == null || h !in 0..23 || m !in 0..59) {
                            statusMessage = "Invalid time format. Use 24-hour HH:mm (e.g., 06:30 or 08:00)."
                        } else {
                            val formatted = String.format(Locale.US, "%02d:%02d", h, m)
                            morningTime = formatted
                            prefs.edit()
                                .putInt("morningHour", h)
                                .putInt("morningMinute", m)
                                .apply()
                            if (remindersActive) {
                                StudyAlarm.scheduleAll(context)
                                statusMessage = "Morning reminder updated to $formatted. 9:00 PM feedback reminder is also active."
                            } else {
                                statusMessage = "Morning reminder time saved ($formatted). Start your plan in the Plan tab to activate daily reminders."
                            }
                        }
                    },
                    onNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                statusMessage = "Notification permission is already granted."
                            } else {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            statusMessage = "Notifications are allowed by default on this Android version."
                        }
                    },
                    onExactAlarmSettings = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            if (StudyAlarm.canScheduleExact(context)) {
                                statusMessage = "Exact alarm access is already granted."
                            } else {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                runCatching { context.startActivity(intent) }.onFailure {
                                    statusMessage = "Open Android Settings > Apps > STUDY ORGANISER > Alarms & reminders to allow exact alarms."
                                }
                            }
                        } else {
                            statusMessage = "Exact alarms do not require special permission on this Android version."
                        }
                    },
                    modifier = Modifier.padding(padding)
                )
            }
        }

        if (showFeedback) {
            AlertDialog(
                onDismissRequest = { showFeedback = false },
                title = { Text("Daily Feedback • $date") },
                text = {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 520.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Tick each task on the Today tab, then record your results here.")
                        OutlinedTextField(
                            value = chemMcq,
                            onValueChange = { chemMcq = it.filter(Char::isDigit) },
                            label = { Text("Chemistry MCQs solved") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = gkMcq,
                            onValueChange = { gkMcq = it.filter(Char::isDigit) },
                            label = { Text("GK MCQs solved") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = studyMinutes,
                            onValueChange = { studyMinutes = it.filter(Char::isDigit) },
                            label = { Text("Study time (minutes)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Today's confidence: $confidence / 5")
                        Slider(
                            value = confidence.toFloat(),
                            onValueChange = { confidence = it.toInt().coerceIn(1, 5) },
                            valueRange = 1f..5f,
                            steps = 3
                        )
                        OutlinedTextField(
                            value = feedbackNotes,
                            onValueChange = { feedbackNotes = it },
                            label = { Text("What went well / what remained?") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        scope.launch {
                            dao.saveFeedback(
                                DailyFeedback(
                                    studyDate = date.toString(),
                                    chemistryMcq = chemMcq.toIntOrNull() ?: 0,
                                    gkMcq = gkMcq.toIntOrNull() ?: 0,
                                    studyMinutes = studyMinutes.toIntOrNull() ?: 0,
                                    confidence = confidence,
                                    notes = feedbackNotes.trim()
                                )
                            )
                        }
                        showFeedback = false
                        statusMessage = "Daily feedback saved for $date."
                    }) {
                        Text("Save report")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFeedback = false }) {
                        Text("Later")
                    }
                }
            )
        }

        if (statusMessage.isNotBlank()) {
            AlertDialog(
                onDismissRequest = { statusMessage = "" },
                confirmButton = {
                    TextButton(onClick = { statusMessage = "" }) {
                        Text("OK")
                    }
                },
                text = { Text(statusMessage) }
            )
        }
    }
}

@Composable
private fun TodayScreen(
    date: String,
    setDate: (String) -> Unit,
    startDate: String,
    checks: List<DailyCheck>,
    onCheck: (DailyCheck, Boolean) -> Unit,
    onFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parsed = runCatching { LocalDate.parse(date) }.getOrDefault(LocalDate.now())
    val plan = runCatching { LocalDate.parse(startDate) }.getOrNull()
    val isBeforePlan = plan != null && parsed.isBefore(plan)
    val dayNo = if (plan == null) 0 else ChronoUnit.DAYS.between(plan, parsed).toInt()
    val completed = checks.count { it.completed }

    Column(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            "TODAY'S MISSION",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            parsed.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { setDate(parsed.minusDays(1).toString()) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous day")
                        }
                        TextButton(onClick = { setDate(LocalDate.now().toString()) }) {
                            Text("Today")
                        }
                        IconButton(onClick = { setDate(parsed.plusDays(1).toString()) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next day")
                        }
                    }
                }
            }

            if (plan == null) {
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Your plan has not started", fontWeight = FontWeight.Bold)
                            Text("Open the Plan tab and choose your start date to unlock daily topics and reminders.")
                        }
                    }
                }
            } else if (isBeforePlan) {
                val daysLeft = ChronoUnit.DAYS.between(parsed, plan)
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Plan starts on $startDate", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("$daysLeft day(s) remaining before Day 1 begins. Use the arrows above to preview upcoming days.")
                        }
                    }
                }
            } else {
                item {
                    TopicCard(
                        label = "CHEMISTRY • PAPER-II",
                        topic = topicForChemistry(plan, parsed),
                        subtitle = "One Chemistry focus topic per study day"
                    )
                }
                item {
                    TopicCard(
                        label = "GENERAL STUDIES • PAPER-I",
                        topic = topicForGk(plan, parsed),
                        subtitle = "Daily GK focus topic"
                    )
                }
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Day ${dayNo + 1} of your plan", fontWeight = FontWeight.Bold)
                            Text(
                                when {
                                    parsed.dayOfWeek == DayOfWeek.SUNDAY -> "Sunday: Revision only • No new Chemistry topic"
                                    dayNo < 120 -> "Course completion phase"
                                    else -> "Revision and mock-test phase"
                                }
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Today's checklist",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "$completed/${checks.size} done",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { if (checks.isEmpty()) 0f else completed.toFloat() / checks.size },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (checks.isEmpty()) {
                item {
                    Text(
                        when {
                            plan == null -> "Start your plan to generate today's checklist."
                            isBeforePlan -> "Checklist starts on $startDate."
                            else -> "Loading today's checklist..."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                items(checks, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.completed,
                                onCheckedChange = { onCheck(item, it) }
                            )
                            Text(
                                item.title,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onFeedback,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Icon(Icons.Default.AssignmentTurnedIn, null)
            Spacer(Modifier.width(8.dp))
            Text("Submit Daily Feedback")
        }
    }
}

@Composable
private fun TopicCard(label: String, topic: String, subtitle: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                label,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Text(topic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PlanScreen(
    startDate: String,
    remindersActive: Boolean,
    onStart: (String) -> Unit,
    onPauseReminders: () -> Unit,
    selectedDate: String,
    setSelectedDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var chosen by remember(startDate) { mutableStateOf(startDate.ifBlank { LocalDate.now().toString() }) }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Study Plan Setup", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Start date is completely under your control. Reminders and day-wise topics activate only after you press Start Plan.")
        OutlinedTextField(
            value = chosen,
            onValueChange = { chosen = it },
            label = { Text("Start date (YYYY-MM-DD)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { onStart(chosen) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.PlayArrow, null)
            Spacer(Modifier.width(6.dp))
            Text(if (startDate.isBlank()) "Start Plan" else "Update / Restart Plan")
        }
        if (remindersActive) {
            OutlinedButton(onClick = onPauseReminders, modifier = Modifier.fillMaxWidth()) {
                Text("Pause Daily Reminders")
            }
        }
        HorizontalDivider()
        Text("Daily reminder schedule", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text("Morning study notification + fixed 9:00 PM feedback notification. Sunday is revision-only.")
        OutlinedTextField(
            value = selectedDate,
            onValueChange = setSelectedDate,
            label = { Text("Preview date (YYYY-MM-DD)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun LibraryScreen(
    docs: List<StudyDocument>,
    onImport: (Uri) -> Unit,
    onOpen: (StudyDocument) -> Unit,
    onDelete: (StudyDocument) -> Unit,
    modifier: Modifier = Modifier
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImport(uri)
    }
    Column(
        modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("My Study Library", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Two RPSC syllabus PDFs and the study roadmap are bundled with the app. Add your own PDFs anytime.",
            style = MaterialTheme.typography.bodySmall
        )
        Button(
            onClick = { picker.launch(arrayOf("application/pdf")) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.UploadFile, null)
            Spacer(Modifier.width(8.dp))
            Text("Upload additional PDF")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(docs, key = { it.id }) { doc ->
                Card(Modifier.fillMaxWidth()) {
                    ListItem(
                        headlineContent = { Text(doc.title) },
                        supportingContent = {
                            Text(if (doc.isBundled) "Preloaded syllabus / roadmap" else "Your uploaded PDF")
                        },
                        leadingContent = {
                            val icon = if (doc.mimeType == "application/pdf") {
                                Icons.Default.PictureAsPdf
                            } else {
                                Icons.Default.Description
                            }
                            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
                        },
                        trailingContent = {
                            Row {
                                IconButton(onClick = { onOpen(doc) }) {
                                    Icon(Icons.Default.OpenInNew, "Open")
                                }
                                if (!doc.isBundled) {
                                    IconButton(onClick = { onDelete(doc) }) {
                                        Icon(Icons.Default.Delete, "Delete")
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportsScreen(
    total: Int,
    done: Int,
    reports: List<DailyFeedback>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Progress & Records", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard("Completed", done.toString(), Modifier.weight(1f))
            MetricCard("Checklist items", total.toString(), Modifier.weight(1f))
            MetricCard("Completion", if (total == 0) "0%" else "${done * 100 / total}%", Modifier.weight(1f))
        }
        Text("Daily feedback history", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (reports.isEmpty()) {
            Text("No feedback submitted yet. Use Submit Daily Feedback on the Today tab.", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(reports, key = { it.studyDate }) { report ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(report.studyDate, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Chemistry MCQ: ${report.chemistryMcq} • GK MCQ: ${report.gkMcq} • Study: ${report.studyMinutes} min")
                            Text("Confidence: ${report.confidence}/5")
                            if (report.notes.isNotBlank()) {
                                Text(report.notes, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun SettingsScreen(
    morning: String,
    setMorning: (String) -> Unit,
    remindersActive: Boolean,
    onSave: () -> Unit,
    onNotificationPermission: () -> Unit,
    onExactAlarmSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            if (remindersActive) "Reminder status: Active" else "Reminder status: Not started / Paused",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge
        )
        OutlinedTextField(
            value = morning,
            onValueChange = setMorning,
            label = { Text("Morning reminder (24h HH:mm)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Daily feedback notification is fixed at 09:00 PM. Notification and Exact Alarm permissions help ensure timely reminders.")
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text("Save reminder settings")
        }
        OutlinedButton(onClick = onNotificationPermission, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Notifications, null)
            Spacer(Modifier.width(8.dp))
            Text("Allow notifications (Android 13+)")
        }
        OutlinedButton(onClick = onExactAlarmSettings, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Alarm, null)
            Spacer(Modifier.width(8.dp))
            Text("Allow exact alarms (Android 12+)")
        }
        Text(
            "Data is stored locally on this device. Back up the app data before uninstalling.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

private fun makeDailyTasks(date: LocalDate): List<String> {
    if (date.dayOfWeek == DayOfWeek.SUNDAY) {
        return listOf(
            "Revise this week's Chemistry topics",
            "Solve 100 Chemistry MCQs / PYQs",
            "Revise this week's Paper-I GK",
            "Solve 100 GK MCQs",
            "Review error notebook",
            "Update weekly progress"
        )
    }
    return listOf(
        "Study today's Chemistry topic",
        "Chemistry notes / formulas / reaction map",
        "Solve 40–60 Chemistry MCQs / PYQs",
        "Study today's Paper-I GK topic",
        "Solve 30–40 GK MCQs",
        "Read current affairs and update error log"
    )
}

private fun topicForChemistry(start: LocalDate, date: LocalDate): String {
    val days = ChronoUnit.DAYS.between(start, date).toInt().coerceAtLeast(0)
    if (date.dayOfWeek == DayOfWeek.SUNDAY) return "Revision only — no new Chemistry topic"
    val studyDay = (0..days).count { start.plusDays(it.toLong()).dayOfWeek != DayOfWeek.SUNDAY } - 1
    if (days >= 120) {
        return listOf(
            "Senior Secondary + Graduation revision",
            "Post Graduation revision",
            "Organic mechanisms and spectroscopy revision",
            "Pedagogy & ICT revision",
            "Mixed PYQ and mock-test analysis"
        )[(studyDay.coerceAtLeast(0) / 6) % 5]
    }
    return chemDayTopics[studyDay.coerceAtLeast(0) % chemDayTopics.size]
}

private fun topicForGk(start: LocalDate, date: LocalDate): String {
    val days = ChronoUnit.DAYS.between(start, date).toInt().coerceAtLeast(0)
    val studyDay = (0..days).count { start.plusDays(it.toLong()).dayOfWeek != DayOfWeek.SUNDAY } - 1
    return if (date.dayOfWeek == DayOfWeek.SUNDAY) {
        "Weekly GK revision and test"
    } else {
        gkDayTopics[studyDay.coerceAtLeast(0) % gkDayTopics.size]
    }
}

private suspend fun copyBundledFiles(context: Context) {
    val db = StudyDb.get(context)
    val docDao = db.documentDao()
    val files = listOf(
        Triple("Paper-I • General Studies", "syllabus/Paper_I_General_Studies.pdf", "Paper-I"),
        Triple("Paper-II • Chemistry", "syllabus/Paper_II_Chemistry.pdf", "Paper-II"),
        Triple("Chemistry + GK Master Roadmap", "syllabus/Study_Roadmap.docx", "Roadmap")
    )
    val dir = File(context.filesDir, "bundled").apply { mkdirs() }
    files.forEach { (title, asset, category) ->
        val target = File(dir, asset.substringAfterLast('/'))
        if (!target.exists() || target.length() == 0L) {
            context.assets.open(asset).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
        if (docDao.findByPath(target.absolutePath) == null) {
            docDao.add(
                StudyDocument(
                    title = title,
                    localPath = target.absolutePath,
                    category = category,
                    mimeType = if (asset.endsWith(".pdf")) {
                        "application/pdf"
                    } else {
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    },
                    isBundled = true
                )
            )
        }
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String {
    return context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null
    )?.use { c -> if (c.moveToFirst()) c.getString(0) else null } ?: "Study PDF.pdf"
}

private fun openDocument(context: Context, doc: StudyDocument) {
    val file = File(doc.localPath)
    if (!file.exists()) {
        Toast.makeText(context, "Document file is missing from storage.", Toast.LENGTH_LONG).show()
        return
    }
    if (doc.mimeType == "application/pdf") {
        context.startActivity(
            Intent(context, PdfViewerActivity::class.java)
                .putExtra("pdf_path", file.absolutePath)
                .putExtra("pdf_title", doc.title)
        )
    } else {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, doc.mimeType)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        runCatching { context.startActivity(intent) }.onFailure {
            Toast.makeText(context, "No compatible app found for this document.", Toast.LENGTH_LONG).show()
        }
    }
}
