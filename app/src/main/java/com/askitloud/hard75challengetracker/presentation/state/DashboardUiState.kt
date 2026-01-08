package com.askitloud.hard75challengetracker.presentation.state

import com.askitloud.hard75challengetracker.domain.model.Quote

/**
 * UI state for the main dashboard screen.
 */
data class DashboardUiState(
    val isLoading: Boolean = true,
    
    // Challenge stats
    val currentDay: Int = 1,
    val currentAttempt: Int = 1,
    val totalRestarts: Int = 0,
    val longestStreak: Int = 0,
    val challengeProgress: Float = 0f,
    
    // Today's tasks
    val dietFollowed: Boolean = false,
    val workout1Done: Boolean = false,
    val workout2OutdoorDone: Boolean = false,
    val waterIntakeMl: Int = 0,
    val pagesRead: Int = 0,
    val hasProgressPhoto: Boolean = false,
    val photoPath: String? = null,
    val noCheatOrAlcohol: Boolean = false,
    
    // Calculated
    val waterProgress: Float = 0f,
    val readingProgress: Float = 0f,
    val tasksCompleted: Int = 0,
    val isDayComplete: Boolean = false,
    val isChallengeComplete: Boolean = false,
    
    // 75-day calendar grid
    val completedDays: List<Int> = emptyList(),
    val showCalendarGrid: Boolean = false,
    val viewingDayNumber: Int = 0, // For viewing a specific day (0 = today)
    val canAdvanceDay: Boolean = false, // Whether user can start next day
    
    // Navigation flags
    val showMotivationScreen: Boolean = false,
    val showFailureScreen: Boolean = false,
    val failureReason: String = "",
    
    // First launch
    val isFirstLaunch: Boolean = true
) {
    companion object {
        const val WATER_TARGET_ML = 3700
        const val PAGES_TARGET = 10
        const val TOTAL_DAYS = 75
    }
}

/**
 * UI state for the motivation celebration screen
 */
data class MotivationUiState(
    val dayCompleted: Int = 0,
    val quote: Quote = Quote("", ""),
    val streakMessage: String = "",
    val isVisible: Boolean = false
)

/**
 * UI state for the failure/reset screen
 */
data class FailureUiState(
    val daysLost: Int = 0,
    val failedTask: String = "",
    val attemptNumber: Int = 0,
    val longestStreak: Int = 0,
    val isVisible: Boolean = false
)

/**
 * UI state for photo gallery
 */
data class GalleryUiState(
    val photos: List<PhotoItem> = emptyList(),
    val isLoading: Boolean = false
)

data class PhotoItem(
    val date: String,
    val dayNumber: Int,
    val photoPath: String
)

/**
 * UI state for history/stats screen
 */
data class HistoryUiState(
    val attempts: List<AttemptItem> = emptyList(),
    val totalDaysCompleted: Int = 0,
    val successfulAttempts: Int = 0,
    val isLoading: Boolean = false
)

data class AttemptItem(
    val attemptNumber: Int,
    val startDate: String,
    val endDate: String?,
    val daysCompleted: Int,
    val wasSuccessful: Boolean,
    val failureReason: String?
)

