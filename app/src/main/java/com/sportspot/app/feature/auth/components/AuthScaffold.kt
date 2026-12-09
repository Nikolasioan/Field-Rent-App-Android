package com.sportspot.app.feature.auth.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.brand.BrandSurface
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.layout.LightStatusBarIcons
import com.sportspot.app.core.designsystem.layout.readableWidth
import com.sportspot.app.core.designsystem.theme.Spacing

enum class AuthNavIcon { BACK, CLOSE }

private val HeroShape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)

/**
 * Shared frame of every sign-in page: a dark brand panel at the top (behind the status bar) holding
 * the close/back button and the page's [header], then the form. Everything scrolls together, moves
 * up with the keyboard and is capped at a readable width and centred on tablets and in landscape.
 */
@Composable
fun AuthScaffold(
    onNavigate: (() -> Unit)?,
    header: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    navIcon: AuthNavIcon = AuthNavIcon.BACK,
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    LightStatusBarIcons()
    Scaffold(
        modifier = modifier,
        snackbarHost = { snackbarHostState?.let { SnackbarHost(it) } },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            BrandSurface(Modifier.fillMaxWidth(), shape = HeroShape) {
                Column(
                    Modifier
                        .statusBarsPadding()
                        .padding(horizontal = Layout.gutter)
                        .padding(top = Spacing.xs, bottom = Spacing.xxl + Spacing.sm),
                ) {
                    Box(Modifier.readableWidth().height(48.dp)) {
                        if (onNavigate != null) {
                            IconButton(onClick = onNavigate, modifier = Modifier.offset(x = (-12).dp)) {
                                when (navIcon) {
                                    AuthNavIcon.BACK -> Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back))
                                    AuthNavIcon.CLOSE -> Icon(Icons.Filled.Close, stringResource(R.string.cd_close))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(Spacing.sm))
                    Column(Modifier.readableWidth(), content = header)
                }
            }
            Column(
                Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = Layout.gutter)
                    .padding(top = Spacing.xl, bottom = Spacing.xxl),
            ) {
                Column(
                    Modifier.readableWidth(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.lg),
                    content = content,
                )
            }
        }
    }
}
