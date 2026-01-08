package com.askitloud.hard75challengetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity to track challenge attempt history.
 * Each time user fails and resets, a new entry is created.
 */
@Entity(tableName = "challenge_history")
data class ChallengeHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    
    val attemptNumber: Int,
    val startDate: String, // Format: yyyy-MM-dd
    val endDate: String?, // Null if ongoing, set when failed or completed
    val daysCompleted: Int, // How many days were completed in this attempt
    val wasSuccessful: Boolean = false, // True only if all 75 days completed
    val failureReason: String? = null, // Which task was missed
    
    val createdAt: Long = System.currentTimeMillis()
)

