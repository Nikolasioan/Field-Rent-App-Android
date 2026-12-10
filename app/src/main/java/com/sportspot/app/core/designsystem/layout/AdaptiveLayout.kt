package com.sportspot.app.core.designsystem.layout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp

/**
 * Screen geometry shared by every page.
 *
 * Content is laid out between two horizontal gutters. On phones the gutter is 20dp; on wider
 * windows (tablets, foldables, landscape) it grows so content never gets wider than
 * [MaxContentWidth] and stays centred, instead of stretching lines and cards edge to edge.
 * Screens use [Layout.gutter] for horizontal padding and never hard-code it.
 */
object Layout {
    val CompactGutter = 20.dp
    val MaxContentWidth = 720.dp
    /** Card grids (venues) may use more of a tablet's width, several cards per row. */
    val MaxGridWidth = 1200.dp
    /** Narrowest a card in a grid gets before the grid drops a column. */
    val MinCardWidth = 320.dp
    /** Forms and sign-in pages read best narrower than lists. */
    val MaxFormWidth = 520.dp
    /** From this width on, the app shows a navigation rail instead of a bottom bar. */
    val RailBreakpoint = 600.dp

    /** Horizontal padding between the window edge and the content. */
    val gutter: Dp
        @Composable @ReadOnlyComposable
        get() = LocalGutter.current
}

private val LocalGutter = compositionLocalOf { Layout.CompactGutter }

/**
 * Computes the gutter for the available width: once around the navigation host, and again with
 * [Layout.MaxGridWidth] by screens that show card grids.
 */
@Composable
fun AdaptiveGutter(maxContentWidth: Dp = Layout.MaxContentWidth, content: @Composable () -> Unit) {
    BoxWithConstraints {
        val gutter = ((maxWidth - maxContentWidth) / 2).coerceAtLeast(Layout.CompactGutter)
        CompositionLocalProvider(LocalGutter provides gutter) { content() }
    }
}

/** Bottom sheets and dialogs have their own (narrow) width: they use the compact gutter. */
@Composable
fun CompactGutter(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalGutter provides Layout.CompactGutter, content = content)
}

/** Centres a block of content and caps its width (forms, sign-in pages, empty states). */
fun Modifier.readableWidth(max: Dp = Layout.MaxFormWidth): Modifier =
    fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = max)
