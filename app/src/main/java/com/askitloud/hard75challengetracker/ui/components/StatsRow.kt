package com.askitloud.hard75challengetracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.askitloud.hard75challengetracker.ui.theme.DarkCard
import com.askitloud.hard75challengetracker.ui.theme.FireOrange
import com.askitloud.hard75challengetracker.ui.theme.TextPrimary
import com.askitloud.hard75challengetracker.ui.theme.TextSecondary

/**
 * Row of statistics cards showing key metrics
 */
@Composable
fun StatsRow(
    currentAttempt: Int,
    totalRestarts: Int,
    longestStreak: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            label = "ATTEMPT",
            value = "#$currentAttempt",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "RESTARTS",
            value = totalRestarts.toString(),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "BEST STREAK",
            value = "$longestStreak days",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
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
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = FireOrange
        )
    }
}

/**
 * Tasks completion summary
 */
@Composable
fun TasksSummary(
    tasksCompleted: Int,
    totalTasks: Int = 7,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "TODAY'S TASKS",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Text(
            text = "$tasksCompleted / $totalTasks completed",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (tasksCompleted == totalTasks) 
                com.askitloud.hard75challengetracker.ui.theme.SuccessGreen 
            else TextPrimary
        )
    }
}

