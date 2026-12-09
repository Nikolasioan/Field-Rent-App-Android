package com.sportspot.app.feature.auth.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.layout.readableWidth
import com.sportspot.app.core.designsystem.theme.Spacing

enum class AuthNavIcon { BACK, CLOSE }

/**
 * Shared frame of every sign-in page: a plain top bar, then a scrollable column capped at a
 * readable width and centred (so phones, tablets and landscape all look right), which moves up
 * with the keyboard.
 */
@Composable
fun AuthScaffold(
    onNavigate: (() -> Unit)?,
    modifier: Modifier = Modifier,
    navIcon: AuthNavIcon = AuthNavIcon.BACK,
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    if (onNavigate != null) {
                        IconButton(onClick = onNavigate) {
                            when (navIcon) {
                                AuthNavIcon.BACK -> Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back))
                                AuthNavIcon.CLOSE -> Icon(Icons.Filled.Close, stringResource(R.string.cd_close))
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        snackbarHost = { snackbarHostState?.let { SnackbarHost(it) } },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Layout.gutter)
                .padding(top = Spacing.sm, bottom = Spacing.xxl),
        ) {
            Column(
                Modifier.readableWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
                content = content,
            )
        }
    }
}
