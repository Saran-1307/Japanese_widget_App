
package com.nagumo.japanesevocabulary.widget

import android.content.Context
import android.util.Log
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.state.updateAppWidgetState

class RefreshVocabularyAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        try {
            Log.d("WidgetRefresh", "Refresh button clicked")

            val word = WidgetVocabularyReader.getNextWord(context)

            if (word == null) {
                Log.d("WidgetRefresh", "No vocabulary found")
                return
            }

            updateAppWidgetState(context, glanceId) { prefs ->
                prefs[WidgetStateKeys.kanji] = word.kanji
                prefs[WidgetStateKeys.hiragana] = word.hiragana
                prefs[WidgetStateKeys.romaji] = word.romaji
                prefs[WidgetStateKeys.meaning] = word.meaning
                prefs[WidgetStateKeys.jlptLevel] = word.jlptLevel
            }

            JapaneseVocabularyWidget().update(
                context,
                glanceId
            )

            Log.d(
                "WidgetRefresh",
                "Widget updated: ${word.kanji} (${word.jlptLevel})"
            )

        } catch (e: Exception) {
            Log.e("WidgetRefresh", "Refresh failed", e)
        }
    }
}
