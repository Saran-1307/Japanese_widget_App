
package com.nagumo.japanesevocabulary.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationManagerCompat
import com.nagumo.japanesevocabulary.MainActivity
import com.nagumo.japanesevocabulary.R
import com.nagumo.japanesevocabulary.widget.WidgetVocabularyReader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VocabularyNotificationService : Service() {

    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )

    private var rotationJob: Job? = null

    companion object {
        const val ACTION_START =
            "com.nagumo.japanesevocabulary.START_VOCABULARY_NOTIFICATION"

        const val ACTION_STOP =
            "com.nagumo.japanesevocabulary.STOP_VOCABULARY_NOTIFICATION"

        private const val CHANNEL_ID =
            "japanese_vocabulary_channel"

        private const val NOTIFICATION_ID = 2001

        private const val UPDATE_INTERVAL = 60_000L

        fun start(context: Context) {
            val intent = Intent(
                context,
                VocabularyNotificationService::class.java
            ).apply {
                action = ACTION_START
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(
                context,
                VocabularyNotificationService::class.java
            )

            context.stopService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_STOP -> {
                stopLearning()
                return START_NOT_STICKY
            }

            ACTION_START, null -> {
                startForeground(
                    NOTIFICATION_ID,
                    buildNotification(
                        title = "Starting vocabulary session",
                        hiragana = "日本語",
                        details = "Your learning session is active."
                    )
                )

                startRotation()
            }
        }

        return START_STICKY
    }

    private fun startRotation() {
        if (rotationJob?.isActive == true) return

        rotationJob = serviceScope.launch {

            while (isActive) {

                val word = withContext(Dispatchers.IO) {
                    WidgetVocabularyReader.getNextWord(
                        applicationContext
                    )
                }

                if (word != null) {

                    val notification = buildNotification(
                        title = word.kanji,
                        hiragana = word.hiragana,
                        details = "${word.romaji} • ${word.meaning}",
                        level = word.jlptLevel
                    )

                    NotificationManagerCompat
                        .from(applicationContext)
                        .notify(
                            NOTIFICATION_ID,
                            notification
                        )

                } else {

                    val notification = buildNotification(
                        title = "No vocabulary available",
                        hiragana = "単語",
                        details = "Add vocabulary to start learning."
                    )

                    NotificationManagerCompat
                        .from(applicationContext)
                        .notify(
                            NOTIFICATION_ID,
                            notification
                        )
                }

                delay(UPDATE_INTERVAL)
            }
        }
    }

    private fun buildNotification(
        title: String,
        hiragana: String,
        details: String,
        level: String = ""
    ): Notification {

        // Open app when notification is tapped
        val openAppIntent = Intent(
            this,
            MainActivity::class.java
        )

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        // Stop notification action
        val stopIntent = Intent(
            this,
            VocabularyNotificationService::class.java
        ).apply {
            action = ACTION_STOP
        }

        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        val content = buildString {

            if (level.isNotBlank()) {
                append("[$level] ")
            }

            append(hiragana)
            append("\n")
            append(details)
        }

        return Notification.Builder(this, CHANNEL_ID)

            .setSmallIcon(R.mipmap.ic_launcher)

            .setContentTitle(title)

            .setContentText(
                content.replace("\n", " • ")
            )

            .setStyle(
                Notification.BigTextStyle()
                    .bigText(content)
            )

            .setContentIntent(pendingIntent)

            .setCategory(Notification.CATEGORY_PROGRESS)

            .setVisibility(
                Notification.VISIBILITY_PUBLIC
            )

            .setOngoing(true)

            .setOnlyAlertOnce(true)

            .setShowWhen(false)

            .addAction(
                android.R.drawable.ic_media_pause,
                "Stop",
                stopPendingIntent
            )

            .build()
    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Japanese Vocabulary",
                NotificationManager.IMPORTANCE_LOW
            ).apply {

                description =
                    "Ongoing Japanese vocabulary learning notification"

                lockscreenVisibility =
                    Notification.VISIBILITY_PUBLIC

                setShowBadge(false)
            }

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    private fun stopLearning() {

        rotationJob?.cancel()
        rotationJob = null

        stopForeground(STOP_FOREGROUND_REMOVE)

        stopSelf()
    }

    override fun onDestroy() {

        rotationJob?.cancel()

        serviceScope.cancel()

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
