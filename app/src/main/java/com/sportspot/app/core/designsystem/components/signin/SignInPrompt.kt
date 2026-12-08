package com.sportspot.app.core.designsystem.components.signin

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.state.EmptyState

/** Shown in tabs that need an account while the user is browsing as a guest. */
@Composable
fun SignInPrompt(message: String, onSignIn: () -> Unit, modifier: Modifier = Modifier) {
    EmptyState(
        icon = Icons.Outlined.Lock,
        title = stringResource(R.string.signin_prompt_title),
        message = message,
        actionLabel = stringResource(R.string.action_sign_in),
        onAction = onSignIn,
        modifier = modifier,
    )
}
