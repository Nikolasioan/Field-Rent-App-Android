package com.sportspot.app.feature.leagues.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sportspot.app.core.model.TeamBrief

/** Colors offered when creating a team, and used for teams that have none. */
val TeamPalette = listOf(
    "#E53935", "#D81B60", "#8E24AA", "#5E35B1", "#3949AB", "#1E88E5", "#039BE5", "#00897B",
    "#43A047", "#7CB342", "#FDD835", "#FB8C00", "#F4511E", "#6D4C41", "#546E7A", "#212121",
)

fun parseTeamColor(hex: String?): Color? =
    hex?.removePrefix("#")?.takeIf { it.length == 6 }?.toLongOrNull(16)?.let { Color(0xFF000000 or it) }

/** The team's own color, or a stable color picked from its name. */
fun teamColor(team: TeamBrief): Color =
    parseTeamColor(team.color) ?: parseTeamColor(TeamPalette[Math.floorMod(team.name.hashCode(), TeamPalette.size)])!!

fun teamInitials(team: TeamBrief): String =
    team.shortName?.takeIf { it.isNotBlank() }?.uppercase()
        ?: team.name.split(' ', '-').filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1) }.uppercase()
            .ifBlank { "?" }

/** Round crest with the team color and its short name. */
@Composable
fun TeamBadge(team: TeamBrief?, modifier: Modifier = Modifier, size: Dp = 32.dp) {
    val background = team?.let(::teamColor) ?: Color.Gray.copy(alpha = 0.3f)
    val content = if (background.luminance() > 0.55f) Color(0xFF111111) else Color.White
    val label = team?.let(::teamInitials) ?: "?"
    val fontSize: TextUnit = when {
        label.length >= 4 -> (size.value * 0.28f).sp
        label.length == 3 -> (size.value * 0.32f).sp
        else -> (size.value * 0.38f).sp
    }
    Box(modifier.size(size).background(background, CircleShape), contentAlignment = Alignment.Center) {
        Text(label, color = content, fontSize = fontSize, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
