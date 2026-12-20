
package com.nagumo.japanesevocabulary.widget

import androidx.datastore.preferences.core.stringPreferencesKey

object WidgetStateKeys {
    val jlptLevel = stringPreferencesKey("widget_jlpt_level")
    val kanji = stringPreferencesKey("widget_kanji")
    val hiragana = stringPreferencesKey("widget_hiragana")
    val romaji = stringPreferencesKey("widget_romaji")
    val meaning = stringPreferencesKey("widget_meaning")
}
