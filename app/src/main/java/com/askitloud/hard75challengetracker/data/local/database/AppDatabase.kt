package com.askitloud.hard75challengetracker.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.askitloud.hard75challengetracker.data.local.dao.ChallengeHistoryDao
import com.askitloud.hard75challengetracker.data.local.dao.DailyLogDao
import com.askitloud.hard75challengetracker.data.local.entity.ChallengeHistoryEntity
import com.askitloud.hard75challengetracker.data.local.entity.DailyLogEntity

/**
 * Room database for the Hard 75 Challenge Tracker app.
 * Singleton pattern ensures only one instance exists.
 */
@Database(
    entities = [
        DailyLogEntity::class,
        ChallengeHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun challengeHistoryDao(): ChallengeHistoryDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hard75_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

