package com.askitloud.hard75challengetracker.data.repository

import com.askitloud.hard75challengetracker.data.local.dao.ChallengeHistoryDao
import com.askitloud.hard75challengetracker.data.local.dao.DailyLogDao
import com.askitloud.hard75challengetracker.data.local.datastore.PreferencesManager
import com.askitloud.hard75challengetracker.data.local.entity.ChallengeHistoryEntity
import com.askitloud.hard75challengetracker.data.local.entity.DailyLogEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Repository handling all challenge-related data operations.
 * Acts as single source of truth for the app.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ChallengeRepository(
    private val dailyLogDao: DailyLogDao,
    private val challengeHistoryDao: ChallengeHistoryDao,
    private val preferencesManager: PreferencesManager
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    
    // Preferences flows
    val currentAttempt: Flow<Int> = preferencesManager.currentAttempt
    val currentDay: Flow<Int> = preferencesManager.currentDay
    val totalRestarts: Flow<Int> = preferencesManager.totalRestarts
    val longestStreak: Flow<Int> = preferencesManager.longestStreak
    val isFirstLaunch: Flow<Boolean> = preferencesManager.isFirstLaunch
    val lastCompletedDate: Flow<String?> = preferencesManager.lastCompletedDate
    val showMotivationScreen: Flow<Boolean> = preferencesManager.showMotivationScreen
    
    /**
     * Get today's date formatted as string
     */
    fun getTodayDate(): String = LocalDate.now().format(dateFormatter)
    
    /**
     * Get or create today's log entry for the CURRENT attempt
     */
    suspend fun getOrCreateTodayLog(): DailyLogEntity {
        val today = getTodayDate()
        val currentAttempt = preferencesManager.currentAttempt.first()
        val currentDay = preferencesManager.currentDay.first()
        
        // Check for existing log for TODAY and CURRENT ATTEMPT
        val existingLog = dailyLogDao.getLogByDateAndAttempt(today, currentAttempt)
        
        if (existingLog != null) {
            return existingLog
        }
        
        // Create new log for today with current attempt
        val newLog = DailyLogEntity(
            date = today,
            dayNumber = currentDay,
            challengeAttempt = currentAttempt
        )
        dailyLogDao.insertOrUpdate(newLog)
        return newLog
    }
    
    /**
     * Observe today's log for the current attempt
     */
    fun observeTodayLog(): Flow<DailyLogEntity?> {
        val today = getTodayDate()
        // Combine with currentAttempt to always get the log for the current attempt
        return currentAttempt.flatMapLatest { attempt ->
            dailyLogDao.observeLogByDateAndAttempt(today, attempt)
        }
    }
    
    /**
     * Update today's log
     */
    suspend fun updateTodayLog(log: DailyLogEntity) {
        dailyLogDao.insertOrUpdate(log)
    }
    
    /**
     * Mark a task as completed and check if day is complete
     */
    suspend fun updateTask(
        followedDiet: Boolean? = null,
        workout1Completed: Boolean? = null,
        workout2Outdoor: Boolean? = null,
        waterIntakeMl: Int? = null,
        pagesRead: Int? = null,
        progressPhotoPath: String? = null,
        noAlcoholOrCheatMeals: Boolean? = null
    ): DailyLogEntity {
        val currentLog = getOrCreateTodayLog()
        
        val updatedLog = currentLog.copy(
            followedDiet = followedDiet ?: currentLog.followedDiet,
            workout1Completed = workout1Completed ?: currentLog.workout1Completed,
            workout2Outdoor = workout2Outdoor ?: currentLog.workout2Outdoor,
            waterIntakeMl = waterIntakeMl ?: currentLog.waterIntakeMl,
            pagesRead = pagesRead ?: currentLog.pagesRead,
            progressPhotoPath = progressPhotoPath ?: currentLog.progressPhotoPath,
            noAlcoholOrCheatMeals = noAlcoholOrCheatMeals ?: currentLog.noAlcoholOrCheatMeals
        )
        
        // Check if all tasks are complete
        val isComplete = checkDayComplete(updatedLog)
        val finalLog = if (isComplete && !currentLog.isCompleted) {
            updatedLog.copy(
                isCompleted = true,
                completedAt = System.currentTimeMillis()
            )
        } else {
            updatedLog.copy(isCompleted = isComplete)
        }
        
        dailyLogDao.insertOrUpdate(finalLog)
        return finalLog
    }
    
    /**
     * Check if all daily requirements are met
     */
    private fun checkDayComplete(log: DailyLogEntity): Boolean {
        return log.followedDiet &&
                log.workout1Completed &&
                log.workout2Outdoor &&
                log.waterIntakeMl >= 3700 && // 1 gallon in ml
                log.pagesRead >= 10 &&
                log.progressPhotoPath != null &&
                log.noAlcoholOrCheatMeals
    }
    
    /**
     * Complete the day and advance to next day
     */
    suspend fun completeDay(): Boolean {
        val todayLog = getOrCreateTodayLog()
        
        if (!checkDayComplete(todayLog)) {
            return false
        }
        
        val currentDay = preferencesManager.currentDay.first()
        val currentAttempt = preferencesManager.currentAttempt.first()
        
        // Update log as completed
        val completedLog = todayLog.copy(
            isCompleted = true,
            completedAt = System.currentTimeMillis()
        )
        dailyLogDao.insertOrUpdate(completedLog)
        
        // Update last completed date
        preferencesManager.setLastCompletedDate(getTodayDate())
        
        // Update longest streak if needed
        preferencesManager.updateLongestStreak(currentDay)
        
        // Advance to next day (unless we completed day 75!)
        if (currentDay < 75) {
            preferencesManager.setCurrentDay(currentDay + 1)
            // Set flag to show motivation screen
            preferencesManager.setShowMotivationScreen(true)
        } else {
            // Challenge completed!
            val history = challengeHistoryDao.getCurrentAttempt()
            history?.let {
                challengeHistoryDao.update(
                    it.copy(
                        endDate = getTodayDate(),
                        daysCompleted = 75,
                        wasSuccessful = true
                    )
                )
            }
        }
        
        return true
    }
    
    /**
     * Reset challenge due to failure
     */
    suspend fun resetChallenge(failureReason: String) {
        val currentAttempt = preferencesManager.currentAttempt.first()
        val currentDay = preferencesManager.currentDay.first()
        
        // Update current attempt history as failed
        val history = challengeHistoryDao.getCurrentAttempt()
        if (history != null) {
            challengeHistoryDao.update(
                history.copy(
                    endDate = getTodayDate(),
                    daysCompleted = currentDay - 1,
                    wasSuccessful = false,
                    failureReason = failureReason
                )
            )
        }
        
        // Reset preferences
        preferencesManager.resetChallenge()
        
        // Create new attempt history
        val newAttempt = currentAttempt + 1
        challengeHistoryDao.insert(
            ChallengeHistoryEntity(
                attemptNumber = newAttempt,
                startDate = getTodayDate(),
                endDate = null,
                daysCompleted = 0,
                wasSuccessful = false
            )
        )
        
        // Set new start date
        preferencesManager.setChallengeStartDate(getTodayDate())
    }
    
    /**
     * Start a new challenge (first time or after completion)
     */
    suspend fun startNewChallenge() {
        val attempt = preferencesManager.currentAttempt.first()
        
        // Create history entry
        challengeHistoryDao.insert(
            ChallengeHistoryEntity(
                attemptNumber = attempt,
                startDate = getTodayDate(),
                endDate = null,
                daysCompleted = 0,
                wasSuccessful = false
            )
        )
        
        preferencesManager.setChallengeStartDate(getTodayDate())
        preferencesManager.setFirstLaunchComplete()
    }
    
    /**
     * Start next day manually (user wants to continue immediately after completing a day)
     * User can only be 1 day ahead maximum
     * 
     * This creates a new log for the current day if it doesn't exist
     * (since completeDay already incremented the day number)
     */
    suspend fun startNextDay(): Boolean {
        val currentDay = preferencesManager.currentDay.first()
        val currentAttempt = preferencesManager.currentAttempt.first()
        
        // Check if user can advance (only 1 day ahead allowed)
        if (!canAdvanceToNextDay()) {
            return false
        }
        
        // Create the log for current day (which was already incremented by completeDay)
        // This essentially "starts" the new day by creating its log
        if (currentDay <= 75) {
            createLogForDay(currentDay, currentAttempt)
            return true
        }
        return false
    }
    
    /**
     * Check if user can advance to next day (max 1 day ahead)
     * 
     * User can start the next day only if:
     * 1. Current day is 75 or less
     * 2. The previous day is completed
     * 3. Current day doesn't have a log yet (not already started)
     */
    suspend fun canAdvanceToNextDay(): Boolean {
        val currentAttempt = preferencesManager.currentAttempt.first()
        val currentDay = preferencesManager.currentDay.first()
        val completedDays = dailyLogDao.getCompletedDayNumbersForAttemptSync(currentAttempt)
        
        val lastCompleted = completedDays.maxOrNull() ?: 0
        
        // User can advance if:
        // 1. Current day is 75 or less
        // 2. Previous day (currentDay - 1) is completed
        // 3. They're only 1 day ahead of last completed
        val previousDayCompleted = (currentDay - 1) in completedDays
        val notTooFarAhead = currentDay <= lastCompleted + 1
        
        return currentDay <= 75 && previousDayCompleted && notTooFarAhead
    }
    
    /**
     * Create log for a specific day
     */
    private suspend fun createLogForDay(dayNumber: Int, attempt: Int): DailyLogEntity {
        val today = getTodayDate()
        
        // Check for existing log for this day and attempt
        val existingLog = dailyLogDao.getLogByDayAndAttempt(dayNumber, attempt)
        
        if (existingLog != null) {
            return existingLog
        }
        
        // Create new log for this day
        val newLog = DailyLogEntity(
            date = today,
            dayNumber = dayNumber,
            challengeAttempt = attempt
        )
        dailyLogDao.insertOrUpdate(newLog)
        return newLog
    }
    
    /**
     * Get completed day numbers for current attempt
     */
    fun getCompletedDays(): Flow<List<Int>> {
        return currentAttempt.flatMapLatest { attempt ->
            dailyLogDao.getCompletedDayNumbersForAttempt(attempt)
        }
    }
    
    /**
     * Observe log for a specific day (for viewing/editing specific days)
     */
    fun observeDayLog(dayNumber: Int): Flow<DailyLogEntity?> {
        return currentAttempt.flatMapLatest { attempt ->
            dailyLogDao.observeLogByDayAndAttempt(dayNumber, attempt)
        }
    }
    
    /**
     * Get or create log for a specific day
     */
    suspend fun getOrCreateDayLog(dayNumber: Int): DailyLogEntity {
        val currentAttempt = preferencesManager.currentAttempt.first()
        return createLogForDay(dayNumber, currentAttempt)
    }
    
    /**
     * Update task for a specific day
     */
    suspend fun updateTaskForDay(
        dayNumber: Int,
        followedDiet: Boolean? = null,
        workout1Completed: Boolean? = null,
        workout2Outdoor: Boolean? = null,
        waterIntakeMl: Int? = null,
        pagesRead: Int? = null,
        progressPhotoPath: String? = null,
        noAlcoholOrCheatMeals: Boolean? = null
    ): DailyLogEntity {
        val currentLog = getOrCreateDayLog(dayNumber)
        
        val updatedLog = currentLog.copy(
            followedDiet = followedDiet ?: currentLog.followedDiet,
            workout1Completed = workout1Completed ?: currentLog.workout1Completed,
            workout2Outdoor = workout2Outdoor ?: currentLog.workout2Outdoor,
            waterIntakeMl = waterIntakeMl ?: currentLog.waterIntakeMl,
            pagesRead = pagesRead ?: currentLog.pagesRead,
            progressPhotoPath = progressPhotoPath ?: currentLog.progressPhotoPath,
            noAlcoholOrCheatMeals = noAlcoholOrCheatMeals ?: currentLog.noAlcoholOrCheatMeals
        )
        
        // Check if all tasks are complete
        val isComplete = checkDayComplete(updatedLog)
        val finalLog = if (isComplete && !currentLog.isCompleted) {
            updatedLog.copy(
                isCompleted = true,
                completedAt = System.currentTimeMillis()
            )
        } else {
            updatedLog.copy(isCompleted = isComplete)
        }
        
        dailyLogDao.insertOrUpdate(finalLog)
        return finalLog
    }
    
    /**
     * Check if yesterday was completed (for midnight reset logic)
     */
    suspend fun checkYesterdayCompletion(): Boolean {
        val yesterday = LocalDate.now().minusDays(1).format(dateFormatter)
        val lastCompleted = preferencesManager.lastCompletedDate.first()
        
        return lastCompleted == yesterday
    }
    
    /**
     * Get all photos for gallery
     */
    fun getAllPhotos(): Flow<List<DailyLogEntity>> = dailyLogDao.getAllPhotos()
    
    /**
     * Get all challenge attempts
     */
    fun getAllAttempts(): Flow<List<ChallengeHistoryEntity>> = challengeHistoryDao.getAllAttempts()
    
    /**
     * Clear motivation screen flag
     */
    suspend fun clearMotivationScreen() {
        preferencesManager.setShowMotivationScreen(false)
    }
}

