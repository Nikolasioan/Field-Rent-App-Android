package com.sportspot.app.feature.leagues.requests.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.button.SecondaryButton
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.JoinRequest
import com.sportspot.app.core.model.TeamBrief
import com.sportspot.app.core.util.ExternalActions
import com.sportspot.app.feature.leagues.components.TeamBadge

/** A team asking to join: who sent it, how to reach them, their players, and the two answers. */
@Composable
fun JoinRequestCard(
    request: JoinRequest,
    working: Boolean,
    canApprove: Boolean,
    onApprove: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showPlayers by rememberSaveable(request.id) { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth().animateContentSize(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TeamBadge(TeamBrief(request.id, request.teamName, request.shortName, request.color), size = 44.dp)
                Spacer(Modifier.width(Spacing.md))
                Column(Modifier.weight(1f)) {
                    Text(request.teamName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        stringResource(R.string.requests_sent_by, request.applicantName),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            request.message?.let { note ->
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Outlined.FormatQuote, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(Spacing.xs))
                    Text(note, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
                }
            }
            request.contactPhone?.let { phone ->
                Row(
                    Modifier.clickable { ExternalActions.dial(context, phone) }.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Call, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(Spacing.xs))
                    Text(phone, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
            Row(
                Modifier.fillMaxWidth().clickable(enabled = request.players.isNotEmpty()) { showPlayers = !showPlayers },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Groups, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(Spacing.xs))
                Text(
                    if (request.players.isEmpty()) {
                        stringResource(R.string.requests_no_players)
                    } else {
                        pluralStringResource(R.plurals.team_players_count, request.players.size, request.players.size)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (request.players.isNotEmpty()) {
                    Icon(
                        if (showPlayers) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = stringResource(if (showPlayers) R.string.cd_collapse else R.string.cd_expand),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (showPlayers) {
                Column(Modifier.padding(start = Spacing.xl), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    request.players.forEach { player ->
                        Text(
                            listOfNotNull(player.number?.toString(), player.name, player.position).joinToString("  ·  "),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SecondaryButton(
                    text = stringResource(R.string.requests_decline),
                    onClick = onDecline,
                    enabled = !working,
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    text = stringResource(R.string.requests_approve),
                    onClick = onApprove,
                    enabled = canApprove,
                    loading = working,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
