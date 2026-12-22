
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
import kotlin.math.ceil

enum class ReviewRating {
    AGAIN,
    HARD,
    GOOD,
    EASY
}

class VocabularyViewModel(application: Application) :
    AndroidViewModel(application) {

    private val dao = VocabularyDatabase
        .getDatabase(application)
        .vocabularyDao()

    private val repository = VocabularyRepository(dao)
    private val dailyStatsStore = DailyStatsDataStore(application)

    val dailyStats = dailyStatsStore.stats.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    val reviewHistory = dailyStatsStore.history.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val currentStreak = dailyStatsStore.currentStreak.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    val vocabulary = repository.getAllVocabulary().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val currentTime = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(60_000L)
        }
    }

    val dueVocabulary = combine(
        vocabulary,
        currentTime
    ) { words, now ->
        words.filter { it.nextReviewTime <= now }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private fun calculatePriorityScore(
        word: VocabularyEntity,
        now: Long
    ): Int {
        val dayMillis = 24L * 60L * 60L * 1000L

        val overdueDays = if (word.nextReviewTime < now) {
            ((now - word.nextReviewTime) / dayMillis)
                .toInt()
                .coerceAtMost(30)
        } else {
            0
        }

        val lapseScore = word.lapses * 10
        val overdueScore = overdueDays * 5

        val difficultyScore =
            ((2.5f - word.easeFactor).coerceAtLeast(0f) * 10)
                .toInt()

        val notKnownScore = if (!word.isKnown) 5 else 0

        return lapseScore +
            overdueScore +
            difficultyScore +
            notKnownScore
    }

    val priorityVocabulary = combine(
        vocabulary,
        currentTime
    ) { words, now ->
        words
            .filter { it.reviewCount > 0 }
            .sortedWith(
                compareByDescending<VocabularyEntity> {
                    calculatePriorityScore(it, now)
                }.thenByDescending {
                    it.lapses
                }.thenByDescending {
                    it.reviewCount
                }
            )
            .take(5)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private data class ReviewSchedule(
        val easeFactor: Float,
        val intervalDays: Int,
        val lapses: Int
    )

    private fun calculateSchedule(
        word: VocabularyEntity,
        rating: ReviewRating
    ): ReviewSchedule {
        var ease = word.easeFactor
        var interval = word.intervalDays
        var lapses = word.lapses

        when (rating) {
            ReviewRating.AGAIN -> {
                ease = (ease - 0.20f).coerceAtLeast(1.3f)
                interval = 0
                lapses++
            }

            ReviewRating.HARD -> {
                ease = (ease - 0.15f).coerceAtLeast(1.3f)
                interval = when {
                    interval <= 0 -> 1
                    else -> ceil(interval * 1.2).toInt()
                }
            }

            ReviewRating.GOOD -> {
                interval = when {
                    interval <= 0 -> 1
                    interval == 1 -> 3
                    else -> ceil(interval * ease).toInt()
                }
            }

            ReviewRating.EASY -> {
                ease = (ease + 0.15f).coerceAtMost(3.0f)
                interval = when {
                    interval <= 0 -> 4
                    else -> ceil(interval * ease * 1.3f).toInt()
                }
            }
        }

        return ReviewSchedule(
            easeFactor = ease,
            intervalDays = interval,
            lapses = lapses
        )
    }

    fun getIntervalPreview(
        word: VocabularyEntity,
        rating: ReviewRating
    ): String {
        if (rating == ReviewRating.AGAIN) {
            return "10 min"
        }

        val schedule = calculateSchedule(word, rating)
        val days = schedule.intervalDays

        return if (days == 1) "1 day" else "$days days"
    }

    private fun scheduleReview(
        word: VocabularyEntity,
        rating: ReviewRating
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val schedule = calculateSchedule(word, rating)

            val nextReviewTime = when (rating) {
                ReviewRating.AGAIN -> now + 10 * 60 * 1000L
                else -> now +
                    schedule.intervalDays * 24L * 60L * 60L * 1000L
            }

            val updatedWord = word.copy(
                isKnown = rating != ReviewRating.AGAIN,
                reviewCount = word.reviewCount + 1,
                nextReviewTime = nextReviewTime,
                easeFactor = schedule.easeFactor,
                intervalDays = schedule.intervalDays,
                lapses = schedule.lapses,
                lastReviewTime = now
            )

            repository.updateVocabulary(updatedWord)

            dailyStatsStore.recordReview(
                known = rating != ReviewRating.AGAIN
            )
        }
    }

    fun reviewWord(
        word: VocabularyEntity,
        rating: ReviewRating
    ) {
        scheduleReview(word, rating)
    }

    fun markAsKnown(word: VocabularyEntity) {
        reviewWord(word, ReviewRating.GOOD)
    }

    fun markAsAgain(word: VocabularyEntity) {
        reviewWord(word, ReviewRating.AGAIN)
    }

    suspend fun importVocabulary(
        words: List<VocabularyEntity>
    ): Int {
        return repository.importVocabulary(words)
    }

    suspend fun deleteAllVocabulary() {
        repository.deleteAllVocabulary()
    }

    suspend fun resetAllVocabulary() {
        vocabulary.value.forEach { word ->
            repository.updateVocabulary(
                word.copy(
                    isKnown = false,
                    reviewCount = 0,
                    nextReviewTime = 0L,
                    easeFactor = 2.5f,
                    intervalDays = 0,
                    lapses = 0,
                    lastReviewTime = 0L
                )
            )
        }
    }
}
