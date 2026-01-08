package com.askitloud.hard75challengetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.askitloud.hard75challengetracker.data.repository.ChallengeRepository
import com.askitloud.hard75challengetracker.domain.model.MotivationalQuotes
import com.askitloud.hard75challengetracker.presentation.state.DashboardUiState
import com.askitloud.hard75challengetracker.presentation.state.FailureUiState
import com.askitloud.hard75challengetracker.presentation.state.MotivationUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * ViewModel for the main dashboard screen.
 * Handles all business logic for daily tracking.
 */
class DashboardViewModel(
    private val repository: ChallengeRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    private val _motivationState = MutableStateFlow(MotivationUiState())
    val motivationState: StateFlow<MotivationUiState> = _motivationState.asStateFlow()
    
    private val _failureState = MutableStateFlow(FailureUiState())
    val failureState: StateFlow<FailureUiState> = _failureState.asStateFlow()
    
    init {
        loadDashboardData()
        checkMidnightReset()
    }
    
    /**
     * Load all dashboard data and observe changes
     */
    private fun loadDashboardData() {
        viewModelScope.launch {
            // Combine all data sources INCLUDING isFirstLaunch and completedDays
            combine(
                repository.currentDay,
                repository.currentAttempt,
                repository.totalRestarts,
                repository.longestStreak,
                repository.observeTodayLog(),
                repository.isFirstLaunch,
                repository.getCompletedDays()
            ) { values ->
                val currentDay = values[0] as Int
                val attempt = values[1] as Int
                val restarts = values[2] as Int
                val streak = values[3] as Int
                @Suppress("UNCHECKED_CAST")
                val todayLog = values[4] as? com.askitloud.hard75challengetracker.data.local.entity.DailyLogEntity
                val isFirstLaunch = values[5] as Boolean
                @Suppress("UNCHECKED_CAST")
                val completedDays = values[6] as List<Int>
                
                val waterProgress = (todayLog?.waterIntakeMl?.toFloat() ?: 0f) / DashboardUiState.WATER_TARGET_ML
                val readingProgress = (todayLog?.pagesRead?.toFloat() ?: 0f) / DashboardUiState.PAGES_TARGET
                
                // Count completed tasks
                var tasksCompleted = 0
                if (todayLog?.followedDiet == true) tasksCompleted++
                if (todayLog?.workout1Completed == true) tasksCompleted++
                if (todayLog?.workout2Outdoor == true) tasksCompleted++
                if ((todayLog?.waterIntakeMl ?: 0) >= DashboardUiState.WATER_TARGET_ML) tasksCompleted++
                if ((todayLog?.pagesRead ?: 0) >= DashboardUiState.PAGES_TARGET) tasksCompleted++
                if (todayLog?.progressPhotoPath != null) tasksCompleted++
                if (todayLog?.noAlcoholOrCheatMeals == true) tasksCompleted++
                
                // Calculate if user can advance (1 day ahead max)
                // User can advance if previous day is completed
                val lastCompleted = completedDays.maxOrNull() ?: 0
                val previousDayCompleted = (currentDay - 1) in completedDays
                val canAdvance = currentDay <= 75 && previousDayCompleted && currentDay <= lastCompleted + 1
                
                DashboardUiState(
                    isLoading = false,
                    isFirstLaunch = isFirstLaunch,
                    currentDay = currentDay,
                    currentAttempt = attempt,
                    totalRestarts = restarts,
                    longestStreak = streak,
                    challengeProgress = currentDay.toFloat() / DashboardUiState.TOTAL_DAYS,
                    dietFollowed = todayLog?.followedDiet ?: false,
                    workout1Done = todayLog?.workout1Completed ?: false,
                    workout2OutdoorDone = todayLog?.workout2Outdoor ?: false,
                    waterIntakeMl = todayLog?.waterIntakeMl ?: 0,
                    pagesRead = todayLog?.pagesRead ?: 0,
                    hasProgressPhoto = todayLog?.progressPhotoPath != null,
                    photoPath = todayLog?.progressPhotoPath,
                    noCheatOrAlcohol = todayLog?.noAlcoholOrCheatMeals ?: false,
                    waterProgress = waterProgress.coerceIn(0f, 1f),
                    readingProgress = readingProgress.coerceIn(0f, 1f),
                    tasksCompleted = tasksCompleted,
                    isDayComplete = todayLog?.isCompleted ?: false,
                    isChallengeComplete = currentDay > 75,
                    completedDays = completedDays,
                    canAdvanceDay = canAdvance,
                    showCalendarGrid = currentDay > 75 // Show grid when challenge complete
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
        
        // Check for motivation screen flag
        viewModelScope.launch {
            repository.showMotivationScreen.collect { show ->
                if (show) {
                    val currentDay = repository.currentDay.first()
                    showMotivationScreen(currentDay - 1) // Show for completed day
                }
            }
        }
    }
    
    /**
     * Check if we missed yesterday and need to reset
     */
    private fun checkMidnightReset() {
        viewModelScope.launch {
            val lastCompleted = repository.lastCompletedDate.first()
            val today = LocalDate.now()
            
            if (lastCompleted != null) {
                val lastDate = LocalDate.parse(lastCompleted, DateTimeFormatter.ISO_LOCAL_DATE)
                val daysBetween = ChronoUnit.DAYS.between(lastDate, today)
                
                // If more than 1 day has passed, user missed a day
                if (daysBetween > 1) {
                    val currentDay = repository.currentDay.first()
                    triggerFailure("Missed a day - no daily log completed", currentDay)
                }
            }
        }
    }
    
    /**
     * Start the challenge (first time)
     */
    fun startChallenge() {
        viewModelScope.launch {
            // Immediately update UI state to show dashboard
            _uiState.value = _uiState.value.copy(isFirstLaunch = false)
            
            // Then persist to database
            repository.startNewChallenge()
            repository.getOrCreateTodayLog()
        }
    }
    
    /**
     * Update diet task
     */
    fun updateDietFollowed(followed: Boolean) {
        viewModelScope.launch {
            repository.updateTask(followedDiet = followed)
        }
    }
    
    /**
     * Update workout 1 task
     */
    fun updateWorkout1(completed: Boolean) {
        viewModelScope.launch {
            repository.updateTask(workout1Completed = completed)
        }
    }
    
    /**
     * Update workout 2 outdoor task
     */
    fun updateWorkout2Outdoor(completed: Boolean) {
        viewModelScope.launch {
            repository.updateTask(workout2Outdoor = completed)
        }
    }
    
    /**
     * Update water intake
     */
    fun updateWaterIntake(ml: Int) {
        viewModelScope.launch {
            repository.updateTask(waterIntakeMl = ml)
        }
    }
    
    /**
     * Add water intake incrementally
     */
    fun addWater(ml: Int) {
        viewModelScope.launch {
            val current = _uiState.value.waterIntakeMl
            val newValue = (current + ml).coerceIn(0, 5000)
            repository.updateTask(waterIntakeMl = newValue)
        }
    }
    
    /**
     * Update pages read
     */
    fun updatePagesRead(pages: Int) {
        viewModelScope.launch {
            repository.updateTask(pagesRead = pages)
        }
    }
    
    /**
     * Add pages incrementally
     */
    fun addPages(pages: Int) {
        viewModelScope.launch {
            val current = _uiState.value.pagesRead
            val newValue = (current + pages).coerceIn(0, 100)
            repository.updateTask(pagesRead = newValue)
        }
    }
    
    /**
     * Set progress photo path
     */
    fun setProgressPhoto(path: String) {
        viewModelScope.launch {
            repository.updateTask(progressPhotoPath = path)
        }
    }
    
    /**
     * Update no alcohol/cheat meals
     */
    fun updateNoCheatOrAlcohol(followed: Boolean) {
        viewModelScope.launch {
            repository.updateTask(noAlcoholOrCheatMeals = followed)
        }
    }
    
    /**
     * Complete the day
     */
    fun completeDay() {
        viewModelScope.launch {
            val success = repository.completeDay()
            if (success) {
                val currentDay = repository.currentDay.first()
                showMotivationScreen(currentDay - 1)
            }
        }
    }
    
    /**
     * Start next day manually (user wants to continue immediately)
     * Only allows 1 day advance maximum
     */
    fun startNextDay() {
        viewModelScope.launch {
            val success = repository.startNextDay()
            if (!success) {
                // Could show a message that user can only advance 1 day
                // For now, silently ignore
            }
        }
    }
    
    /**
     * Toggle calendar grid visibility
     */
    fun toggleCalendarGrid() {
        _uiState.value = _uiState.value.copy(
            showCalendarGrid = !_uiState.value.showCalendarGrid
        )
    }
    
    /**
     * Show calendar grid
     */
    fun showCalendarGrid() {
        _uiState.value = _uiState.value.copy(showCalendarGrid = true)
    }
    
    /**
     * Hide calendar grid and return to current day
     */
    fun hideCalendarGrid() {
        _uiState.value = _uiState.value.copy(showCalendarGrid = false)
    }
    
    /**
     * Manually reset challenge (user admits failure)
     */
    fun manualReset(reason: String) {
        viewModelScope.launch {
            val currentDay = repository.currentDay.first()
            triggerFailure(reason, currentDay)
        }
    }
    
    /**
     * Trigger failure and show failure screen
     */
    private suspend fun triggerFailure(reason: String, daysLost: Int) {
        val attempt = repository.currentAttempt.first()
        val streak = repository.longestStreak.first()
        
        _failureState.value = FailureUiState(
            daysLost = daysLost - 1,
            failedTask = reason,
            attemptNumber = attempt,
            longestStreak = streak,
            isVisible = true
        )
        
        _uiState.value = _uiState.value.copy(
            showFailureScreen = true,
            failureReason = reason
        )
    }
    
    /**
     * Confirm restart after failure
     */
    fun confirmRestart() {
        viewModelScope.launch {
            val reason = _failureState.value.failedTask
            repository.resetChallenge(reason)
            repository.getOrCreateTodayLog()
            
            _failureState.value = _failureState.value.copy(isVisible = false)
            _uiState.value = _uiState.value.copy(showFailureScreen = false)
        }
    }
    
    /**
     * Show motivation screen with quote
     */
    private fun showMotivationScreen(completedDay: Int) {
        val quote = MotivationalQuotes.getQuoteForDay(completedDay)
        val streakMessage = when {
            completedDay >= 70 -> "FINAL STRETCH! 🔥"
            completedDay >= 50 -> "UNSTOPPABLE! 💪"
            completedDay >= 30 -> "HALFWAY WARRIOR!"
            completedDay >= 14 -> "TWO WEEKS STRONG!"
            completedDay >= 7 -> "ONE WEEK DOWN!"
            completedDay >= 3 -> "BUILDING MOMENTUM!"
            else -> "EVERY DAY COUNTS!"
        }
        
        _motivationState.value = MotivationUiState(
            dayCompleted = completedDay,
            quote = quote,
            streakMessage = streakMessage,
            isVisible = true
        )
    }
    
    /**
     * Dismiss motivation screen
     */
    fun dismissMotivation() {
        viewModelScope.launch {
            repository.clearMotivationScreen()
            _motivationState.value = _motivationState.value.copy(isVisible = false)
        }
    }
}

