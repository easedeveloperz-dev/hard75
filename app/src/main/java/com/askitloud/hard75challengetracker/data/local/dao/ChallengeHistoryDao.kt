package com.askitloud.hard75challengetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.askitloud.hard75challengetracker.data.local.entity.ChallengeHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for challenge history operations.
 */
@Dao
interface ChallengeHistoryDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: ChallengeHistoryEntity): Long
    
    @Update
    suspend fun update(history: ChallengeHistoryEntity)
    
    @Query("SELECT * FROM challenge_history ORDER BY attemptNumber DESC LIMIT 1")
    suspend fun getCurrentAttempt(): ChallengeHistoryEntity?
    
    @Query("SELECT * FROM challenge_history ORDER BY attemptNumber DESC LIMIT 1")
    fun observeCurrentAttempt(): Flow<ChallengeHistoryEntity?>
    
    @Query("SELECT * FROM challenge_history ORDER BY attemptNumber DESC")
    fun getAllAttempts(): Flow<List<ChallengeHistoryEntity>>
    
    @Query("SELECT COUNT(*) FROM challenge_history")
    suspend fun getTotalAttempts(): Int
    
    @Query("SELECT MAX(daysCompleted) FROM challenge_history")
    suspend fun getLongestStreak(): Int?
    
    @Query("SELECT MAX(daysCompleted) FROM challenge_history")
    fun observeLongestStreak(): Flow<Int?>
    
    @Query("SELECT * FROM challenge_history WHERE wasSuccessful = 1")
    fun getSuccessfulAttempts(): Flow<List<ChallengeHistoryEntity>>
}

