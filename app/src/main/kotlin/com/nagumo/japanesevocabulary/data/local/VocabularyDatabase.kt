
package com.nagumo.japanesevocabulary.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [VocabularyEntity::class],
    version = 4,
    exportSchema = false
)
abstract class VocabularyDatabase : RoomDatabase() {

    abstract fun vocabularyDao(): VocabularyDao

    companion object {

        @Volatile
        private var INSTANCE: VocabularyDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE vocabulary ADD COLUMN exampleJapanese TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE vocabulary ADD COLUMN exampleReading TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE vocabulary ADD COLUMN exampleMeaning TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE vocabulary ADD COLUMN easeFactor REAL NOT NULL DEFAULT 2.5"
                )
                db.execSQL(
                    "ALTER TABLE vocabulary ADD COLUMN intervalDays INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE vocabulary ADD COLUMN lapses INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE vocabulary ADD COLUMN lastReviewTime INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE vocabulary ADD COLUMN imageIcon TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        fun getDatabase(context: Context): VocabularyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VocabularyDatabase::class.java,
                    "japanese_vocabulary_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
