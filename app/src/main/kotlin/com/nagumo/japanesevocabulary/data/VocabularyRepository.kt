
package com.nagumo.japanesevocabulary.data

import com.nagumo.japanesevocabulary.data.local.VocabularyDao
import com.nagumo.japanesevocabulary.data.local.VocabularyEntity
import kotlinx.coroutines.flow.Flow
import com.nagumo.japanesevocabulary.data.ExampleSentence

class VocabularyRepository(
    private val vocabularyDao: VocabularyDao
) {

    fun getAllVocabulary(): Flow<List<VocabularyEntity>> {
        return vocabularyDao.getAllVocabulary()
    }

    fun getVocabularyByLevel(level: String): Flow<List<VocabularyEntity>> {
        return vocabularyDao.getVocabularyByLevel(level)
    }

    fun getKnownVocabulary(): Flow<List<VocabularyEntity>> {
        return vocabularyDao.getKnownVocabulary()
    }

    fun getUnknownVocabulary(): Flow<List<VocabularyEntity>> {
        return vocabularyDao.getUnknownVocabulary()
    }

    fun getDueVocabulary(currentTime: Long): Flow<List<VocabularyEntity>> {
        return vocabularyDao.getDueVocabulary(currentTime)
    }

    suspend fun addVocabulary(word: VocabularyEntity) {
        vocabularyDao.insertVocabulary(word)
    }

    suspend fun addAllVocabulary(words: List<VocabularyEntity>) {
        vocabularyDao.insertAll(words)
    }

    suspend fun updateVocabulary(word: VocabularyEntity) {
        vocabularyDao.updateVocabulary(word)
    }

    suspend fun deleteVocabulary(word: VocabularyEntity) {
        vocabularyDao.deleteVocabulary(word)
    }

    suspend fun getVocabularyCount(): Int {
        return vocabularyDao.getVocabularyCount()
    }

    suspend fun deleteAllVocabulary() {
        vocabularyDao.deleteAllVocabulary()
    }

    suspend fun updateExampleSentence(
        kanji: String,
        jlptLevel: String,
        japanese: String,
        reading: String,
        meaning: String
    ) = vocabularyDao.updateExampleSentence(
    kanji, jlptLevel, japanese, reading, meaning
    )

    suspend fun seedExampleSentences(
    examples: List<ExampleSentence>
    ) {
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
