package com.sportspot.app.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Colors for the owner dashboard's charts. The four "money" colors are a categorical set checked
 * for colour-blind separation and contrast on both the light and the dark surface; every chart that
 * uses them also labels each part, so colour is never the only cue.
 */
data class ChartColors(
    val online: Color,
    val atVenue: Color,
    val toCollect: Color,
    val lost: Color,
    /** Single-hue magnitude (bars, heatmap): stronger = more. */
    val magnitude: Color,
    /** The empty end of the magnitude scale and chart tracks. */
    val track: Color,
)

private val LightCharts = ChartColors(
    online = Color(0xFF2F80ED),
    atVenue = Color(0xFF1F9D55),
    toCollect = Color(0xFFE5A100),
    lost = Color(0xFFD64545),
    magnitude = Color(0xFF0E7C66),
    track = Color(0xFFE6ECE8),
)

private val DarkCharts = ChartColors(
    online = Color(0xFF5B9DF5),
    atVenue = Color(0xFF2BA862),
    toCollect = Color(0xFFC7890C),
    lost = Color(0xFFE46AA8),
    magnitude = Color(0xFF7FD8BF),
    track = Color(0xFF26302C),
)

val chartColors: ChartColors
    @Composable @ReadOnlyComposable
    get() = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) DarkCharts else LightCharts
