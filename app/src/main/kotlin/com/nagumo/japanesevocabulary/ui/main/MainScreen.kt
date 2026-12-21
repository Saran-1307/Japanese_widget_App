
package com.nagumo.japanesevocabulary.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.nagumo.japanesevocabulary.VocabularyViewModel
import com.nagumo.japanesevocabulary.data.local.VocabularyEntity

private val Navy = Color(0xFF101A35)
private val CardNavy = Color(0xFF1C2948)
private val Pink = Color(0xFFFF91B8)
private val SoftWhite = Color(0xFFF5F5FA)
private val Muted = Color(0xFFABB5CC)
private val Green = Color(0xFF9AE6C0)

private fun mascotFor(word: VocabularyEntity): String {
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

@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf("Review") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Navy)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Review", "Library").forEach { tab ->
                FilterChip(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    label = { Text(tab) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Pink,
                        selectedLabelColor = Navy,
                        containerColor = CardNavy,
                        labelColor = SoftWhite
                    )
                )
            }
        }

        when (selectedTab) {
            "Library" -> VocabularyListScreen(
                modifier = Modifier.weight(1f)
            )

            else -> ReviewScreen(
                onItemClick = onItemClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ReviewScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: VocabularyViewModel = viewModel()

    val vocabulary by viewModel.vocabulary.collectAsState()
    val dueVocabulary by viewModel.dueVocabulary.collectAsState()
    val dailyStats by viewModel.dailyStats.collectAsState()

    val vocabularyQueue = remember {
        mutableStateListOf<Int>()
    }

    var initialized by remember { mutableStateOf(false) }
    var reviewCount by remember { mutableIntStateOf(0) }
    var knownCount by remember { mutableIntStateOf(0) }
    var sessionTotal by remember { mutableIntStateOf(0) }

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

    val currentWord = vocabulary.firstOrNull {
        it.id == vocabularyQueue.firstOrNull()
    }

    val progress = if (sessionTotal > 0) {
        (reviewCount.toFloat() / sessionTotal).coerceIn(0f, 1f)
    } else {
        0f
    }

    fun answerWord(known: Boolean) {
        val wordId = vocabularyQueue.firstOrNull() ?: return

        val answeredWord = vocabulary.firstOrNull {
            it.id == wordId
        } ?: return

        vocabularyQueue.removeAt(0)
        reviewCount++

        if (known) {
            knownCount++
            viewModel.markAsKnown(answeredWord)
        } else {
            viewModel.markAsAgain(answeredWord)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Navy)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "TODAY'S JAPANESE",
            color = Pink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // DAILY STATISTICS
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardNavy
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    "DAILY PROGRESS",
                    color = Pink,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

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

        Spacer(modifier = Modifier.height(14.dp))

        if (!initialized) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardNavy, RoundedCornerShape(28.dp))
                    .padding(30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Pink)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Loading vocabulary...",
                    color = SoftWhite,
                    fontSize = 18.sp
                )
            }
        } else if (currentWord != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardNavy, RoundedCornerShape(28.dp))
                    .padding(20.dp)
            ) {
                // SESSION PROGRESS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "SESSION PROGRESS",
                        color = Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "$reviewCount / $sessionTotal",
                        color = Pink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp),
                    color = Pink,
                    trackColor = Color(0xFF344466),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "${vocabularyQueue.size} words remaining",
                    color = Muted,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // VOCABULARY CARD
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .background(
                                Color(0xFF344466),
                                RoundedCornerShape(22.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mascotFor(currentWord),
                            fontSize = 42.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentWord.kanji,
                            color = SoftWhite,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = currentWord.hiragana,
                            color = Pink,
                            fontSize = 22.sp
                        )

                        Text(
                            text = currentWord.romaji,
                            color = Muted,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = currentWord.category.uppercase(),
                    color = Muted,
                    fontSize = 12.sp,
                    letterSpacing = 1.5.sp
                )

                Text(
                    text = currentWord.meaning,
                    color = SoftWhite,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(22.dp))

                HorizontalDivider(color = Color(0xFF3A4661))

                Spacer(modifier = Modifier.height(16.dp))

                // SESSION METRICS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TOTAL", color = Muted, fontSize = 10.sp)
                        Text(
                            "${vocabulary.size}",
                            color = SoftWhite,
                            fontSize = 22.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SESSION", color = Muted, fontSize = 10.sp)
                        Text(
                            "$reviewCount",
                            color = SoftWhite,
                            fontSize = 22.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("KNOWN", color = Muted, fontSize = 10.sp)
                        Text(
                            "$knownCount",
                            color = Green,
                            fontSize = 22.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("DUE", color = Muted, fontSize = 10.sp)
                        Text(
                            "${dueVocabulary.size}",
                            color = Pink,
                            fontSize = 22.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ANSWER BUTTONS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { answerWord(false) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Pink,
                            contentColor = Navy
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Again", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { answerWord(true) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green,
                            contentColor = Navy
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Known", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // SESSION COMPLETED
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardNavy, RoundedCornerShape(28.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎉", fontSize = 52.sp)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Session completed!",
                    color = SoftWhite,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "You reviewed $reviewCount words and marked $knownCount as known.",
                    color = Muted,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp),
                    color = Green,
                    trackColor = Color(0xFF344466),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Your next reviews will appear when they are due.",
                    color = Muted,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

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
                    )
                ) {
                    Text("Refresh Due Words")
                }

                Spacer(modifier = Modifier.height(18.dp))

                HorizontalDivider(color = Color(0xFF3A4661))

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    "TODAY'S SUMMARY",
                    color = Pink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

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

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Total vocabulary: ${vocabulary.size}",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }
    }
}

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
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = value,
            color = color,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
