package com.sportspot.app.feature.owner.companyeditor.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.SecondaryButton
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.designsystem.theme.SuccessColor
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.core.designsystem.components.form.FormSection
import com.sportspot.app.core.designsystem.components.form.SwitchRow

@Composable
fun PaymentsSection(
    allowOnSite: Boolean,
    allowOnline: Boolean,
    isNew: Boolean,
    accountConnected: Boolean,
    chargesEnabled: Boolean,
    startingOnboarding: Boolean,
    error: Int?,
    onAllowOnSite: (Boolean) -> Unit,
    onAllowOnline: (Boolean) -> Unit,
    onSetUpPayouts: () -> Unit,
) {
    FormSection(
        title = stringResource(R.string.owner_section_payments),
        subtitle = stringResource(R.string.owner_section_payments_hint),
    ) {
        SwitchRow(
            title = stringResource(R.string.owner_pay_on_site),
            subtitle = stringResource(R.string.owner_pay_on_site_hint),
            checked = allowOnSite,
            onCheckedChange = onAllowOnSite,
        )
        SwitchRow(
            title = stringResource(R.string.owner_pay_online),
            subtitle = stringResource(R.string.owner_pay_online_hint),
            checked = allowOnline,
            onCheckedChange = onAllowOnline,
        )
        if (error != null) Text(stringResource(error), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        if (allowOnline) {
            when {
                isNew -> Text(
                    stringResource(R.string.owner_payouts_after_create),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                chargesEnabled -> StatusLine(Icons.Outlined.CheckCircle, stringResource(R.string.owner_payouts_ready), SuccessColor)
                else -> {
                    StatusLine(
                        Icons.Outlined.HourglassTop,
                        stringResource(if (accountConnected) R.string.owner_payouts_incomplete else R.string.owner_payouts_missing),
                        WarningColor,
                    )
                    SecondaryButton(
                        text = stringResource(if (accountConnected) R.string.owner_payouts_continue else R.string.owner_payouts_setup),
                        onClick = onSetUpPayouts,
                        loading = startingOnboarding,
                        icon = Icons.Outlined.AccountBalance,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusLine(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
