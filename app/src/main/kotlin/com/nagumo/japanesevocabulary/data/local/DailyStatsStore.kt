package com.nagumo.japanesevocabulary.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dailyStatsDataStore by preferencesDataStore(
    name = "daily_review_stats"
)

data class DailyReviewStats(
    val date: String,
    val reviews: Int,
    val known: Int,
    val again: Int
)

class DailyStatsDataStore(private val context: Context) {

    private object Keys {
        val DATE = stringPreferencesKey("date")
        val REVIEWS = intPreferencesKey("reviews")
        val KNOWN = intPreferencesKey("known")
        val AGAIN = intPreferencesKey("again")
    }

    private fun today(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Date())
    }

    val stats: Flow<DailyReviewStats> =
        context.dailyStatsDataStore.data.map { preferences ->

            val savedDate = preferences[Keys.DATE] ?: ""

            if (savedDate == today()) {
                DailyReviewStats(
                    date = savedDate,
                    reviews = preferences[Keys.REVIEWS] ?: 0,
                    known = preferences[Keys.KNOWN] ?: 0,
                    again = preferences[Keys.AGAIN] ?: 0
                )
            } else {
                DailyReviewStats(
                    date = today(),
                    reviews = 0,
                    known = 0,
                    again = 0
                )
            }
        }

    suspend fun recordReview(known: Boolean) {
        context.dailyStatsDataStore.edit { preferences ->

            if (preferences[Keys.DATE] != today()) {
                preferences[Keys.DATE] = today()
                preferences[Keys.REVIEWS] = 0
                preferences[Keys.KNOWN] = 0
                preferences[Keys.AGAIN] = 0
            }

            preferences[Keys.REVIEWS] =
                (preferences[Keys.REVIEWS] ?: 0) + 1

            if (known) {
                preferences[Keys.KNOWN] =
                    (preferences[Keys.KNOWN] ?: 0) + 1
            } else {
                preferences[Keys.AGAIN] =
                    (preferences[Keys.AGAIN] ?: 0) + 1
            }
        }
    }
}