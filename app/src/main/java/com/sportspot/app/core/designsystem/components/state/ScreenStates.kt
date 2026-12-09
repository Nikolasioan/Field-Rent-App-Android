package com.sportspot.app.core.designsystem.components.state

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.Volt
import com.sportspot.app.core.network.AppError
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        EmptyIllustration(icon)
        Spacer(Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            FilledTonalButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}

/**
 * Brand illustration for empty and error states: the icon on a filled disc inside a dashed "centre
 * circle", with the volt ball resting on the line. Drawn, so it adapts to light and dark themes.
 */
@Composable
private fun EmptyIllustration(icon: ImageVector) {
    val ring = MaterialTheme.colorScheme.outlineVariant
    val ball = Volt
    val ballOutline = MaterialTheme.colorScheme.background
    Box(
        Modifier.size(128.dp).drawBehind {
            val radius = size.minDimension / 2f - 6.dp.toPx()
            drawCircle(
                color = ring,
                radius = radius,
                style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))),
            )
            val angle = Math.toRadians(-42.0)
            val ballCenter = center + Offset((radius * cos(angle)).toFloat(), (radius * sin(angle)).toFloat())
            drawCircle(ballOutline, 8.dp.toPx(), ballCenter)
            drawCircle(ball, 6.dp.toPx(), ballCenter)
        },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(88.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun ErrorState(error: AppError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val offline = error is AppError.Network
    EmptyState(
        icon = if (offline) Icons.Outlined.CloudOff else Icons.Outlined.ErrorOutline,
        title = stringResource(if (offline) R.string.error_offline_title else R.string.error_generic_title),
        message = errorMessage(error),
        actionLabel = stringResource(R.string.action_retry),
        onAction = onRetry,
        modifier = modifier,
    )
}

/** Human readable message for any error. Server messages are shown as-is (they are user-facing). */
@Composable
fun errorMessage(error: AppError): String = when (error) {
    is AppError.Network -> stringResource(R.string.error_offline_message)
    is AppError.Unauthorized -> stringResource(R.string.error_session_expired)
    is AppError.Api -> when (error.code) {
        // Codes the app can explain better (and in the user's language) than the server's English message.
        "email_not_verified" -> stringResource(R.string.error_email_not_verified)
        else -> error.message.ifBlank { stringResource(R.string.error_generic_message) }
    }
    is AppError.Unknown -> stringResource(R.string.error_generic_message)
}
