package com.sportspot.app.feature.leagues.members.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.formatInviteCode
import com.sportspot.app.core.util.ExternalActions

/**
 * The league's invite code: friends type it in the app to join. It can be shared, replaced (the old
 * one stops working) or turned off.
 */
@Composable
fun InviteCodeCard(
    leagueName: String,
    code: String?,
    busy: Boolean,
    onCreate: () -> Unit,
    onDisable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Icon(Icons.Outlined.Key, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(
                    stringResource(R.string.members_code_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            if (code == null) {
                Text(
                    stringResource(R.string.members_code_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                PrimaryButton(text = stringResource(R.string.members_code_create), onClick = onCreate, loading = busy)
                return@Column
            }
            val shown = formatInviteCode(code)
            val spoken = stringResource(R.string.members_code_spoken, code.toList().joinToString(" "))
            Text(
                shown,
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.sm).semantics { contentDescription = spoken },
            )
            Text(
                stringResource(R.string.members_code_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            val shareText = stringResource(R.string.members_code_share_text, leagueName, shown)
            PrimaryButton(
                text = stringResource(R.string.members_code_share),
                icon = Icons.Outlined.Share,
                onClick = { ExternalActions.share(context, shareText) },
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onCreate, enabled = !busy) {
                    Icon(Icons.Outlined.Refresh, null)
                    Text(stringResource(R.string.members_code_new), Modifier.padding(start = Spacing.xs))
                }
                TextButton(onClick = onDisable, enabled = !busy) { Text(stringResource(R.string.members_code_disable)) }
            }
        }
    }
}
