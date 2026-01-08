package com.askitloud.hard75challengetracker.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.askitloud.hard75challengetracker.ui.theme.DarkCard
import com.askitloud.hard75challengetracker.ui.theme.FireOrange
import com.askitloud.hard75challengetracker.ui.theme.ProgressBackground
import com.askitloud.hard75challengetracker.ui.theme.SuccessGreen
import com.askitloud.hard75challengetracker.ui.theme.TextPrimary
import com.askitloud.hard75challengetracker.ui.theme.TextSecondary

/**
 * Compact header with progress ring and stats
 */
@Composable
fun CompactProgressHeader(
    currentDay: Int,
    tasksCompleted: Int,
    totalTasks: Int = 7,
    currentAttempt: Int,
    longestStreak: Int,
    onCalendarClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkCard)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Progress Ring - clickable to view calendar
        Box(
            modifier = Modifier
                .then(
                    if (onCalendarClick != null) {
                        Modifier.clickable { onCalendarClick() }
                    } else {
                        Modifier
                    }
                )
        ) {
            ProgressRing(
                currentDay = currentDay,
                size = 100.dp,
                strokeWidth = 10.dp
            )
        }
        
        Spacer(modifier = Modifier.width(20.dp))
        
        // Stats column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Today's progress with calendar icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TODAY'S PROGRESS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
                
                // Calendar icon button - Use subtle gray, not orange
                if (onCalendarClick != null) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "View Calendar",
                        tint = TextSecondary,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onCalendarClick() }
                    )
                }
            }
            
            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                // Use green for complete, white for in-progress (cleaner)
                Text(
                    text = "$tasksCompleted",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = if (tasksCompleted == totalTasks) SuccessGreen else TextPrimary
                )
                Text(
                    text = "/$totalTasks",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )
                Text(
                    text = " tasks",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            
            // Mini progress bar for today - Green when complete, subtle blue when in progress
            Spacer(modifier = Modifier.height(4.dp))
            TaskProgressBar(
                progress = tasksCompleted.toFloat() / totalTasks,
                progressColor = if (tasksCompleted == totalTasks) SuccessGreen else Color(0xFF64B5F6),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            )
            
            // Quick stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MiniStat(label = "Attempt", value = "#$currentAttempt")
                MiniStat(label = "Best", value = "$longestStreak days")
            }
        }
    }
}

@Composable
private fun MiniStat(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

/**
 * Animated circular progress ring showing day progress (x/75)
 * Uses subtle blue for progress, green only at completion
 */
@Composable
fun ProgressRing(
    currentDay: Int,
    totalDays: Int = 75,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    strokeWidth: Dp = 10.dp,
    progressColor: Color = Color(0xFF64B5F6),
    backgroundColor: Color = ProgressBackground
) {
    val progress = currentDay.toFloat() / totalDays
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000),
        label = "progress"
    )
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        // Background ring
        Canvas(modifier = Modifier.size(size)) {
            drawArc(
                color = backgroundColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(
                    width = strokeWidth.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }
        
        // Progress ring
        Canvas(modifier = Modifier.size(size)) {
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(
                    width = strokeWidth.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }
        
        // Center text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "DAY",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = currentDay.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }
    }
}

/**
 * Linear progress bar for tasks
 */
@Composable
fun TaskProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    progressColor: Color = FireOrange,
    backgroundColor: Color = ProgressBackground,
    height: Dp = 6.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "taskProgress"
    )
    
    Canvas(modifier = modifier) {
        // Background
        drawRoundRect(
            color = backgroundColor,
            size = this.size.copy(height = height.toPx()),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(height.toPx() / 2)
        )
        
        // Progress
        if (animatedProgress > 0f) {
            drawRoundRect(
                color = progressColor,
                size = this.size.copy(
                    width = this.size.width * animatedProgress,
                    height = height.toPx()
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(height.toPx() / 2)
            )
        }
    }
}
