package com.example.planerpodryzaliczenie.ui.components

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val polish: Locale = Locale.forLanguageTag("pl-PL")
private val dayMonth = DateTimeFormatter.ofPattern("d MMMM", polish)
private val dayMonthYear = DateTimeFormatter.ofPattern("d MMMM yyyy", polish)
private val weekdayDayMonth = DateTimeFormatter.ofPattern("EEEE, d MMMM", polish)

fun formatKm(meters: Double): String = String.format(polish, "%.1f km", meters / 1000)

fun formatDuration(seconds: Double): String {
    val minutes = Math.round(seconds / 60).toInt()
    return if (minutes < 60) "$minutes min" else "${minutes / 60} h ${minutes % 60} min"
}

fun tripDays(start: LocalDate, end: LocalDate): Int = ChronoUnit.DAYS.between(start, end).toInt() + 1

fun formatTripDates(start: LocalDate, end: LocalDate): String {
    val days = tripDays(start, end)
    val daysText = if (days == 1) "1 dzień" else "$days dni"
    return "${start.format(dayMonth)} – ${end.format(dayMonthYear)} · $daysText"
}

fun formatDayHeader(day: Int, start: LocalDate): String =
    "Dzień $day · ${start.plusDays((day - 1).toLong()).format(weekdayDayMonth)}"

fun formatDayDate(day: Int, start: LocalDate): String =
    start.plusDays((day - 1).toLong()).format(weekdayDayMonth)

sealed interface TripStatus {
    data class Upcoming(val daysLeft: Long) : TripStatus
    data class Ongoing(val day: Int) : TripStatus
    data object Finished : TripStatus
}

fun tripStatus(start: LocalDate, end: LocalDate, today: LocalDate = LocalDate.now()): TripStatus = when {
    today.isBefore(start) -> TripStatus.Upcoming(ChronoUnit.DAYS.between(today, start))
    today.isAfter(end) -> TripStatus.Finished
    else -> TripStatus.Ongoing(ChronoUnit.DAYS.between(start, today).toInt() + 1)
}

fun formatTripStatus(status: TripStatus): String = when (status) {
    is TripStatus.Upcoming -> if (status.daysLeft == 1L) "Jutro wyjazd" else "Za ${status.daysLeft} dni"
    is TripStatus.Ongoing -> "W trakcie · dzień ${status.day}"
    TripStatus.Finished -> "Zakończona"
}
