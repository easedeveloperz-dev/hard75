package com.askitloud.hard75challengetracker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.askitloud.hard75challengetracker.ui.theme.DarkBorder
import com.askitloud.hard75challengetracker.ui.theme.DarkCard
import com.askitloud.hard75challengetracker.ui.theme.FireOrange
import com.askitloud.hard75challengetracker.ui.theme.SuccessGreen
import com.askitloud.hard75challengetracker.ui.theme.TaskIncomplete
import com.askitloud.hard75challengetracker.ui.theme.TextPrimary
import com.askitloud.hard75challengetracker.ui.theme.TextSecondary

/**
 * Compact checkbox task card for boolean tasks
 */
@Composable
fun CheckboxTaskCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (isChecked) SuccessGreen else DarkBorder,
        animationSpec = tween(300),
        label = "border"
    )
    
    val checkboxColor by animateColorAsState(
        targetValue = if (isChecked) SuccessGreen else TaskIncomplete,
        animationSpec = tween(300),
        label = "checkbox"
    )
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!isChecked) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isChecked) SuccessGreen.copy(alpha = 0.15f) else DarkBorder.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isChecked) SuccessGreen else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Text
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        
        // Checkbox
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(checkboxColor),
            contentAlignment = Alignment.Center
        ) {
            if (isChecked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Compact progress task card with +/- controls (water, reading)
 */
@Composable
fun ProgressTaskCard(
    title: String,
    currentValue: Int,
    targetValue: Int,
    unit: String,
    icon: ImageVector,
    progressColor: Color,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    incrementAmount: Int,
    modifier: Modifier = Modifier
) {
    val progress = (currentValue.toFloat() / targetValue).coerceIn(0f, 1f)
    val isComplete = currentValue >= targetValue
    
    val borderColor by animateColorAsState(
        targetValue = if (isComplete) SuccessGreen else DarkBorder,
        animationSpec = tween(300),
        label = "border"
    )
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isComplete) SuccessGreen.copy(alpha = 0.15f) else progressColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isComplete) SuccessGreen else progressColor,
                modifier = Modifier.size(18.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Progress info
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = "$currentValue/$targetValue $unit",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isComplete) SuccessGreen else progressColor
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // Progress bar
            TaskProgressBar(
                progress = progress,
                progressColor = if (isComplete) SuccessGreen else progressColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // Compact controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(DarkBorder)
                    .clickable { onDecrement() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease",
                    tint = TextPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
            
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(progressColor)
                    .clickable { onIncrement() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Water task card with liters display
 * Shows: 3.7 / 3.7 L (uses liters for cleaner display)
 */
@Composable
fun WaterTaskCard(
    currentMl: Int,
    targetMl: Int,
    icon: ImageVector,
    progressColor: Color,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentL = currentMl / 1000f
    val targetL = targetMl / 1000f
    val progress = (currentMl.toFloat() / targetMl).coerceIn(0f, 1f)
    val isComplete = currentMl >= targetMl
    
    val borderColor by animateColorAsState(
        targetValue = if (isComplete) SuccessGreen else DarkBorder,
        animationSpec = tween(300),
        label = "border"
    )
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isComplete) SuccessGreen.copy(alpha = 0.15f) else progressColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isComplete) SuccessGreen else progressColor,
                modifier = Modifier.size(18.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Progress info
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Water",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                // Display in liters with unit
                Text(
                    text = String.format("%.1f / %.1f L", currentL, targetL),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isComplete) SuccessGreen else progressColor
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // Progress bar
            TaskProgressBar(
                progress = progress,
                progressColor = if (isComplete) SuccessGreen else progressColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // Compact controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(DarkBorder)
                    .clickable { onDecrement() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease",
                    tint = TextPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
            
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(progressColor)
                    .clickable { onIncrement() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Reading task card with capped display
 * Shows: "10 / 10 pages" when complete, with extra pages shown below
 */
@Composable
fun ReadingTaskCard(
    currentPages: Int,
    targetPages: Int,
    icon: ImageVector,
    progressColor: Color,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isComplete = currentPages >= targetPages
    val extraPages = if (currentPages > targetPages) currentPages - targetPages else 0
    val displayCurrent = minOf(currentPages, targetPages)
    val progress = (currentPages.toFloat() / targetPages).coerceIn(0f, 1f)
    
    val borderColor by animateColorAsState(
        targetValue = if (isComplete) SuccessGreen else DarkBorder,
        animationSpec = tween(300),
        label = "border"
    )
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isComplete) SuccessGreen.copy(alpha = 0.15f) else progressColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isComplete) SuccessGreen else progressColor,
                modifier = Modifier.size(18.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Progress info
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reading",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                // Show capped display: "10 / 10 pages"
                Text(
                    text = "$displayCurrent / $targetPages pages",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isComplete) SuccessGreen else progressColor
                )
            }
            
            // Show extra pages if over target
            if (extraPages > 0) {
                Text(
                    text = "+$extraPages extra pages 🌟",
                    style = MaterialTheme.typography.labelSmall,
                    color = SuccessGreen.copy(alpha = 0.8f)
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // Progress bar (capped at 100%)
            TaskProgressBar(
                progress = progress.coerceAtMost(1f),
                progressColor = if (isComplete) SuccessGreen else progressColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // Compact controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(DarkBorder)
                    .clickable { onDecrement() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease",
                    tint = TextPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
            
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(progressColor)
                    .clickable { onIncrement() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Compact photo task card
 */
@Composable
fun PhotoTaskCard(
    hasPhoto: Boolean,
    onTakePhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (hasPhoto) SuccessGreen else DarkBorder,
        animationSpec = tween(300),
        label = "border"
    )
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onTakePhoto() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon - Use neutral gray when not captured, green when done
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (hasPhoto) SuccessGreen.copy(alpha = 0.15f) else DarkBorder.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "📸",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Progress Photo",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = if (hasPhoto) "Photo captured ✓" else "Tap to capture",
                style = MaterialTheme.typography.labelSmall,
                color = if (hasPhoto) SuccessGreen else TextSecondary
            )
        }
        
        // Status
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (hasPhoto) SuccessGreen else TaskIncomplete),
            contentAlignment = Alignment.Center
        ) {
            if (hasPhoto) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Done",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
