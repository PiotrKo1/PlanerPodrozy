package com.example.planerpodryzaliczenie.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class TripStatusTest {

    private val start = LocalDate.of(2027, 5, 10)
    private val end = LocalDate.of(2027, 5, 12)

    @Test
    fun beforeStartIsUpcomingWithDaysLeft() {
        val status = tripStatus(start, end, today = LocalDate.of(2027, 5, 1))
        assertEquals(TripStatus.Upcoming(9), status)
        assertEquals("Za 9 dni", formatTripStatus(status))
    }

    @Test
    fun dayBeforeStartSaysTomorrow() {
        val status = tripStatus(start, end, today = LocalDate.of(2027, 5, 9))
        assertEquals("Jutro wyjazd", formatTripStatus(status))
    }

    @Test
    fun duringTripReturnsCurrentDay() {
        assertEquals(TripStatus.Ongoing(1), tripStatus(start, end, today = start))
        assertEquals(TripStatus.Ongoing(3), tripStatus(start, end, today = end))
    }

    @Test
    fun afterEndIsFinished() {
        val status = tripStatus(start, end, today = LocalDate.of(2027, 5, 13))
        assertEquals(TripStatus.Finished, status)
        assertEquals("Zakończona", formatTripStatus(status))
    }
}
