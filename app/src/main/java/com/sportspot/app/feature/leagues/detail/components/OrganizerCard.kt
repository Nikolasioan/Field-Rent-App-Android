package com.sportspot.app.feature.leagues.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.core.model.LeagueMatch
import com.sportspot.app.core.model.MatchStatus

/** The organizer's next step, shown above the tabs until the league runs by itself. */
@Composable
fun OrganizerCard(
    league: LeagueDetail,
    matches: List<LeagueMatch>,
    onAddTeam: () -> Unit,
    onSchedule: () -> Unit,
    onAddMatch: () -> Unit,
    onKnockout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        league.teamCount < 2 -> StepCard(
            icon = Icons.Outlined.GroupAdd,
            title = stringResource(R.string.organizer_add_teams_title),
            message = stringResource(R.string.organizer_add_teams_message),
            action = stringResource(R.string.league_add_team),
            onAction = onAddTeam,
            modifier = modifier,
        )
        league.format == LeagueFormat.CUSTOM && matches.isEmpty() -> StepCard(
            icon = Icons.Outlined.Add,
            title = stringResource(R.string.organizer_custom_title),
            message = stringResource(R.string.organizer_custom_message),
            action = stringResource(R.string.league_add_match),
            onAction = onAddMatch,
            modifier = modifier,
        )
        league.format != LeagueFormat.CUSTOM && !league.hasSchedule -> StepCard(
            icon = Icons.Outlined.AutoAwesome,
            title = stringResource(R.string.organizer_schedule_title),
            message = stringResource(R.string.organizer_schedule_message),
            action = stringResource(R.string.league_generate_schedule),
            onAction = onSchedule,
            modifier = modifier,
        )
        league.canStartKnockout -> StepCard(
            icon = Icons.Outlined.AccountTree,
            title = stringResource(R.string.organizer_knockout_title),
            message = stringResource(R.string.organizer_knockout_message),
            action = stringResource(R.string.league_draw_knockout),
            onAction = onKnockout,
            modifier = modifier,
        )
        league.format == LeagueFormat.GROUPS_KNOCKOUT && !league.knockoutStarted && league.hasSchedule -> {
            val left = matches.count { it.status == MatchStatus.SCHEDULED || it.status == MatchStatus.POSTPONED }
            StepCard(
                icon = Icons.Outlined.AccountTree,
                title = stringResource(R.string.organizer_groups_running_title),
                message = stringResource(R.string.organizer_groups_running_message, left),
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun StepCard(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = Layout.gutter),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(Modifier.width(Spacing.sm))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            if (action != null && onAction != null) {
                PrimaryButton(text = action, onClick = onAction, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
