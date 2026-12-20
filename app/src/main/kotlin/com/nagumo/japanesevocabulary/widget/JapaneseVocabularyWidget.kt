
package com.nagumo.japanesevocabulary.widget

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

private val CardNavy = Color(0xFF1C2948)
private val Pink = Color(0xFFFF91B8)
private val SoftWhite = Color(0xFFF5F5FA)
private val Muted = Color(0xFFABB5CC)

class JapaneseVocabularyWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*>
        get() = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        Log.d("WidgetRefresh", "provideGlance CALLED")

        val preferences = getAppWidgetState<Preferences>(
            context,
            PreferencesGlanceStateDefinition,
            id
        )

        if (preferences[WidgetStateKeys.kanji].isNullOrBlank()) {
            val word = WidgetVocabularyReader.getNextWord(context)

            if (word != null) {
                updateAppWidgetState(context, id) { prefs ->
                    prefs[WidgetStateKeys.kanji] = word.kanji
                    prefs[WidgetStateKeys.hiragana] = word.hiragana
                    prefs[WidgetStateKeys.romaji] = word.romaji
                    prefs[WidgetStateKeys.meaning] = word.meaning
                    prefs[WidgetStateKeys.jlptLevel] = word.jlptLevel
                }
            }
        }

        provideContent {
            WidgetContent()
        }
    }

    @Composable
    private fun WidgetContent() {
        val preferences = currentState<Preferences>()

        val kanji = preferences[WidgetStateKeys.kanji] ?: "日本語"
        val hiragana = preferences[WidgetStateKeys.hiragana] ?: "にほんご"
        val romaji = preferences[WidgetStateKeys.romaji] ?: "Nihongo"
        val meaning = preferences[WidgetStateKeys.meaning] ?: "Japanese"
        val jlptLevel = preferences[WidgetStateKeys.jlptLevel] ?: "N5"

        Log.d("WidgetRefresh", "Rendering word: $kanji ($jlptLevel)")

        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(CardNavy))
                .clickable(
                    onClick = actionRunCallback<RefreshVocabularyAction>()
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = GlanceModifier
                    .size(76.dp)
                    .background(ColorProvider(Color(0xFF344466))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mascotFor(kanji),
                    style = TextStyle(fontSize = 36.sp)
                )
            }

            Spacer(modifier = GlanceModifier.width(16.dp))

            Column {
                Box(
                    modifier = GlanceModifier
                        .background(ColorProvider(Pink))
                        .padding(
                            horizontal = 8.dp,
                            vertical = 3.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = jlptLevel,
                        style = TextStyle(
                            color = ColorProvider(CardNavy),
                            fontSize = 11.sp
                        )
                    )
                }

                Text(
                    text = kanji,
                    style = TextStyle(
                        color = ColorProvider(SoftWhite),
                        fontSize = 32.sp
                    )
                )

                Text(
                    text = hiragana,
                    style = TextStyle(
                        color = ColorProvider(Pink),
                        fontSize = 18.sp
                    )
                )

                Text(
                    text = romaji,
                    style = TextStyle(
                        color = ColorProvider(Muted),
                        fontSize = 13.sp
                    )
                )

                Text(
                    text = meaning,
                    style = TextStyle(
                        color = ColorProvider(SoftWhite),
                        fontSize = 17.sp
                    )
                )
            }
        }
    }

    private fun mascotFor(kanji: String): String {
        return when (kanji) {
            "海" -> "🌊"
            "山" -> "⛰️"
            "水" -> "💧"
            "花" -> "🌸"
            "空" -> "☁️"
            "雨" -> "🌧️"
            "猫" -> "🐱"
            "犬" -> "🐶"
            "本" -> "📖"
            "学校" -> "🏫"
            "友達" -> "👥"
            "先生" -> "👨‍🏫"
            "時間" -> "⏰"
            "食べ物" -> "🍱"
            "電車" -> "🚆"
            "経験" -> "💡"
            "必要" -> "📌"
            "準備" -> "📝"
            "安心" -> "😌"
            "説明" -> "💬"
            "特別" -> "⭐"
            "最近" -> "📅"
            "連絡" -> "📩"
            "途中" -> "🚶"
            "残念" -> "😔"
            else -> "🌸"
        }
    }
}
