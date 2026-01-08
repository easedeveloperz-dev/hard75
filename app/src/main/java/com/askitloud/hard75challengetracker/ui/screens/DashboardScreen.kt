package com.askitloud.hard75challengetracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NaturePeople
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import com.askitloud.hard75challengetracker.presentation.state.DashboardUiState
import com.askitloud.hard75challengetracker.presentation.viewmodel.DashboardViewModel
import com.askitloud.hard75challengetracker.ui.components.CalendarGrid75Days
import com.askitloud.hard75challengetracker.ui.components.CheckboxTaskCard
import com.askitloud.hard75challengetracker.ui.components.CompactProgressHeader
import com.askitloud.hard75challengetracker.ui.components.PhotoTaskCard
import com.askitloud.hard75challengetracker.ui.components.ProgressTaskCard
import com.askitloud.hard75challengetracker.ui.components.WaterTaskCard
import com.askitloud.hard75challengetracker.ui.components.ReadingTaskCard
import com.askitloud.hard75challengetracker.domain.model.MotivationalQuotes
import com.askitloud.hard75challengetracker.ui.theme.DarkCard
import com.askitloud.hard75challengetracker.ui.theme.DeepBlack
import com.askitloud.hard75challengetracker.ui.theme.ErrorRed
import com.askitloud.hard75challengetracker.ui.theme.FireOrange
import com.askitloud.hard75challengetracker.ui.theme.ReadingPurple
import com.askitloud.hard75challengetracker.ui.theme.SuccessGreen
import com.askitloud.hard75challengetracker.ui.theme.TextPrimary
import com.askitloud.hard75challengetracker.ui.theme.TextSecondary
import com.askitloud.hard75challengetracker.ui.theme.WaterBlue

/**
 * Main dashboard screen showing daily progress and task checklist.
 */
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onTakePhoto: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DeepBlack,
                        DeepBlack.copy(alpha = 0.95f),
                        DeepBlack
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        if (uiState.isFirstLaunch) {
            WelcomeContent(
                onStartChallenge = { viewModel.startChallenge() }
            )
        } else {
            DashboardContent(
                uiState = uiState,
                viewModel = viewModel,
                onTakePhoto = onTakePhoto,
                onNavigateToHistory = onNavigateToHistory
            )
        }
    }
}

@Composable
private fun WelcomeContent(
    onStartChallenge: () -> Unit
) {
    // Animation states
    val logoVisible = remember { MutableTransitionState(false) }
    val contentVisible = remember { MutableTransitionState(false) }
    val buttonVisible = remember { MutableTransitionState(false) }
    
    // Rules confirmation dialog state
    var showRulesConfirmation by remember { mutableStateOf(false) }
    
    // Get a random quote for the welcome screen
    val welcomeQuote = remember { MotivationalQuotes.getRandomQuote() }
    
    // One-time rules confirmation dialog
    if (showRulesConfirmation) {
        RulesConfirmationDialog(
            onConfirm = {
                showRulesConfirmation = false
                onStartChallenge()
            },
            onDismiss = { showRulesConfirmation = false }
        )
    }
    
    LaunchedEffect(Unit) {
        logoVisible.targetState = true
        kotlinx.coroutines.delay(300)
        contentVisible.targetState = true
        kotlinx.coroutines.delay(300)
        buttonVisible.targetState = true
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.3f))
        
        // Logo and Title
        AnimatedVisibility(
            visibleState = logoVisible,
            enter = scaleIn(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeIn()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "🔥",
                    fontSize = 48.sp
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "HARD",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        color = FireOrange
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "75",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Motivational Quote - Fix #4: Larger attribution text
        AnimatedVisibility(
            visibleState = logoVisible,
            enter = fadeIn(tween(600))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text(
                    text = "\"${welcomeQuote.text}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "— ${welcomeQuote.author}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB0B0B0),
                    fontWeight = FontWeight.Medium
                )
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // Compact rules grid
        AnimatedVisibility(
            visibleState = contentVisible,
            enter = fadeIn(tween(400))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkCard)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "COMPLETE DAILY:",
                    style = MaterialTheme.typography.labelSmall,
                    color = FireOrange,
                    letterSpacing = 1.sp
                )
                
                // Row 1 - Fix #1: Reduce orange, use distinct colors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactRuleChip(Icons.Default.Fastfood, "Diet", SuccessGreen, Modifier.weight(1f))
                    CompactRuleChip(Icons.Default.FitnessCenter, "2 Workouts", Color(0xFF64B5F6), Modifier.weight(1f))
                }
                
                // Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactRuleChip(Icons.Default.WaterDrop, "1 Gallon", WaterBlue, Modifier.weight(1f))
                    CompactRuleChip(Icons.Default.MenuBook, "10 Pages", ReadingPurple, Modifier.weight(1f))
                }
                
                // Row 3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactRuleChip(Icons.Default.PhotoCamera, "Photo", Color(0xFF90A4AE), Modifier.weight(1f))
                    CompactRuleChip(Icons.Default.LocalBar, "No Alcohol", ErrorRed, Modifier.weight(1f))
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Warning text
        AnimatedVisibility(
            visibleState = contentVisible,
            enter = fadeIn(tween(500))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ErrorRed.copy(alpha = 0.1f))
                    .border(1.dp, ErrorRed.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "⚠️", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Miss ANY task = Restart from Day 1",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "No exceptions. No excuses.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Fix #5: Info tooltip for new users
        AnimatedVisibility(
            visibleState = contentVisible,
            enter = fadeIn(tween(600))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A1A1A))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "ℹ️", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "New day unlocks at midnight • Complete all 7 tasks daily",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.8f)
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Start Button - Shows rules confirmation first
        AnimatedVisibility(
            visibleState = buttonVisible,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                initialOffsetY = { it }
            ) + fadeIn()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = { showRulesConfirmation = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FireOrange
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = "🔥 START DAY 1",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "75 days to transform your life",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CompactRuleChip(
    icon: ImageVector,
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary
        )
    }
}

@Composable
private fun DashboardContent(
    uiState: DashboardUiState,
    viewModel: DashboardViewModel,
    onTakePhoto: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    // State for reset confirmation dialog
    var showResetDialog by remember { mutableStateOf(false) }
    
    // Reset confirmation dialog
    if (showResetDialog) {
        ResetConfirmationDialog(
            daysLost = uiState.currentDay - 1,
            onConfirm = {
                showResetDialog = false
                viewModel.manualReset("Manual reset - user admitted failure")
            },
            onDismiss = { showResetDialog = false }
        )
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Show calendar grid or normal view
        if (uiState.showCalendarGrid) {
            // Full 75-day calendar grid
            CalendarGridContent(
                uiState = uiState,
                onBackToToday = { viewModel.hideCalendarGrid() },
                onDayClick = { dayNumber ->
                    // For now, just go back to today view
                    // Could expand to view specific day details
                    viewModel.hideCalendarGrid()
                },
                modifier = Modifier.weight(1f)
            )
        } else {
            Spacer(modifier = Modifier.height(12.dp))
            
            // Show challenge complete screen or normal dashboard
            if (uiState.isChallengeComplete) {
                // Challenge Complete - Show celebration with calendar
                ChallengeCompleteContent(
                    completedDays = uiState.completedDays,
                    onViewCalendar = { viewModel.showCalendarGrid() },
                    modifier = Modifier.weight(1f)
                )
            } else {
                // Compact Progress Header with ring and stats
                CompactProgressHeader(
                    currentDay = uiState.currentDay,
                    tasksCompleted = uiState.tasksCompleted,
                    totalTasks = 7,
                    currentAttempt = uiState.currentAttempt,
                    longestStreak = uiState.longestStreak,
                    onCalendarClick = { viewModel.showCalendarGrid() }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Day Complete Banner (if completed)
                if (uiState.isDayComplete) {
                    DayCompleteBanner(
                        currentDay = uiState.currentDay,
                        completedDays = uiState.completedDays,
                        onViewCalendar = { viewModel.showCalendarGrid() }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                
                // Always show checklist (tasks will show as completed)
                ChecklistContent(
                    uiState = uiState,
                    viewModel = viewModel,
                    onTakePhoto = onTakePhoto,
                    modifier = Modifier.weight(1f)
                )
                
                // Bottom buttons
                Column {
                    // Complete Day Button (only if all tasks done but not yet completed)
                    if (uiState.tasksCompleted == 7 && !uiState.isDayComplete) {
                        Button(
                            onClick = { viewModel.completeDay() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SuccessGreen
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = "✓ COMPLETE DAY ${uiState.currentDay}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    // Fix #3: Reset button moved to overflow-style, harder to tap
                    // Only show after 3 seconds of being on screen OR via settings
                    if (!uiState.isDayComplete) {
                        var showResetOption by remember { mutableStateOf(false) }
                        
                        if (!showResetOption) {
                            // Collapsed state - subtle "more options" style
                            Text(
                                text = "•••",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showResetOption = true }
                                    .padding(vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        } else {
                            // Expanded state - shows reset option with warning
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1A1A1A))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Need to restart?",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Cancel - more prominent
                                    Text(
                                        text = "Cancel",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                            .clickable { showResetOption = false }
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                    // Reset - less prominent, requires confirmation
                                    Text(
                                        text = "I failed - Reset",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ErrorRed.copy(alpha = 0.7f),
                                        modifier = Modifier
                                            .clickable { 
                                                showResetOption = false
                                                showResetDialog = true 
                                            }
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

/**
 * Banner shown when day is complete - stays on checklist with message
 * Uses completedDays list to get the actual completed day number
 */
@Composable
private fun DayCompleteBanner(
    currentDay: Int,
    completedDays: List<Int>,
    onViewCalendar: () -> Unit
) {
    // Get the actual completed day from the list (most recent)
    val completedDay = completedDays.maxOrNull() ?: currentDay
    val nextDay = completedDay + 1
    val daysRemaining = 75 - completedDay
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Success Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            SuccessGreen.copy(alpha = 0.2f),
                            SuccessGreen.copy(alpha = 0.1f)
                        )
                    )
                )
                .border(1.dp, SuccessGreen.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "🏆", fontSize = 32.sp)
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DAY $completedDay COMPLETE!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SuccessGreen
                )
                Text(
                    text = if (completedDay >= 75) 
                        "🎉 You've completed the Hard 75 Challenge!" 
                    else 
                        "Great work! Come back tomorrow for Day $nextDay",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        
        // Calendar Preview Button - Fix #1: Use gray instead of orange
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1E1E1E))
                .clickable { onViewCalendar() }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "📅", fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "VIEW YOUR JOURNEY",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${completedDays.size}/75 days • $daysRemaining to go",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            
            // Mini progress - Use green for completion
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SuccessGreen.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${(completedDays.size * 100 / 75)}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = SuccessGreen,
                    fontSize = 10.sp
                )
            }
        }
        
        // Tomorrow reminder with guidance - Fix #5: Info about next day unlock
        if (completedDay < 75) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkCard)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = "⏰", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "See you tomorrow for Day $nextDay!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                // Fix #5: Guidance text
                Text(
                    text = "Next day unlocks at midnight",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.6f)
                )
            }
        }
    }
}

/**
 * Content shown when full challenge is complete
 */
@Composable
private fun ChallengeCompleteContent(
    completedDays: List<Int>,
    onViewCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Celebration icon
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            FireOrange.copy(alpha = 0.3f),
                            SuccessGreen.copy(alpha = 0.2f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🎉", fontSize = 48.sp)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "CHALLENGE COMPLETE!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = SuccessGreen
        )
        
        Text(
            text = "You conquered 75 days of discipline!",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Stats card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCard)
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "75",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = SuccessGreen
                )
                Text(
                    text = "Days",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "525",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = FireOrange
                )
                Text(
                    text = "Tasks",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "150",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = WaterBlue
                )
                Text(
                    text = "Workouts",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // View calendar button - Use green for completion
        Button(
            onClick = onViewCalendar,
            colors = ButtonDefaults.buttonColors(
                containerColor = SuccessGreen
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "📅 View Your 75-Day Journey",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

/**
 * Full calendar grid content
 */
@Composable
private fun CalendarGridContent(
    uiState: DashboardUiState,
    onBackToToday: () -> Unit,
    onDayClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        
        // Back button - clean minimal style, subtle color
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E1E1E))
                .clickable { onBackToToday() }
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "← Back to Day ${uiState.currentDay}",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Full calendar grid - CalendarGrid75Days has its own scroll
        CalendarGrid75Days(
            currentDay = uiState.currentDay,
            completedDays = uiState.completedDays,
            onDayClick = onDayClick,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * One-time rules confirmation dialog - shown before starting Day 1
 */
@Composable
private fun RulesConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    var isChecked by remember { mutableStateOf(false) }
    
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DarkCard)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Warning icon
            Text(text = "⚠️", fontSize = 48.sp)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "75 HARD RULES",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = FireOrange
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Rules list
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A1A1A))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RuleItem("Follow a diet (no cheat meals)")
                RuleItem("Two 45-min workouts (one outdoor)")
                RuleItem("Drink 1 gallon of water")
                RuleItem("Read 10 pages of non-fiction")
                RuleItem("Take a progress photo")
                RuleItem("No alcohol")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Warning message
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ErrorRed.copy(alpha = 0.15f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "💀", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Miss ANY task → Restart from Day 1",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = ErrorRed
                    )
                    Text(
                        text = "No exceptions. No excuses.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Checkbox confirmation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { isChecked = !isChecked }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isChecked) SuccessGreen else Color(0xFF2A2A2A))
                        .border(
                            1.dp, 
                            if (isChecked) SuccessGreen else TextSecondary, 
                            RoundedCornerShape(4.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isChecked) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "I understand and accept these rules",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cancel button
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2A2A2A),
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Cancel",
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                // Start button - only enabled when checkbox is checked
                Button(
                    onClick = onConfirm,
                    enabled = isChecked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isChecked) FireOrange else Color(0xFF3A3A3A),
                        disabledContainerColor = Color(0xFF3A3A3A)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "🔥 BEGIN",
                        fontWeight = FontWeight.Bold,
                        color = if (isChecked) Color.White else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleItem(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "•",
            color = SuccessGreen,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary
        )
    }
}

/**
 * Reset confirmation dialog
 */
@Composable
private fun ResetConfirmationDialog(
    daysLost: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DarkCard)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Warning icon
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(ErrorRed.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "⚠️", fontSize = 32.sp)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Reset Challenge?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = if (daysLost > 0) 
                    "You will lose $daysLost day${if (daysLost > 1) "s" else ""} of progress and start over from Day 1."
                else 
                    "You will start over from Day 1.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "This cannot be undone!",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = ErrorRed
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cancel button
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkCard,
                        contentColor = TextPrimary
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TextSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Cancel",
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                // Confirm button
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRed
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Reset",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Checklist content - the actual task list
 * Hides tasks when day is complete, shows "View Today's Tasks" button
 */
@Composable
private fun ChecklistContent(
    uiState: DashboardUiState,
    viewModel: DashboardViewModel,
    onTakePhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCompletedTasks by remember { mutableStateOf(false) }
    
    Column(modifier = modifier) {
        if (uiState.isDayComplete) {
            // Day complete - show toggle button to view tasks
            if (!showCompletedTasks) {
                // Hidden state - styled button matching theme
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SuccessGreen.copy(alpha = 0.1f))
                        .border(1.dp, SuccessGreen.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { showCompletedTasks = true }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Fastfood,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "View Today's Tasks",
                        style = MaterialTheme.typography.labelMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "(7/7 ✓)",
                        style = MaterialTheme.typography.labelSmall,
                        color = SuccessGreen.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "▼",
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Expanded state - show tasks with hide button
                Column {
                    // Header with hide button - matching theme
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SuccessGreen.copy(alpha = 0.1f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "TODAY'S TASKS",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "✓",
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showCompletedTasks = false }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hide",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "▲",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Show full task list - user can still modify
                    TaskListContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        onTakePhoto = onTakePhoto
                    )
                }
            }
        } else {
            // Normal state - show checklist header and tasks
            Text(
                text = "DAILY CHECKLIST",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                letterSpacing = 1.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            TaskListContent(
                uiState = uiState,
                viewModel = viewModel,
                onTakePhoto = onTakePhoto
            )
        }
    }
}

/**
 * The actual task list content - user can always modify tasks
 */
@Composable
private fun TaskListContent(
    uiState: DashboardUiState,
    viewModel: DashboardViewModel,
    onTakePhoto: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Diet Task
        item {
            CheckboxTaskCard(
                title = "Follow Diet",
                subtitle = "No cheat meals",
                icon = Icons.Default.Fastfood,
                isChecked = uiState.dietFollowed,
                onCheckedChange = { viewModel.updateDietFollowed(it) }
            )
        }
        
        // Workout 1
        item {
            CheckboxTaskCard(
                title = "Workout #1",
                subtitle = "45 min minimum",
                icon = Icons.Default.FitnessCenter,
                isChecked = uiState.workout1Done,
                onCheckedChange = { viewModel.updateWorkout1(it) }
            )
        }
        
        // Workout 2 (Outdoor)
        item {
            CheckboxTaskCard(
                title = "Workout #2 (Outdoor)",
                subtitle = "45 min outside",
                icon = Icons.Default.NaturePeople,
                isChecked = uiState.workout2OutdoorDone,
                onCheckedChange = { viewModel.updateWorkout2Outdoor(it) }
            )
        }
        
        // Water Intake - with liters display
        item {
            WaterTaskCard(
                currentMl = uiState.waterIntakeMl,
                targetMl = DashboardUiState.WATER_TARGET_ML,
                icon = Icons.Default.WaterDrop,
                progressColor = WaterBlue,
                onIncrement = { viewModel.addWater(500) },
                onDecrement = { viewModel.addWater(-500) }
            )
        }
        
        // Reading - with capped display and extra pages
        item {
            ReadingTaskCard(
                currentPages = uiState.pagesRead,
                targetPages = DashboardUiState.PAGES_TARGET,
                icon = Icons.Default.MenuBook,
                progressColor = ReadingPurple,
                onIncrement = { viewModel.addPages(5) },
                onDecrement = { viewModel.addPages(-5) }
            )
        }
        
        // Progress Photo
        item {
            PhotoTaskCard(
                hasPhoto = uiState.hasProgressPhoto,
                onTakePhoto = onTakePhoto
            )
        }
        
        // No Alcohol/Cheat Meals
        item {
            CheckboxTaskCard(
                title = "No Alcohol",
                subtitle = "Stay disciplined",
                icon = Icons.Default.LocalBar,
                isChecked = uiState.noCheatOrAlcohol,
                onCheckedChange = { viewModel.updateNoCheatOrAlcohol(it) }
            )
        }
        
        // Bottom spacing
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

