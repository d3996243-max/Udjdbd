package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AmneziaDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = CyberBackground,
    primaryContainer = CyberSurfaceVariant,
    onPrimaryContainer = TextPrimary,
    secondary = NeonEmerald,
    onSecondary = CyberBackground,
    background = CyberBackground,
    onBackground = TextPrimary,
    surface = CyberSurface,
    onSurface = TextPrimary,
    surfaceVariant = CyberSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = CyberBorder,
    error = NeonRed,
    onError = TextPrimary
)

@Composable
fun AmneziaVpnTheme(
    darkTheme: Boolean = true, // Default to dark theme for Cyber VPN look
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AmneziaDarkColorScheme,
        typography = Typography,
        content = content
    )
}
