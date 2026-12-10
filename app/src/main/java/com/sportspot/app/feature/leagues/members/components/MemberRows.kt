package com.sportspot.app.feature.leagues.members.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AddModerator
import androidx.compose.material.icons.outlined.RemoveModerator
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonRemove
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.status.StatusPill
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueMember
import com.sportspot.app.core.model.LeagueRole
import com.sportspot.app.core.model.SentInvite
import com.sportspot.app.feature.leagues.members.MemberOption

/** A person with their initial, role, the teams they look after, and what the viewer can do about them. */
@Composable
fun MemberRow(
    member: LeagueMember,
    isMe: Boolean,
    options: List<MemberOption>,
    onOption: (MemberOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(modifier.fillMaxWidth().padding(vertical = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                member.name.trim().take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        Spacer(Modifier.width(Spacing.md))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                if (isMe) stringResource(R.string.members_you, member.name) else member.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (member.role.runsLeague) {
                StatusPill(
                    text = stringResource(member.role.shortLabel()),
                    color = if (member.role == LeagueRole.MAIN) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                )
            }
            if (member.teams.isNotEmpty()) {
                Text(
                    stringResource(R.string.members_manages, member.teams.joinToString(", ")),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (options.isNotEmpty()) {
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, stringResource(R.string.members_options_cd, member.name))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    options.forEach { option ->
                        val danger = option in DANGEROUS
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(option.label()),
                                    color = if (danger) MaterialTheme.colorScheme.error else Color.Unspecified,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    option.icon(),
                                    null,
                                    tint = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            onClick = { menuOpen = false; onOption(option) },
                        )
                    }
                }
            }
        }
    }
}

private val DANGEROUS = setOf(MemberOption.REMOVE, MemberOption.LEAVE)

@StringRes
private fun MemberOption.label(): Int = when (this) {
    MemberOption.MAKE_COORDINATOR -> R.string.members_make_coordinator
    MemberOption.MAKE_MAIN -> R.string.members_make_main
    MemberOption.REMOVE_COORDINATOR -> R.string.members_remove_coordinator
    MemberOption.REMOVE -> R.string.members_remove_from_league
    MemberOption.STEP_DOWN_TO_COORDINATOR -> R.string.members_step_down_to_coordinator
    MemberOption.STEP_DOWN -> R.string.members_step_down
    MemberOption.LEAVE -> R.string.league_leave
}

private fun MemberOption.icon(): ImageVector = when (this) {
    MemberOption.MAKE_COORDINATOR -> Icons.Outlined.AddModerator
    MemberOption.MAKE_MAIN -> Icons.Outlined.WorkspacePremium
    MemberOption.REMOVE_COORDINATOR, MemberOption.STEP_DOWN_TO_COORDINATOR, MemberOption.STEP_DOWN -> Icons.Outlined.RemoveModerator
    MemberOption.REMOVE -> Icons.Outlined.PersonRemove
    MemberOption.LEAVE -> Icons.AutoMirrored.Outlined.Logout
}

/** "Main coordinator", "Coordinator" or "Member". */
@StringRes
fun LeagueRole.shortLabel(): Int = when (this) {
    LeagueRole.MAIN -> R.string.members_role_main
    LeagueRole.COORDINATOR -> R.string.members_role_coordinator
    LeagueRole.MEMBER -> R.string.members_role_member
}

/** What the role lets someone do, in one sentence. */
@StringRes
fun LeagueRole.description(): Int = when (this) {
    LeagueRole.MAIN -> R.string.members_role_main_about
    LeagueRole.COORDINATOR -> R.string.members_role_coordinator_about
    LeagueRole.MEMBER -> R.string.members_role_member_about
}

/** An invitation that hasn't been answered yet, with a button to take it back when the viewer may. */
@Composable
fun PendingInviteRow(invite: SentInvite, onCancel: (() -> Unit)?, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.MailOutline, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(Spacing.md))
        Column(Modifier.weight(1f)) {
            Text(invite.who, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (invite.role == LeagueRole.MEMBER) {
                    stringResource(R.string.members_invite_waiting)
                } else {
                    stringResource(R.string.members_invite_waiting_role, stringResource(invite.role.shortLabel()))
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (onCancel != null) {
            IconButton(onClick = onCancel) { Icon(Icons.Outlined.Close, stringResource(R.string.members_invite_cancel)) }
        }
    }
}
