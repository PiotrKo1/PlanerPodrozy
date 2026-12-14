package com.example.planerpodryzaliczenie.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.time.LocalDate

class TripValidatorTest {

    private val validator = TripValidator()
    private val day = LocalDate.of(2027, 5, 1)

    @Test
    fun pustaNazwaDajeBlad() {
        assertEquals("Podaj nazwę planu", validator.validate("  ", day, day).name)
    }

    @Test
    fun zaKrotkaNazwaDajeBlad() {
        assertNotNull(validator.validate("ab", day, day).name)
    }

    @Test
    fun koniecPrzedPoczatkiemDajeBladDat() {
        assertNotNull(validator.validate("Weekend", day, day.minusDays(1)).dates)
    }

    @Test
    fun poprawneDaneNieMajaBledow() {
        assertFalse(validator.validate("Weekend we Wrocławiu", day, day.plusDays(2)).hasErrors)
    }
}
