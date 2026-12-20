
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
    val viewModel: VocabularyViewModel = viewModel()

    val vocabulary by viewModel.vocabulary.collectAsState()
    val dueVocabulary by viewModel.dueVocabulary.collectAsState()

    val vocabularyQueue = remember {
        mutableStateListOf<Int>()
    }

    var initialized by remember { mutableStateOf(false) }
    var reviewCount by remember { mutableIntStateOf(0) }
    var knownCount by remember { mutableIntStateOf(0) }

    // Load words whose review time has arrived.
    LaunchedEffect(vocabulary) {
        if (!initialized && vocabulary.isNotEmpty()) {
            val now = System.currentTimeMillis()

            val dueIds = vocabulary
                .filter { it.nextReviewTime <= now }
                .map { it.id }

            vocabularyQueue.clear()
            vocabularyQueue.addAll(dueIds)

            initialized = true
        }
    }

    val currentWord = vocabulary.firstOrNull {
        it.id == vocabularyQueue.firstOrNull()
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

        Spacer(modifier = Modifier.height(18.dp))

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
                    .padding(22.dp)
            ) {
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

                Spacer(modifier = Modifier.height(24.dp))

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

                Spacer(modifier = Modifier.height(24.dp))

                HorizontalDivider(color = Color(0xFF3A4661))

                Spacer(modifier = Modifier.height(18.dp))

                // Vocabulary statistics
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
                            color = Color(0xFF9AE6C0),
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

                Spacer(modifier = Modifier.height(22.dp))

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
                            containerColor = Color(0xFF9AE6C0),
                            contentColor = Navy
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Known", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardNavy, RoundedCornerShape(28.dp))
                    .padding(30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎉", fontSize = 52.sp)

                Spacer(modifier = Modifier.height(16.dp))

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

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    "Your next reviews will appear when they are due.",
                    color = Muted,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val now = System.currentTimeMillis()
                        val dueIds = dueVocabulary
                            .filter { it.nextReviewTime <= now }
                            .map { it.id }

                        vocabularyQueue.clear()
                        vocabularyQueue.addAll(dueIds)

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

                Spacer(modifier = Modifier.height(20.dp))

                HorizontalDivider(color = Color(0xFF3A4661))

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "DEBUG INFORMATION",
                    color = Pink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Total words: ${vocabulary.size}",
                    color = SoftWhite,
                    fontSize = 14.sp
                )

                Text(
                    "Due words: ${dueVocabulary.size}",
                    color = SoftWhite,
                    fontSize = 14.sp
                )

                Text(
                    "Queue words: ${vocabularyQueue.size}",
                    color = SoftWhite,
                    fontSize = 14.sp
                )
            }
        }
    }
}
