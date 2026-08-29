package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = ClinicalBlue,
    onPrimary = PureWhiteSurface,
    primaryContainer = ClinicalBlueLight,
    onPrimaryContainer = ClinicalBlueDark,
    secondary = Slate600,
    onSecondary = PureWhiteSurface,
    secondaryContainer = Slate100,
    onSecondaryContainer = CharcoalDark,
    tertiary = StomaTeal,
    onTertiary = PureWhiteSurface,
    background = OffWhiteBackground,
    onBackground = CharcoalDark,
    surface = PureWhiteSurface,
    onSurface = CharcoalDark,
    surfaceVariant = Slate50,
    onSurfaceVariant = Slate600,
    outline = BorderSubtle,
    outlineVariant = BorderLight,
    error = AlertRed,
    onError = PureWhiteSurface,
    errorContainer = AlertRedLight,
    onErrorContainer = AlertRedDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Clean Minimalism medical monitoring theme
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}

