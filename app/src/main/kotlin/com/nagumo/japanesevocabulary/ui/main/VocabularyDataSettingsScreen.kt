
package com.nagumo.japanesevocabulary.ui.main

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nagumo.japanesevocabulary.VocabularyViewModel
import com.nagumo.japanesevocabulary.data.VocabularyCsvParser
import com.nagumo.japanesevocabulary.data.CsvParseResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStreamReader
import com.nagumo.japanesevocabulary.ui.theme.AppPalette

@Composable
fun VocabularyDataSettingsScreen(
    viewModel: VocabularyViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var parsedResult by remember { mutableStateOf<CsvParseResult?>(null) }
    var importSummary by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isImporting by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isImporting = true
                parsedResult = null
                importSummary = null
                errorMessage = null

                try {
                    val result = withContext(Dispatchers.IO) {
                        val input = context.contentResolver.openInputStream(uri)
                            ?: error("Unable to open the selected file.")

                        InputStreamReader(input, Charsets.UTF_8).use {
                            VocabularyCsvParser.parse(it)
                        }
                    }

                    parsedResult = result
                } catch (e: Exception) {
                    errorMessage = e.message ?: "Could not read this CSV file."
                } finally {
                    isImporting = false
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 28.dp)
    ) {
        HorizontalDivider(color = AppPalette.current.track)

        Spacer(Modifier.height(22.dp))

        Text(
            "VOCABULARY DATA",
            color = AppPalette.current.accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Import and manage your vocabulary",
            color = AppPalette.current.text,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Import words from a CSV file or permanently clear your vocabulary library.",
            color = AppPalette.current.muted,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = {
                filePicker.launch(
                    arrayOf("text/*", "application/csv", "application/vnd.ms-excel")
                )
            },
            enabled = !isImporting,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppPalette.current.accent,
                contentColor = AppPalette.current.background
            )
        ) {
            Text(
                if (isImporting) "Reading CSV..." else "📂  Choose CSV File",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            "Required columns: Kanji, Hiragana, Romaji, Meaning, JLPT Level. Category and Image/Icon are optional.",
            color = AppPalette.current.muted,
            fontSize = 12.sp
        )

        if (errorMessage != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }

        parsedResult?.let { result ->
            Spacer(Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AppPalette.current.card
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "CSV PREVIEW",
                        color = AppPalette.current.accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "Rows found: ${result.totalRows}",
                        color = AppPalette.current.text
                    )
                    Text(
                        "Valid words: ${result.words.size}",
                        color = AppPalette.current.success
                    )
                    Text(
                        "Rows with issues: ${result.errors.size}",
                        color = AppPalette.current.warning
                    )

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = AppPalette.current.track)
                    Spacer(Modifier.height(12.dp))

                    Text(
                        "SAMPLE WORDS",
                        color = AppPalette.current.muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    result.words.take(5).forEach { word ->
                        Text(
                            "${word.kanji}  •  ${word.hiragana}  •  ${word.meaning}  (${word.jlptLevel})",
                            color = AppPalette.current.text,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 7.dp)
                        )
                    }

                    if (result.errors.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "VALIDATION ISSUES",
                            color = AppPalette.current.warning,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        result.errors.take(8).forEach { issue ->
                            Text(
                                "Row ${issue.row}: ${issue.message}",
                                color = AppPalette.current.muted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 5.dp)
                            )
                        }

                        if (result.errors.size > 8) {
                            Text(
                                "...and ${result.errors.size - 8} more issues.",
                                color = AppPalette.current.muted,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                isImporting = true
                                try {
                                    val imported = viewModel.importVocabulary(result.words)
                                    val databaseDuplicates = result.words.size - imported

                                    importSummary =
                                        "Imported: $imported\n" +
                                        "Already in library: $databaseDuplicates\n" +
                                        "Invalid or duplicate CSV rows: ${result.errors.size}"

                                    parsedResult = null
                                } catch (e: Exception) {
                                    errorMessage = e.message ?: "Import failed."
                                } finally {
                                    isImporting = false
                                }
                            }
                        },
                        enabled = result.words.isNotEmpty() && !isImporting,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppPalette.current.success,
                            contentColor = AppPalette.current.background
                        )
                    ) {
                        Text("Import ${result.words.size} Valid Words")
                    }

                    TextButton(
                        onClick = { parsedResult = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Cancel",
                            color = AppPalette.current.muted
                        )
                    }
                }
            }
        }

        importSummary?.let {
            Spacer(Modifier.height(14.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = AppPalette.current.card
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    it,
                    color = AppPalette.current.text,
                    modifier = Modifier.padding(16.dp),
                    fontSize = 14.sp
                )
            }
        }

        Spacer(Modifier.height(28.dp))
        HorizontalDivider(color = AppPalette.current.track)
        Spacer(Modifier.height(20.dp))

        Text(
            "DANGER ZONE",
            color = MaterialTheme.colorScheme.error,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Delete all vocabulary",
            color = AppPalette.current.text,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "This removes all default and imported words, including their SRS progress. Your review statistics, streak, themes and app settings will remain.",
            color = AppPalette.current.muted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(14.dp))

        OutlinedButton(
            onClick = { showDeleteConfirmation = true },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Delete All Vocabulary")
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = {
                Text("Delete all vocabulary?")
            },
            text = {
                Text(
                    "This permanently deletes every vocabulary word, including the original 125 words and imported words. SRS progress for those words will also be deleted. Your daily statistics, streak and theme settings will remain. The library will stay empty until you import another CSV."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        scope.launch {
                            try {
                                viewModel.deleteAllVocabulary()
                                parsedResult = null
                                importSummary = null
                                errorMessage = null
                            } catch (e: Exception) {
                                errorMessage = e.message ?: "Could not delete vocabulary."
                            }
                        }
                    }
                ) {
                    Text(
                        "Delete All",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
