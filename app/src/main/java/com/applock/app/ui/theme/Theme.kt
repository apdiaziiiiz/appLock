package com.applock.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class AppLockExtendedColors(
    val surfaceSelected: Color,
    val onSurfaceSelected: Color,
    val textSecondary: Color,
    val outline: Color,
    val success: Color,
    val accent: Color,
    val heroCard: Color,
    val onHeroCard: Color,
    val heroSubtext: Color,
    val heroBadgeBg: Color,
    val pinSetupBg: Color,
    val onPinSetupBg: Color
)

private val LightExtendedColors = AppLockExtendedColors(
    surfaceSelected = LightGreen,
    onSurfaceSelected = ForestGreen,
    textSecondary = SecondaryText,
    outline = MutedBeige,
    success = SuccessGreen,
    accent = ElectricPurple,
    heroCard = ForestGreen,
    onHeroCard = White,
    heroSubtext = LightGreen,
    heroBadgeBg = DeepGreen.copy(alpha = 0.70f),
    pinSetupBg = SandBeige,
    onPinSetupBg = DarkText
)

private val DarkExtendedColors = AppLockExtendedColors(
    surfaceSelected = DarkSurfaceVariant,
    onSurfaceSelected = WarmWhite,
    textSecondary = DarkTextSecondary,
    outline = DarkSurfaceVariant,
    success = SuccessGreen,
    accent = ElectricPurple,
    heroCard = ForestGreen,
    onHeroCard = WarmWhite,
    heroSubtext = LightGreen,
    heroBadgeBg = DeepGreen.copy(alpha = 0.70f),
    pinSetupBg = DeepGreen,
    onPinSetupBg = WarmWhite
)

val LocalAppLockColors = staticCompositionLocalOf { LightExtendedColors }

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
    outline = MutedBeige,
    error = ErrorRed,
    onError = White
)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricPurple,
    onPrimary = White,
    secondary = DarkSurfaceVariant,
    onSecondary = WarmWhite,
    tertiary = ElectricPurple,
    onTertiary = White,
    background = DeepGreen,
    onBackground = WarmWhite,
    surface = ForestGreen,
    onSurface = WarmWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = WarmWhite,
    outline = DarkSurfaceVariant,
    error = ErrorRed,
    onError = White
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

object AppLockThemeTokens {
    val colors: AppLockExtendedColors
        @Composable
        get() = LocalAppLockColors.current
}

@Composable
fun AppLockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalAppLockColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
