
package com.nagumo.japanesevocabulary.ui.main

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.nagumo.japanesevocabulary.notification.VocabularyNotificationService
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

import kotlinx.coroutines.launch
import com.nagumo.japanesevocabulary.ui.theme.AppPalette
import com.nagumo.japanesevocabulary.ui.theme.AppThemeOption
import com.nagumo.japanesevocabulary.ui.theme.colors
import com.nagumo.japanesevocabulary.ui.theme.appThemeFlow
import com.nagumo.japanesevocabulary.ui.theme.saveAppTheme
import com.nagumo.japanesevocabulary.ui.theme.JapaneseVocabularyWidgetTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.nagumo.japanesevocabulary.ReviewRating
import com.nagumo.japanesevocabulary.VocabularyViewModel
import com.nagumo.japanesevocabulary.data.local.VocabularyEntity

private val Navy get() = AppPalette.current.background
private val CardNavy get() = AppPalette.current.card
private val Pink get() = AppPalette.current.accent
private val SoftWhite get() = AppPalette.current.text
private val Muted get() = AppPalette.current.muted
private val Green get() = AppPalette.current.success
private val HardColor get() = AppPalette.current.warning
private val EasyColor get() = AppPalette.current.secondaryAccent

private fun mascotFor(word: VocabularyEntity): String {
    if (word.imageIcon.isNotBlank()) return word.imageIcon

    return when (word.kanji) {
        "海" -> "🌊"
        "山" -> "⛰️"
        "水" -> "💧"
        "花" -> "🌸"
        "空" -> "☁️"
        "雨" -> "🌧️"
        "猫" -> "🐱"
        "犬" -> "🐶"
        "本" -> "📖"
        "学校" -> "🏫"
        "友達" -> "👥"
        "経験" -> "💡"
        "必要" -> "📌"
        "準備" -> "📝"
        "安心" -> "😌"
        "説明" -> "💬"
        "先生" -> "👨‍🏫"
        "時間" -> "⏰"
        "今日" -> "📅"
        "食べ物" -> "🍱"
        "電車" -> "🚆"
        "特別" -> "⭐"
        "最近" -> "🕒"
        "連絡" -> "📩"
        "途中" -> "🚶"
        "残念" -> "😔"
        else -> "🌸"
    }
}

// ----------------------------------------------------
// MAIN SCREEN AND NAVIGATION
// ----------------------------------------------------

@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedTheme by context.appThemeFlow.collectAsState(initial = AppThemeOption.MIDNIGHT_PURPLE)
    LaunchedEffect(selectedTheme) { AppPalette.apply(selectedTheme) }

    JapaneseVocabularyWidgetTheme(appTheme = selectedTheme) {
        MainScreenContent(onItemClick = onItemClick, modifier = modifier, selectedTheme = selectedTheme) { option ->
            AppPalette.apply(option)
        }
    }
}

@Composable
private fun MainScreenContent(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier,
    selectedTheme: AppThemeOption,
    previewTheme: (AppThemeOption) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val vocabularyViewModel: VocabularyViewModel = viewModel()

    var selectedSection by remember { mutableStateOf("Home") }
    var selectedStudyTab by remember { mutableStateOf("Review") }

    var selectedPracticeWordId by remember {
        mutableStateOf<Int?>(null)
    }

    BackHandler(enabled = selectedSection == "Settings") {
        selectedSection = "Home"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Navy)
    ) {
        // App header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "JLPT PREP",
                color = SoftWhite,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
        }

        // Main content
        when (selectedSection) {
            "Home" -> {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Study section tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Review", "Priority", "Quiz", "Games")
                            .forEach { tab ->
                                FilterChip(
                                    modifier = Modifier.weight(1f),
                                    selected = selectedStudyTab == tab,
                                    onClick = { selectedStudyTab = tab },
                                    label = {
                                        Text(
                                            text = tab,
                                            maxLines = 1,
                                            fontSize = 10.sp
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Pink,
                                        selectedLabelColor = Navy,
                                        containerColor = CardNavy,
                                        labelColor = SoftWhite
                                    )
                                )
                            }
                    }

                    when (selectedStudyTab) {
                        "Priority" -> PriorityTrainingScreen(
                            onPracticeWord = { wordId ->
                                selectedPracticeWordId = wordId
                                selectedStudyTab = "Review"
                            },
                            modifier = Modifier.weight(1f)
                        )

                        "Quiz" -> QuizScreen(
                            modifier = Modifier.weight(1f)
                        )

                        "Games" -> MatchingGameScreen(
                            modifier = Modifier.weight(1f)
                        )

                        else -> ReviewScreen(
                            onItemClick = onItemClick,
                            practiceWordId = selectedPracticeWordId,
                            onPracticeWordConsumed = {
                                selectedPracticeWordId = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            "Library" -> VocabularyListScreen(
                modifier = Modifier.weight(1f)
            )

            "Statistics" -> StatisticsScreen(
                modifier = Modifier.weight(1f)
            )

            "Settings" -> ThemeSettingsScreen(
                selectedTheme = selectedTheme,
                onThemeSelected = { option ->
                    previewTheme(option)
                    scope.launch {
                        context.saveAppTheme(option)
                    }
                },
                vocabularyViewModel = vocabularyViewModel,
                modifier = Modifier.weight(1f)
            )
        }

        // Instagram-style bottom navigation
        NavigationBar(
            containerColor = CardNavy,
            contentColor = SoftWhite
        ) {
            val navigationItems = listOf(
                Triple("Home", "⌂", "Home"),
                Triple("Library", "▤", "Library"),
                Triple("Statistics", "▥", "Stats"),
                Triple("Settings", "⚙", "Settings")
            )

            navigationItems.forEach { item ->
                NavigationBarItem(
                    selected = selectedSection == item.first,
                    onClick = {
                        selectedSection = item.first
                    },
                    icon = {
                        Text(
                            text = item.second,
                            fontSize = 23.sp
                        )
                    },
                    label = {
                        Text(
                            text = item.third,
                            fontSize = 10.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Pink,
                        selectedTextColor = Pink,
                        indicatorColor = Navy,
                        unselectedIconColor = Muted,
                        unselectedTextColor = Muted
                    )
                )
            }
        }
    }
}

// ----------------------------------------------------
// REVIEW SCREEN
// ----------------------------------------------------

@Composable
private fun ReviewScreen(
    onItemClick: (NavKey) -> Unit,
    practiceWordId: Int?,
    onPracticeWordConsumed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: VocabularyViewModel = viewModel()

    val vocabulary by viewModel.vocabulary.collectAsState()
    val dueVocabulary by viewModel.dueVocabulary.collectAsState()
    val dailyStats by viewModel.dailyStats.collectAsState()


    val vocabularyQueue = remember {
        mutableStateListOf<Int>()
    }

    var initialized by remember {
        mutableStateOf(false)
    }

    var reviewCount by remember {
        mutableIntStateOf(0)
    }

    var knownCount by remember {
        mutableIntStateOf(0)
    }

    var answerRevealed by remember {
        mutableStateOf(false)
    }

    var sessionTotal by remember {
        mutableIntStateOf(0)
    }

    // Initialize the normal due-word review queue.
    LaunchedEffect(vocabulary) {
        if (!initialized && vocabulary.isNotEmpty()) {
            val now = System.currentTimeMillis()

            val dueIds = vocabulary
                .filter { it.nextReviewTime <= now }
                .map { it.id }

            vocabularyQueue.clear()
            vocabularyQueue.addAll(dueIds)

            sessionTotal = dueIds.size
            initialized = true
        }
    }

    // Load a selected word from Priority Training.
    LaunchedEffect(
        practiceWordId,
        vocabulary,
        initialized
    ) {
        if (initialized && practiceWordId != null) {
            val selectedWord = vocabulary.firstOrNull {
                it.id == practiceWordId
            }

            if (selectedWord != null) {
                vocabularyQueue.clear()
                vocabularyQueue.add(selectedWord.id)

                sessionTotal = 1
                reviewCount = 0
                knownCount = 0
            }

            onPracticeWordConsumed()
        }
    }

    val currentWord = vocabulary.firstOrNull {
        it.id == vocabularyQueue.firstOrNull()
    }

    // Hide the answer whenever the displayed word changes.
    LaunchedEffect(currentWord?.id) {
        answerRevealed = false
    }

    val progress = if (sessionTotal > 0) {
        (reviewCount.toFloat() / sessionTotal)
            .coerceIn(0f, 1f)
    } else {
        0f
    }

    fun answerWord(rating: ReviewRating) {
        val wordId = vocabularyQueue.firstOrNull() ?: return

        val answeredWord = vocabulary.firstOrNull {
            it.id == wordId
        } ?: return

        vocabularyQueue.removeAt(0)
        reviewCount++

        if (rating != ReviewRating.AGAIN) {
            knownCount++
        }

        viewModel.reviewWord(answeredWord, rating)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Navy)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 24.dp, bottom = 40.dp)
    ) {

        // --------------------------------------------
        // FLASHCARD FIRST
        // --------------------------------------------

        Text(
            text = "TODAY'S JAPANESE",
            color = Pink,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (!initialized) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        CardNavy,
                        RoundedCornerShape(28.dp)
                    )
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Pink)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Loading vocabulary...",
                    color = SoftWhite,
                    fontSize = 18.sp
                )
            }

        } else if (currentWord != null) {

            // Main flashcard.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        CardNavy,
                        RoundedCornerShape(28.dp)
                    )
                    .padding(
                        horizontal = 22.dp,
                        vertical = 26.dp
                    )
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SESSION PROGRESS",
                        color = Muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "$reviewCount / $sessionTotal",
                        color = Pink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Pink,
                    trackColor = AppPalette.current.track,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "${vocabularyQueue.size} words remaining",
                    color = Muted,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(30.dp))

                // Japanese word and mascot.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .background(
                                AppPalette.current.track,
                                RoundedCornerShape(24.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mascotFor(currentWord),
                            fontSize = 48.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = currentWord.kanji,
                            color = SoftWhite,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = currentWord.hiragana,
                            color = Pink,
                            fontSize = 23.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = currentWord.romaji,
                            color = Muted,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                if (!answerRevealed) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Think of the meaning...",
                            color = Muted,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = { answerRevealed = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Pink,
                                contentColor = Navy
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "Show Answer",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = currentWord.meaning,
                            color = SoftWhite,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = "How well did you remember?",
                            color = Muted,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                HorizontalDivider(
                    color = AppPalette.current.track
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Vocabulary statistics.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TOTAL", color = Muted, fontSize = 11.sp)
                        Text(
                            "${vocabulary.size}",
                            color = SoftWhite,
                            fontSize = 23.sp
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("SESSION", color = Muted, fontSize = 11.sp)
                        Text(
                            "$reviewCount",
                            color = SoftWhite,
                            fontSize = 23.sp
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("KNOWN", color = Muted, fontSize = 11.sp)
                        Text(
                            "$knownCount",
                            color = Green,
                            fontSize = 23.sp
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("DUE", color = Muted, fontSize = 11.sp)
                        Text(
                            "${dueVocabulary.size}",
                            color = Pink,
                            fontSize = 23.sp
                        )
                    }
                }

                if (answerRevealed) {
                    Spacer(modifier = Modifier.height(28.dp))

                    // Again and Hard.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SrsButton(
                            label = "Again",
                            interval = viewModel.getIntervalPreview(
                                currentWord,
                                ReviewRating.AGAIN
                            ),
                            color = Pink,
                            modifier = Modifier.weight(1f)
                        ) {
                            answerWord(ReviewRating.AGAIN)
                        }

                        SrsButton(
                            label = "Hard",
                            interval = viewModel.getIntervalPreview(
                                currentWord,
                                ReviewRating.HARD
                            ),
                            color = HardColor,
                            modifier = Modifier.weight(1f)
                        ) {
                            answerWord(ReviewRating.HARD)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Good and Easy.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SrsButton(
                            label = "Good",
                            interval = viewModel.getIntervalPreview(
                                currentWord,
                                ReviewRating.GOOD
                            ),
                            color = Green,
                            modifier = Modifier.weight(1f)
                        ) {
                            answerWord(ReviewRating.GOOD)
                        }

                        SrsButton(
                            label = "Easy",
                            interval = viewModel.getIntervalPreview(
                                currentWord,
                                ReviewRating.EASY
                            ),
                            color = EasyColor,
                            modifier = Modifier.weight(1f)
                        ) {
                            answerWord(ReviewRating.EASY)
                        }
                    }
                }

            }

        } else {

            // ----------------------------------------
            // SESSION COMPLETED
            // ----------------------------------------

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        CardNavy,
                        RoundedCornerShape(28.dp)
                    )
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎉", fontSize = 52.sp)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Session completed!",
                    color = SoftWhite,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "You reviewed $reviewCount words and marked $knownCount as known.",
                    color = Muted,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                LinearProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Green,
                    trackColor = AppPalette.current.track,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Your next reviews will appear when they are due.",
                    color = Muted,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = {
                        val now = System.currentTimeMillis()

                        val dueIds = vocabulary
                            .filter { it.nextReviewTime <= now }
                            .map { it.id }

                        vocabularyQueue.clear()
                        vocabularyQueue.addAll(dueIds)

                        sessionTotal = dueIds.size
                        reviewCount = 0
                        knownCount = 0
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Pink,
                        contentColor = Navy
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Refresh Due Words",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // --------------------------------------------
        // DAILY PROGRESS AT THE BOTTOM
        // --------------------------------------------

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardNavy
            )
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 24.dp
                )
            ) {
                Text(
                    text = "DAILY PROGRESS",
                    color = Pink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DailyStat(
                        label = "REVIEWS",
                        value = "${dailyStats?.reviews ?: 0}",
                        color = SoftWhite
                    )

                    DailyStat(
                        label = "KNOWN",
                        value = "${dailyStats?.known ?: 0}",
                        color = Green
                    )

                    DailyStat(
                        label = "AGAIN",
                        value = "${dailyStats?.again ?: 0}",
                        color = Pink
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}


// ----------------------------------------------------
// JLPT LEVEL-BASED MULTIPLE-CHOICE QUIZ
// ----------------------------------------------------

private data class QuizQuestion(
    val word: VocabularyEntity,
    val options: List<String>
)

private fun buildQuizQuestions(
    vocabulary: List<VocabularyEntity>,
    selectedLevel: String,
    requestedCount: Int
): List<QuizQuestion> {
    val levelWords = vocabulary
        .filter { word ->
            word.kanji.isNotBlank() &&
                word.meaning.isNotBlank() &&
                (selectedLevel == "All" || word.jlptLevel.equals(selectedLevel, ignoreCase = true))
        }
        .distinctBy { it.meaning.trim().lowercase() }
        .shuffled()

    if (levelWords.size < 4) return emptyList()

    return levelWords.take(requestedCount).map { word ->
        val distractors = levelWords
            .filter { it.id != word.id }
            .shuffled()
            .take(3)
            .map { it.meaning }

        QuizQuestion(
            word = word,
            options = (distractors + word.meaning).shuffled()
        )
    }
}

// ----------------------------------------------------
// VOCABULARY MATCHING GAME
// ----------------------------------------------------

@Composable
private fun MatchingGameScreen(
    modifier: Modifier = Modifier
) {
    val viewModel: VocabularyViewModel = viewModel()
    val vocabulary by viewModel.vocabulary.collectAsState()

    var selectedLevel by remember { mutableStateOf("N5") }
    var gameSeed by remember { mutableIntStateOf(0) }
    var selectedJapaneseId by remember { mutableStateOf<Int?>(null) }
    var selectedMeaningId by remember { mutableStateOf<Int?>(null) }
    var matchedIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var wrongAttempts by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Choose a Japanese word and its English meaning.") }
    var startedAt by remember { mutableLongStateOf(0L) }
    var completedAt by remember { mutableLongStateOf(0L) }

    val gameWords = remember(vocabulary, selectedLevel, gameSeed) {
        vocabulary
            .filter {
                it.jlptLevel.equals(selectedLevel, ignoreCase = true) &&
                    it.kanji.isNotBlank() &&
                    it.meaning.isNotBlank()
            }
            .distinctBy { it.meaning.trim().lowercase() }
            .shuffled()
            .take(5)
    }

    val meaningWords = remember(gameWords, gameSeed) {
        gameWords.shuffled()
    }

    LaunchedEffect(gameWords) {
        selectedJapaneseId = null
        selectedMeaningId = null
        matchedIds = emptySet()
        wrongAttempts = 0
        feedback = "Choose a Japanese word and its English meaning."
        startedAt = 0L
        completedAt = 0L
    }

    fun tryMatch(japaneseId: Int, meaningId: Int) {
        if (japaneseId == meaningId) {
            val updated = matchedIds + japaneseId
            matchedIds = updated
            feedback = "Correct match!"
            if (updated.size == gameWords.size) {
                completedAt = System.currentTimeMillis()
                feedback = "Excellent! All pairs matched."
            }
        } else {
            wrongAttempts++
            feedback = "Not a match. Try again!"
        }
        selectedJapaneseId = null
        selectedMeaningId = null
    }

    val gameStarted = startedAt > 0L
    val gameFinished = gameWords.isNotEmpty() && matchedIds.size == gameWords.size
    val elapsedSeconds = if (gameFinished && completedAt > startedAt) {
        (completedAt - startedAt) / 1000L
    } else {
        0L
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Navy)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 22.dp)
    ) {
        Text(
            text = "VOCABULARY MATCH",
            color = Pink,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Match each Japanese word with its English meaning.",
            color = Muted,
            fontSize = 15.sp
        )
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "JLPT LEVEL",
            color = SoftWhite,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            listOf("N5", "N4", "N3", "N2", "N1").forEach { level ->
                FilterChip(
                    modifier = Modifier.weight(1f),
                    selected = selectedLevel == level,
                    onClick = { selectedLevel = level },
                    label = { Text(level, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Pink,
                        selectedLabelColor = Navy,
                        containerColor = CardNavy,
                        labelColor = SoftWhite
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (gameWords.size < 5) {
            QuizInfoCard(
                message = "You need at least five different $selectedLevel vocabulary meanings to play this game. Add more words at this level first."
            )
        } else if (gameFinished) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardNavy)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🏆", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "All pairs matched!",
                        color = SoftWhite,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Time: ${elapsedSeconds / 60}m ${elapsedSeconds % 60}s",
                        color = Pink,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Incorrect attempts: $wrongAttempts",
                        color = Muted,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { gameSeed++ },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Pink,
                            contentColor = Navy
                        )
                    ) {
                        Text("Play Again", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "MATCHED ${matchedIds.size} / ${gameWords.size}",
                    color = Green,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "WRONG: $wrongAttempts",
                    color = Pink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { matchedIds.size.toFloat() / gameWords.size.toFloat() },
                modifier = Modifier.fillMaxWidth().height(7.dp),
                color = Green,
                trackColor = AppPalette.current.track,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "JAPANESE",
                        color = Pink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    gameWords.forEach { word ->
                        val isMatched = word.id in matchedIds
                        val isSelected = selectedJapaneseId == word.id
                        Button(
                            onClick = {
                                if (!isMatched) {
                                    if (!gameStarted) startedAt = System.currentTimeMillis()
                                    selectedJapaneseId = word.id
                                    val meaningId = selectedMeaningId
                                    if (meaningId != null) tryMatch(word.id, meaningId)
                                    else feedback = "Now choose the matching English meaning."
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                            enabled = !isMatched,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    isMatched -> Green
                                    isSelected -> Pink
                                    else -> AppPalette.current.track
                                },
                                contentColor = when {
                                    isMatched || isSelected -> Navy
                                    else -> SoftWhite
                                },
                                disabledContainerColor = Green,
                                disabledContentColor = Navy
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = if (isMatched) "✓ ${word.kanji}" else word.kanji,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "MEANING",
                        color = Pink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    meaningWords.forEach { word ->
                        val isMatched = word.id in matchedIds
                        val isSelected = selectedMeaningId == word.id
                        Button(
                            onClick = {
                                if (!isMatched) {
                                    if (!gameStarted) startedAt = System.currentTimeMillis()
                                    selectedMeaningId = word.id
                                    val japaneseId = selectedJapaneseId
                                    if (japaneseId != null) tryMatch(japaneseId, word.id)
                                    else feedback = "Now choose the Japanese word that matches."
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                            enabled = !isMatched,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    isMatched -> Green
                                    isSelected -> Pink
                                    else -> AppPalette.current.track
                                },
                                contentColor = when {
                                    isMatched || isSelected -> Navy
                                    else -> SoftWhite
                                },
                                disabledContainerColor = Green,
                                disabledContentColor = Navy
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = if (isMatched) "✓ ${word.meaning}" else word.meaning,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = feedback,
                color = if (feedback.startsWith("Correct") || feedback.startsWith("Excellent")) Green else Muted,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = { gameSeed++ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftWhite)
            ) {
                Text("Restart Game")
            }
        }
    }
}

@Composable
private fun QuizScreen(
    modifier: Modifier = Modifier
) {
    val viewModel: VocabularyViewModel = viewModel()
    val vocabulary by viewModel.vocabulary.collectAsState()

    var selectedLevel by remember { mutableStateOf("N5") }
    var selectedCount by remember { mutableIntStateOf(10) }
    var quizSeed by remember { mutableIntStateOf(0) }

    val questions = remember(vocabulary, selectedLevel, selectedCount, quizSeed) {
        buildQuizQuestions(vocabulary, selectedLevel, selectedCount)
    }

    var questionIndex by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var showIncorrectReview by remember { mutableStateOf(false) }
    val incorrectQuestions = remember { mutableStateListOf<QuizQuestion>() }

    LaunchedEffect(questions) {
        questionIndex = 0
        selectedAnswer = null
        score = 0
        showIncorrectReview = false
        incorrectQuestions.clear()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Navy)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp)
    ) {
        Text(
            text = "JLPT LEVEL QUIZ",
            color = Pink,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Choose your level and session length",
            color = Muted,
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(20.dp))

        Text("JLPT LEVEL", color = SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("N5", "N4", "N3", "N2", "N1").forEach { level ->
                FilterChip(
                    modifier = Modifier.weight(1f),
                    selected = selectedLevel == level,
                    onClick = { selectedLevel = level },
                    label = { Text(level, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Pink,
                        selectedLabelColor = Navy,
                        containerColor = CardNavy,
                        labelColor = SoftWhite
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("QUESTIONS", color = SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(10, 20, 30).forEach { count ->
                FilterChip(
                    modifier = Modifier.weight(1f),
                    selected = selectedCount == count,
                    onClick = { selectedCount = count },
                    label = { Text("$count", fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Pink,
                        selectedLabelColor = Navy,
                        containerColor = CardNavy,
                        labelColor = SoftWhite
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        val eligibleCount = vocabulary.count {
            it.kanji.isNotBlank() && it.meaning.isNotBlank() &&
                it.jlptLevel.equals(selectedLevel, ignoreCase = true)
        }

        Text(
            text = "$selectedLevel vocabulary available: $eligibleCount",
            color = Muted,
            fontSize = 13.sp
        )
        if (eligibleCount in 1..3) {
            Spacer(modifier = Modifier.height(8.dp))
            QuizInfoCard(message = "At least four different meanings at $selectedLevel are needed to create multiple-choice questions.")
        }

        Spacer(modifier = Modifier.height(22.dp))

        when {
            vocabulary.isEmpty() -> {
                QuizInfoCard(message = "Loading your vocabulary...")
            }

            questions.isEmpty() -> {
                QuizInfoCard(
                    message = "There are not enough different $selectedLevel meanings for a quiz yet. Add at least four vocabulary words at this level."
                )
            }

            questionIndex < questions.size -> {
                val question = questions[questionIndex]
                val isAnswered = selectedAnswer != null
                val isCorrect = selectedAnswer == question.word.meaning

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CardNavy)
                ) {
                    Column(modifier = Modifier.padding(22.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${question.word.jlptLevel} • QUESTION ${questionIndex + 1} / ${questions.size}",
                                color = Muted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("SCORE: $score", color = Green, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { (questionIndex + if (isAnswered) 1f else 0f) / questions.size.toFloat() },
                            modifier = Modifier.fillMaxWidth().height(7.dp),
                            color = Pink,
                            trackColor = AppPalette.current.track,
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                        )

                        Spacer(modifier = Modifier.height(30.dp))
                        Text(question.word.kanji, color = SoftWhite, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(question.word.hiragana, color = Pink, fontSize = 23.sp)
                        Text(question.word.romaji, color = Muted, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("What does this word mean?", color = SoftWhite, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(20.dp))

                        question.options.forEachIndexed { index, option ->
                            val optionIsCorrect = option == question.word.meaning
                            val optionIsSelected = selectedAnswer == option
                            val optionColor = when {
                                isAnswered && optionIsCorrect -> Green
                                isAnswered && optionIsSelected && !optionIsCorrect -> Pink
                                else -> AppPalette.current.track
                            }

                            Button(
                                onClick = {
                                    if (!isAnswered) {
                                        selectedAnswer = option
                                        if (optionIsCorrect) score++ else incorrectQuestions.add(question)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).heightIn(min = 54.dp),
                                shape = RoundedCornerShape(15.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = optionColor,
                                    contentColor = if (isAnswered && (optionIsCorrect || optionIsSelected)) Navy else SoftWhite
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "${index + 1}. $option",
                                    fontSize = 15.sp,
                                    fontWeight = if (optionIsSelected || (isAnswered && optionIsCorrect)) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }

                        if (isAnswered) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isCorrect) "Correct! Great job." else "Not quite. Correct answer: ${question.word.meaning}",
                                color = if (isCorrect) Green else Pink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    questionIndex++
                                    selectedAnswer = null
                                },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(15.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Pink, contentColor = Navy)
                            ) {
                                Text(
                                    text = if (questionIndex == questions.lastIndex) "See Results" else "Next Question",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CardNavy)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎉", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("$selectedLevel quiz completed!", color = SoftWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("$score / ${questions.size}", color = Pink, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                        Text("${(score * 100) / questions.size}% accuracy", color = Muted, fontSize = 15.sp)
                        Text("${questions.size} questions • $selectedLevel", color = Muted, fontSize = 13.sp)

                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = {
                                quizSeed++
                                questionIndex = 0
                                selectedAnswer = null
                                score = 0
                                showIncorrectReview = false
                                incorrectQuestions.clear()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Pink, contentColor = Navy)
                        ) {
                            Text("Try Another Quiz", fontWeight = FontWeight.Bold)
                        }

                        if (incorrectQuestions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { showIncorrectReview = !showIncorrectReview },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftWhite)
                            ) {
                                Text(if (showIncorrectReview) "Hide Incorrect Answers" else "Review Incorrect Answers (${incorrectQuestions.size})")
                            }
                        }
                    }
                }

                if (showIncorrectReview && incorrectQuestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Text("WORDS TO REVIEW", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    incorrectQuestions.forEach { incorrect ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = CardNavy)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(incorrect.word.kanji, color = SoftWhite, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                                Text(incorrect.word.hiragana, color = Pink, fontSize = 17.sp)
                                Text(incorrect.word.meaning, color = Green, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text(incorrect.word.jlptLevel, color = Muted, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizInfoCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardNavy)
    ) {
        Text(
            text = message,
            color = Muted,
            fontSize = 15.sp,
            modifier = Modifier.padding(24.dp)
        )
    }
}

// ----------------------------------------------------
// PRIORITY TRAINING SCREEN
// ----------------------------------------------------

@Composable
private fun PriorityTrainingScreen(
    onPracticeWord: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: VocabularyViewModel = viewModel()

    val priorityVocabulary by
        viewModel.priorityVocabulary.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Navy)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp)
    ) {
        Text(
            text = "PRIORITY TRAINING",
            color = Pink,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Focus on words that challenge you",
            color = Muted,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (priorityVocabulary.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CardNavy
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text(
                    text = "Complete some reviews to receive personalized practice recommendations.",
                    color = Muted,
                    modifier = Modifier.padding(24.dp),
                    fontSize = 15.sp
                )
            }
        } else {
            priorityVocabulary.forEach { word ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CardNavy
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = word.kanji,
                                color = SoftWhite,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = word.hiragana,
                                color = Pink,
                                fontSize = 19.sp
                            )

                            Text(
                                text = word.meaning,
                                color = Muted,
                                fontSize = 15.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "${word.jlptLevel} • ${word.reviewCount} reviews",
                                color = Muted,
                                fontSize = 12.sp
                            )

                            Text(
                                text = "${word.lapses} lapses",
                                color = HardColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                onPracticeWord(word.id)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Pink,
                                contentColor = Navy
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Practice",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SRS BUTTON
// ----------------------------------------------------

@Composable
private fun SrsButton(
    label: String,
    interval: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(68.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Navy
        ),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(6.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 1
            )

            Text(
                text = interval,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

// ----------------------------------------------------
// DAILY STAT
// ----------------------------------------------------

@Composable
private fun DailyStat(
    label: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = Muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = value,
            color = color,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


@Composable
private fun ThemeSettingsScreen(
    selectedTheme: AppThemeOption,
    onThemeSelected: (AppThemeOption) -> Unit,
    vocabularyViewModel: VocabularyViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
            .background(Navy)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        Text("APPEARANCE", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Text("Choose your theme", color = SoftWhite, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Your choice is saved automatically and used the next time you open the app.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))

        AppThemeOption.entries.forEach { option ->
            val colors = option.colors()
            val selected = option == selectedTheme
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.card),
                onClick = { onThemeSelected(option) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(colors.background, colors.card, colors.accent, colors.secondaryAccent).forEach { swatch ->
                            Box(Modifier.size(24.dp).background(swatch, RoundedCornerShape(8.dp)))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(option.title, color = colors.text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(option.subtitle, color = colors.muted, fontSize = 12.sp)
                    }
                    if (selected) {
                        Text("✓", color = colors.accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        VocabularyNotificationSettings()

        Spacer(Modifier.height(24.dp))

        VocabularyDataSettingsScreen(
            viewModel = vocabularyViewModel
        )
    }
}

@Composable
private fun VocabularyNotificationSettings() {

    val context = LocalContext.current

    fun startSession() {
        VocabularyNotificationService.start(context)
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                startSession()
            }
        }

    fun requestPermissionAndStart() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            val permissionGranted =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

            if (permissionGranted) {
                startSession()
            } else {
                notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }

        } else {
            startSession()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardNavy
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {

            Text(
                text = "VOCABULARY NOTIFICATION",
                color = Pink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Lock Screen Learning",
                color = SoftWhite,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Keep Japanese vocabulary visible in an ongoing notification while you study.",
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Words rotate approximately every 60 seconds. Android may delay background updates.",
                color = Muted,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    requestPermissionAndStart()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Pink,
                    contentColor = Navy
                )
            ) {
                Text(
                    text = "▶  Start Study Session",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    VocabularyNotificationService.stop(context)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = SoftWhite
                )
            ) {
                Text(
                    text = "■  Stop Study Session",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
