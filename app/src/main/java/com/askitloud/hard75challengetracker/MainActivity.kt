package com.askitloud.hard75challengetracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.askitloud.hard75challengetracker.presentation.viewmodel.DashboardViewModel
import com.askitloud.hard75challengetracker.presentation.viewmodel.HistoryViewModel
import com.askitloud.hard75challengetracker.presentation.viewmodel.ViewModelFactory
import com.askitloud.hard75challengetracker.ui.navigation.Hard75NavHost
import com.askitloud.hard75challengetracker.ui.theme.DeepBlack
import com.askitloud.hard75challengetracker.ui.theme.Hard75ChallengeTrackerTheme
import com.askitloud.hard75challengetracker.util.NotificationHelper
import com.askitloud.hard75challengetracker.util.PhotoHelper
import java.io.File

/**
 * Main Activity for Hard 75 Challenge Tracker.
 * Handles navigation, camera capture, and permissions.
 */
class MainActivity : ComponentActivity() {
    
    // ViewModels
    private lateinit var dashboardViewModel: DashboardViewModel
    private lateinit var historyViewModel: HistoryViewModel
    
    // Photo capture state
    private var currentPhotoFile: File? = null
    
    // Camera launcher
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoFile != null) {
            dashboardViewModel.setProgressPhoto(currentPhotoFile!!.absolutePath)
        }
    }
    
    // Camera permission launcher
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCamera()
        }
    }
    
    // Notification permission launcher (for Android 13+)
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            NotificationHelper.scheduleDailyReminders(this)
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen before super.onCreate
        installSplashScreen()
        
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize ViewModels
        val factory = ViewModelFactory(applicationContext)
        dashboardViewModel = ViewModelProvider(this, factory)[DashboardViewModel::class.java]
        historyViewModel = ViewModelProvider(this, factory)[HistoryViewModel::class.java]
        
        // Setup notifications
        setupNotifications()
        
        setContent {
            Hard75ChallengeTrackerTheme {
                val navController = rememberNavController()
                
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DeepBlack
                ) {
                    Hard75NavHost(
                        navController = navController,
                        dashboardViewModel = dashboardViewModel,
                        historyViewModel = historyViewModel,
                        onTakePhoto = { requestCameraPermissionAndCapture() }
                    )
                }
            }
        }
    }
    
    /**
     * Sets up notification channel and schedules reminders.
     */
    private fun setupNotifications() {
        NotificationHelper.createNotificationChannel(this)
        
        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                NotificationHelper.scheduleDailyReminders(this)
            }
        } else {
            NotificationHelper.scheduleDailyReminders(this)
        }
    }
    
    /**
     * Requests camera permission and launches camera if granted.
     */
    private fun requestCameraPermissionAndCapture() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                launchCamera()
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }
    
    /**
     * Creates a photo file and launches the camera.
     */
    private fun launchCamera() {
        val photoData = PhotoHelper.createPhotoFile(this)
        if (photoData != null) {
            currentPhotoFile = photoData.first
            cameraLauncher.launch(photoData.second)
        }
    }
}
