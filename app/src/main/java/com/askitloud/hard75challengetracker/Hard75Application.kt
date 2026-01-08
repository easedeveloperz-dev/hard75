package com.askitloud.hard75challengetracker

import android.app.Application
import com.askitloud.hard75challengetracker.util.NotificationHelper

/**
 * Application class for Hard 75 Challenge Tracker.
 * Initializes app-wide components.
 */
class Hard75Application : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Create notification channel on app startup
        NotificationHelper.createNotificationChannel(this)
    }
}

