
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
    val isKnown: Boolean = false,
    val reviewCount: Int = 0,
    val nextReviewTime: Long = 0L,

    // Example sentence fields
    val exampleJapanese: String = "",
    val exampleReading: String = "",
    val exampleMeaning: String = ""
)
