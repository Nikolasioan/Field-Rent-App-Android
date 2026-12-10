package com.sportspot.app.feature.leagues.invitations.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.sport.SportBadge
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeaguePreview
import com.sportspot.app.core.designsystem.components.sport.label
import com.sportspot.app.feature.leagues.components.teamsCount

/** Shows "ABCD" + "EFGH" as "ABCD-EFGH" while the field holds only the eight characters. */
private object InviteCodeTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val shown = if (raw.length > 4) raw.take(4) + "-" + raw.drop(4) else raw
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = if (offset > 4) offset + 1 else offset
            override fun transformedToOriginal(offset: Int) = if (offset > 4) offset - 1 else offset
        }
        return TransformedText(AnnotatedString(shown), mapping)
    }
}

/** Type a code a friend shared, see which league it opens, then join. */
@Composable
fun InviteCodeEntry(
    code: String,
    error: String?,
    checking: Boolean,
    preview: LeaguePreview?,
    joining: Boolean,
    onCodeChange: (String) -> Unit,
    onCheck: () -> Unit,
    onJoin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        OutlinedTextField(
            value = code,
            onValueChange = onCodeChange,
            label = { Text(stringResource(R.string.invitations_code_label)) },
            placeholder = { Text("ABCD-1234", fontFamily = FontFamily.Monospace) },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            singleLine = true,
            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 22.sp, letterSpacing = 3.sp),
            visualTransformation = InviteCodeTransformation,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                keyboardType = KeyboardType.Ascii,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Go,
            ),
            keyboardActions = KeyboardActions(onGo = { onCheck() }),
            modifier = Modifier.fillMaxWidth(),
        )
        if (preview == null) {
            PrimaryButton(text = stringResource(R.string.invitations_code_check), onClick = onCheck, loading = checking)
            return@Column
        }
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
                SportBadge(preview.sport, size = 44.dp)
                Spacer(Modifier.width(Spacing.md))
                Column(Modifier.weight(1f)) {
                    Text(
                        preview.leagueName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        listOfNotNull(preview.season, preview.sport.label(), teamsCount(preview.teamCount)).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        stringResource(R.string.league_organized_by, preview.organizerName),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
        PrimaryButton(
            text = stringResource(if (preview.alreadyMember) R.string.invitations_open_league else R.string.invitations_join),
            onClick = onJoin,
            loading = joining,
        )
    }
}
