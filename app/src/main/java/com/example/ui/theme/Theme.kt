package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldLightContainer,
    onPrimaryContainer = EmeraldDark,
    secondary = GoldAccent,
    onSecondary = EmeraldDark,
    secondaryContainer = ExplanationYellow,
    onSecondaryContainer = ExplanationTextDark,
    tertiary = EmeraldBright,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    error = WrongRed,
    errorContainer = WrongRedContainer,
    onError = Color.White,
    onErrorContainer = WrongRed
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkBackground,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = Color(0xFFCFF2D9),
    secondary = GoldBright,
    onSecondary = EmeraldDark,
    secondaryContainer = DarkExplanationSurface,
    onSecondaryContainer = GoldBright,
    tertiary = EmeraldBright,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    error = Color(0xFFEF7A7A),
    errorContainer = Color(0xFF471C1C),
    onError = Color(0xFF2B0000),
    onErrorContainer = Color(0xFFFFD6D6)
)

val SindhAppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SindhTestTayariTheme(
    darkTheme: Boolean = false,
    isSindhi: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = buildAppTypography(isSindhi = isSindhi)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = SindhAppShapes,
        content = content
    )
}
