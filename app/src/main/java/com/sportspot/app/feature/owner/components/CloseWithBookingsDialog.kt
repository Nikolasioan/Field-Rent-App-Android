package com.sportspot.app.feature.owner.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.dialog.ConfirmDialog
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.api.UpcomingBookings
import com.sportspot.app.core.network.detailsOf
import com.sportspot.app.core.ui.UiText

/** How many bookings are still ahead, when the server refused to close a venue or field because of them. */
fun AppError.upcomingBookings(): Int? = detailsOf("has_upcoming_bookings", UpcomingBookings.serializer())?.count

/** Snackbar after turning something off together with its bookings. */
fun closedMessage(cancelledBookings: Boolean): UiText? = if (cancelledBookings) UiText.Res(R.string.closure_done) else null

/**
 * Turning off a venue or field that still has bookings ahead: the owner can cancel them all at once.
 * Each player is told, online payments are refunded in full; an optional reason goes to the players.
 */
@Composable
fun CloseWithBookingsDialog(
    count: Int,
    venue: Boolean,
    onConfirm: (reason: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var reason by rememberSaveable { mutableStateOf("") }
    ConfirmDialog(
        title = pluralStringResource(R.plurals.closure_title, count, count),
        message = "",
        confirmLabel = stringResource(R.string.closure_confirm),
        onConfirm = { onConfirm(reason) },
        onDismiss = onDismiss,
        destructive = true,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text(
                stringResource(if (venue) R.string.closure_message_venue else R.string.closure_message_field),
                style = MaterialTheme.typography.bodyMedium,
            )
            AppTextField(
                value = reason,
                onValueChange = { reason = it },
                label = stringResource(R.string.closure_reason),
                supportingText = stringResource(R.string.closure_reason_hint),
                singleLine = false,
                maxLength = 300,
            )
        }
    }
}
