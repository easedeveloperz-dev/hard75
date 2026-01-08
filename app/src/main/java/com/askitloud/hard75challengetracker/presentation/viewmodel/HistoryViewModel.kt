package com.askitloud.hard75challengetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.askitloud.hard75challengetracker.data.repository.ChallengeRepository
import com.askitloud.hard75challengetracker.presentation.state.AttemptItem
import com.askitloud.hard75challengetracker.presentation.state.GalleryUiState
import com.askitloud.hard75challengetracker.presentation.state.HistoryUiState
import com.askitloud.hard75challengetracker.presentation.state.PhotoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for history and gallery screens.
 */
class HistoryViewModel(
    private val repository: ChallengeRepository
) : ViewModel() {
    
    private val _historyState = MutableStateFlow(HistoryUiState())
    val historyState: StateFlow<HistoryUiState> = _historyState.asStateFlow()
    
    private val _galleryState = MutableStateFlow(GalleryUiState())
    val galleryState: StateFlow<GalleryUiState> = _galleryState.asStateFlow()
    
    init {
        loadHistory()
        loadGallery()
    }
    
    private fun loadHistory() {
        viewModelScope.launch {
            _historyState.value = _historyState.value.copy(isLoading = true)
            
            repository.getAllAttempts().collect { attempts ->
                val items = attempts.map { entity ->
                    AttemptItem(
                        attemptNumber = entity.attemptNumber,
                        startDate = entity.startDate,
                        endDate = entity.endDate,
                        daysCompleted = entity.daysCompleted,
                        wasSuccessful = entity.wasSuccessful,
                        failureReason = entity.failureReason
                    )
                }
                
                val totalDays = items.sumOf { it.daysCompleted }
                val successful = items.count { it.wasSuccessful }
                
                _historyState.value = HistoryUiState(
                    attempts = items,
                    totalDaysCompleted = totalDays,
                    successfulAttempts = successful,
                    isLoading = false
                )
            }
        }
    }
    
    private fun loadGallery() {
        viewModelScope.launch {
            _galleryState.value = _galleryState.value.copy(isLoading = true)
            
            repository.getAllPhotos().collect { logs ->
                val photos = logs.mapNotNull { log ->
                    log.progressPhotoPath?.let { path ->
                        PhotoItem(
                            date = log.date,
                            dayNumber = log.dayNumber,
                            photoPath = path
                        )
                    }
                }
                
                _galleryState.value = GalleryUiState(
                    photos = photos,
                    isLoading = false
                )
            }
        }
    }
}

