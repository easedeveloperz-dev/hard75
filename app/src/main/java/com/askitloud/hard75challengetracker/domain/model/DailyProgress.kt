package com.askitloud.hard75challengetracker.domain.model

/**
 * Domain model representing daily progress in the challenge.
 * Contains calculated fields and presentation-ready data.
 */
data class DailyProgress(
    val date: String,
    val dayNumber: Int,
    val attemptNumber: Int,
    
    // Task completion status
    val dietFollowed: Boolean,
    val workout1Done: Boolean,
    val workout2OutdoorDone: Boolean,
    val waterIntakeMl: Int,
    val pagesRead: Int,
    val hasProgressPhoto: Boolean,
    val noCheatOrAlcohol: Boolean,
    
    // Calculated fields
    val waterProgress: Float, // 0.0 to 1.0
    val readingProgress: Float, // 0.0 to 1.0
    val overallProgress: Float, // 0.0 to 1.0 (tasks completed / total tasks)
    val isComplete: Boolean,
    val tasksCompleted: Int,
    val totalTasks: Int
) {
    companion object {
        const val WATER_TARGET_ML = 3700 // 1 gallon
        const val PAGES_TARGET = 10
        const val TOTAL_TASKS = 7
    }
}

/**
 * Extension function to calculate water progress percentage
 */
fun Int.toWaterProgress(): Float = (this.toFloat() / DailyProgress.WATER_TARGET_ML).coerceIn(0f, 1f)

/**
 * Extension function to calculate reading progress percentage
 */
fun Int.toReadingProgress(): Float = (this.toFloat() / DailyProgress.PAGES_TARGET).coerceIn(0f, 1f)

