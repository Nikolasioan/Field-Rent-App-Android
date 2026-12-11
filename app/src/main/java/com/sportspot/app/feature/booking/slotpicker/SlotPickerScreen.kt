package com.sportspot.app.feature.booking.slotpicker

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.datestrip.DateStrip
import com.sportspot.app.core.designsystem.components.section.SectionHeader
import com.sportspot.app.core.designsystem.components.sport.SportBadge
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.DealText
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.SlotStatus
import com.sportspot.app.core.navigation.CheckoutRoute
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.booking.slotpicker.components.DurationSelector
import com.sportspot.app.feature.booking.slotpicker.components.SlotGrid
import java.time.LocalDate

@Composable
fun SlotPickerScreen(
    onBack: () -> Unit,
    onContinue: (CheckoutRoute) -> Unit,
    viewModel: SlotPickerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val field = state.field
    val company = state.company

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(field?.name ?: "", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            company?.name ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
                actions = { field?.let { SportBadge(it.sport, Modifier.padding(end = 16.dp)) } },
            )
        },
        bottomBar = {
            AnimatedVisibility(visible = state.selectedSlots.isNotEmpty()) {
                val slots = state.selectedSlots
                if (slots.isNotEmpty() && field != null && company != null) {
                    Surface(shadowElevation = 12.dp, color = MaterialTheme.colorScheme.surface) {
                        Row(
                            Modifier.fillMaxWidth().navigationBarsPadding().padding(Spacing.lg),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "${Formatters.day(state.selectedDate)} · " +
                                        Formatters.timeRange(slots.first().startAt, slots.last().endAt, company.timezone),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        Formatters.money(state.totalCents, field.currency),
                                        style = MaterialTheme.typography.titleLarge.merge(NumericStyle),
                                        color = if (state.originalTotalCents > state.totalCents) DealText else Color.Unspecified,
                                    )
                                    if (state.originalTotalCents > state.totalCents) {
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            Formatters.money(state.originalTotalCents, field.currency),
                                            style = MaterialTheme.typography.bodyMedium,
                                            textDecoration = TextDecoration.LineThrough,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(bottom = 2.dp),
                                        )
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    onContinue(
                                        CheckoutRoute(
                                            fieldId = field.id,
                                            companyId = company.id,
                                            startAt = slots.first().startAt,
                                            endAt = slots.last().endAt,
                                            slotCount = slots.size,
                                            priceCents = state.totalCents,
                                        ),
                                    )
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                            ) { Text(stringResource(R.string.action_continue)) }
                        }
                    }
                }
            }
        },
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            field == null || company == null -> state.error?.let {
                ErrorState(it, onRetry = viewModel::load, modifier = Modifier.padding(padding))
            }
            else -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = Spacing.md),
            ) {
                Text(
                    stringResource(R.string.slots_pick_day),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = Layout.gutter),
                )
                Spacer(Modifier.height(Spacing.sm))
                DateStrip(
                    dates = state.dates,
                    selected = state.selectedDate,
                    onSelect = viewModel::selectDate,
                    availability = state.availabilityByDate,
                )
                Spacer(Modifier.height(Spacing.lg))
                Box(Modifier.height(4.dp).fillMaxWidth()) {
                    if (state.dayLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
                }
                Column(Modifier.padding(horizontal = Layout.gutter)) {
                    SectionHeader(Formatters.longDay(state.selectedDate))
                    val day = state.day
                    // The first later day that still has a free time, to jump to from a full or closed day.
                    val nextFreeDay = state.dates.firstOrNull { it > state.selectedDate && (state.availabilityByDate[it] ?: 0) > 0 }
                    when {
                        day == null && state.dayError != null -> ErrorState(state.dayError!!, onRetry = viewModel::retryDay)
                        day == null -> Spacer(Modifier.height(120.dp))
                        day.closed || day.slots.isEmpty() -> EmptyState(
                            icon = Icons.Outlined.EventBusy,
                            title = stringResource(if (day.closed) R.string.slots_closed_title else R.string.slots_none_title),
                            message = day.note ?: stringResource(R.string.slots_none_message),
                            actionLabel = nextFreeDay?.let { stringResource(R.string.slots_next_free, Formatters.day(it)) },
                            onAction = nextFreeDay?.let { date -> { viewModel.selectDate(date) } },
                        )
                        else -> {
                            if (day.slots.none { it.status == SlotStatus.AVAILABLE }) {
                                FullyBookedBanner(nextFreeDay, onGo = viewModel::selectDate)
                            }
                            day.note?.let { NoteBanner(it) }
                            day.dealMinMinutes?.let { minutes ->
                                NoteBanner(stringResource(R.string.slots_deal_min, Formatters.duration(minutes.toLong())))
                            }
                            SlotGrid(
                                slots = day.slots,
                                selectedStarts = state.selectedSlots.map { it.startAt }.toSet(),
                                currency = day.currency,
                                onSlotClick = viewModel::selectSlot,
                            )
                            val chain = state.chainFromSelection
                            if (chain.size > 1) {
                                Spacer(Modifier.height(Spacing.xl))
                                Text(stringResource(R.string.slots_duration), style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(Spacing.sm))
                                DurationSelector(chain, state.slotCount, viewModel::setSlotCount)
                            }
                            Spacer(Modifier.height(Spacing.lg))
                            Text(
                                stringResource(R.string.slots_timezone_hint, day.timezone),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(96.dp))
            }
        }
    }
}

@Composable
private fun NoteBanner(note: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .background(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.shapes.medium)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
        Text(note, color = MaterialTheme.colorScheme.onTertiaryContainer, style = MaterialTheme.typography.bodyMedium)
    }
}

/** A full day: says so plainly and offers the next day that still has free times. */
@Composable
private fun FullyBookedBanner(nextFreeDay: LocalDate?, onGo: (LocalDate) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.medium)
            .padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Outlined.EventBusy, null, tint = MaterialTheme.colorScheme.onErrorContainer)
        Text(
            stringResource(R.string.slots_fully_booked_short),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f).padding(vertical = 8.dp),
        )
        if (nextFreeDay != null) {
            TextButton(onClick = { onGo(nextFreeDay) }) {
                Text(stringResource(R.string.slots_next_free_short, Formatters.day(nextFreeDay)), textAlign = TextAlign.End)
            }
        }
    }
}
