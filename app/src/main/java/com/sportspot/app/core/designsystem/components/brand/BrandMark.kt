package com.sportspot.app.core.designsystem.components.brand

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.DisplayFontFamily
import com.sportspot.app.core.designsystem.theme.Night
import com.sportspot.app.core.designsystem.theme.Volt

/** Brand name as written in the wordmark. A name, so it is never translated. */
const val BRAND_NAME = "SportSpot"

/** The SportSpot mark (pin + ball seam "S") on its own, tinted with [tint]. */
@Composable
fun BrandMark(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(painterResource(R.drawable.ic_brand_mark), contentDescription = null, tint = tint, modifier = modifier)
}

/** The mark on its Night tile: the app icon, at any size. */
@Composable
fun BrandMarkTile(modifier: Modifier = Modifier, size: Dp = 48.dp) {
    Box(
        modifier.size(size).background(Night, RoundedCornerShape(size * 0.28f)),
        contentAlignment = Alignment.Center,
    ) {
        BrandMark(Modifier.size(size * 0.72f), tint = Volt)
    }
}

/**
 * Wordmark "SportSpot": "Sport" in the text colour, "Spot" in the accent. On dark surfaces the
 * accent is Volt, on light surfaces it is the primary colour (Volt on white fails contrast).
 */
@Composable
fun Wordmark(
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    onDark: Boolean = false,
) {
    val base = if (onDark) Color.White else MaterialTheme.colorScheme.onSurface
    val accent = if (onDark) Volt else MaterialTheme.colorScheme.primary
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = base)) { append("Sport") }
            withStyle(SpanStyle(color = accent)) { append("Spot") }
        },
        style = style.copy(fontWeight = FontWeight.ExtraBold, fontFamily = DisplayFontFamily),
        maxLines = 1,
        modifier = modifier,
    )
}

/** Mark + wordmark side by side, read by screen readers as just "SportSpot". */
@Composable
fun BrandLockup(
    modifier: Modifier = Modifier,
    markSize: Dp = 32.dp,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    onDark: Boolean = false,
) {
    Row(
        modifier.clearAndSetSemantics { contentDescription = BRAND_NAME },
        horizontalArrangement = Arrangement.spacedBy(markSize * 0.3f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onDark) {
            BrandMark(Modifier.size(markSize), tint = Volt)
        } else {
            BrandMarkTile(size = markSize)
        }
        Wordmark(style = style, onDark = onDark)
    }
}
