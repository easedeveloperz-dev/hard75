package com.askitloud.hard75challengetracker.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property for DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "hard75_preferences")

/**
 * Manages app preferences using DataStore.
 * Handles settings, notification preferences, and quick access data.
 */
class PreferencesManager(private val context: Context) {
    
    companion object {
        // Challenge state keys
        private val CURRENT_ATTEMPT = intPreferencesKey("current_attempt")
        private val CURRENT_DAY = intPreferencesKey("current_day")
        private val CHALLENGE_START_DATE = stringPreferencesKey("challenge_start_date")
        private val LAST_COMPLETED_DATE = stringPreferencesKey("last_completed_date")
        
        // Notification keys
        private val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val MORNING_REMINDER_TIME = longPreferencesKey("morning_reminder_time")
        private val EVENING_REMINDER_TIME = longPreferencesKey("evening_reminder_time")
        
        // Stats keys
        private val TOTAL_RESTARTS = intPreferencesKey("total_restarts")
        private val LONGEST_STREAK = intPreferencesKey("longest_streak")
        
        // App state
        private val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
        private val SHOW_MOTIVATION_SCREEN = booleanPreferencesKey("show_motivation_screen")
    }
    
    // Current attempt number
    val currentAttempt: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[CURRENT_ATTEMPT] ?: 1
    }
    
    suspend fun setCurrentAttempt(attempt: Int) {
        context.dataStore.edit { prefs ->
            prefs[CURRENT_ATTEMPT] = attempt
        }
    }
    
    // Current day in challenge
    val currentDay: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[CURRENT_DAY] ?: 1
    }
    
    suspend fun setCurrentDay(day: Int) {
        context.dataStore.edit { prefs ->
            prefs[CURRENT_DAY] = day
        }
    }
    
    // Challenge start date
    val challengeStartDate: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[CHALLENGE_START_DATE]
    }
    
    suspend fun setChallengeStartDate(date: String) {
        context.dataStore.edit { prefs ->
            prefs[CHALLENGE_START_DATE] = date
        }
    }
    
    // Last completed date
    val lastCompletedDate: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[LAST_COMPLETED_DATE]
    }
    
    suspend fun setLastCompletedDate(date: String) {
        context.dataStore.edit { prefs ->
            prefs[LAST_COMPLETED_DATE] = date
        }
    }
    
    // Notifications enabled
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[NOTIFICATIONS_ENABLED] ?: true
    }
    
    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[NOTIFICATIONS_ENABLED] = enabled
        }
    }
    
    // Total restarts
    val totalRestarts: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[TOTAL_RESTARTS] ?: 0
    }
    
    suspend fun incrementRestarts() {
        context.dataStore.edit { prefs ->
            val current = prefs[TOTAL_RESTARTS] ?: 0
            prefs[TOTAL_RESTARTS] = current + 1
        }
    }
    
    // Longest streak
    val longestStreak: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[LONGEST_STREAK] ?: 0
    }
    
    suspend fun updateLongestStreak(streak: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[LONGEST_STREAK] ?: 0
            if (streak > current) {
                prefs[LONGEST_STREAK] = streak
            }
        }
    }
    
    // First launch
    val isFirstLaunch: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[IS_FIRST_LAUNCH] ?: true
    }
    
    suspend fun setFirstLaunchComplete() {
        context.dataStore.edit { prefs ->
            prefs[IS_FIRST_LAUNCH] = false
        }
    }
    
    // Show motivation screen flag
    val showMotivationScreen: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SHOW_MOTIVATION_SCREEN] ?: false
    }
    
    suspend fun setShowMotivationScreen(show: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[SHOW_MOTIVATION_SCREEN] = show
        }
    }
    
    // Reset all challenge data (for full restart)
    suspend fun resetChallenge() {
        context.dataStore.edit { prefs ->
            val currentAttempt = prefs[CURRENT_ATTEMPT] ?: 1
            val currentDay = prefs[CURRENT_DAY] ?: 1
            val longestStreak = prefs[LONGEST_STREAK] ?: 0
            
            // Update longest streak if current was better
            if (currentDay > longestStreak) {
                prefs[LONGEST_STREAK] = currentDay
            }
            
            // Increment attempt and restart counters
            prefs[CURRENT_ATTEMPT] = currentAttempt + 1
            prefs[TOTAL_RESTARTS] = (prefs[TOTAL_RESTARTS] ?: 0) + 1
            prefs[CURRENT_DAY] = 1
            prefs.remove(CHALLENGE_START_DATE)
            prefs.remove(LAST_COMPLETED_DATE)
        }
    }
}

