
package com.nagumo.japanesevocabulary.data

import com.nagumo.japanesevocabulary.data.local.VocabularyDao
import com.nagumo.japanesevocabulary.data.local.VocabularyEntity
import kotlinx.coroutines.flow.Flow

class VocabularyRepository(
    private val vocabularyDao: VocabularyDao
) {

    fun getAllVocabulary(): Flow<List<VocabularyEntity>> =
        vocabularyDao.getAllVocabulary()

    fun getVocabularyByLevel(level: String): Flow<List<VocabularyEntity>> =
        vocabularyDao.getVocabularyByLevel(level)

    fun getKnownVocabulary(): Flow<List<VocabularyEntity>> =
        vocabularyDao.getKnownVocabulary()

    fun getUnknownVocabulary(): Flow<List<VocabularyEntity>> =
        vocabularyDao.getUnknownVocabulary()

    fun getDueVocabulary(currentTime: Long): Flow<List<VocabularyEntity>> =
        vocabularyDao.getDueVocabulary(currentTime)

    suspend fun addVocabulary(word: VocabularyEntity) {
        vocabularyDao.insertVocabulary(word)
    }

    suspend fun addAllVocabulary(words: List<VocabularyEntity>) {
        vocabularyDao.insertAll(words)
    }

    // Returns the number of newly imported words.
    // Existing Kanji + JLPT level combinations are skipped.
    suspend fun importVocabulary(words: List<VocabularyEntity>): Int {
        var importedCount = 0

        words.forEach { word ->
            val exists = vocabularyDao.wordExists(
                kanji = word.kanji.trim(),
                jlptLevel = word.jlptLevel.trim().uppercase()
            )

            if (!exists) {
                val result = vocabularyDao.insertImportedWord(word)
                if (result != -1L) importedCount++
            }
        }

        return importedCount
    }

    suspend fun updateVocabulary(word: VocabularyEntity) {
        vocabularyDao.updateVocabulary(word)
    }

    suspend fun deleteVocabulary(word: VocabularyEntity) {
        vocabularyDao.deleteVocabulary(word)
    }

    suspend fun getVocabularyCount(): Int =
        vocabularyDao.getVocabularyCount()

    suspend fun deleteAllVocabulary() {
        vocabularyDao.deleteAllVocabulary()
    }

    suspend fun updateExampleSentence(
        kanji: String,
        jlptLevel: String,
        japanese: String,
        reading: String,
        meaning: String
    ) {
        vocabularyDao.updateExampleSentence(
            kanji,
            jlptLevel,
            japanese,
            reading,
            meaning
        )
    }

    suspend fun seedExampleSentences(examples: List<ExampleSentence>) {
        examples.forEach { example ->
            vocabularyDao.updateExampleSentence(
                kanji = example.kanji,
                jlptLevel = example.jlptLevel,
                japanese = example.japanese,
                reading = example.reading,
                meaning = example.meaning
            )
        }
    }
}
