package com.askitloud.hard75challengetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a daily log entry for the Hard 75 Challenge.
 * Each day's progress is stored as a separate entry.
 */
@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey
    val date: String, // Format: yyyy-MM-dd
    
    val dayNumber: Int, // Current day in the challenge (1-75)
    val challengeAttempt: Int, // Which attempt this is (starts at 1, increments on reset)
    
    // Core challenge requirements
    val followedDiet: Boolean = false,
    val workout1Completed: Boolean = false,
    val workout2Outdoor: Boolean = false,
    val waterIntakeMl: Int = 0, // Track in milliliters (target: 3700ml = 1 gallon)
    val pagesRead: Int = 0, // Target: 10 pages
    val progressPhotoPath: String? = null, // Local file path to photo
    val noAlcoholOrCheatMeals: Boolean = false,
    
    // Metadata
    val isCompleted: Boolean = false, // All tasks done for the day
    val completedAt: Long? = null, // Timestamp when day was completed
    val createdAt: Long = System.currentTimeMillis()
)

