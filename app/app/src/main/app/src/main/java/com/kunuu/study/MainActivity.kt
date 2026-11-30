package com.kunuu.study

import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val BgDark = Color(0xFF090D16)
val SurfaceCard = Color(0xFF121827)
val SurfaceElevated = Color(0xFF1A2236)
val SurfaceBorder = Color(0xFF25304A)
val IndigoPrimary = Color(0xFF6366F1)
val VioletAccent = Color(0xFF8B5CF6)
val CyanAccent = Color(0xFF38BDF8)
val EmeraldSuccess = Color(0xFF10B981)
val RoseError = Color(0xFFF43F5E)
val AmberStreak = Color(0xFFF59E0B)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

data class SubjectItem(
    val title: String,
    val chapters: String,
    val progress: Float,
    val accentColor: Color,
    val tag: String
)

data class StudyTask(
    val id: Int,
    val title: String,
    val subtitle: String,
    val isDone: Boolean
)

data class NoteChapter(
    val title: String,
    val subject: String,
    val duration: String,
    val tag: String,
    val color: Color
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Agar koi unexpected crash ho toh app bahar fekne ke bajay screen par error dikhaye
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            runOnUiThread {
                val scroll = ScrollView(this)
                val tv = TextView(this).apply {
                    text = "APP CRASH LOG:\n\n${throwable.stackTraceToString()}"
                    setTextColor(android.graphics.Color.RED)
                    setBackgroundColor(android.graphics.Color.BLACK)
                    setPadding(32, 64, 32, 32)
                    textSize = 12f
                }
                scroll.addView(tv)
                setContentView(scroll)
            }
        }

        try {
            window.statusBarColor = android.graphics.Color.parseColor("#090D16")
            window.navigationBarColor = android.graphics.Color.parseColor("#090D16")

            setContent {
                val darkScheme = darkColorScheme(
                    primary = IndigoPrimary,
                    secondary = VioletAccent,
                    background = BgDark,
                    surface = SurfaceCard,
                    onBackground = TextPrimary,
                    onSurface = TextPrimary
                )
                MaterialTheme(colorScheme = darkScheme) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = BgDark
                    ) {
                        KunuuStudyMainApp()
                    }
                }
            }
        } catch (e: Throwable) {
            val tv = TextView(this).apply {
                text = "STARTUP ERROR:\n\n${e.stackTraceToString()}"
                setTextColor(android.graphics.Color.RED)
                setBackgroundColor(android.graphics.Color.BLACK)
                setPadding(32, 64, 32, 32)
            }
            setContentView(tv)
        }
    }
}

@Composable
fun KunuuStudyMainApp() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = BgDark,
        bottomBar = {
            FloatingCapsuleNavBar(
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeDashboardScreen(
                    onStartQuiz = { selectedTab = 2 },
                    onExploreNotes = { selectedTab = 1 }
                )
                1 -> CoursesAndNotesScreen()
                2 -> InteractiveQuizScreen()
                3 -> StudentProfileScreen()
            }
        }
    }
}

@Composable
fun HomeDashboardScreen(
    onStartQuiz: () -> Unit,
    onExploreNotes: () -> Unit
) {
    val subjects = remember {
        listOf(
            SubjectItem("Physics", "14/18 Chapters", 0.78f, CyanAccent, "HIGH YIELD"),
            SubjectItem("Mathematics", "11/20 Chapters", 0.55f, VioletAccent, "PRACTICE"),
            SubjectItem("Chemistry", "16/18 Chapters", 0.89f, EmeraldSuccess, "REVISION"),
            SubjectItem("Computer Sc.", "9/12 Chapters", 0.75f, AmberStreak, "CODING")
        )
    }

    var tasks by remember {
        mutableStateOf(
            listOf(
                StudyTask(1, "Electrostatics PYQ Set - 04", "30 Questions • 45 mins", true),
                StudyTask(2, "Integration Formula Sheet", "Chapter 7 • Quick Revision", false),
                StudyTask(3, "All India Live Mock Test #12", "Starts 8:00 PM • 180 Marks", false)
            )
        )
    }

    val completedCount = tasks.count { it.isDone }
    val dynamicProgress = (0.55f + (completedCount * 0.15f)).coerceAtMost(1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Welcome back,", color = TextSecondary, fontSize = 13.sp)
                    Text("Kunuu Scholar", color = TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = AmberStreak.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, AmberStreak.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = AmberStreak, modifier = Modifier.size(16.dp))
                            Text("14 Days", color = AmberStreak, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SurfaceCard)
                            .border(1.dp, SurfaceBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        item {
            HeroStudyCard(progress = dynamicProgress, onResumeClick = onExploreNotes)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BentoActionTile("Live Quiz", "Test Now", CyanAccent, Modifier.weight(1f), onStartQuiz)
                BentoActionTile("PDF Notes", "48 Files", EmeraldSuccess, Modifier.weight(1f), onExploreNotes)
                BentoActionTile("Top PYQs", "2026 Set", RoseError, Modifier.weight(1f), onStartQuiz)
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tumhare Subjects", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "See All",
                        color = IndigoPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onExploreNotes() }
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(subjects) { subject ->
                        SubjectProgressCard(subject = subject, onClick = onExploreNotes)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Aaj Ka Study Plan", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("$completedCount/${tasks.size} Done", color = EmeraldSuccess, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        items(tasks, key = { it.id }) { task ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        tasks = tasks.map { if (it.id == task.id) it.copy(isDone = !it.isDone) else it }
                    },
                shape = RoundedCornerShape(18.dp),
                color = if (task.isDone) SurfaceCard.copy(alpha = 0.65f) else SurfaceCard,
                border = BorderStroke(1.dp, if (task.isDone) EmeraldSuccess.copy(alpha = 0.45f) else SurfaceBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (task.isDone) EmeraldSuccess else TextSecondary.copy(alpha = 0.35f),
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text(
                                text = task.title,
                                color = if (task.isDone) TextSecondary else TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(text = task.subtitle, color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun HeroStudyCard(progress: Float, onResumeClick: () -> Unit) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800),
        label = "ringAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED), Color(0xFF1D4ED8))
                )
            )
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.18f)) {
                    Text(
                        text = "DAILY GOAL • ${(animatedProgress * 100).toInt()}% ACHIEVED",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Rotational Motion\nLecture - 06",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 25.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = onResumeClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF312E81)),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Resume Study", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 9.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                    drawArc(
                        color = Color.White.copy(alpha = 0.22f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${(animatedProgress * 100).toInt()}%",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
fun BentoActionTile(title: String, subtitle: String, dotColor: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(dotColor))
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = TextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
fun SubjectProgressCard(subject: SubjectItem, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .width(175.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = RoundedCornerShape(8.dp), color = subject.accentColor.copy(alpha = 0.15f)) {
                Text(
                    text = subject.tag,
                    color = subject.accentColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Text(subject.title, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(subject.chapters, color = TextSecondary, fontSize = 12.sp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(SurfaceBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(subject.progress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(subject.accentColor)
                )
            }
        }
    }
}

@Composable
fun CoursesAndNotesScreen() {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Physics", "Maths", "Chemistry")

    val allChapters = remember {
        listOf(
            NoteChapter("Electrostatics & Gauss Law", "Physics", "45 Mins • 24 Pages PDF", "VIDEO + NOTES", CyanAccent),
            NoteChapter("Definite Integration Masterclass", "Maths", "55 Mins • 18 Pages PDF", "FORMULA SHEET", VioletAccent),
            NoteChapter("Chemical Kinetics One-Shot", "Chemistry", "40 Mins • 22 Pages PDF", "MIND MAP", EmeraldSuccess),
            NoteChapter("Optics & Wave Interference", "Physics", "50 Mins • 30 Pages PDF", "PYQ BANK", AmberStreak),
            NoteChapter("Matrices & Determinants", "Maths", "35 Mins • 15 Pages PDF", "SHORT NOTES", VioletAccent)
        )
    }

    val filteredList = allChapters.filter {
        (selectedCategory == "All" || it.subject == selectedCategory) &&
                it.title.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Text("Study Library", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("HD Video Lectures & Handwritten Notes", color = TextSecondary, fontSize = 13.sp)
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, SurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text("Chapter ya topic search karo...", color = TextSecondary, fontSize = 14.sp)
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                            cursorBrush = SolidColor(IndigoPrimary),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) IndigoPrimary else SurfaceCard,
                        border = BorderStroke(1.dp, if (isSelected) IndigoPrimary else SurfaceBorder),
                        modifier = Modifier.clickable { selectedCategory = category }
                    ) {
                        Text(
                            text = category,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        items(filteredList) { chapter ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, SurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(6.dp), color = chapter.color.copy(alpha = 0.16f)) {
                                Text(
                                    text = chapter.subject.uppercase(),
                                    color = chapter.color,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(6.dp), color = SurfaceElevated) {
                                Text(
                                    text = chapter.tag,
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(chapter.title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(chapter.duration, color = TextSecondary, fontSize = 12.sp)
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(IndigoPrimary.copy(alpha = 0.18f))
                            .border(1.dp, IndigoPrimary.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = IndigoPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveQuizScreen() {
    val questions = remember {
        listOf(
            QuizQuestion(
                "What is the SI unit of Electric Flux?",
                listOf("N·m²/C", "Joule/Coulomb", "Newton/Coulomb", "Farad/Meter"),
                0,
                "Electric Flux Φ = E · A, jiski SI unit (N/C)·m² = N·m²/C hoti hai."
            ),
            QuizQuestion(
                "Agar kisi body ki velocity double kar di jaye, toh uski Kinetic Energy kitni ho jayegi?",
                listOf("2 times", "4 times", "Half", "Same rahegi"),
                1,
                "KE = ½mv² hoti hai. Velocity 2x karne par KE = 2² = 4 times ho jati hai."
            ),
            QuizQuestion(
                "d/dx (sin x · cos x) ka derivative kya hoga?",
                listOf("sin 2x", "cos 2x", "-cos 2x", "2 sin x"),
                1,
                "sin x · cos x = ½ sin 2x, aur iska derivative ½ (2 cos 2x) = cos 2x hota hai."
            )
        )
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Daily Practice Quiz", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)

        if (isFinished) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, IndigoPrimary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = AmberStreak, modifier = Modifier.size(54.dp))
                    Text("Quiz Complete!", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = "Tumhara Score: $score / ${questions.size}",
                        color = EmeraldSuccess,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Rozana 15-minute quiz solve karne se exam accuracy 40% tak badh jati hai.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Button(
                        onClick = {
                            currentIndex = 0
                            selectedOption = -1
                            score = 0
                            isFinished = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Restart Quiz", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            val currentQ = questions[currentIndex]

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Question ${currentIndex + 1} of ${questions.size}", color = TextSecondary, fontSize = 13.sp)
                Text("Score: $score", color = IndigoPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(SurfaceBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((currentIndex + 1f) / questions.size)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(IndigoPrimary, VioletAccent)))
                )
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, SurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = currentQ.question,
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 25.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }

            currentQ.options.forEachIndexed { idx, optionText ->
                val isAnswered = selectedOption != -1
                val isCorrect = idx == currentQ.correctIndex
                val isUserChoice = idx == selectedOption

                val borderColor by animateColorAsState(
                    targetValue = when {
                        !isAnswered -> SurfaceBorder
                        isCorrect -> EmeraldSuccess
                        isUserChoice -> RoseError
                        else -> SurfaceBorder
                    },
                    label = "optBorder"
                )

                val bgColor by animateColorAsState(
                    targetValue = when {
                        !isAnswered -> SurfaceCard
                        isCorrect -> EmeraldSuccess.copy(alpha = 0.15f)
                        isUserChoice -> RoseError.copy(alpha = 0.15f)
                        else -> SurfaceCard
                    },
                    label = "optBg"
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                    border = BorderStroke(1.5.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isAnswered) {
                            selectedOption = idx
                            if (idx == currentQ.correctIndex) score++
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${'A' + idx}.  $optionText",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isAnswered && isCorrect) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                        }
                    }
                }
            }

            if (selectedOption != -1) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = IndigoPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, IndigoPrimary.copy(alpha = 0.35f))
                ) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(20.dp))
                        Text(currentQ.explanation, color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }

                Button(
                    onClick = {
                        if (currentIndex < questions.lastIndex) {
                            currentIndex++
                            selectedOption = -1
                        } else {
                            isFinished = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = if (currentIndex < questions.lastIndex) "Next Question" else "View Final Score",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun StudentProfileScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(IndigoPrimary, VioletAccent))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("KS", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text("Kunuu Scholar", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Surface(shape = CircleShape, color = IndigoPrimary.copy(alpha = 0.16f)) {
                    Text(
                        "TARGET 2026 • SCIENCE BATCH",
                        color = IndigoPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBox("42.5h", "Study Time", CyanAccent, Modifier.weight(1f))
                StatBox("86%", "Accuracy", EmeraldSuccess, Modifier.weight(1f))
                StatBox("#14", "Batch Rank", AmberStreak, Modifier.weight(1f))
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF1E1B4B), Color(0xFF312E81))))
                    .border(1.dp, IndigoPrimary.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kunuu Pro Pass", color = AmberStreak, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Text("Unlock 500+ Full Mock Tests & AI Doubt Solver", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Ad-free study experience with offline PDF downloads.", color = TextSecondary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun StatBox(value: String, label: String, color: Color, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, color = color, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, color = TextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
fun FloatingCapsuleNavBar(selectedIndex: Int, onSelect: (Int) -> Unit) {
    val navItems = listOf(
        Pair("Home", Icons.Default.Home),
        Pair("Notes", Icons.Default.Search),
        Pair("Quiz", Icons.Default.Star),
        Pair("Profile", Icons.Default.Person)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            color = SurfaceElevated,
            border = BorderStroke(1.dp, SurfaceBorder),
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEachIndexed { index, (label, icon) ->
                    val isSelected = selectedIndex == index
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) IndigoPrimary else Color.Transparent)
                            .clickable { onSelect(index) }
                            .padding(horizontal = 15.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (isSelected) Color.White else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        if (isSelected) {
                            Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
