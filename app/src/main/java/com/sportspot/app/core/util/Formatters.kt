package com.sportspot.app.core.util

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Currency
import java.util.Locale

object Formatters {

    fun money(cents: Int, currency: String): String {
        val format = NumberFormat.getCurrencyInstance(Locale.getDefault())
        runCatching { format.currency = Currency.getInstance(currency.uppercase()) }
        format.maximumFractionDigits = if (cents % 100 == 0) 0 else 2
        return format.format(cents / 100.0)
    }

    /** "€" for "eur", for the suffix of price fields. Falls back to the upper-case code. */
    fun currencySymbol(currency: String): String =
        runCatching { Currency.getInstance(currency.uppercase()).getSymbol(Locale.getDefault()) }
            .getOrDefault(currency.uppercase())

    fun parseInstant(iso: String): Instant = OffsetDateTime.parse(iso).toInstant()

    /** A moment in the device's time zone, e.g. "9 Dec 2026, 11:47". */
    fun dateTime(iso: String): String = runCatching {
        parseInstant(iso).atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(Locale.getDefault()))
    }.getOrDefault(iso)

    fun zoned(iso: String, zone: String): ZonedDateTime =
        parseInstant(iso).atZone(runCatching { ZoneId.of(zone) }.getOrDefault(ZoneId.systemDefault()))

    private val timeFormatter: DateTimeFormatter get() = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    private val dayFormatter: DateTimeFormatter
        get() = DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault())
    private val longDayFormatter: DateTimeFormatter
        get() = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Locale.getDefault())

    fun time(dateTime: ZonedDateTime): String = dateTime.format(timeFormatter)
    fun time(localTime: LocalTime): String = localTime.format(timeFormatter)

    /** "18:00" from an API wall-clock time such as "18:00:00". */
    fun apiTime(value: String): String = runCatching { time(LocalTime.parse(value)) }.getOrDefault(value.take(5))

    fun timeRange(startIso: String, endIso: String, zone: String): String =
        "${time(zoned(startIso, zone))} – ${time(zoned(endIso, zone))}"

    fun day(date: LocalDate): String = date.format(dayFormatter)
    fun day(dateTime: ZonedDateTime): String = dateTime.format(dayFormatter)
    fun longDay(date: LocalDate): String = date.format(longDayFormatter).replaceFirstChar { it.uppercase() }

    fun dayOfMonth(date: LocalDate): String = date.dayOfMonth.toString()
    fun shortWeekday(date: LocalDate): String =
        date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault())
            .replaceFirstChar { it.uppercase() }

    fun rating(value: Double): String = String.format(Locale.getDefault(), "%.1f", value)

    fun distance(km: Double): String =
        if (km < 1) "${(km * 1000).toInt()} m" else String.format(Locale.getDefault(), "%.1f km", km)

    fun durationMinutes(startIso: String, endIso: String): Long =
        java.time.Duration.between(parseInstant(startIso), parseInstant(endIso)).toMinutes()

    /** "1h 30m", "2h", "45m" in English, "1 ώ. 30 λ." in Greek: the locale's short unit names. */
    fun duration(minutes: Long): String {
        val h = minutes / 60
        val m = minutes % 60
        val measures = buildList {
            if (h > 0) add(android.icu.util.Measure(h, android.icu.util.MeasureUnit.HOUR))
            if (m > 0 || h == 0L) add(android.icu.util.Measure(m, android.icu.util.MeasureUnit.MINUTE))
        }
        return runCatching {
            android.icu.text.MeasureFormat.getInstance(Locale.getDefault(), android.icu.text.MeasureFormat.FormatWidth.NARROW)
                .formatMeasures(*measures.toTypedArray())
        }.getOrElse {
            when {
                h > 0 && m > 0 -> "${h}h ${m}m"
                h > 0 -> "${h}h"
                else -> "${m}m"
            }
        }
    }

    /** Parses a user-typed price such as "25", "25.5" or "25,50" into cents. */
    fun parsePriceCents(input: String): Int? {
        val normalized = input.trim().replace(',', '.')
        val value = normalized.toBigDecimalOrNull() ?: return null
        if (value.signum() < 0 || value.scale() > 2) return null
        return value.movePointRight(2).toInt()
    }

    fun priceInput(cents: Int): String =
        if (cents % 100 == 0) (cents / 100).toString() else String.format(Locale.US, "%.2f", cents / 100.0)
}
