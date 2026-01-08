package com.askitloud.hard75challengetracker.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.askitloud.hard75challengetracker.data.local.database.AppDatabase
import com.askitloud.hard75challengetracker.data.local.datastore.PreferencesManager
import com.askitloud.hard75challengetracker.data.repository.ChallengeRepository

/**
 * Factory for creating ViewModels with dependencies.
 * Manual dependency injection approach for simplicity.
 */
class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val database = AppDatabase.getInstance(context)
        val preferencesManager = PreferencesManager(context)
        val repository = ChallengeRepository(
            dailyLogDao = database.dailyLogDao(),
            challengeHistoryDao = database.challengeHistoryDao(),
            preferencesManager = preferencesManager
        )
        
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                DashboardViewModel(repository) as T
            }
            modelClass.isAssignableFrom(HistoryViewModel::class.java) -> {
                HistoryViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

