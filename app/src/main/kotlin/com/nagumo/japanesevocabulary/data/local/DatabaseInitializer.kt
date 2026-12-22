
package com.nagumo.japanesevocabulary.data.local

import android.content.Context
import android.util.Log
import com.nagumo.japanesevocabulary.data.VocabularySeeder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

object DatabaseInitializer {

    private const val PREFS_NAME = "vocabulary_initialization"
    private const val KEY_DEFAULTS_SEEDED = "defaults_seeded"

    suspend fun initialize(context: Context) {
        withContext(Dispatchers.IO) {

            val preferences = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )

            val database = VocabularyDatabase.getDatabase(context)
            val dao = database.vocabularyDao()

            val existingWords = dao.getAllVocabulary().first()

            if (!preferences.getBoolean(KEY_DEFAULTS_SEEDED, false)) {

                if (existingWords.isNotEmpty()) {
                    // Existing installation: preserve its current vocabulary.
                    preferences.edit()
                        .putBoolean(KEY_DEFAULTS_SEEDED, true)
                        .commit()
                } else {
                    // Fresh installation: insert defaults exactly once.
                    dao.insertAll(VocabularySeeder.initialWords)

                    // Mark complete only after insertion succeeds.
                    preferences.edit()
                        .putBoolean(KEY_DEFAULTS_SEEDED, true)
                        .commit()
                }
            }

            val allWords = dao.getAllVocabulary().first()
            val levels = listOf("N5", "N4", "N3", "N2", "N1")

            levels.forEach { level ->
                val count = allWords.count {
                    it.jlptLevel == level
                }
                Log.i("VocabularyCount", "$level = $count words")
            }

            Log.i("VocabularyCount", "TOTAL = ${allWords.size} words")
        }
    }
}
