
package com.nagumo.japanesevocabulary.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabularyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabulary(word: VocabularyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(words: List<VocabularyEntity>)

    // Used only by CSV import to avoid replacing existing rows.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertImportedWord(word: VocabularyEntity): Long

    @Update
    suspend fun updateVocabulary(word: VocabularyEntity)

    @Delete
    suspend fun deleteVocabulary(word: VocabularyEntity)

    @Query("SELECT * FROM vocabulary ORDER BY id ASC")
    fun getAllVocabulary(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE jlptLevel = :level ORDER BY id ASC")
    fun getVocabularyByLevel(level: String): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE isKnown = 1")
    fun getKnownVocabulary(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE isKnown = 0")
    fun getUnknownVocabulary(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE nextReviewTime <= :currentTime")
    fun getDueVocabulary(currentTime: Long): Flow<List<VocabularyEntity>>

    @Query("SELECT COUNT(*) FROM vocabulary")
    suspend fun getVocabularyCount(): Int

    @Query("DELETE FROM vocabulary")
    suspend fun deleteAllVocabulary()

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM vocabulary
            WHERE kanji = :kanji AND jlptLevel = :jlptLevel
        )
    """)
    suspend fun wordExists(
        kanji: String,
        jlptLevel: String
    ): Boolean

    @Query("""
        UPDATE vocabulary
        SET exampleJapanese = :japanese,
            exampleReading = :reading,
            exampleMeaning = :meaning
        WHERE kanji = :kanji AND jlptLevel = :jlptLevel
    """)
    suspend fun updateExampleSentence(
        kanji: String,
        jlptLevel: String,
        japanese: String,
        reading: String,
        meaning: String
    )
}
