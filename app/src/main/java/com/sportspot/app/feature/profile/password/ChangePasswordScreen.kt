package com.sportspot.app.feature.profile.password

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.scaffold.FormPageScaffold
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.feature.auth.components.FormError

@Composable
fun ChangePasswordScreen(
    onBack: () -> Unit,
    onChanged: () -> Unit,
    viewModel: ChangePasswordViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.changed.collect { onChanged() } }
    val focus = LocalFocusManager.current
    val title = stringResource(if (state.hasPassword) R.string.profile_change_password else R.string.security_add_password)

    FormPageScaffold(title = title, onBack = onBack) {
        Text(
            stringResource(if (state.hasPassword) R.string.change_password_hint else R.string.add_password_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (state.hasPassword) {
            AppTextField(
                value = state.current,
                onValueChange = viewModel::onCurrentChange,
                label = stringResource(R.string.field_current_password),
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                error = state.currentError?.let { stringResource(it) },
                maxLength = 128,
            )
        }
        AppTextField(
            value = state.new,
            onValueChange = viewModel::onNewChange,
            label = stringResource(R.string.field_new_password),
            leadingIcon = Icons.Outlined.LockReset,
            isPassword = true,
            supportingText = stringResource(R.string.password_rules),
            error = state.newError?.let { stringResource(it) },
            maxLength = 128,
        )
        AppTextField(
            value = state.confirm,
            onValueChange = viewModel::onConfirmChange,
            label = stringResource(R.string.field_confirm_password),
            leadingIcon = Icons.Outlined.LockReset,
            isPassword = true,
            imeAction = ImeAction.Done,
            onImeAction = { focus.clearFocus(); viewModel.submit() },
            error = state.confirmError?.let { stringResource(it) },
            maxLength = 128,
        )
        state.error?.let { FormError(it.asString()) }
        PrimaryButton(
            text = title,
            onClick = { focus.clearFocus(); viewModel.submit() },
            loading = state.saving,
        )
    }
}
