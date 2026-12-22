
package com.nagumo.japanesevocabulary.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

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
        val HISTORY = stringPreferencesKey("review_history")
    }

    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE

    private fun today(): String {
        return LocalDate.now().format(formatter)
    }

    private fun parseHistory(value: String?): List<DailyReviewStats> {
        if (value.isNullOrBlank()) return emptyList()

        return value.split(";").mapNotNull { entry ->
            val parts = entry.split("|")

            if (parts.size != 4) {
                null
            } else {
                try {
                    DailyReviewStats(
                        date = parts[0],
                        reviews = parts[1].toInt(),
                        known = parts[2].toInt(),
                        again = parts[3].toInt()
                    )
                } catch (e: Exception) {
                    null
                }
            }
        }.sortedByDescending { it.date }
    }

    private fun encodeHistory(
        history: List<DailyReviewStats>
    ): String {
        return history.joinToString(";") { entry ->
            "${entry.date}|${entry.reviews}|${entry.known}|${entry.again}"
        }
    }

    // Today's review statistics.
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

    // Daily history, newest day first.
    val history: Flow<List<DailyReviewStats>> =
        context.dailyStatsDataStore.data.map { preferences ->
            parseHistory(preferences[Keys.HISTORY])
                .take(365)
        }

    // Consecutive days with at least one review.
    val currentStreak: Flow<Int> =
        history.map { entries ->

            val reviewedDates = entries
                .filter { it.reviews > 0 }
                .map { LocalDate.parse(it.date, formatter) }
                .toSet()

            val todayDate = LocalDate.now()

            var currentDate = if (todayDate in reviewedDates) {
                todayDate
            } else {
                todayDate.minusDays(1)
            }

            var streak = 0

            while (currentDate in reviewedDates) {
                streak++
                currentDate = currentDate.minusDays(1)
            }

            streak
        }

    // Record a review and update today's history.
    suspend fun recordReview(known: Boolean) {
        context.dailyStatsDataStore.edit { preferences ->

            val currentDate = today()
            val savedDate = preferences[Keys.DATE] ?: ""

            // Preserve the existing daily statistics.
            if (savedDate != currentDate) {
                preferences[Keys.DATE] = currentDate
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

            // Update persistent history.
            val history = parseHistory(
                preferences[Keys.HISTORY]
            ).associateBy { it.date }.toMutableMap()

            val oldEntry = history[currentDate]

            history[currentDate] = DailyReviewStats(
                date = currentDate,
                reviews = (oldEntry?.reviews ?: 0) + 1,
                known = (oldEntry?.known ?: 0) + if (known) 1 else 0,
                again = (oldEntry?.again ?: 0) + if (known) 0 else 1
            )

            // Keep the latest 365 days.
            val updatedHistory = history.values
                .sortedByDescending { it.date }
                .take(365)

            preferences[Keys.HISTORY] =
                encodeHistory(updatedHistory)
        }
    }
}
