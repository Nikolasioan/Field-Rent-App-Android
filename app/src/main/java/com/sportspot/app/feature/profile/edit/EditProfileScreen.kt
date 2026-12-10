package com.sportspot.app.feature.profile.edit

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.scaffold.FormPageScaffold
import com.sportspot.app.core.designsystem.components.textfield.AppTextField

@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    onChangeEmail: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    LaunchedEffect(Unit) { viewModel.saved.collect { onBack() } }

    FormPageScaffold(title = stringResource(R.string.profile_edit), onBack = onBack) {
        EmailCard(email = state.email, verified = state.emailVerified, onChange = onChangeEmail)
        AppTextField(
            value = state.fullName,
            onValueChange = viewModel::onNameChange,
            label = stringResource(R.string.field_full_name),
            leadingIcon = Icons.Outlined.Person,
            error = state.nameError?.let { stringResource(it) },
            maxLength = 100,
        )
        AppTextField(
            value = state.phone,
            onValueChange = viewModel::onPhoneChange,
            label = stringResource(if (state.phoneRequired) R.string.field_phone else R.string.field_phone_optional),
            leadingIcon = Icons.Outlined.Phone,
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done,
            onImeAction = { focus.clearFocus(); viewModel.save() },
            supportingText = stringResource(R.string.register_phone_hint),
            error = state.phoneError?.let { stringResource(it) },
            maxLength = 32,
        )
        state.error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
        PrimaryButton(
            text = stringResource(R.string.action_save),
            onClick = { focus.clearFocus(); viewModel.save() },
            loading = state.saving,
        )
    }
}

/** The sign-in address is changed through its own confirmed flow, so it is shown read-only here. */
@Composable
private fun EmailCard(email: String, verified: Boolean, onChange: () -> Unit) {
    OutlinedCard(shape = MaterialTheme.shapes.medium) {
        ListItem(
            leadingContent = { Icon(Icons.Outlined.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            overlineContent = { Text(stringResource(R.string.field_email)) },
            // The ends of an address matter most: "maria.papa…@example.com".
            headlineContent = { Text(email, maxLines = 1, overflow = TextOverflow.MiddleEllipsis) },
            supportingContent = {
                Text(
                    stringResource(if (verified) R.string.security_email_verified else R.string.security_email_unverified),
                    color = if (verified) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                )
            },
            trailingContent = { TextButton(onClick = onChange) { Text(stringResource(R.string.security_change_email_short)) } },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
    }
}
