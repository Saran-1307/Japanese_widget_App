
package com.nagumo.japanesevocabulary.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class VocabularyWidgetWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val manager = GlanceAppWidgetManager(applicationContext)
            val glanceIds = manager.getGlanceIds(
                JapaneseVocabularyWidget::class.java
            )

            glanceIds.forEach { glanceId ->
                JapaneseVocabularyWidget().update(
                    applicationContext,
                    glanceId
                )
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
