package com.askitloud.hard75challengetracker.domain.model

/**
 * Domain model for overall challenge statistics.
 */
data class ChallengeStats(
    val currentDay: Int,
    val currentAttempt: Int,
    val totalRestarts: Int,
    val longestStreak: Int,
    val challengeProgress: Float, // 0.0 to 1.0 (currentDay / 75)
    val isChallengComplete: Boolean
) {
    companion object {
        const val TOTAL_DAYS = 75
    }
}

