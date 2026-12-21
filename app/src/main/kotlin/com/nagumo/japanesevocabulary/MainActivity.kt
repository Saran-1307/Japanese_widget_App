
package com.nagumo.japanesevocabulary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.nagumo.japanesevocabulary.data.ExampleSentenceSeeder
import com.nagumo.japanesevocabulary.data.VocabularyRepository
import com.nagumo.japanesevocabulary.data.local.DatabaseInitializer
import com.nagumo.japanesevocabulary.data.local.VocabularyDatabase
import com.nagumo.japanesevocabulary.ui.theme.JapaneseVocabularyWidgetTheme
import com.nagumo.japanesevocabulary.widget.VocabularyWidgetWorker
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            DatabaseInitializer.initialize(applicationContext)

            val repository = VocabularyRepository(
                VocabularyDatabase.getDatabase(applicationContext)
                    .vocabularyDao()
            )

            repository.seedExampleSentences(
                ExampleSentenceSeeder.examples
            )
        }

        val refreshRequest =
            PeriodicWorkRequestBuilder<VocabularyWidgetWorker>(
                15, TimeUnit.MINUTES
            ).build()

        WorkManager.getInstance(applicationContext)
            .enqueueUniquePeriodicWork(
                "JapaneseVocabularyWidgetRefresh",
                ExistingPeriodicWorkPolicy.KEEP,
                refreshRequest
            )

        enableEdgeToEdge()

        setContent {
            JapaneseVocabularyWidgetTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainNavigation()
                }
            }
        }
    }
}
