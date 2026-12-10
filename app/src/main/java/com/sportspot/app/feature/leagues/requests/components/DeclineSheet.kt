package com.sportspot.app.feature.leagues.requests.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing

/** Decline a team's request, optionally saying why; the team sees the reason in its notification. */
@Composable
fun DeclineSheet(teamName: String, onDismiss: () -> Unit, onDecline: (String) -> Unit) {
    var reason by rememberSaveable { mutableStateOf("") }
    AppBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = Layout.gutter, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(
                stringResource(R.string.requests_decline_title, teamName),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            AppTextField(
                value = reason,
                onValueChange = { reason = it },
                label = stringResource(R.string.requests_decline_reason),
                supportingText = stringResource(R.string.requests_decline_reason_hint),
                singleLine = false,
                minLines = 2,
                maxLength = 200,
                imeAction = ImeAction.Default,
            )
            PrimaryButton(
                text = stringResource(R.string.requests_decline),
                onClick = { onDecline(reason) },
                modifier = Modifier.padding(bottom = Spacing.md),
            )
        }
    }
}
