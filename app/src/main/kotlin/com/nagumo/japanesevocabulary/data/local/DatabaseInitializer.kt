
package com.nagumo.japanesevocabulary.data.local

import android.content.Context
import android.util.Log
import com.nagumo.japanesevocabulary.data.VocabularySeeder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

object DatabaseInitializer {

    suspend fun initialize(context: Context) {
        withContext(Dispatchers.IO) {

            val database = VocabularyDatabase.getDatabase(context)
            val dao = database.vocabularyDao()

            val existingWords = dao.getAllVocabulary().first()

            val existingKeys = existingWords
                .map { it.kanji to it.jlptLevel }
                .toMutableSet()

            val newWords = VocabularySeeder.initialWords.filter { word ->
                existingKeys.add(word.kanji to word.jlptLevel)
            }

            if (newWords.isNotEmpty()) {
                dao.insertAll(newWords)
            }

            // Read the actual database contents after seeding.
            val allWords = dao.getAllVocabulary().first()

            val levels = listOf("N5", "N4", "N3", "N2", "N1")

            levels.forEach { level ->
                val count = allWords.count { it.jlptLevel == level }
                Log.i("VocabularyCount", "$level = $count words")
            }

            Log.i("VocabularyCount", "TOTAL = ${allWords.size} words")
        }
    }
}
