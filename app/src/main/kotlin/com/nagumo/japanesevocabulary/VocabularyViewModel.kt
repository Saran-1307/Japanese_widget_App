
package com.nagumo.japanesevocabulary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nagumo.japanesevocabulary.data.VocabularyRepository
import com.nagumo.japanesevocabulary.data.local.DailyStatsDataStore
import com.nagumo.japanesevocabulary.data.local.VocabularyDatabase
import com.nagumo.japanesevocabulary.data.local.VocabularyEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VocabularyViewModel(application: Application) :
    AndroidViewModel(application) {

    private val dao = VocabularyDatabase
        .getDatabase(application)
        .vocabularyDao()

    private val repository = VocabularyRepository(dao)

    private val dailyStatsStore = DailyStatsDataStore(application)

    val dailyStats = dailyStatsStore.stats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // All vocabulary from Room.
    val vocabulary = repository.getAllVocabulary()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Refresh the current time every minute.
    private val currentTime = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(60_000L)
        }
    }

    // Words whose scheduled review time has arrived.
    val dueVocabulary = combine(
        vocabulary,
        currentTime
    ) { words, now ->
        words.filter { it.nextReviewTime <= now }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Custom spaced-repetition intervals.
    private val intervals = listOf(
        1L,
        3L,
        7L,
        14L,
        30L
    )

    // Mark a word as known and schedule its next review.
    fun markAsKnown(word: VocabularyEntity) {
        viewModelScope.launch {
            val nextReviewCount = word.reviewCount + 1

            val intervalIndex = (nextReviewCount - 1)
                .coerceIn(0, intervals.lastIndex)

            val nextReviewTime = System.currentTimeMillis() +
                intervals[intervalIndex] * 24 * 60 * 60 * 1000L

            repository.updateVocabulary(
                word.copy(
                    isKnown = true,
                    reviewCount = nextReviewCount,
                    nextReviewTime = nextReviewTime
                )
            )

            dailyStatsStore.recordReview(known = true)
        }
    }

    // Mark a word for another review in 10 minutes.
    fun markAsAgain(word: VocabularyEntity) {
        viewModelScope.launch {
            val nextReviewTime = System.currentTimeMillis() +
                10 * 60 * 1000L

            repository.updateVocabulary(
                word.copy(
                    isKnown = false,
                    reviewCount = word.reviewCount + 1,
                    nextReviewTime = nextReviewTime
                )
            )

            dailyStatsStore.recordReview(known = false)
        }
    }

    // Reset all words and their review schedules.
    suspend fun resetAllVocabulary() {
        val words = vocabulary.value

        words.forEach { word ->
            repository.updateVocabulary(
                word.copy(
                    isKnown = false,
                    reviewCount = 0,
                    nextReviewTime = 0L
                )
            )
        }
    }
}
