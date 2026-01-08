package com.askitloud.hard75challengetracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.askitloud.hard75challengetracker.ui.theme.DarkCard
import com.askitloud.hard75challengetracker.ui.theme.DeepBlack
import com.askitloud.hard75challengetracker.ui.theme.ErrorRed
import com.askitloud.hard75challengetracker.ui.theme.FireOrange
import com.askitloud.hard75challengetracker.ui.theme.TextPrimary
import com.askitloud.hard75challengetracker.ui.theme.TextSecondary

/**
 * Failure screen shown when user misses a task and needs to restart.
 * Strict but motivating tone.
 */
@Composable
fun FailureScreen(
    daysLost: Int,
    failedTask: String,
    attemptNumber: Int,
    longestStreak: Int,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animation states
    val headerVisible = remember { MutableTransitionState(false) }
    val statsVisible = remember { MutableTransitionState(false) }
    val messageVisible = remember { MutableTransitionState(false) }
    val buttonVisible = remember { MutableTransitionState(false) }
    
    LaunchedEffect(Unit) {
        headerVisible.targetState = true
        kotlinx.coroutines.delay(400)
        statsVisible.targetState = true
        kotlinx.coroutines.delay(300)
        messageVisible.targetState = true
        kotlinx.coroutines.delay(400)
        buttonVisible.targetState = true
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DeepBlack,
                        ErrorRed.copy(alpha = 0.15f),
                        DeepBlack
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Warning icon and header
            AnimatedVisibility(
                visibleState = headerVisible,
                enter = fadeIn(tween(500))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(ErrorRed.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Failed",
                            tint = ErrorRed,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = "CHALLENGE",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = ErrorRed
                    )
                    
                    Text(
                        text = "FAILED",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Stats row
            AnimatedVisibility(
                visibleState = statsVisible,
                enter = slideInVertically(
                    animationSpec = tween(500),
                    initialOffsetY = { it / 2 }
                ) + fadeIn()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FailureStatCard(
                        label = "DAYS LOST",
                        value = daysLost.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    FailureStatCard(
                        label = "ATTEMPT",
                        value = "#$attemptNumber",
                        modifier = Modifier.weight(1f)
                    )
                    FailureStatCard(
                        label = "BEST STREAK",
                        value = "$longestStreak",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Failure reason and message
            AnimatedVisibility(
                visibleState = messageVisible,
                enter = fadeIn(tween(600))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkCard)
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Reason:",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = failedTask,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ErrorRed,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "The rules are simple and non-negotiable.\n\nEvery day. All tasks. No exceptions.\n\nThis is what separates winners from quitters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Restart button
            AnimatedVisibility(
                visibleState = buttonVisible,
                enter = slideInVertically(
                    animationSpec = tween(500),
                    initialOffsetY = { it }
                ) + fadeIn()
            ) {
                Button(
                    onClick = onRestart,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FireOrange
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RESTART FROM DAY 1",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun FailureStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = ErrorRed
        )
    }
}

