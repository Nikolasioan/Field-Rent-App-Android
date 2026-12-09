package com.sportspot.app.core.designsystem.components.textfield

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.Spacing

/**
 * A one-time code input shown as separate boxes (one per digit) over a single text field, so
 * typing, deleting and pasting all work like a normal field.
 */
@Composable
fun CodeField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    length: Int = 6,
    error: String? = null,
    enabled: Boolean = true,
    autoFocus: Boolean = true,
    onComplete: (String) -> Unit = {},
) {
    val focusRequester = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    if (autoFocus) LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    Column(modifier.fillMaxWidth()) {
        BasicTextField(
            value = value,
            onValueChange = { input ->
                val digits = input.filter(Char::isDigit).take(length)
                if (digits != value) {
                    onValueChange(digits)
                    if (digits.length == length) onComplete(digits)
                }
            },
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (value.length == length) onComplete(value) }),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { focused = it.isFocused }
                .semantics { contentDescription = label },
            decorationBox = {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
                ) {
                    repeat(length) { index ->
                        val char = value.getOrNull(index)
                        val active = focused && (index == value.length || (index == length - 1 && value.length == length))
                        val borderColor = when {
                            error != null -> MaterialTheme.colorScheme.error
                            active -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Box(
                            Modifier
                                .weight(1f, fill = false)
                                .widthIn(max = 56.dp)
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                                .border(if (active) 2.dp else 1.dp, borderColor, MaterialTheme.shapes.medium),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = char?.toString().orEmpty(),
                                style = MaterialTheme.typography.headlineSmall.merge(NumericStyle),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            },
        )
        if (error != null) {
            Text(
                error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = Spacing.lg, top = Spacing.xs),
            )
        }
    }
}
