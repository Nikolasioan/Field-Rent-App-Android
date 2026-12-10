package com.sportspot.app.feature.leagues.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.status.StatusPill
import com.sportspot.app.core.designsystem.theme.SuccessColor
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.core.model.LeagueMatch
import com.sportspot.app.core.model.LeagueStatus
import com.sportspot.app.core.model.MatchEventType
import com.sportspot.app.core.model.MatchStage
import com.sportspot.app.core.model.MatchStatus
import com.sportspot.app.core.model.Sport

@Composable
fun LeagueFormat.label(): String = stringResource(
    when (this) {
        LeagueFormat.ROUND_ROBIN -> R.string.league_format_round_robin
        LeagueFormat.KNOCKOUT -> R.string.league_format_knockout
        LeagueFormat.GROUPS_KNOCKOUT -> R.string.league_format_groups
        LeagueFormat.CUSTOM -> R.string.league_format_custom
    },
)

@Composable
fun LeagueFormat.description(): String = stringResource(
    when (this) {
        LeagueFormat.ROUND_ROBIN -> R.string.league_format_round_robin_hint
        LeagueFormat.KNOCKOUT -> R.string.league_format_knockout_hint
        LeagueFormat.GROUPS_KNOCKOUT -> R.string.league_format_groups_hint
        LeagueFormat.CUSTOM -> R.string.league_format_custom_hint
    },
)

@Composable
fun LeagueStatusPill(status: LeagueStatus, modifier: Modifier = Modifier) {
    val (label, color) = when (status) {
        LeagueStatus.DRAFT -> R.string.league_status_draft to WarningColor
        LeagueStatus.ACTIVE -> R.string.league_status_active to SuccessColor
        LeagueStatus.FINISHED -> R.string.league_status_finished to MaterialTheme.colorScheme.outline
    }
    StatusPill(stringResource(label), color, modifier)
}

@Composable
fun MatchStatusPill(status: MatchStatus, modifier: Modifier = Modifier) {
    when (status) {
        MatchStatus.POSTPONED -> StatusPill(stringResource(R.string.match_status_postponed), WarningColor, modifier)
        MatchStatus.CANCELLED -> StatusPill(stringResource(R.string.match_status_cancelled), MaterialTheme.colorScheme.error, modifier)
        MatchStatus.COMPLETED -> StatusPill(stringResource(R.string.match_status_completed), SuccessColor, modifier)
        MatchStatus.SCHEDULED -> StatusPill(stringResource(R.string.match_status_scheduled), MaterialTheme.colorScheme.primary, modifier)
    }
}

/** "Final", "Semi-finals", "Round of 16"… counted back from the last knockout round. */
@Composable
fun knockoutRoundTitle(round: Int, totalRounds: Int): String = when (val fromEnd = totalRounds - round) {
    0 -> stringResource(R.string.round_final)
    1 -> stringResource(R.string.round_semi_finals)
    2 -> stringResource(R.string.round_quarter_finals)
    else -> stringResource(R.string.round_of, 1 shl (fromEnd + 1))
}

/** Heading of a fixture block: matchday, group matchday or knockout round. */
@Composable
fun roundTitle(match: LeagueMatch, knockoutRounds: Int, customLeague: Boolean): String = when (match.stage) {
    MatchStage.KNOCKOUT -> if (customLeague) stringResource(R.string.round_knockout_n, match.round) else knockoutRoundTitle(match.round, knockoutRounds)
    MatchStage.GROUP -> stringResource(R.string.round_group_matchday, match.round)
    MatchStage.LEAGUE -> stringResource(R.string.round_matchday, match.round)
}

@Composable
fun statLabel(key: String): String = stringResource(
    when (key) {
        "goals" -> R.string.stat_goals
        "assists" -> R.string.stat_assists
        "yellow_cards" -> R.string.stat_yellow_cards
        "red_cards" -> R.string.stat_red_cards
        "points" -> R.string.stat_points
        "rebounds" -> R.string.stat_rebounds
        "steals" -> R.string.stat_steals
        "blocks" -> R.string.stat_blocks
        "fouls" -> R.string.stat_fouls
        "aces" -> R.string.stat_aces
        else -> R.string.stat_other
    },
)

/** Two-letter column header for box scores. */
@Composable
fun statShort(key: String): String = stringResource(
    when (key) {
        "points" -> R.string.stat_short_points
        "rebounds" -> R.string.stat_short_rebounds
        "assists" -> R.string.stat_short_assists
        "steals" -> R.string.stat_short_steals
        "blocks" -> R.string.stat_short_blocks
        "fouls" -> R.string.stat_short_fouls
        "aces" -> R.string.stat_short_aces
        else -> R.string.stat_other
    },
)

/** Box-score columns per sport, in the order the server knows them. */
fun boxScoreKeys(sport: Sport): List<String> = when (sport) {
    Sport.BASKETBALL -> listOf("points", "rebounds", "assists", "steals", "blocks", "fouls")
    Sport.VOLLEYBALL -> listOf("points", "aces", "blocks")
    else -> emptyList()
}

@Composable
fun MatchEventType.label(): String = stringResource(
    when (this) {
        MatchEventType.GOAL -> R.string.event_goal
        MatchEventType.PENALTY_GOAL -> R.string.event_penalty_goal
        MatchEventType.OWN_GOAL -> R.string.event_own_goal
        MatchEventType.YELLOW_CARD -> R.string.event_yellow_card
        MatchEventType.RED_CARD -> R.string.event_red_card
    },
)

val YellowCardColor = Color(0xFFFFC107)
val RedCardColor = Color(0xFFE53935)

/** Ball for goals, a small colored card for bookings. */
@Composable
fun EventIcon(type: MatchEventType, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    when (type) {
        MatchEventType.YELLOW_CARD, MatchEventType.RED_CARD -> Box(
            modifier
                .size(width = size * 0.66f, height = size)
                .background(if (type == MatchEventType.YELLOW_CARD) YellowCardColor else RedCardColor, RoundedCornerShape(2.dp)),
        )
        MatchEventType.OWN_GOAL -> Icon(Icons.Filled.SportsSoccer, null, modifier.size(size), tint = MaterialTheme.colorScheme.error)
        else -> Icon(Icons.Filled.SportsSoccer, null, modifier.size(size), tint = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun teamsCount(count: Int): String = pluralStringResource(R.plurals.league_teams_count, count, count)

/** "5 teams", or "5 of 12 teams" when the organizer set a limit. */
@Composable
fun teamsCount(count: Int, max: Int?): String =
    if (max == null) teamsCount(count) else pluralStringResource(R.plurals.league_teams_of_max, max, count, max)
