package com.sportspot.app.core.designsystem.components.image

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.sportspot.app.core.designsystem.components.brand.courtLines
import com.sportspot.app.core.designsystem.theme.Night
import com.sportspot.app.core.designsystem.theme.NightDeep

/**
 * Network image with a branded placeholder (Night pitch gradient with pitch markings, or the sport's
 * colour), so cards look good even when a venue has not uploaded photos yet.
 */
@Composable
fun RemoteImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    placeholderIcon: ImageVector = Icons.Outlined.SportsSoccer,
    placeholderColor: Color = Night,
    contentScale: ContentScale = ContentScale.Crop,
) {
    if (url == null) {
        Placeholder(modifier, placeholderIcon, placeholderColor)
        return
    }
    SubcomposeAsyncImage(
        model = url,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
        loading = { Placeholder(Modifier.fillMaxSize(), placeholderIcon, placeholderColor) },
        error = { Placeholder(Modifier.fillMaxSize(), placeholderIcon, placeholderColor) },
    )
}

@Composable
private fun Placeholder(modifier: Modifier, icon: ImageVector, color: Color) {
    Box(
        modifier
            .background(Brush.linearGradient(listOf(color, if (color == Night) NightDeep else color.copy(alpha = 0.7f))))
            .courtLines(),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.45f), modifier = Modifier.size(48.dp))
    }
}
