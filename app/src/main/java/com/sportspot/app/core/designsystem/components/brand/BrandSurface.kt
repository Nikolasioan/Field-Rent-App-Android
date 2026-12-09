package com.sportspot.app.core.designsystem.components.brand

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import com.sportspot.app.core.designsystem.theme.Night
import com.sportspot.app.core.designsystem.theme.NightDeep
import com.sportspot.app.core.designsystem.theme.Volt

private val NightGradient = Brush.verticalGradient(listOf(Night, NightDeep))

/**
 * The signature brand panel: Night pitch gradient, a soft floodlight glow from the top end corner
 * and faint pitch markings. Used for hero areas (sign-in pages, guest profile) and the splash, so
 * the app is recognisable at a glance. Content inside defaults to white.
 */
@Composable
fun BrandSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .clip(shape)
            .background(NightGradient)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Volt.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width, 0f),
                        radius = size.maxDimension * 0.75f,
                    ),
                    radius = size.maxDimension * 0.75f,
                    center = Offset(size.width, 0f),
                )
            }
            .courtLines(),
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White) { content() }
    }
}
