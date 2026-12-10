package com.sportspot.app.feature.leagues.detail.components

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.button.SecondaryButton
import com.sportspot.app.core.designsystem.components.form.SwitchRow
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.JoinClosedReason
import com.sportspot.app.core.model.JoinRequestStatus
import com.sportspot.app.core.model.LeagueDetail

/**
 * The coordinators' view of who can get in. Public leagues: the switch for join requests (main
 * coordinators only) and the waiting requests. Every league: the people in it, coordinators included.
 */
@Composable
fun OrganizerJoiningCard(
    league: LeagueDetail,
    onAcceptsRequestsChange: (Boolean) -> Unit,
    onOpenRequests: () -> Unit,
    onOpenMembers: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = Layout.gutter),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(vertical = Spacing.sm)) {
            if (league.isPublic) {
                SwitchRow(
                    title = stringResource(R.string.requests_switch),
                    subtitle = stringResource(
                        when {
                            !league.acceptsRequests -> R.string.requests_switch_off
                            league.joinClosed == JoinClosedReason.SCHEDULE -> R.string.requests_closed_schedule
                            league.joinClosed == JoinClosedReason.FULL -> R.string.requests_closed_full
                            else -> R.string.requests_switch_on
                        },
                    ),
                    checked = league.acceptsRequests,
                    onCheckedChange = onAcceptsRequestsChange,
                    // A league setting: regular coordinators see it but can't change it.
                    enabled = league.isMainCoordinator,
                    modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                )
                if (league.acceptsRequests || league.pendingRequests > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    LinkRow(
                        icon = Icons.Outlined.GroupAdd,
                        title = if (league.pendingRequests > 0) {
                            pluralStringResource(R.plurals.requests_waiting, league.pendingRequests, league.pendingRequests)
                        } else {
                            stringResource(R.string.requests_none_waiting)
                        },
                        badge = league.pendingRequests,
                        onClick = onOpenRequests,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                LinkRow(
                    icon = Icons.Outlined.Groups,
                    title = stringResource(R.string.members_coordinators_row),
                    subtitle = pluralStringResource(R.plurals.members_count, league.memberCount, league.memberCount),
                    onClick = onOpenMembers,
                )
            } else {
                LinkRow(
                    icon = Icons.Outlined.PersonAdd,
                    title = stringResource(R.string.members_invite_people),
                    subtitle = pluralStringResource(R.plurals.members_count, league.memberCount, league.memberCount),
                    onClick = onOpenMembers,
                )
            }
        }
    }
}

@Composable
private fun LinkRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    badge: Int = 0,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = Spacing.lg, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(Spacing.md))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (badge > 0) {
            Badge { Text(badge.toString()) }
            Spacer(Modifier.width(Spacing.sm))
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Whether [JoinStatusCard] has anything to say for this league. */
fun LeagueDetail.hasJoinStatus(signedIn: Boolean): Boolean =
    myTeam != null || myRequest?.status == JoinRequestStatus.PENDING ||
        (acceptsRequests && (joinClosed != null || !signedIn || canRequest))

/**
 * What a visitor can do about joining: ask with their team, see their request waiting or declined,
 * or see that their team is in. Nothing is shown when the league doesn't take requests.
 */
@Composable
fun JoinStatusCard(
    league: LeagueDetail,
    signedIn: Boolean,
    busy: Boolean,
    onRequest: () -> Unit,
    onWithdraw: () -> Unit,
    onSignIn: () -> Unit,
    onOpenTeam: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val myTeam = league.myTeam
    val request = league.myRequest
    when {
        myTeam != null -> StatusCard(
            icon = Icons.Outlined.CheckCircle,
            tint = MaterialTheme.colorScheme.primary,
            title = stringResource(R.string.join_status_in, myTeam.name),
            message = stringResource(R.string.join_status_in_message),
            modifier = modifier,
        ) {
            SecondaryButton(text = stringResource(R.string.join_manage_players), onClick = { onOpenTeam(myTeam.id) })
        }
        request?.status == JoinRequestStatus.PENDING -> StatusCard(
            icon = Icons.Outlined.HourglassTop,
            tint = MaterialTheme.colorScheme.tertiary,
            title = stringResource(R.string.join_status_pending, request.teamName),
            message = stringResource(R.string.join_status_pending_message),
            modifier = modifier,
        ) {
            SecondaryButton(text = stringResource(R.string.join_withdraw), onClick = onWithdraw, loading = busy)
        }
        !league.acceptsRequests -> Unit
        league.joinClosed != null -> StatusCard(
            icon = Icons.Outlined.Info,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            title = stringResource(R.string.join_closed_title),
            message = stringResource(
                if (league.joinClosed == JoinClosedReason.FULL) R.string.join_closed_full else R.string.join_closed_schedule,
            ),
            modifier = modifier,
        )
        !signedIn -> StatusCard(
            icon = Icons.Outlined.GroupAdd,
            tint = MaterialTheme.colorScheme.primary,
            title = stringResource(R.string.join_open_title),
            message = stringResource(R.string.join_open_signin),
            modifier = modifier,
        ) {
            PrimaryButton(text = stringResource(R.string.join_signin), onClick = onSignIn)
        }
        league.canRequest -> StatusCard(
            icon = Icons.Outlined.GroupAdd,
            tint = MaterialTheme.colorScheme.primary,
            title = stringResource(R.string.join_open_title),
            message = if (request?.status == JoinRequestStatus.DECLINED) {
                request.declineReason?.let { stringResource(R.string.join_declined_reason, it) }
                    ?: stringResource(R.string.join_declined)
            } else {
                stringResource(R.string.join_open_message)
            },
            modifier = modifier,
        ) {
            PrimaryButton(text = stringResource(R.string.join_ask), onClick = onRequest)
        }
    }
}

@Composable
private fun StatusCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = Layout.gutter),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, Modifier.size(24.dp), tint = tint)
                Spacer(Modifier.width(Spacing.sm))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            action?.invoke()
        }
    }
}
