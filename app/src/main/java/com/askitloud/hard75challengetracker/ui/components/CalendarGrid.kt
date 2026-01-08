package com.askitloud.hard75challengetracker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.askitloud.hard75challengetracker.ui.theme.DarkBorder
import com.askitloud.hard75challengetracker.ui.theme.DarkCard
import com.askitloud.hard75challengetracker.ui.theme.DeepBlack
import com.askitloud.hard75challengetracker.ui.theme.FireOrange
import com.askitloud.hard75challengetracker.ui.theme.SuccessGreen
import com.askitloud.hard75challengetracker.ui.theme.TextPrimary
import com.askitloud.hard75challengetracker.ui.theme.TextSecondary

/**
 * Day status for the calendar grid
 */
sealed class DayStatus {
    object Completed : DayStatus()
    object Current : DayStatus()
    object Available : DayStatus()
    object Locked : DayStatus()
}

/**
 * Beautiful 75-day calendar grid
 */
@Composable
fun CalendarGrid75Days(
    currentDay: Int,
    completedDays: List<Int>,
    onDayClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = completedDays.size / 75f
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        // Header Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            FireOrange.copy(alpha = 0.15f),
                            DarkCard
                        )
                    )
                )
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "YOUR JOURNEY",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Big progress number
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${completedDays.size}",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                    color = if (completedDays.size >= 75) SuccessGreen else FireOrange
                )
                Text(
                    text = "/75",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            
            Text(
                text = "days completed",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(DarkBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(FireOrange, SuccessGreen)
                            )
                        )
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Milestone markers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MilestoneMarker("Start", completedDays.isNotEmpty())
                MilestoneMarker("25", completedDays.size >= 25)
                MilestoneMarker("50", completedDays.size >= 50)
                MilestoneMarker("75 🏆", completedDays.size >= 75)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Calendar Grid - More visible with better contrast
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DarkCard,
                            DeepBlack.copy(alpha = 0.8f)
                        )
                    )
                )
                .border(1.dp, DarkBorder.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            // Week rows - 11 weeks of 7 days (77 slots, we use 75)
            val days = (1..75).toList()
            val weeks = days.chunked(7)
            
            weeks.forEachIndexed { weekIndex, weekDays ->
                // Week label
                if (weekIndex == 0 || weekIndex == 5 || weekIndex == 10) {
                    Text(
                        text = when (weekIndex) {
                            0 -> "WEEK 1-5"
                            5 -> "WEEK 6-8"
                            else -> "WEEK 9-11"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary.copy(alpha = 0.6f),
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    weekDays.forEach { dayNumber ->
                        val status = getDayStatus(dayNumber, currentDay, completedDays)
                        DayCell(
                            dayNumber = dayNumber,
                            status = status,
                            onClick = {
                                if (status != DayStatus.Locked) {
                                    onDayClick(dayNumber)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Fill remaining space
                    repeat(7 - weekDays.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Legend - simple inline
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            LegendDot(color = SuccessGreen, label = "Done")
            LegendDot(color = FireOrange, label = "Today")
            LegendDot(color = DarkBorder, label = "Locked")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun MilestoneMarker(label: String, achieved: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (achieved) SuccessGreen else DarkBorder)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = if (achieved) TextPrimary else TextSecondary.copy(alpha = 0.5f)
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = TextSecondary
        )
    }
}

private fun getDayStatus(dayNumber: Int, currentDay: Int, completedDays: List<Int>): DayStatus {
    return when {
        dayNumber in completedDays -> DayStatus.Completed
        dayNumber == currentDay -> DayStatus.Current
        dayNumber == currentDay + 1 && currentDay in completedDays -> DayStatus.Available
        else -> DayStatus.Locked
    }
}

/**
 * Individual day cell - more visible and better contrast
 */
@Composable
private fun DayCell(
    dayNumber: Int,
    status: DayStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMilestone = dayNumber in listOf(7, 14, 21, 30, 45, 60, 75)
    
    val backgroundColor by animateColorAsState(
        targetValue = when (status) {
            DayStatus.Completed -> SuccessGreen
            DayStatus.Current -> FireOrange
            DayStatus.Available -> FireOrange.copy(alpha = 0.4f)
            DayStatus.Locked -> DarkBorder.copy(alpha = 0.4f)
        },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "dayBgColor"
    )
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .then(
                when {
                    status == DayStatus.Completed -> Modifier.border(
                        1.dp,
                        SuccessGreen.copy(alpha = 0.5f),
                        RoundedCornerShape(8.dp)
                    )
                    status == DayStatus.Current -> Modifier.border(
                        2.dp,
                        FireOrange,
                        RoundedCornerShape(8.dp)
                    )
                    isMilestone -> Modifier.border(
                        1.dp,
                        TextSecondary.copy(alpha = 0.3f),
                        RoundedCornerShape(8.dp)
                    )
                    else -> Modifier
                }
            )
            .clickable(enabled = status != DayStatus.Locked) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        when (status) {
            DayStatus.Completed -> {
                // Checkmark for completed - bigger and bolder
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            DayStatus.Current -> {
                // Day number for current - bold and visible
                Text(
                    text = dayNumber.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    fontSize = 11.sp
                )
            }
            DayStatus.Available -> {
                // Day number for available
                Text(
                    text = dayNumber.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 10.sp
                )
            }
            DayStatus.Locked -> {
                // Day number for locked - more visible
                Text(
                    text = dayNumber.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.5f),
                    fontSize = 10.sp
                )
            }
        }
    }
}
