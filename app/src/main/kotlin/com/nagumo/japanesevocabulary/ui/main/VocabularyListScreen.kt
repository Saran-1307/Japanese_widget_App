
package com.nagumo.japanesevocabulary.ui.main

import com.nagumo.japanesevocabulary.ui.theme.AppPalette

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nagumo.japanesevocabulary.VocabularyViewModel
import com.nagumo.japanesevocabulary.data.local.VocabularyEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LibraryNavy get() = AppPalette.current.background
private val LibraryCard get() = AppPalette.current.card
private val LibraryPink get() = AppPalette.current.accent
private val LibraryWhite get() = AppPalette.current.text
private val LibraryMuted get() = AppPalette.current.muted
private val LibraryGreen get() = AppPalette.current.success

@Composable
fun VocabularyListScreen(
    modifier: Modifier = Modifier
) {
    val viewModel: VocabularyViewModel = viewModel()
    val vocabulary by viewModel.vocabulary.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf("All") }
    var selectedWord by remember { mutableStateOf<VocabularyEntity?>(null) }

    val levels = listOf("All", "N5", "N4", "N3", "N2", "N1")

    val filteredWords = vocabulary.filter { word ->
        val matchesLevel =
            selectedLevel == "All" || word.jlptLevel == selectedLevel

        val query = searchQuery.trim()

        val matchesSearch = query.isEmpty() ||
            word.kanji.contains(query, ignoreCase = true) ||
            word.hiragana.contains(query, ignoreCase = true) ||
            word.romaji.contains(query, ignoreCase = true) ||
            word.meaning.contains(query, ignoreCase = true)

        matchesLevel && matchesSearch
    }

    if (selectedWord != null) {
        VocabularyDetailScreen(
            word = selectedWord!!,
            onBack = { selectedWord = null },
            onKnown = {
                viewModel.markAsKnown(selectedWord!!)
                selectedWord = null
            },
            onAgain = {
                viewModel.markAsAgain(selectedWord!!)
                selectedWord = null
            },
            modifier = modifier
        )
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(LibraryNavy)
                .padding(20.dp)
        ) {
            Text(
                text = "VOCABULARY LIBRARY",
                color = LibraryPink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Explore Japanese words",
                color = LibraryWhite,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${filteredWords.size} of ${vocabulary.size} words",
                color = LibraryMuted,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Search Kanji, reading or meaning")
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = LibraryWhite,
                    unfocusedTextColor = LibraryWhite,
                    focusedBorderColor = LibraryPink,
                    unfocusedBorderColor = LibraryMuted,
                    focusedPlaceholderColor = LibraryMuted,
                    unfocusedPlaceholderColor = LibraryMuted,
                    cursorColor = LibraryPink
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                levels.forEach { level ->
                    FilterChip(
                        selected = selectedLevel == level,
                        onClick = { selectedLevel = level },
                        label = { Text(level) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LibraryPink,
                            selectedLabelColor = LibraryNavy,
                            containerColor = LibraryCard,
                            labelColor = LibraryWhite
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredWords.isEmpty()) {
                Text(
                    text = "No vocabulary found.",
                    color = LibraryMuted,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(
                        items = filteredWords,
                        key = { it.id }
                    ) { word ->
                        VocabularyCard(
                            word = word,
                            onClick = { selectedWord = word }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VocabularyCard(
    word: VocabularyEntity,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LibraryCard, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = word.kanji,
                color = LibraryWhite,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = word.hiragana,
                color = LibraryPink,
                fontSize = 16.sp
            )

            Text(
                text = word.romaji,
                color = LibraryMuted,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = word.meaning,
                color = LibraryWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Column(
            horizontalAlignment = androidx.compose.ui.Alignment.End
        ) {
            Text(
                text = word.jlptLevel,
                color = LibraryPink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "View →",
                color = LibraryMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun VocabularyDetailScreen(
    word: VocabularyEntity,
    onBack: () -> Unit,
    onKnown: () -> Unit,
    onAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nextReview = if (word.nextReviewTime <= 0L) {
        "Not reviewed yet"
    } else if (word.nextReviewTime <= System.currentTimeMillis()) {
        "Due now"
    } else {
        SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        ).format(Date(word.nextReviewTime))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LibraryNavy)
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text(
                text = "← Back to Library",
                color = LibraryPink,
                fontSize = 15.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LibraryCard, RoundedCornerShape(26.dp))
                    .padding(24.dp)
            ) {
                Text(
                    text = word.jlptLevel,
                    color = LibraryPink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = word.kanji,
                    color = LibraryWhite,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = word.hiragana,
                    color = LibraryPink,
                    fontSize = 25.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = word.romaji,
                    color = LibraryMuted,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(22.dp))
                HorizontalDivider(color = AppPalette.current.track)
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "MEANING",
                    color = LibraryMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = word.meaning,
                    color = LibraryWhite,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = AppPalette.current.track)
                Spacer(modifier = Modifier.height(20.dp))

                // Example sentence section
                Text(
                    text = "EXAMPLE SENTENCE",
                    color = LibraryPink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (word.exampleJapanese.isNotBlank()) {
                    Text(
                        text = word.exampleJapanese,
                        color = LibraryWhite,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = word.exampleReading,
                        color = LibraryPink,
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = word.exampleMeaning,
                        color = LibraryMuted,
                        fontSize = 15.sp
                    )
                } else {
                    Text(
                        text = "Example sentence coming soon.",
                        color = LibraryMuted,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = AppPalette.current.track)
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "CATEGORY",
                    color = LibraryMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = word.category,
                    color = LibraryWhite,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(22.dp))
                HorizontalDivider(color = AppPalette.current.track)
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "REVIEW INFORMATION",
                    color = LibraryPink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                DetailRow("Review count", "${word.reviewCount}")
                DetailRow(
                    "Learning status",
                    if (word.isKnown) "Known" else "Learning"
                )
                DetailRow("Next review", nextReview)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onAgain,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LibraryPink,
                    contentColor = LibraryNavy
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Again", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onKnown,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LibraryGreen,
                    contentColor = LibraryNavy
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Known", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = LibraryMuted,
            fontSize = 13.sp
        )

        Text(
            text = value,
            color = LibraryWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
