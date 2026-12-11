package com.sportspot.app.feature.owner.promotions.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.form.DateField
import com.sportspot.app.core.designsystem.components.form.FormSection
import com.sportspot.app.core.designsystem.components.form.SwitchRow
import com.sportspot.app.core.designsystem.components.form.TimeField
import com.sportspot.app.core.designsystem.components.sport.icon
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.layout.readableWidth
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.DiscountType
import com.sportspot.app.core.model.PromotionKind
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.promotions.components.kindLabel
import com.sportspot.app.feature.owner.promotions.editor.components.KindPicker
import com.sportspot.app.feature.owner.schedule.components.WeekdaySelector

@Composable
fun PromotionEditorScreen(
    onBack: () -> Unit,
    onSaved: (promotionId: String) -> Unit,
    viewModel: PromotionEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()

    LaunchedEffect(Unit) { viewModel.saved.collect(onSaved) }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isNew) R.string.promo_new else R.string.promo_edit)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        bottomBar = {
            if (!state.loading && state.loadError == null) {
                Surface(tonalElevation = 3.dp) {
                    PrimaryButton(
                        text = stringResource(
                            when {
                                !state.isNew -> R.string.action_save
                                state.draft.isCode -> R.string.promo_create_code
                                else -> R.string.promo_create_deal
                            },
                        ),
                        onClick = viewModel::save,
                        loading = state.saving,
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Layout.gutter, vertical = Spacing.md),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            state.loadError != null -> ErrorState(state.loadError!!, viewModel::load, Modifier.padding(padding))
            else -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Layout.gutter, vertical = Spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                EditorForm(state, viewModel, Modifier.readableWidth(Layout.MaxFormWidth))
            }
        }
    }
}

@Composable
private fun EditorForm(state: PromotionEditorUiState, viewModel: PromotionEditorViewModel, modifier: Modifier) {
    val draft = state.draft
    val errors = state.errors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        if (state.isNew) {
            KindPicker(draft.kind, viewModel::selectKind)
        }

        FormSection(
            title = stringResource(R.string.promo_section_what),
            subtitle = if (state.isNew) null else kindLabel(draft.kind),
        ) {
            AppTextField(
                value = draft.name,
                onValueChange = { v -> viewModel.edit { it.copy(name = v) } },
                label = stringResource(R.string.promo_name),
                supportingText = stringResource(if (draft.isCode) R.string.promo_name_code_hint else R.string.promo_name_deal_hint),
                leadingIcon = Icons.AutoMirrored.Outlined.Label,
                error = errors[PromotionDraft.NAME]?.let { stringResource(it) },
                maxLength = 60,
            )
            if (draft.isCode) {
                Row(verticalAlignment = Alignment.Top) {
                    AppTextField(
                        value = draft.code,
                        onValueChange = { v ->
                            viewModel.edit { it.copy(code = v.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' }) }
                        },
                        label = stringResource(R.string.promo_code),
                        supportingText = stringResource(if (state.used) R.string.promo_code_locked else R.string.promo_code_hint),
                        leadingIcon = Icons.Outlined.ConfirmationNumber,
                        error = errors[PromotionDraft.CODE]?.let { stringResource(it) },
                        enabled = !state.used,
                        maxLength = 20,
                        modifier = Modifier.weight(1f),
                    )
                    if (!state.used) {
                        IconButton(onClick = viewModel::generateCode, modifier = Modifier.padding(top = 8.dp)) {
                            Icon(Icons.Outlined.AutoAwesome, stringResource(R.string.promo_code_generate))
                        }
                    }
                }
            }
        }

        FormSection(
            title = stringResource(R.string.promo_section_discount),
            subtitle = stringResource(if (draft.isCode) R.string.promo_discount_code_hint else R.string.promo_discount_deal_hint),
        ) {
            val types = listOf(DiscountType.PERCENT, DiscountType.AMOUNT)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                types.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = draft.discountType == type,
                        onClick = { viewModel.selectDiscountType(type) },
                        shape = SegmentedButtonDefaults.itemShape(index, types.size),
                    ) {
                        Text(
                            if (type == DiscountType.PERCENT) {
                                stringResource(R.string.promo_type_percent)
                            } else {
                                stringResource(R.string.promo_type_amount, state.currency)
                            },
                        )
                    }
                }
            }
            AppTextField(
                value = draft.value,
                onValueChange = { v -> viewModel.edit { it.copy(value = v) } },
                label = stringResource(R.string.promo_value),
                keyboardType = if (draft.discountType == DiscountType.PERCENT) KeyboardType.Number else KeyboardType.Decimal,
                suffix = if (draft.discountType == DiscountType.PERCENT) "%" else Formatters.currencySymbol(state.currency),
                supportingText = if (draft.discountType == DiscountType.AMOUNT && !draft.isCode) {
                    stringResource(R.string.promo_value_per_slot)
                } else {
                    null
                },
                error = errors[PromotionDraft.VALUE]?.let { stringResource(it) },
                maxLength = if (draft.discountType == DiscountType.PERCENT) 3 else 8,
            )
        }

        FormSection(title = stringResource(R.string.promo_section_when)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                DateField(
                    label = stringResource(R.string.promo_starts),
                    value = draft.startsOn,
                    onChange = { d -> if (d != null) viewModel.edit { it.copy(startsOn = d) } },
                    minDate = minOf(state.today, draft.startsOn),
                    modifier = Modifier.weight(1f),
                )
                DateField(
                    label = stringResource(R.string.promo_ends),
                    value = draft.endsOn,
                    onChange = { d -> viewModel.edit { it.copy(endsOn = d) } },
                    placeholder = stringResource(R.string.promo_no_end),
                    minDate = maxOf(state.today, draft.startsOn),
                    clearable = true,
                    modifier = Modifier.weight(1f),
                )
            }
            errors[PromotionDraft.DATES]?.let { ErrorLine(stringResource(it)) }

            Text(stringResource(R.string.promo_days), style = MaterialTheme.typography.titleSmall)
            WeekdaySelector(draft.weekdays, onChange = { days -> viewModel.edit { it.copy(weekdays = days) } })
            errors[PromotionDraft.DAYS]?.let { ErrorLine(stringResource(it)) }

            SwitchRow(
                title = stringResource(R.string.promo_only_hours),
                subtitle = stringResource(R.string.promo_only_hours_hint),
                checked = draft.timed,
                onCheckedChange = { v -> viewModel.edit { it.copy(timed = v) } },
            )
            if (draft.timed) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    TimeField(
                        label = stringResource(R.string.promo_from),
                        value = draft.startTime,
                        onChange = { t -> viewModel.edit { it.copy(startTime = t) } },
                        modifier = Modifier.weight(1f),
                    )
                    TimeField(
                        label = stringResource(R.string.promo_to),
                        value = draft.endTime,
                        onChange = { t -> viewModel.edit { it.copy(endTime = t) } },
                        modifier = Modifier.weight(1f),
                    )
                }
                errors[PromotionDraft.HOURS]?.let { ErrorLine(stringResource(it)) }
            }
        }

        if (state.fields.size > 1) {
            FormSection(
                title = stringResource(R.string.promo_section_fields),
                subtitle = stringResource(R.string.promo_fields_hint),
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    SelectableChip(
                        label = stringResource(R.string.deal_all_fields),
                        selected = draft.fieldIds.isEmpty(),
                        onClick = viewModel::allFields,
                    )
                    state.fields.forEach { field ->
                        SelectableChip(
                            label = field.name,
                            selected = field.id in draft.fieldIds,
                            onClick = { viewModel.toggleField(field.id) },
                            icon = field.sport.icon,
                        )
                    }
                }
            }
        }

        FormSection(
            title = stringResource(R.string.promo_section_rules),
            subtitle = stringResource(R.string.promo_rules_hint),
        ) {
            AppTextField(
                value = draft.maxUses,
                onValueChange = { v -> viewModel.edit { it.copy(maxUses = v.filter(Char::isDigit)) } },
                label = stringResource(R.string.promo_max_uses),
                supportingText = stringResource(R.string.promo_max_uses_hint),
                keyboardType = KeyboardType.Number,
                error = errors[PromotionDraft.MAX_USES]?.let { stringResource(it) },
                maxLength = 6,
            )
            SwitchRow(
                title = stringResource(R.string.promo_once_per_player),
                subtitle = stringResource(R.string.promo_once_per_player_hint),
                checked = draft.oncePerPlayer,
                onCheckedChange = { v -> viewModel.edit { it.copy(oncePerPlayer = v) } },
            )
            SwitchRow(
                title = stringResource(R.string.promo_new_customers),
                subtitle = stringResource(R.string.promo_new_customers_hint),
                checked = draft.newCustomersOnly,
                onCheckedChange = { v -> viewModel.edit { it.copy(newCustomersOnly = v) } },
            )
            Text(stringResource(R.string.promo_min_length), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SelectableChip(
                    label = stringResource(R.string.promo_min_length_any),
                    selected = draft.minMinutes == null,
                    onClick = { viewModel.edit { it.copy(minMinutes = null) } },
                )
                PromotionDraft.MIN_LENGTHS.forEach { minutes ->
                    SelectableChip(
                        label = Formatters.duration(minutes.toLong()),
                        selected = draft.minMinutes == minutes,
                        onClick = { viewModel.edit { it.copy(minMinutes = minutes) } },
                    )
                }
            }
        }

        if (!state.isNew) {
            Text(
                stringResource(R.string.promo_edit_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ErrorLine(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}
