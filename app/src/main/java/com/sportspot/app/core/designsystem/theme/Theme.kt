package com.sportspot.app.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Pitch,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC9F0E3),
    onPrimaryContainer = Color(0xFF00201A),
    secondary = Color(0xFF4A6359),
    onSecondary = Color.White,
    secondaryContainer = Lime,
    onSecondaryContainer = Ink,
    tertiary = Color(0xFF3D6373),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC1E8FB),
    onTertiaryContainer = Color(0xFF001F29),
    background = Mist,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE6EEEA),
    onSurfaceVariant = Color(0xFF55625D),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAF9),
    surfaceContainer = Color(0xFFF1F5F3),
    surfaceContainerHigh = Color(0xFFEAF0ED),
    surfaceContainerHighest = Color(0xFFE3EAE7),
    outline = Color(0xFF8A9792),
    outlineVariant = Color(0xFFD5DFDA),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

private val DarkColors = darkColorScheme(
    primary = PitchLight,
    onPrimary = Color(0xFF00382D),
    primaryContainer = PitchDark,
    onPrimaryContainer = Color(0xFFC9F0E3),
    secondary = Color(0xFFB1CCC0),
    onSecondary = Color(0xFF1C352C),
    secondaryContainer = LimeDark,
    onSecondaryContainer = Ink,
    tertiary = Color(0xFFA5CCDE),
    onTertiary = Color(0xFF073543),
    tertiaryContainer = Color(0xFF244C5B),
    onTertiaryContainer = Color(0xFFC1E8FB),
    background = Color(0xFF0D1412),
    onBackground = Color(0xFFDEE4E1),
    surface = Color(0xFF121A17),
    onSurface = Color(0xFFDEE4E1),
    surfaceVariant = Color(0xFF3F4945),
    onSurfaceVariant = Color(0xFFBEC9C4),
    surfaceContainerLowest = Color(0xFF0A110F),
    surfaceContainerLow = Color(0xFF161E1B),
    surfaceContainer = Color(0xFF1A2320),
    surfaceContainerHigh = Color(0xFF242D2A),
    surfaceContainerHighest = Color(0xFF2F3835),
    outline = Color(0xFF89938F),
    outlineVariant = Color(0xFF3F4945),
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun SportSpotTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    // Brand colours on purpose (no dynamic colour): sport colours must stay recognisable.
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
