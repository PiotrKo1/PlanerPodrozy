package com.example.planerpodryzaliczenie.domain.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PlaceValidatorTest {

    private val validator = PlaceValidator()

    @Test
    fun poprawnaAtrakcjaNieMaBledow() {
        assertFalse(validator.validate("Rynek", "51.11", "17.032", "1", 3).hasErrors)
    }

    @Test
    fun przecinekWWspolrzednychJestAkceptowany() {
        assertNull(validator.validate("Rynek", "51,11", "17,032", "1", 3).lat)
    }

    @Test
    fun szerokoscPozaZakresemDajeBlad() {
        assertNotNull(validator.validate("Rynek", "200", "17.0", "1", 3).lat)
    }

    @Test
    fun dzienPozaPlanemDajeBlad() {
        assertNotNull(validator.validate("Rynek", "51.1", "17.0", "5", 3).day)
    }

    @Test
    fun pustaNazwaDajeBlad() {
        assertNotNull(validator.validate("", "51.1", "17.0", "1", 3).name)
    }
}
