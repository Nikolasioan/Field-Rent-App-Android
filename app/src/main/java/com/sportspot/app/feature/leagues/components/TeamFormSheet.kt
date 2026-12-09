package com.sportspot.app.feature.leagues.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueTeam
import com.sportspot.app.core.network.api.TeamRequest

private val ShortNamePattern = Regex("^[A-Za-z0-9Α-Ωα-ω]{1,4}$")
private val PhonePattern = Regex("^\\+?[0-9 ()\\-]{6,31}$")

/** Create or edit a team: name, short name and colour for its crest, and the captain's contact. */
@Composable
fun TeamFormSheet(
    initial: LeagueTeam?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (TeamRequest) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    var shortName by rememberSaveable { mutableStateOf(initial?.shortName.orEmpty()) }
    var color by rememberSaveable { mutableStateOf(initial?.color ?: TeamPalette.first()) }
    var captain by rememberSaveable { mutableStateOf(initial?.captainName.orEmpty()) }
    var phone by rememberSaveable { mutableStateOf(initial?.contactPhone.orEmpty()) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val nameError = name.isBlank()
    val shortError = shortName.isNotBlank() && !ShortNamePattern.matches(shortName.trim())
    val phoneError = phone.isNotBlank() && !PhonePattern.matches(phone.trim())

    AppBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = Layout.gutter, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(
                stringResource(if (initial == null) R.string.league_add_team else R.string.team_edit),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.team_name),
                leadingIcon = Icons.Outlined.Groups,
                error = if (showErrors && nameError) stringResource(R.string.validation_required) else null,
                maxLength = 60,
            )
            AppTextField(
                value = shortName,
                onValueChange = { shortName = it.take(4).uppercase() },
                label = stringResource(R.string.team_short_name),
                supportingText = stringResource(R.string.team_short_name_hint),
                leadingIcon = Icons.Outlined.Badge,
                error = if (showErrors && shortError) stringResource(R.string.team_short_name_invalid) else null,
                maxLength = 4,
            )
            Text(stringResource(R.string.team_color), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                TeamPalette.forEach { hex ->
                    val swatch = parseTeamColor(hex) ?: Color.Gray
                    val selected = hex.equals(color, ignoreCase = true)
                    Box(
                        Modifier
                            .size(36.dp)
                            .background(swatch, CircleShape)
                            .border(
                                width = if (selected) 3.dp else 0.dp,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                shape = CircleShape,
                            )
                            .clickable { color = hex },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = stringResource(R.string.cd_selected),
                                tint = if (swatch.luminance() > 0.55f) Color.Black else Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
            AppTextField(
                value = captain,
                onValueChange = { captain = it },
                label = stringResource(R.string.team_captain),
                leadingIcon = Icons.Outlined.Person,
                maxLength = 100,
            )
            AppTextField(
                value = phone,
                onValueChange = { phone = it },
                label = stringResource(R.string.team_phone),
                supportingText = stringResource(R.string.team_phone_hint),
                leadingIcon = Icons.Outlined.Phone,
                keyboardType = KeyboardType.Phone,
                error = if (showErrors && phoneError) stringResource(R.string.validation_phone) else null,
                maxLength = 32,
            )
            PrimaryButton(
                text = stringResource(if (initial == null) R.string.league_add_team else R.string.action_save),
                onClick = {
                    showErrors = true
                    if (!nameError && !shortError && !phoneError) {
                        onSave(
                            TeamRequest(
                                name = name.trim(),
                                shortName = shortName.trim().ifBlank { null },
                                color = color,
                                captainName = captain.trim().ifBlank { null },
                                contactPhone = phone.trim().ifBlank { null },
                            ),
                        )
                    }
                },
                loading = busy,
                modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.md),
            )
        }
    }
}
