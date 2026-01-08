package com.askitloud.hard75challengetracker.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Broadcast receiver to reschedule notifications after device reboot.
 */
class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Reschedule daily reminders after boot
            NotificationHelper.createNotificationChannel(context)
            NotificationHelper.scheduleDailyReminders(context)
        }
    }
}

