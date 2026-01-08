package com.askitloud.hard75challengetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.askitloud.hard75challengetracker.data.local.entity.DailyLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for daily log operations.
 */
@Dao
interface DailyLogDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(log: DailyLogEntity)
    
    @Update
    suspend fun update(log: DailyLogEntity)
    
    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    suspend fun getLogByDate(date: String): DailyLogEntity?
    
    @Query("SELECT * FROM daily_logs WHERE date = :date AND challengeAttempt = :attempt LIMIT 1")
    suspend fun getLogByDateAndAttempt(date: String, attempt: Int): DailyLogEntity?
    
    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    fun observeLogByDate(date: String): Flow<DailyLogEntity?>
    
    @Query("SELECT * FROM daily_logs WHERE date = :date AND challengeAttempt = :attempt LIMIT 1")
    fun observeLogByDateAndAttempt(date: String, attempt: Int): Flow<DailyLogEntity?>
    
    @Query("SELECT * FROM daily_logs WHERE challengeAttempt = :attempt ORDER BY dayNumber DESC")
    fun getLogsForAttempt(attempt: Int): Flow<List<DailyLogEntity>>
    
    @Query("SELECT * FROM daily_logs WHERE isCompleted = 1 AND challengeAttempt = :attempt ORDER BY dayNumber DESC")
    fun getCompletedLogsForAttempt(attempt: Int): Flow<List<DailyLogEntity>>
    
    @Query("SELECT MAX(dayNumber) FROM daily_logs WHERE challengeAttempt = :attempt AND isCompleted = 1")
    suspend fun getLastCompletedDayForAttempt(attempt: Int): Int?
    
    @Query("SELECT * FROM daily_logs ORDER BY date DESC LIMIT 1")
    suspend fun getLatestLog(): DailyLogEntity?
    
    @Query("SELECT * FROM daily_logs WHERE progressPhotoPath IS NOT NULL ORDER BY date DESC")
    fun getAllPhotos(): Flow<List<DailyLogEntity>>
    
    @Query("DELETE FROM daily_logs")
    suspend fun deleteAll()
    
    @Query("SELECT COUNT(*) FROM daily_logs WHERE isCompleted = 1")
    suspend fun getTotalCompletedDays(): Int
    
    @Query("SELECT dayNumber FROM daily_logs WHERE challengeAttempt = :attempt AND isCompleted = 1 ORDER BY dayNumber ASC")
    fun getCompletedDayNumbersForAttempt(attempt: Int): Flow<List<Int>>
    
    @Query("SELECT dayNumber FROM daily_logs WHERE challengeAttempt = :attempt AND isCompleted = 1 ORDER BY dayNumber ASC")
    suspend fun getCompletedDayNumbersForAttemptSync(attempt: Int): List<Int>
    
    @Query("SELECT * FROM daily_logs WHERE dayNumber = :dayNumber AND challengeAttempt = :attempt LIMIT 1")
    suspend fun getLogByDayAndAttempt(dayNumber: Int, attempt: Int): DailyLogEntity?
    
    @Query("SELECT * FROM daily_logs WHERE dayNumber = :dayNumber AND challengeAttempt = :attempt LIMIT 1")
    fun observeLogByDayAndAttempt(dayNumber: Int, attempt: Int): Flow<DailyLogEntity?>
}

