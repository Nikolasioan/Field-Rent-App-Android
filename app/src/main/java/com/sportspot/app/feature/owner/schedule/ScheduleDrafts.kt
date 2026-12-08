package com.sportspot.app.feature.owner.schedule

import com.sportspot.app.core.model.AvailabilityRule
import com.sportspot.app.core.network.api.ExceptionRequest
import com.sportspot.app.core.network.api.RuleRequest
import com.sportspot.app.core.util.Formatters
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val apiTimeFormat = DateTimeFormatter.ofPattern("HH:mm")

/** Editable weekly rule. [stepMinutes] null means "back to back" (step = slot length). */
data class RuleDraft(
    val id: String? = null,
    val weekdays: Set<Int> = setOf(1, 2, 3, 4, 5),
    val start: LocalTime = LocalTime.of(17, 0),
    val end: LocalTime = LocalTime.MIDNIGHT,
    val slotMinutes: Int = 60,
    val stepMinutes: Int? = null,
    val price: String = "",
    val validFrom: LocalDate? = null,
    val validUntil: LocalDate? = null,
    val label: String = "",
    val isActive: Boolean = true,
) {
    /** Minutes in the window; an end of 00:00 means midnight (and 00:00–00:00 the whole day). */
    val windowMinutes: Int
        get() {
            val startMin = start.toSecondOfDay() / 60
            val endMin = if (end == LocalTime.MIDNIGHT) 24 * 60 else end.toSecondOfDay() / 60
            return endMin - startMin
        }

    val slotCount: Int
        get() {
            val step = stepMinutes ?: slotMinutes
            return if (windowMinutes < slotMinutes) 0 else (windowMinutes - slotMinutes) / step + 1
        }

    fun toRequest(priceCents: Int?) = RuleRequest(
        weekdays = weekdays.sorted(),
        startTime = start.format(apiTimeFormat),
        endTime = end.format(apiTimeFormat),
        slotMinutes = slotMinutes,
        stepMinutes = stepMinutes,
        priceCents = priceCents,
        validFrom = validFrom?.toString(),
        validUntil = validUntil?.toString(),
        label = label.trim().ifBlank { null },
        isActive = isActive,
    )

    companion object {
        fun from(rule: AvailabilityRule) = RuleDraft(
            id = rule.id,
            weekdays = rule.weekdays.toSet(),
            start = LocalTime.parse(rule.startTime),
            end = LocalTime.parse(rule.endTime),
            slotMinutes = rule.slotMinutes,
            stepMinutes = rule.stepMinutes.takeIf { it != rule.slotMinutes },
            price = rule.priceCents?.let(Formatters::priceInput).orEmpty(),
            validFrom = rule.validFrom?.let(LocalDate::parse),
            validUntil = rule.validUntil?.let(LocalDate::parse),
            label = rule.label.orEmpty(),
            isActive = rule.isActive,
        )
    }
}

/** Editable special date (closure or custom hours). */
data class ExceptionDraft(
    val date: LocalDate,
    val isClosed: Boolean = true,
    val start: LocalTime = LocalTime.of(10, 0),
    val end: LocalTime = LocalTime.of(14, 0),
    val slotMinutes: Int = 60,
    val price: String = "",
    val note: String = "",
) {
    fun toRequest(priceCents: Int?) = ExceptionRequest(
        date = date.toString(),
        isClosed = isClosed,
        startTime = if (isClosed) null else start.format(apiTimeFormat),
        endTime = if (isClosed) null else end.format(apiTimeFormat),
        slotMinutes = slotMinutes,
        stepMinutes = null,
        priceCents = if (isClosed) null else priceCents,
        note = note.trim().ifBlank { null },
    )
}
