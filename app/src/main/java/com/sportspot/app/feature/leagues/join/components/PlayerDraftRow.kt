package com.sportspot.app.feature.leagues.join.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.leagues.join.PlayerDraft

/** One player of a join request: shirt number, name and a button to take the row out. */
@Composable
fun PlayerDraftRow(
    draft: PlayerDraft,
    numberTaken: Boolean,
    onChange: (PlayerDraft) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        OutlinedTextField(
            value = draft.number,
            onValueChange = { value -> if (value.length <= 2 && value.all(Char::isDigit)) onChange(draft.copy(number = value)) },
            label = { Text(stringResource(R.string.player_number_short)) },
            isError = numberTaken,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            modifier = Modifier.width(76.dp),
        )
        OutlinedTextField(
            value = draft.name,
            onValueChange = { if (it.length <= 100) onChange(draft.copy(name = it)) },
            label = { Text(stringResource(R.string.player_name)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onRemove) {
            Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.player_remove))
        }
    }
}
