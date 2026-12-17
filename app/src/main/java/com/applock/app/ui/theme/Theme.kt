package com.applock.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = White,
    secondary = SandBeige,
    onSecondary = DarkText,
    tertiary = ElectricPurple,
    onTertiary = White,
    background = WarmWhite,
    onBackground = DarkText,
    surface = White,
    onSurface = DarkText,
    surfaceVariant = SandBeige,
    onSurfaceVariant = DarkText,
    error = ErrorRed,
    onError = White
)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricPurple,
    onPrimary = White,
    secondary = DeepGreen,
    onSecondary = WarmWhite,
    tertiary = ElectricPurple,
    onTertiary = White,
    background = DeepGreen,
    onBackground = WarmWhite,
    surface = ForestGreen,
    onSurface = WarmWhite,
    surfaceVariant = DeepGreen,
    onSurfaceVariant = WarmWhite,
    error = ErrorRed,
    onError = White
)

@Composable
fun AppLockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
