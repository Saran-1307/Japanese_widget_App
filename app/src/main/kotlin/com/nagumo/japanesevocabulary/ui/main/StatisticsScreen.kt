
package com.nagumo.japanesevocabulary.ui.main

import com.nagumo.japanesevocabulary.ui.theme.AppPalette

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.nagumo.japanesevocabulary.VocabularyViewModel
import com.nagumo.japanesevocabulary.data.local.DailyReviewStats
import com.nagumo.japanesevocabulary.data.local.VocabularyEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val StatsNavy get() = AppPalette.current.background
private val StatsCard get() = AppPalette.current.card
private val StatsPink get() = AppPalette.current.accent
private val StatsWhite get() = AppPalette.current.text
private val StatsMuted get() = AppPalette.current.muted
private val StatsGreen get() = AppPalette.current.success
private val StatsOrange get() = AppPalette.current.warning

@Composable
fun StatisticsScreen(
    modifier: Modifier = Modifier,
    viewModel: VocabularyViewModel = viewModel()
) {
    val dailyStats by viewModel.dailyStats.collectAsState()
    val history by viewModel.reviewHistory.collectAsState()
    val streak by viewModel.currentStreak.collectAsState()
    val vocabulary by viewModel.vocabulary.collectAsState()

    val reviews = dailyStats?.reviews ?: 0
    val known = dailyStats?.known ?: 0
    val again = dailyStats?.again ?: 0

    val accuracy = if (reviews > 0) {
        (known * 100f / reviews).toInt()
    } else {
        0
    }

    val levels = listOf("N5", "N4", "N3", "N2", "N1")

    val lastSevenDays = remember(history) {
        val today = LocalDate.now()
        val historyByDate = history.associateBy { it.date }

        (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            historyByDate[date.toString()] ?: DailyReviewStats(
                date = date.toString(),
                reviews = 0,
                known = 0,
                again = 0
            )
        }
    }

    val maxReviews = maxOf(
        1,
        lastSevenDays.maxOfOrNull { it.reviews } ?: 0
    )

    // Words that have been forgotten at least once.
    val forgottenWords = remember(vocabulary) {
        vocabulary.filter { it.lapses > 0 }
    }

    // Words with previous lapses that are currently marked known.
    val recoveredWords = remember(forgottenWords) {
        forgottenWords.filter { it.isKnown }
    }

    // Words with the highest number of lapses.
    val difficultWords = remember(forgottenWords) {
        forgottenWords
            .sortedWith(
                compareByDescending<VocabularyEntity> { it.lapses }
                    .thenByDescending { it.reviewCount }
            )
            .take(5)
    }

    val totalLapses = remember(forgottenWords) {
        forgottenWords.sumOf { it.lapses }
    }

    val recoveryPercentage = if (forgottenWords.isNotEmpty()) {
        (recoveredWords.size * 100f / forgottenWords.size).toInt()
    } else {
        0
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StatsNavy)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 20.dp)
    ) {
        item {
            Text(
                text = "YOUR LEARNING",
                color = StatsPink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                text = "Statistics",
                color = StatsWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Daily statistics
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "REVIEWS",
                    value = reviews.toString(),
                    color = StatsWhite,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "ACCURACY",
                    value = "$accuracy%",
                    color = StatsGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "KNOWN",
                    value = known.toString(),
                    color = StatsGreen,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "AGAIN",
                    value = again.toString(),
                    color = StatsPink,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Streak
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = StatsCard
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🔥", fontSize = 38.sp)

                    Spacer(Modifier.width(16.dp))

                    Column {
                        Text(
                            "CURRENT STREAK",
                            color = StatsMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "$streak days",
                            color = StatsWhite,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Seven-day activity
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = StatsCard
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        "LAST 7 DAYS",
                        color = StatsPink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(18.dp))

                    lastSevenDays.forEach { day ->
                        val date = LocalDate.parse(day.date)
                        val label = date.format(
                            DateTimeFormatter.ofPattern(
                                "EEE, dd",
                                Locale.getDefault()
                            )
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                label,
                                color = StatsMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.width(65.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .background(
                                        AppPalette.current.track,
                                        RoundedCornerShape(10.dp)
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(
                                            day.reviews.toFloat() / maxReviews
                                        )
                                        .fillMaxHeight()
                                        .background(
                                            StatsPink,
                                            RoundedCornerShape(10.dp)
                                        )
                                )
                            }

                            Text(
                                day.reviews.toString(),
                                color = StatsWhite,
                                fontSize = 12.sp,
                                modifier = Modifier.width(35.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.End
                            )
                        }
                    }
                }
            }
        }

        // New review insights section
        item {
            Column {
                Text(
                    "REVIEW INSIGHTS",
                    color = StatsPink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Text(
                    "Understand your difficult words",
                    color = StatsMuted,
                    fontSize = 13.sp
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "FORGOTTEN WORDS",
                    value = forgottenWords.size.toString(),
                    color = StatsOrange,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "TOTAL LAPSES",
                    value = totalLapses.toString(),
                    color = StatsPink,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Recovery progress
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = StatsCard
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "RECOVERY PROGRESS",
                            color = StatsWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "$recoveryPercentage%",
                            color = StatsGreen,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "${recoveredWords.size} of ${forgottenWords.size} previously forgotten words are currently marked known.",
                        color = StatsMuted,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(16.dp))

                    LinearProgressIndicator(
                        progress = { recoveryPercentage / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp),
                        color = StatsGreen,
                        trackColor = AppPalette.current.track,
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }
        }

        // Most difficult words
        item {
            Text(
                "WORDS NEEDING EXTRA PRACTICE",
                color = StatsPink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        if (difficultWords.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = StatsCard
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🌸", fontSize = 36.sp)

                        Spacer(Modifier.height(10.dp))

                        Text(
                            "No difficult words yet!",
                            color = StatsWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Keep reviewing to discover which words need more practice.",
                            color = StatsMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            items(
                items = difficultWords,
                key = { it.id }
            ) { word ->
                DifficultWordCard(word)
            }
        }

        // JLPT progress
        item {
            Text(
                "JLPT PROGRESS",
                color = StatsPink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(levels) { level ->
            val levelWords = vocabulary.filter {
                it.jlptLevel == level
            }

            val knownWords = levelWords.count {
                it.isKnown
            }

            val totalWords = levelWords.size

            val progress = if (totalWords > 0) {
                knownWords.toFloat() / totalWords
            } else {
                0f
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = StatsCard
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            level,
                            color = StatsWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "$knownWords / $totalWords known",
                            color = StatsMuted,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = StatsGreen,
                        trackColor = AppPalette.current.track,
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(10.dp))

            Text(
                "Keep learning every day. Small progress adds up!",
                color = StatsMuted,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun DifficultWordCard(word: VocabularyEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = StatsCard
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    word.kanji,
                    color = StatsWhite,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    word.hiragana,
                    color = StatsPink,
                    fontSize = 14.sp
                )

                Text(
                    word.meaning,
                    color = StatsMuted,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    "${word.jlptLevel} • ${word.reviewCount} reviews",
                    color = StatsMuted,
                    fontSize = 11.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    "×${word.lapses}",
                    color = StatsOrange,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "LAPSES",
                    color = StatsMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    if (word.isKnown) "Recovering" else "Needs practice",
                    color = if (word.isKnown) StatsGreen else StatsPink,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = StatsCard
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                title,
                color = StatsMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                value,
                color = color,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
