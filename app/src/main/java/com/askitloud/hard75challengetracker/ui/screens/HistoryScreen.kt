package com.askitloud.hard75challengetracker.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.askitloud.hard75challengetracker.presentation.state.AttemptItem
import com.askitloud.hard75challengetracker.presentation.state.PhotoItem
import com.askitloud.hard75challengetracker.presentation.viewmodel.HistoryViewModel
import com.askitloud.hard75challengetracker.ui.theme.DarkCard
import com.askitloud.hard75challengetracker.ui.theme.DeepBlack
import com.askitloud.hard75challengetracker.ui.theme.ErrorRed
import com.askitloud.hard75challengetracker.ui.theme.FireOrange
import com.askitloud.hard75challengetracker.ui.theme.SuccessGreen
import com.askitloud.hard75challengetracker.ui.theme.TextPrimary
import com.askitloud.hard75challengetracker.ui.theme.TextSecondary

/**
 * History and gallery screen with tabs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val historyState by viewModel.historyState.collectAsState()
    val galleryState by viewModel.galleryState.collectAsState()
    
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("History", "Photos")
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Progress",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepBlack,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
                )
            )
        },
        containerColor = DeepBlack
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tab row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = DeepBlack,
                contentColor = FireOrange
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }
            
            // Tab content
            when (selectedTab) {
                0 -> HistoryContent(
                    attempts = historyState.attempts,
                    totalDays = historyState.totalDaysCompleted,
                    successfulAttempts = historyState.successfulAttempts
                )
                1 -> GalleryContent(photos = galleryState.photos)
            }
        }
    }
}

@Composable
private fun HistoryContent(
    attempts: List<AttemptItem>,
    totalDays: Int,
    successfulAttempts: Int
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary stats
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    label = "Total Days",
                    value = totalDays.toString(),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label = "Completions",
                    value = successfulAttempts.toString(),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label = "Attempts",
                    value = attempts.size.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ATTEMPT HISTORY",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
        
        if (attempts.isEmpty()) {
            item {
                EmptyState(message = "No attempts yet. Start your challenge!")
            }
        } else {
            items(attempts) { attempt ->
                AttemptCard(attempt = attempt)
            }
        }
    }
}

@Composable
private fun SummaryCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = FireOrange
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun AttemptCard(attempt: AttemptItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Status icon
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (attempt.wasSuccessful) SuccessGreen.copy(alpha = 0.2f)
                    else ErrorRed.copy(alpha = 0.2f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (attempt.wasSuccessful) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                tint = if (attempt.wasSuccessful) SuccessGreen else ErrorRed,
                modifier = Modifier.size(28.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Attempt #${attempt.attemptNumber}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            
            Text(
                text = "${attempt.startDate}${attempt.endDate?.let { " → $it" } ?: " (ongoing)"}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            
            if (attempt.failureReason != null) {
                Text(
                    text = attempt.failureReason,
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorRed
                )
            }
        }
        
        // Days completed
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${attempt.daysCompleted}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (attempt.wasSuccessful) SuccessGreen else FireOrange
            )
            Text(
                text = "days",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun GalleryContent(photos: List<PhotoItem>) {
    if (photos.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            EmptyState(message = "No progress photos yet.\nStart taking daily photos!")
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(photos) { photo ->
                PhotoCard(photo = photo)
            }
        }
    }
}

@Composable
private fun PhotoCard(photo: PhotoItem) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
    ) {
        AsyncImage(
            model = photo.photoPath,
            contentDescription = "Day ${photo.dayNumber}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        )
        
        // Day label overlay
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .background(DeepBlack.copy(alpha = 0.7f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "Day ${photo.dayNumber}",
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Timeline,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

