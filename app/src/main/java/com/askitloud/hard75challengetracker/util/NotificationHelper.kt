package com.askitloud.hard75challengetracker.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.askitloud.hard75challengetracker.MainActivity
import com.askitloud.hard75challengetracker.R
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Helper class for managing local notifications.
 * Schedules daily reminders at configured times.
 */
object NotificationHelper {
    
    private const val CHANNEL_ID = "hard75_reminders"
    private const val CHANNEL_NAME = "Daily Reminders"
    private const val MORNING_WORK_TAG = "morning_reminder"
    private const val EVENING_WORK_TAG = "evening_reminder"
    
    /**
     * Creates the notification channel (required for Android 8.0+).
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = "Reminders to complete your Hard 75 Challenge tasks"
                enableVibration(true)
            }
            
            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    /**
     * Schedules the daily reminder notifications.
     */
    fun scheduleDailyReminders(context: Context) {
        val workManager = WorkManager.getInstance(context)
        
        // Morning reminder at 8 AM
        scheduleMorningReminder(workManager)
        
        // Evening reminder at 8 PM
        scheduleEveningReminder(workManager)
    }
    
    private fun scheduleMorningReminder(workManager: WorkManager) {
        val morningDelay = calculateDelayToTime(8, 0) // 8:00 AM
        
        val morningRequest = PeriodicWorkRequestBuilder<MorningReminderWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(morningDelay, TimeUnit.MILLISECONDS)
            .setConstraints(Constraints.Builder().build())
            .addTag(MORNING_WORK_TAG)
            .build()
        
        workManager.enqueueUniquePeriodicWork(
            MORNING_WORK_TAG,
            ExistingPeriodicWorkPolicy.UPDATE,
            morningRequest
        )
    }
    
    private fun scheduleEveningReminder(workManager: WorkManager) {
        val eveningDelay = calculateDelayToTime(20, 0) // 8:00 PM
        
        val eveningRequest = PeriodicWorkRequestBuilder<EveningReminderWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(eveningDelay, TimeUnit.MILLISECONDS)
            .setConstraints(Constraints.Builder().build())
            .addTag(EVENING_WORK_TAG)
            .build()
        
        workManager.enqueueUniquePeriodicWork(
            EVENING_WORK_TAG,
            ExistingPeriodicWorkPolicy.UPDATE,
            eveningRequest
        )
    }
    
    /**
     * Calculates delay in milliseconds to the next occurrence of the specified time.
     */
    private fun calculateDelayToTime(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            
            // If the time has passed today, schedule for tomorrow
            if (before(now)) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        
        return target.timeInMillis - now.timeInMillis
    }
    
    /**
     * Cancels all scheduled reminders.
     */
    fun cancelAllReminders(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelAllWorkByTag(MORNING_WORK_TAG)
        workManager.cancelAllWorkByTag(EVENING_WORK_TAG)
    }
    
    /**
     * Shows a notification with the given title and message.
     */
    fun showNotification(context: Context, title: String, message: String, notificationId: Int) {
        // Check for notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }
        
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}

/**
 * Worker for morning reminder notifications.
 */
class MorningReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {
    
    override fun doWork(): Result {
        NotificationHelper.showNotification(
            context = applicationContext,
            title = "🔥 HARD 75 - New Day!",
            message = "Rise and grind! Time to crush your daily tasks.",
            notificationId = 1001
        )
        return Result.success()
    }
}

/**
 * Worker for evening reminder notifications.
 */
class EveningReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {
    
    override fun doWork(): Result {
        NotificationHelper.showNotification(
            context = applicationContext,
            title = "⏰ HARD 75 - Check Your Tasks",
            message = "Day's almost over. Have you completed all tasks?",
            notificationId = 1002
        )
        return Result.success()
    }
}

