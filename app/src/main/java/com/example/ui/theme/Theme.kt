package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CogniDarkColorScheme = darkColorScheme(
    primary = ElectricBlueBright,
    onPrimary = NavyMidnight,
    primaryContainer = ElectricBlueDeep,
    onPrimaryContainer = PureIceWhite,
    secondary = VioletAccent,
    onSecondary = PureIceWhite,
    secondaryContainer = VioletDeep,
    onSecondaryContainer = PureIceWhite,
    tertiary = CyanInfo,
    onTertiary = NavyMidnight,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldMastery,
    background = NavyMidnight,
    onBackground = PureIceWhite,
    surface = NavySurface,
    onSurface = PureIceWhite,
    surfaceVariant = NavyCard,
    onSurfaceVariant = CoolSlate300,
    surfaceContainerLowest = NavyMidnight,
    surfaceContainerLow = NavyDeep,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavyCard,
    surfaceContainerHighest = NavyCardElevated,
    outline = NavyBorder,
    outlineVariant = Color(0xFF1E305A),
    error = CoralError,
    onError = PureIceWhite,
    errorContainer = CoralContainer,
    onErrorContainer = Color(0xFFFCA5A5)
)

private val CogniLightColorScheme = lightColorScheme(
    primary = ElectricBlueDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = NavyDeep,
    secondary = VioletDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF2E1065),
    tertiary = EmeraldMastery,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = NavyTextDark,
    surface = LightSurface,
    onSurface = NavyTextDark,
    surfaceVariant = LightCard,
    onSurfaceVariant = NavyTextMuted,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightCard,
    outline = LightOutline,
    error = CoralError,
    onError = Color.White
)

val CogniShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CogniCoachTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CogniDarkColorScheme else CogniLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = CogniTypography,
        shapes = CogniShapes,
        content = content
    )
}
