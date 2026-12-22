
package com.nagumo.japanesevocabulary.data

import com.nagumo.japanesevocabulary.data.local.VocabularyEntity
import java.io.Reader
import java.util.Locale

data class CsvImportError(
    val row: Int,
    val message: String
)

data class CsvParseResult(
    val words: List<VocabularyEntity>,
    val errors: List<CsvImportError>,
    val totalRows: Int
)

object VocabularyCsvParser {

    private val requiredHeaders = listOf(
        "kanji",
        "hiragana",
        "romaji",
        "meaning",
        "jlpt level"
    )

    fun parse(reader: Reader): CsvParseResult {
        val content = reader.readText().removePrefix("\uFEFF")
        val records = parseRecords(content)

        if (records.isEmpty()) {
            return CsvParseResult(
                words = emptyList(),
                errors = listOf(CsvImportError(1, "CSV file is empty.")),
                totalRows = 0
            )
        }

        val headers = records.first().values.map {
            normalizeHeader(it)
        }

        val missingHeaders = requiredHeaders.filter {
            it !in headers
        }

        if (missingHeaders.isNotEmpty()) {
            return CsvParseResult(
                words = emptyList(),
                errors = listOf(
                    CsvImportError(
                        1,
                        "Missing required columns: ${missingHeaders.joinToString()}"
                    )
                ),
                totalRows = records.size - 1
            )
        }

        val indices = headers.withIndex().associate {
            it.value to it.index
        }

        val words = mutableListOf<VocabularyEntity>()
        val errors = mutableListOf<CsvImportError>()
        val seen = mutableSetOf<String>()

        val dataRecords = records.drop(1)

        dataRecords.forEachIndexed { index, record ->
            val rowNumber = record.startLine
            val values = record.values

            if (values.all { it.isBlank() }) {
                return@forEachIndexed
            }

            fun value(column: String): String {
                val columnIndex = indices[column] ?: return ""
                return values.getOrNull(columnIndex)?.trim().orEmpty()
            }

            val kanji = value("kanji")
            val hiragana = value("hiragana")
            val romaji = value("romaji")
            val meaning = value("meaning")
            val jlpt = value("jlpt level").uppercase(Locale.ROOT)
            val category = value("category").ifBlank { "General" }
            val imageIcon = value("image/icon")

            val missing = buildList {
                if (kanji.isBlank()) add("Kanji")
                if (hiragana.isBlank()) add("Hiragana")
                if (romaji.isBlank()) add("Romaji")
                if (meaning.isBlank()) add("Meaning")
                if (jlpt.isBlank()) add("JLPT Level")
            }

            if (missing.isNotEmpty()) {
                errors += CsvImportError(
                    rowNumber,
                    "Missing values: ${missing.joinToString()}"
                )
                return@forEachIndexed
            }

            if (jlpt !in setOf("N5", "N4", "N3", "N2", "N1")) {
                errors += CsvImportError(
                    rowNumber,
                    "Invalid JLPT level '$jlpt'. Use N5, N4, N3, N2 or N1."
                )
                return@forEachIndexed
            }

            val duplicateKey = "$kanji|$jlpt"

            if (!seen.add(duplicateKey)) {
                errors += CsvImportError(
                    rowNumber,
                    "Duplicate word in CSV: $kanji ($jlpt)."
                )
                return@forEachIndexed
            }

            words += VocabularyEntity(
                kanji = kanji,
                hiragana = hiragana,
                romaji = romaji,
                meaning = meaning,
                jlptLevel = jlpt,
                category = category,
                imageIcon = imageIcon
            )
        }

        return CsvParseResult(
            words = words,
            errors = errors,
            totalRows = dataRecords.count {
                it.values.any(String::isNotBlank)
            }
        )
    }

    private fun normalizeHeader(header: String): String {
        return header.trim()
            .lowercase(Locale.ROOT)
            .replace("_", " ")
            .replace("-", " ")
            .replace(Regex("\\s+"), " ")
            .let {
                when (it) {
                    "image", "icon", "image icon", "image / icon" ->
                        "image/icon"
                    else -> it
                }
            }
    }

    private data class CsvRecord(
        val values: List<String>,
        val startLine: Int
    )

    private fun parseRecords(content: String): List<CsvRecord> {
        val records = mutableListOf<CsvRecord>()
        val row = mutableListOf<String>()
        val field = StringBuilder()

        var inQuotes = false
        var line = 1
        var rowStartLine = 1
        var i = 0

        while (i < content.length) {
            val char = content[i]

            when {
                char == '"' && inQuotes &&
                    i + 1 < content.length &&
                    content[i + 1] == '"' -> {
                    field.append('"')
                    i++
                }

                char == '"' -> {
                    inQuotes = !inQuotes
                }

                char == ',' && !inQuotes -> {
                    row += field.toString()
                    field.clear()
                }

                (char == '\n' || char == '\r') && !inQuotes -> {
                    row += field.toString()
                    field.clear()

                    records += CsvRecord(row.toList(), rowStartLine)
                    row.clear()

                    if (char == '\r' &&
                        i + 1 < content.length &&
                        content[i + 1] == '\n'
                    ) {
                        i++
                    }

                    line++
                    rowStartLine = line
                }

                else -> {
                    field.append(char)
                    if (char == '\n') line++
                }
            }

            i++
        }

        if (inQuotes) {
            return records + CsvRecord(
                listOf(""),
                rowStartLine
            )
        }

        if (field.isNotEmpty() || row.isNotEmpty()) {
            row += field.toString()
            records += CsvRecord(row.toList(), rowStartLine)
        }

        return records
    }
}
