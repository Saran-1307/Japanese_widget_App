
package com.nagumo.japanesevocabulary.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocabulary")
data class VocabularyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val kanji: String,
    val hiragana: String,
    val romaji: String,
    val meaning: String,
    val jlptLevel: String,
    val category: String,

    // Optional CSV image or emoji icon
    val imageIcon: String = "",

    // Review fields
    val isKnown: Boolean = false,
    val reviewCount: Int = 0,
    val nextReviewTime: Long = 0L,

    // Example sentence fields
    val exampleJapanese: String = "",
    val exampleReading: String = "",
    val exampleMeaning: String = "",

    // Adaptive SRS fields
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 0,
    val lapses: Int = 0,
    val lastReviewTime: Long = 0L
)
