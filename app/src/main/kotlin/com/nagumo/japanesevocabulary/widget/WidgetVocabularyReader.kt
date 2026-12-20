
package com.nagumo.japanesevocabulary.widget

import android.content.Context
import com.nagumo.japanesevocabulary.data.local.VocabularyDatabase
import com.nagumo.japanesevocabulary.data.local.VocabularyEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

object WidgetVocabularyReader {

    suspend fun getNextWord(
        context: Context
    ): VocabularyEntity? = withContext(Dispatchers.IO) {

        val dao = VocabularyDatabase
            .getDatabase(context)
            .vocabularyDao()

        val words = dao.getAllVocabulary().first()

        if (words.isEmpty()) {
            return@withContext null
        }

        val preferences = context.getSharedPreferences(
            "widget_preferences",
            Context.MODE_PRIVATE
        )

        val lastWordId = preferences.getInt("last_word_id", 0)

        val availableWords = if (words.size > 1) {
            words.filter { it.id != lastWordId }
        } else {
            words
        }

        val randomWord = availableWords.random()

        preferences.edit()
            .putInt("last_word_id", randomWord.id)
            .apply()

        randomWord
    }
}
