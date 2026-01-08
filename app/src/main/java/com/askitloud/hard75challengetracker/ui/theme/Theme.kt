package com.askitloud.hard75challengetracker.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Dark color scheme - the only theme for this hardcore app
private val DarkColorScheme = darkColorScheme(
    primary = FireOrange,
    onPrimary = DeepBlack,
    primaryContainer = DeepOrange,
    onPrimaryContainer = TextPrimary,
    
    secondary = ElectricBlue,
    onSecondary = DeepBlack,
    secondaryContainer = DarkCard,
    onSecondaryContainer = ElectricBlue,
    
    tertiary = NeonGreen,
    onTertiary = DeepBlack,
    tertiaryContainer = DarkCard,
    onTertiaryContainer = NeonGreen,
    
    error = ErrorRed,
    onError = DeepBlack,
    errorContainer = DarkCard,
    onErrorContainer = ErrorRed,
    
    background = DeepBlack,
    onBackground = TextPrimary,
    
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextSecondary,
    
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    
    inverseSurface = TextPrimary,
    inverseOnSurface = DeepBlack,
    inversePrimary = BurntOrange
)

@Composable
fun Hard75ChallengeTrackerTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = DeepBlack.toArgb()
            window.navigationBarColor = DeepBlack.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
