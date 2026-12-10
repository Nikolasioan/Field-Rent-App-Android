package com.sportspot.app.feature.booking.checkout.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.DealText
import com.sportspot.app.core.designsystem.theme.Spacing

/**
 * "Have a code?" at checkout. Closed it's one quiet line, so people without a code aren't made to
 * feel they're missing out; open it checks the code with the server and shows what it did.
 */
@Composable
fun PromoCodeBox(
    open: Boolean,
    input: String,
    appliedCode: String?,
    checking: Boolean,
    error: String?,
    betterDealKept: Boolean,
    enabled: Boolean,
    onOpen: () -> Unit,
    onChange: (String) -> Unit,
    onApply: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(targetState = Triple(open, appliedCode, enabled), modifier = modifier, label = "promo") { (isOpen, code, canEdit) ->
        when {
            code != null -> Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, DealText),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, null, tint = DealText, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.checkout_code_applied, code), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    if (canEdit) TextButton(onClick = onRemove) { Text(stringResource(R.string.action_remove)) }
                }
            }
            !isOpen -> TextButton(onClick = onOpen, enabled = canEdit) {
                Icon(Icons.Outlined.LocalOffer, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.checkout_have_code))
            }
            else -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = onChange,
                        label = { Text(stringResource(R.string.checkout_code_label)) },
                        singleLine = true,
                        isError = error != null,
                        enabled = canEdit && !checking,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onApply() }),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(Spacing.sm))
                    TextButton(
                        onClick = onApply,
                        enabled = canEdit && !checking && input.isNotBlank(),
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        if (checking) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text(stringResource(R.string.action_apply))
                    }
                }
                when {
                    error != null -> Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    betterDealKept -> Text(
                        stringResource(R.string.checkout_code_better_deal),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
