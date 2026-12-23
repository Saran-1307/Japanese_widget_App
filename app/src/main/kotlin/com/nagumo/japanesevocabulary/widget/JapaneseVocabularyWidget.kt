
package com.nagumo.japanesevocabulary.widget

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import com.nagumo.japanesevocabulary.R
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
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
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

private val PrimaryText = Color(0xFFF1F6FA)
private val AccentMint = Color(0xFF8CE6D0)
private val SecondaryText = Color(0xFFA9B8C8)
private val DividerColor = Color(0x668CE6D0)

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

        val kanji = preferences[WidgetStateKeys.kanji] ?: "図書館"
        val hiragana = preferences[WidgetStateKeys.hiragana] ?: "としょかん"
        val romaji = preferences[WidgetStateKeys.romaji] ?: "toshokan"
        val meaning = preferences[WidgetStateKeys.meaning] ?: "Library"
        val jlptLevel = preferences[WidgetStateKeys.jlptLevel] ?: "N3"

        Log.d("WidgetRefresh", "Rendering word: $kanji ($jlptLevel)")

        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_liquid_glass))
                .clickable(
                    onClick = actionRunCallback<RefreshVocabularyAction>()
                )
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // LEFT SECTION: JLPT level above Kanji
            Column(
                modifier = GlanceModifier.width(120.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = GlanceModifier
                        .background(ImageProvider(R.drawable.widget_level_badge))
                        .padding(horizontal = 12.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = jlptLevel,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF102536)),
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = GlanceModifier.height(4.dp))

                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = kanji,
                        style = TextStyle(
                            color = ColorProvider(PrimaryText),
                            fontSize = 29.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            // SINGLE VERTICAL DIVIDER
            Box(
                modifier = GlanceModifier
                    .width(1.dp)
                    .height(64.dp)
                    .background(ColorProvider(DividerColor))
            ) {}

            Spacer(modifier = GlanceModifier.width(10.dp))

            // RIGHT SECTION: Hiragana above Romaji + English
            Column(
                modifier = GlanceModifier.width(168.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // TOP: Hiragana centered
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = hiragana,
                        style = TextStyle(
                            color = ColorProvider(PrimaryText),
                            fontSize = 23.sp
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = GlanceModifier.height(7.dp))

                // BOTTOM: Romaji left, English meaning right
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = GlanceModifier.width(82.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = romaji,
                            style = TextStyle(
                                color = ColorProvider(AccentMint),
                                fontSize = 13.sp
                            ),
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = GlanceModifier.width(86.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = meaning,
                            style = TextStyle(
                                color = ColorProvider(SecondaryText),
                                fontSize = 13.sp
                            ),
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}
