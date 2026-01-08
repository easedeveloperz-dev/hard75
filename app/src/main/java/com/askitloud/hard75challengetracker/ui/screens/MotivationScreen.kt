package com.askitloud.hard75challengetracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.askitloud.hard75challengetracker.domain.model.Quote
import com.askitloud.hard75challengetracker.ui.theme.DeepBlack
import com.askitloud.hard75challengetracker.ui.theme.FireOrange
import com.askitloud.hard75challengetracker.ui.theme.NeonGreen
import com.askitloud.hard75challengetracker.ui.theme.SuccessGreen
import com.askitloud.hard75challengetracker.ui.theme.TextPrimary
import com.askitloud.hard75challengetracker.ui.theme.TextSecondary

/**
 * Celebration screen shown when user completes a day.
 * Features animated entry and motivational quote.
 */
@Composable
fun MotivationScreen(
    dayCompleted: Int,
    quote: Quote,
    streakMessage: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animation states
    val iconVisible = remember { MutableTransitionState(false) }
    val textVisible = remember { MutableTransitionState(false) }
    val quoteVisible = remember { MutableTransitionState(false) }
    val buttonVisible = remember { MutableTransitionState(false) }
    
    LaunchedEffect(Unit) {
        iconVisible.targetState = true
        kotlinx.coroutines.delay(300)
        textVisible.targetState = true
        kotlinx.coroutines.delay(200)
        quoteVisible.targetState = true
        kotlinx.coroutines.delay(300)
        buttonVisible.targetState = true
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DeepBlack,
                        SuccessGreen.copy(alpha = 0.1f),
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
            // Trophy icon with animation
            AnimatedVisibility(
                visibleState = iconVisible,
                enter = scaleIn(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ) + fadeIn()
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    SuccessGreen.copy(alpha = 0.3f),
                                    SuccessGreen.copy(alpha = 0.1f),
                                    Color.Transparent
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Success",
                        tint = SuccessGreen,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Day completed text
            AnimatedVisibility(
                visibleState = textVisible,
                enter = slideInVertically(
                    animationSpec = tween(500),
                    initialOffsetY = { it / 2 }
                ) + fadeIn()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = streakMessage,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "DAY $dayCompleted",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    
                    Text(
                        text = "COMPLETE",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "${75 - dayCompleted} days remaining",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Quote
            AnimatedVisibility(
                visibleState = quoteVisible,
                enter = fadeIn(tween(800))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(FireOrange.copy(alpha = 0.1f))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "\"${quote.text}\"",
                        style = MaterialTheme.typography.bodyLarge,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center,
                        color = TextPrimary
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "— ${quote.author}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FireOrange
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Continue button
            AnimatedVisibility(
                visibleState = buttonVisible,
                enter = slideInVertically(
                    animationSpec = tween(500),
                    initialOffsetY = { it }
                ) + fadeIn()
            ) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SuccessGreen
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 48.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = "CONTINUE TO DAY ${dayCompleted + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Challenge completion screen (all 75 days done!)
 */
@Composable
fun ChallengeCompleteScreen(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DeepBlack,
                        NeonGreen.copy(alpha = 0.2f),
                        FireOrange.copy(alpha = 0.1f),
                        DeepBlack
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🏆",
                style = MaterialTheme.typography.displayLarge
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "CHALLENGE",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = NeonGreen
            )
            
            Text(
                text = "COMPLETE",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "You did it. 75 days of relentless discipline.\n\nYou are mentally tougher than 99% of people.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = TextSecondary
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 48.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "VIEW PROGRESS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    }
}

