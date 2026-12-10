package com.sportspot.app.feature.leagues.invitations.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.button.SecondaryButton
import com.sportspot.app.core.designsystem.components.sport.SportBadge
import com.sportspot.app.core.designsystem.components.sport.label
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueInvitation
import com.sportspot.app.core.model.LeagueRole
import com.sportspot.app.feature.leagues.components.teamsCount

/** "Nikos invited you to Sunday League": accept to see it under My leagues, or decline. */
@Composable
fun InvitationCard(
    invitation: LeagueInvitation,
    working: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SportBadge(invitation.sport, size = 44.dp)
                Spacer(Modifier.width(Spacing.md))
                Column(Modifier.weight(1f)) {
                    Text(invitation.leagueName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        listOfNotNull(invitation.season, invitation.sport.label(), teamsCount(invitation.teamCount)).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                stringResource(
                    when (invitation.role) {
                        LeagueRole.MAIN -> R.string.invitations_from_main
                        LeagueRole.COORDINATOR -> R.string.invitations_from_coordinator
                        LeagueRole.MEMBER -> R.string.invitations_from
                    },
                    invitation.organizerName,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SecondaryButton(
                    text = stringResource(R.string.invitations_decline),
                    onClick = onDecline,
                    enabled = !working,
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    text = stringResource(R.string.invitations_accept),
                    onClick = onAccept,
                    loading = working,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
